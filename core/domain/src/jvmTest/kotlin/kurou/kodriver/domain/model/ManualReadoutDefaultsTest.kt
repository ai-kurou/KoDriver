package kurou.kodriver.domain.model

import kotlin.test.Test
import kotlin.test.assertEquals

class ManualReadoutDefaultsTest {
    @Test
    fun `名前は上限文字数に切り詰め改行を除去しサロゲートペアを分割しない`() {
        val max = MANUAL_READOUT_SET_NAME_MAX_LENGTH
        val fitSurrogate = "a".repeat(max - 2) + "🏁"
        listOf(
            "上限以内" to ("ABC" to "ABC"),
            "上限超過" to ("あ".repeat(max + 5) to "あ".repeat(max)),
            "上限境界でサロゲートペアが分割される" to
                (("a".repeat(max - 1) + "🏁") to "a".repeat(max - 1)),
            "上限ちょうどに収まるサロゲートペア" to (fitSurrogate to fitSurrogate),
            "改行" to ("A\nB\r\nC\rD" to "ABCD"),
        ).forEach { (case, io) ->
            assertEquals(io.second, io.first.takeManualReadoutSetName(), case)
        }
    }
}
