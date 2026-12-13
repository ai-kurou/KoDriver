package kurou.kodriver.core.feedbackdata

import io.sentry.Hint
import io.sentry.Scope
import io.sentry.SentryOptions
import io.sentry.protocol.SentryId
import kotlinx.coroutines.test.runTest
import kurou.kodriver.domain.feedback.model.Feedback
import kurou.kodriver.domain.feedback.model.FeedbackType
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue
import io.sentry.protocol.Feedback as SentryFeedback

class SentryFeedbackSenderRepositoryTest {
    @Test
    fun `Sentryにフィードバックを送信する`() =
        runTest {
            val sentryId = SentryId("0123456789abcdef0123456789abcdef")
            var capturedFeedback: SentryFeedback? = null
            var capturedHint: Hint? = null
            var captureFeedbackCount = 0
            val scope = Scope(SentryOptions())
            val repository =
                SentryFeedbackSenderRepository(
                    captureFeedback = { sentryFeedback, hint, configureScope ->
                        captureFeedbackCount += 1
                        capturedFeedback = sentryFeedback
                        capturedHint = hint
                        configureScope.run(scope)
                        sentryId
                    },
                )

            val result =
                repository.send(
                    Feedback(
                        type = FeedbackType.FeatureRequest,
                        message = "要望です",
                        email = "user@example.com",
                        name = "Kurou",
                        includesDiagnostics = true,
                    ),
                )

            assertTrue(result.isSuccess)
            assertEquals(1, captureFeedbackCount)
            assertEquals("要望です", capturedFeedback?.message)
            assertEquals("user@example.com", capturedFeedback?.contactEmail)
            assertEquals("Kurou", capturedFeedback?.name)
            assertTrue(capturedHint != null)
            assertEquals("feature_request", scope.tags["feedback.type"])
            val context = scope.contexts.get("kodriver.feedback") as Map<*, *>
            assertEquals(true, context["includesDiagnostics"])
            assertTrue(!context.containsKey("telemetryLogId"))
            assertTrue(!context.containsKey("telemetryLogJson"))
        }

    @Test
    fun `添付されたテレメトリログの情報をコンテキストへ含めて送信する`() =
        runTest {
            val sentryId = SentryId("0123456789abcdef0123456789abcdef")
            val scope = Scope(SentryOptions())
            val repository =
                SentryFeedbackSenderRepository(
                    captureFeedback = { _, _, configureScope ->
                        configureScope.run(scope)
                        sentryId
                    },
                )

            val result =
                repository.send(
                    Feedback(
                        type = FeedbackType.BugReport,
                        message = "本文",
                        telemetryLogId = 1L,
                        telemetryLogJson = """{"lapCount":1}""",
                    ),
                )

            assertTrue(result.isSuccess)
            val context = scope.contexts.get("kodriver.feedback") as Map<*, *>
            assertEquals(1L, context["telemetryLogId"])
            assertEquals("""{"lapCount":1}""", context["telemetryLogJson"])
        }

    @Test
    fun `Sentryが空のIDを返したらResult failureを返す`() =
        runTest {
            var captureFeedbackCount = 0
            val repository =
                SentryFeedbackSenderRepository(
                    captureFeedback = { _, _, _ ->
                        captureFeedbackCount += 1
                        SentryId.EMPTY_ID
                    },
                )

            val result =
                repository.send(
                    Feedback(
                        type = FeedbackType.Other,
                        message = "本文",
                    ),
                )

            assertTrue(result.isFailure)
            assertEquals(1, captureFeedbackCount)
            assertIs<IllegalStateException>(result.exceptionOrNull())
            assertEquals("Sentry did not accept feedback.", result.exceptionOrNull()?.message)
        }

    @Test
    fun `Sentry送信に失敗したらResult failureを返す`() =
        runTest {
            var captureFeedbackCount = 0
            val repository =
                SentryFeedbackSenderRepository(
                    captureFeedback = { _, _, _ ->
                        captureFeedbackCount += 1
                        error("failed")
                    },
                )

            val result =
                repository.send(
                    Feedback(
                        type = FeedbackType.Other,
                        message = "本文",
                    ),
                )

            assertTrue(result.isFailure)
            assertEquals(1, captureFeedbackCount)
            assertEquals("failed", result.exceptionOrNull()?.message)
        }
}
