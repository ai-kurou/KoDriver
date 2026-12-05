package kurou.kodriver.domain.model

import kotlin.test.Test
import kotlin.test.assertEquals

class ReadoutTextDefaultsTest {
    @Test
    fun `前後の空白を除去し空白のみや空文字は空文字にする`() {
        assertEquals("レッドフラッグ、セッション中断", "  レッドフラッグ、セッション中断  ".normalizeReadoutCustomText())
        assertEquals("", "   ".normalizeReadoutCustomText())
        assertEquals("", "".normalizeReadoutCustomText())
    }

    @Test
    fun `最大文字数を超える入力だけを切り詰める`() {
        val max = "あ".repeat(READOUT_CUSTOM_TEXT_MAX_LENGTH)

        assertEquals(max, (max + "あ".repeat(5)).normalizeReadoutCustomText())
        assertEquals(max, max.normalizeReadoutCustomText())
        assertEquals(max, " $max ".normalizeReadoutCustomText())
    }
}
