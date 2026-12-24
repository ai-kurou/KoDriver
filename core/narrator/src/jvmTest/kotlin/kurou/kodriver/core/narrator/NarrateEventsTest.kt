package kurou.kodriver.core.narrator

import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class NarrateEventsTest {
    @Test
    fun `本文がないイベントは再生せず skipped として記録し後続を処理する`() =
        runTest {
            val calls = mutableListOf<String>()

            val dropped =
                narrateEvents(
                    events = listOf("fail", "null", "blank", "ok"),
                    resolveText = {
                        when (it) {
                            "fail" -> error("解決失敗")
                            "null" -> null
                            "blank" -> " "
                            else -> "本文"
                        }
                    },
                    speak = { event, text ->
                        calls += "speak:$event:$text"
                        "spoken"
                    },
                    skipped = "skipped",
                    buildLog = { event, text, outcome -> "$event:$text:$outcome" },
                    saveLog = { calls += "save:$it" },
                    onOutcome = { calls += "outcome:$it" },
                )

            assertFalse(dropped)
            assertEquals(
                listOf(
                    "save:fail::skipped",
                    "outcome:skipped",
                    "save:null::skipped",
                    "outcome:skipped",
                    "save:blank::skipped",
                    "outcome:skipped",
                    "speak:ok:本文",
                    "save:ok:本文:spoken",
                    "outcome:spoken",
                ),
                calls,
            )
        }

    @Test
    fun `本文があるのに skipped なら true を返しログ保存に失敗しても後続を処理する`() =
        runTest {
            val saved = mutableListOf<String>()

            val dropped =
                narrateEvents(
                    events = listOf("first", "second"),
                    resolveText = { it },
                    speak = { event, _ -> if (event == "first") "skipped" else "spoken" },
                    skipped = "skipped",
                    buildLog = { event, _, outcome -> "$event:$outcome" },
                    saveLog = {
                        saved += it
                        error("保存失敗")
                    },
                )

            assertTrue(dropped)
            assertEquals(listOf("first:skipped", "second:spoken"), saved)
        }
}
