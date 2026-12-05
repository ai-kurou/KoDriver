@file:Suppress("FunctionNaming")

package kurou.kodriver.core.texttospeechdata.repository

import io.mockk.confirmVerified
import kotlin.test.Test
import kotlin.test.assertEquals

class VoiceDisplayNameTest {
    @Test
    fun `音声名を種類ごとに整形する`() {
        mapOf(
            "ja-jp-x-jab-local" to "日本語 (jab・ローカル)",
            "ja-jp-x-jab-network" to "日本語 (jab・ネットワーク)",
            "ja-jp-x-jab-custom" to "日本語 (jab・custom)",
            "JA-JP-X-JAB-LOCAL" to "日本語 (jab・ローカル)",
        ).forEach { (name, expected) -> assertEquals(expected, formatVoiceDisplayName(name), name) }
        confirmVerified()
    }

    @Test
    fun `想定外の形式は元の名前を返す`() {
        listOf(
            "",
            "日本語",
            "en-us-x-jab-local",
            "ja-jp-x-jab",
            "ja-jp-x--local",
            "ja-jp-x-jab-",
            "ja-jp-x-jab-local-extra",
        ).forEach { name -> assertEquals(name, formatVoiceDisplayName(name)) }
        confirmVerified()
    }
}
