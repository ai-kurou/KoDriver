package kurou.kodriver.feature.speechrecognition

import kotlin.test.Test
import kotlin.test.assertEquals

class SpeechRecognitionUiStateTest {
    @Test
    fun `カットの閾値はコマンド待ちでコマンド受付中もカットする設定がオフのときだけ使わない`() {
        val cases =
            listOf(
                "ウェイクワード待ちは閾値をそのまま使う" to
                    SpeechRecognitionUiState(status = SpeechRecognitionStatus.Listening, cutThreshold = 0.3f) to 0.3f,
                "コマンド待ちでカット設定がオフなら閾値を使わない" to
                    SpeechRecognitionUiState(
                        status = SpeechRecognitionStatus.CommandWaiting,
                        cutThreshold = 0.3f,
                        cutInCommand = false,
                    ) to 0f,
                "コマンド待ちでカット設定がオンなら閾値をそのまま使う" to
                    SpeechRecognitionUiState(
                        status = SpeechRecognitionStatus.CommandWaiting,
                        cutThreshold = 0.3f,
                        cutInCommand = true,
                    ) to 0.3f,
            )

        cases.forEach { (nameAndState, expected) ->
            val (name, state) = nameAndState
            assertEquals(expected, state.effectiveCutThreshold, name)
        }
    }
}
