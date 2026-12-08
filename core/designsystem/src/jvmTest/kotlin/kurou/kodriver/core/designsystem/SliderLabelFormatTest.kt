package kurou.kodriver.core.designsystem

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class SliderLabelFormatTest {
    @Test
    fun `整数値は整数と文字列のプレースホルダーへ埋め込み エスケープされたパーセント記号に続く文字列は未対応扱いにしない`() {
        val cases =
            listOf(
                Triple("整数プレースホルダー", "残り約: %1\$d 周" to 3, "残り約: 3 周"),
                Triple("文字列プレースホルダーとエスケープされたパーセント記号", "%1\$s%%" to 30, "30%"),
                Triple("エスケープされたパーセント記号に続く文字列", "%%2\$d" to 3, "%2\$d"),
            )

        cases.forEach { (name, templateAndValue, expected) ->
            val (template, value) = templateAndValue
            assertEquals(expected, template.formatSliderLabel(value), name)
        }
    }

    @Test
    fun `小数プレースホルダーへ小数値を埋め込み負の0点5境界値はString formatと同じhalf-upで丸める`() {
        val cases =
            listOf(
                Triple("小数第1位", "前後: %1\$.1f m" to 1.2f, "前後: 1.2 m"),
                Triple("小数第1位の負の値", "前後: %1\$.1f m" to -1.2f, "前後: -1.2 m"),
                Triple("小数第0位は整数として丸める", "継続接近: %1\$.0f 秒" to 3.4f, "継続接近: 3 秒"),
                Triple("小数第1位の負の0点5境界値", "前後: %1\$.1f m" to -1.25f, "前後: -1.3 m"),
                Triple("小数第0位の負の0点5境界値", "継続接近: %1\$.0f 秒" to -1.5f, "継続接近: -2 秒"),
            )

        cases.forEach { (name, templateAndValue, expected) ->
            val (template, value) = templateAndValue
            assertEquals(expected, template.formatSliderLabel(value), name)
        }
    }

    @Test
    fun `NaNとInfinityはKotlin標準のtoStringと同じ表記になる`() {
        assertEquals("値: NaN", "値: %1\$.1f".formatSliderLabel(Float.NaN))
        assertEquals("値: Infinity", "値: %1\$.1f".formatSliderLabel(Float.POSITIVE_INFINITY))
        assertEquals("値: -Infinity", "値: %1\$.1f".formatSliderLabel(Float.NEGATIVE_INFINITY))
    }

    @Test
    fun `未対応のプレースホルダーを含むテンプレートは例外になる`() {
        val integerException =
            assertFailsWith<IllegalArgumentException> {
                "値: %2\$d".formatSliderLabel(3)
            }
        assertEquals(
            "Unsupported slider label placeholder: %2\$d in template: 値: %2\$d",
            integerException.message,
        )

        val decimalException =
            assertFailsWith<IllegalArgumentException> {
                "値: %1\$02.1f".formatSliderLabel(1.2f)
            }
        assertEquals(
            "Unsupported slider label placeholder: %1\$02.1f in template: 値: %1\$02.1f",
            decimalException.message,
        )
    }
}
