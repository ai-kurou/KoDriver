package kurou.kodriver.domain.speechrecognition.model

import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class SpeechRecognitionWakeWordTest {
    @Test
    fun `ウェイクワードを含む候補を検出する`() {
        val cases =
            listOf(
                "表記ゆれのコドライバ" to listOf("コドライバ"),
                "表記ゆれのコドライヴァー" to listOf("コドライヴァー"),
                "コドライバー" to listOf("コドライバー"),
                "このドライバー" to listOf("このドライバー"),
                "後続の語が付いている" to listOf("コドライバー燃料"),
                "2番目以降の候補だけに含まれる" to listOf("ドライ", "このドライバー"),
            )

        cases.forEach { (name, candidates) ->
            assertTrue(containsSpeechRecognitionWakeWord(candidates), name)
        }
    }

    @Test
    fun `ウェイクワードを含まない候補や空の候補は検出しない`() {
        val cases =
            listOf(
                "ウェイクワードを含まない候補" to listOf("燃料", "タイヤ"),
                "コもこのも付かない単独のドライバー" to listOf("ドライバー", "ドライバ", "ドライヴァー"),
                "他の語に付いたドライバー" to listOf("ゴルフドライバー"),
                "候補が空" to emptyList(),
            )
        cases.forEach { (name, candidates) ->
            assertFalse(containsSpeechRecognitionWakeWord(candidates), name)
        }
    }
}
