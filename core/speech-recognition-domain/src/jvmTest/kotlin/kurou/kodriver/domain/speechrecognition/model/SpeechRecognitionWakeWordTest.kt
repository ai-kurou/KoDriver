package kurou.kodriver.domain.speechrecognition.model

import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class SpeechRecognitionWakeWordTest {
    @Test
    fun `ドライバーを含む候補を検出する`() {
        assertTrue(containsSpeechRecognitionWakeWord(listOf("ドライバー")))
    }

    @Test
    fun `表記ゆれのドライバとドライヴァーを検出する`() {
        assertTrue(containsSpeechRecognitionWakeWord(listOf("ドライバ")))
        assertTrue(containsSpeechRecognitionWakeWord(listOf("ドライヴァー")))
    }

    @Test
    fun `コドライバーやこのドライバーも検出する`() {
        assertTrue(containsSpeechRecognitionWakeWord(listOf("コドライバー")))
        assertTrue(containsSpeechRecognitionWakeWord(listOf("このドライバー")))
    }

    @Test
    fun `後続の語が付いていても検出する`() {
        assertTrue(containsSpeechRecognitionWakeWord(listOf("コドライバー燃料")))
    }

    @Test
    fun `2番目以降の候補だけに含まれていても検出する`() {
        assertTrue(containsSpeechRecognitionWakeWord(listOf("ドライ", "このドライバー")))
    }

    @Test
    fun `ウェイクワードを含まない候補や空の候補は検出しない`() {
        val cases =
            listOf(
                "ウェイクワードを含まない候補" to listOf("燃料", "タイヤ"),
                "候補が空" to emptyList(),
            )
        cases.forEach { (name, candidates) ->
            assertFalse(containsSpeechRecognitionWakeWord(candidates), name)
        }
    }
}
