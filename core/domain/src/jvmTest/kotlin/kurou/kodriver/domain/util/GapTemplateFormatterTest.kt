package kurou.kodriver.domain.util

import kotlin.test.Test
import kotlin.test.assertEquals

class GapTemplateFormatterTest {
    private val clause = "前方{ahead}秒"
    private val placeholder = "{ahead}"

    private fun String.replaceAhead(seconds: String?): String =
        replaceGap(
            clause = clause,
            placeholder = placeholder,
            seconds = seconds,
            noneClauseText = "前方車なし",
            noneValueText = "なし",
        )

    @Test
    fun `秒数が非nullならすべてのプレースホルダーを秒数に置換する`() {
        assertEquals("前方1.2秒", "前方{ahead}秒".replaceAhead("1.2"))
        assertEquals("1.2秒、つまり1.2", "{ahead}秒、つまり{ahead}".replaceAhead("1.2"))
        assertEquals("注意", "注意".replaceAhead("1.2"))
    }

    @Test
    fun `秒数がnullなら節全体または値だけを車なしの文言に置換する`() {
        assertEquals("前方車なし", "前方{ahead}秒".replaceAhead(null))
        assertEquals("差: なし", "差: {ahead}".replaceAhead(null))
        assertEquals("注意", "注意".replaceAhead(null))
    }
}
