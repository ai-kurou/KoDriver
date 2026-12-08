package kurou.kodriver.core.narrator

import kotlin.test.Test
import kotlin.test.assertEquals

class SpeakWithOutcomeTest {
    @Test
    fun `自動の読み上げはキュー設定と優先度に応じて queued・skipped・interrupted・spoken を返す`() {
        listOf(
            AutoCase("キュー再生が有効", "low", "high", true, "queued", listOf("speak:true")),
            AutoCase("優先度に負けた", "low", "high", false, "skipped", emptyList()),
            AutoCase("優先度に勝った", "high", "low", false, "interrupted", listOf("speak:false")),
            AutoCase("再生中のイベントがない", "high", null, false, "spoken", listOf("speak:false")),
        ).forEach { (name, eventKey, currentKey, queueEnabled, expected, expectedCalls) ->
            val calls = mutableListOf<String>()
            val result =
                speakWithOutcome(
                    eventKey = eventKey,
                    currentKey = { currentKey },
                    autoReadoutOrder = listOf("high", "low"),
                    queueEnabled = queueEnabled,
                    speak = { queue -> calls += "speak:$queue" },
                    outcomes = OUTCOMES,
                )

            assertEquals(expected, result, name)
            assertEquals(expectedCalls, calls, name)
        }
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

    private data class AutoCase(
        val name: String,
        val eventKey: String,
        val currentKey: String?,
        val queueEnabled: Boolean,
        val expected: String,
        val expectedCalls: List<String>,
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
