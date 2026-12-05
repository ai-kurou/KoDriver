package kurou.kodriver.core.narrator

import kotlin.test.Test
import kotlin.test.assertEquals

class SpeakWithOutcomeTest {
    @Test
    fun `キュー再生が有効なら queued を返す`() {
        val calls = mutableListOf<String>()

        val result =
            speakWithOutcome(
                eventKey = "low",
                currentKey = { "high" },
                autoReadoutOrder = listOf("high", "low"),
                queueEnabled = true,
                speak = { queue -> calls += "speak:$queue" },
                outcomes =
                    SpeakOutcomes(
                        skipped = "skipped",
                        queued = "queued",
                        interrupted = "interrupted",
                        spoken = "spoken",
                    ),
            )

        assertEquals("queued", result)
        assertEquals(listOf("speak:true"), calls)
    }

    @Test
    fun `優先度に負けた場合は skipped を返す`() {
        val calls = mutableListOf<String>()

        val result =
            speakWithOutcome(
                eventKey = "low",
                currentKey = { "high" },
                autoReadoutOrder = listOf("high", "low"),
                queueEnabled = false,
                speak = { queue -> calls += "speak:$queue" },
                outcomes =
                    SpeakOutcomes(
                        skipped = "skipped",
                        queued = "queued",
                        interrupted = "interrupted",
                        spoken = "spoken",
                    ),
            )

        assertEquals("skipped", result)
        assertEquals(emptyList(), calls)
    }

    @Test
    fun `優先度に勝った場合は interrupted を返す`() {
        val calls = mutableListOf<String>()

        val result =
            speakWithOutcome(
                eventKey = "high",
                currentKey = { "low" },
                autoReadoutOrder = listOf("high", "low"),
                queueEnabled = false,
                speak = { queue -> calls += "speak:$queue" },
                outcomes =
                    SpeakOutcomes(
                        skipped = "skipped",
                        queued = "queued",
                        interrupted = "interrupted",
                        spoken = "spoken",
                    ),
            )

        assertEquals("interrupted", result)
        assertEquals(listOf("speak:false"), calls)
    }

    @Test
    fun `再生中のイベントがなければ spoken を返す`() {
        val calls = mutableListOf<String>()

        val result =
            speakWithOutcome(
                eventKey = "high",
                currentKey = { null },
                autoReadoutOrder = listOf("high", "low"),
                queueEnabled = false,
                speak = { queue -> calls += "speak:$queue" },
                outcomes =
                    SpeakOutcomes(
                        skipped = "skipped",
                        queued = "queued",
                        interrupted = "interrupted",
                        spoken = "spoken",
                    ),
            )

        assertEquals("spoken", result)
        assertEquals(listOf("speak:false"), calls)
    }

    @Test
    fun `手動の読み上げは再生中の状態に応じて interrupted・queued・spoken を返す`() {
        // (再生中のキー, 再生中が手動か, 期待する結果, 期待する speak の queue 引数)
        listOf(
            Quad("auto", false, "interrupted", "speak:false"),
            Quad("manual2", true, "queued", "speak:true"),
            Quad(null, false, "spoken", "speak:false"),
        ).forEach { (currentKey, currentIsManual, expected, expectedCall) ->
            val calls = mutableListOf<String>()

            val result = manualOutcome(calls, currentKey = currentKey, currentIsManual = currentIsManual)

            assertEquals(expected, result)
            assertEquals(listOf(expectedCall), calls)
        }
    }

    @Test
    fun `手動の再生中に自動イベントが来てキュー無効なら skipped を返す`() {
        val calls = mutableListOf<String>()

        val result =
            speakWithOutcome(
                eventKey = "high",
                currentKey = { "low" },
                autoReadoutOrder = listOf("high", "low"),
                queueEnabled = false,
                speak = { queue -> calls += "speak:$queue" },
                outcomes = OUTCOMES,
                currentIsManual = { true },
            )

        assertEquals("skipped", result)
        assertEquals(emptyList(), calls)
    }

    private fun manualOutcome(
        calls: MutableList<String>,
        currentKey: String?,
        currentIsManual: Boolean,
    ): String =
        speakWithOutcome(
            eventKey = "manual",
            currentKey = { currentKey },
            autoReadoutOrder = emptyList(),
            queueEnabled = false,
            speak = { queue -> calls += "speak:$queue" },
            outcomes = OUTCOMES,
            isManual = true,
            currentIsManual = { currentIsManual },
        )

    private data class Quad(
        val currentKey: String?,
        val currentIsManual: Boolean,
        val expected: String,
        val expectedCall: String,
    )

    private companion object {
        val OUTCOMES =
            SpeakOutcomes(
                skipped = "skipped",
                queued = "queued",
                interrupted = "interrupted",
                spoken = "spoken",
            )
    }
}
