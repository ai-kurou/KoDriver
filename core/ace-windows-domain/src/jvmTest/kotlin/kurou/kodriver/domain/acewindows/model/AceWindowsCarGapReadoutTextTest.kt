package kurou.kodriver.domain.acewindows.model

import kotlin.test.Test
import kotlin.test.assertEquals

class AceWindowsCarGapReadoutTextTest {
    @Test
    fun `既定文言は前後の節を含み未知のプレースホルダーを持たない`() {
        val template = ACE_WINDOWS_MANUAL_READOUT_CAR_GAP_TEXT_DEFAULT
        assertEquals("前方{ahead}秒、後方{behind}秒", template)
        assertEquals(template, ACE_WINDOWS_CAR_GAP_PLACEHOLDERS)
        assertEquals("前方{ahead}秒", ACE_WINDOWS_CAR_GAP_AHEAD_CLAUSE)
        assertEquals("後方{behind}秒", ACE_WINDOWS_CAR_GAP_BEHIND_CLAUSE)
        assertEquals(emptyList(), findUnknownAceWindowsCarGapReadoutPlaceholders(template))
    }

    @Test
    fun `前後の秒数を小数1桁の単位なし数値に丸めて節に置換する`() {
        assertEquals(
            "前方1.5秒、後方2.3秒",
            formatAceWindowsCarGapReadoutText(
                ACE_WINDOWS_MANUAL_READOUT_CAR_GAP_TEXT_DEFAULT,
                AceWindowsCarGapData(1.5f, 2.26f),
            ),
        )
        assertEquals(
            "前方12.0秒",
            formatAceWindowsCarGapReadoutText(ACE_WINDOWS_CAR_GAP_AHEAD_CLAUSE, AceWindowsCarGapData(11.96f, 0.5f)),
        )
    }

    @Test
    fun `節を含まない文言では数値のみを置換する`() {
        assertEquals(
            "1.5と2.3",
            formatAceWindowsCarGapReadoutText("{ahead}と{behind}", AceWindowsCarGapData(1.5f, 2.3f)),
        )
    }

    @Test
    fun `負の値は絶対値で読む`() {
        assertEquals(
            "前方1.5秒、後方2.3秒",
            formatAceWindowsCarGapReadoutText(
                ACE_WINDOWS_MANUAL_READOUT_CAR_GAP_TEXT_DEFAULT,
                AceWindowsCarGapData(-1.5f, -2.3f),
            ),
        )
    }

    @Test
    fun `0と小数1桁で0になる値と非有限値は節ごと車なしにする`() {
        listOf(0f, -0f, 0.04f, Float.NaN, Float.POSITIVE_INFINITY, Float.NEGATIVE_INFINITY).forEach { value ->
            assertEquals(
                "前方車なし、後方車なし",
                formatAceWindowsCarGapReadoutText(
                    ACE_WINDOWS_MANUAL_READOUT_CAR_GAP_TEXT_DEFAULT,
                    AceWindowsCarGapData(value, value),
                ),
            )
        }
    }

    @Test
    fun `車なしの節を含まないプレースホルダーは なし に置換する`() {
        assertEquals(
            "なしと2.3",
            formatAceWindowsCarGapReadoutText("{ahead}と{behind}", AceWindowsCarGapData(0f, 2.3f)),
        )
        assertEquals(
            "1.5となし",
            formatAceWindowsCarGapReadoutText("{ahead}と{behind}", AceWindowsCarGapData(1.5f, Float.NaN)),
        )
        assertEquals(
            "なしとなし",
            formatAceWindowsCarGapReadoutText("{ahead}と{behind}", AceWindowsCarGapData(0f, 0f)),
        )
    }

    @Test
    fun `前後の片方だけがなしのときもう片方は秒数で読む`() {
        assertEquals(
            "前方車なし、後方3.0秒",
            formatAceWindowsCarGapReadoutText(
                ACE_WINDOWS_MANUAL_READOUT_CAR_GAP_TEXT_DEFAULT,
                AceWindowsCarGapData(0f, 3f),
            ),
        )
        assertEquals(
            "前方3.0秒、後方車なし",
            formatAceWindowsCarGapReadoutText(
                ACE_WINDOWS_MANUAL_READOUT_CAR_GAP_TEXT_DEFAULT,
                AceWindowsCarGapData(3f, 0f),
            ),
        )
    }

    @Test
    fun `前後以外のトークンは置換せず未知プレースホルダーとして重複なしで返す`() {
        assertEquals(
            "前方1.0秒 {other} {other} {seconds}",
            formatAceWindowsCarGapReadoutText("前方{ahead}秒 {other} {other} {seconds}", AceWindowsCarGapData(1f, 2f)),
        )
        assertEquals(
            listOf("{other}", "{seconds}"),
            findUnknownAceWindowsCarGapReadoutPlaceholders("{ahead}{behind}{other}{other}{seconds}"),
        )
    }
}
