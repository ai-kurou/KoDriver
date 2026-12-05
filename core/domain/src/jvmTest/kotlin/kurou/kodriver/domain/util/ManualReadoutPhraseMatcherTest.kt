package kurou.kodriver.domain.util

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class ManualReadoutPhraseMatcherTest {
    private val phrases =
        mapOf(
            "fuel" to listOf("燃料", "ガソリン"),
            "laps" to listOf("燃料周回", "燃料はあと何周"),
            "ve" to listOf("VE"),
            "behind" to listOf("後方"),
            "brake" to listOf("ブレーキ温度"),
        )

    @Test
    fun `語句に一致する発話は空白と英字の大文字小文字を無視して最も長い語句の項目キーを返す`() {
        val cases =
            listOf(
                Triple("語句に一致する", listOf("ガソリンを教えて"), "fuel"),
                Triple("複数項目に一致したら最も長い語句の項目", listOf("燃料周回を教えて"), "laps"),
                Triple("登録された語句と完全に一致する", listOf("燃料はあと何周"), "laps"),
                Triple("英字の大文字小文字と空白を無視する", listOf("v e"), "ve"),
                Triple("日本語の空白を無視する", listOf("燃 料"), "fuel"),
            )

        cases.forEach { (name, candidates, expected) ->
            assertEquals(expected, matchManualReadoutItemKey(candidates, phrases), "$name: candidates=$candidates")
        }
    }

    @Test
    fun `英字だけの語句は英単語の途中には一致せず単独や日本語に隣接する場合は一致する`() {
        assertNull(matchManualReadoutItemKey(listOf("have a nice day"), phrases))
        assertEquals("ve", matchManualReadoutItemKey(listOf("VEを教えて"), phrases))
        assertEquals("ve", matchManualReadoutItemKey(listOf("have", "VE"), phrases))
    }

    @Test
    fun `英字だけの語句は後ろに英字が続く位置を飛ばし同じ発話の後の単独の位置で一致する`() {
        assertNull(matchManualReadoutItemKey(listOf("vest"), phrases))
        assertEquals("ve", matchManualReadoutItemKey(listOf("vestとVE"), phrases))
    }

    @Test
    fun `一致した語句の長さが同じ場合は先頭に近い候補を採用する`() {
        assertEquals("fuel", matchManualReadoutItemKey(listOf("関係ない言葉", "燃料", "VE"), phrases))
    }

    @Test
    fun `第1候補が短い語句でも下位候補のより長い語句の項目を選ぶ`() {
        assertEquals("laps", matchManualReadoutItemKey(listOf("燃料", "燃料周回数"), phrases))
        assertEquals("laps", matchManualReadoutItemKey(listOf("関係ない言葉", "燃料", "燃料周回"), phrases))
    }

    @Test
    fun `下位候補では無関係な項目は第1候補に勝てず現在の最良語句を含む最も長い語句の項目を選ぶ`() {
        val cases =
            listOf(
                Triple("無関係な下位候補は語句が長くても第1候補に勝てない", listOf("後方", "ブレーキ温度"), "behind"),
                Triple("無関係な下位候補は語句が長くても第1候補に勝てない(VE)", listOf("VE", "燃料周回"), "ve"),
                Triple("現在の最良語句を含む最も長い語句の項目を選ぶ", listOf("燃料", "燃料周回とブレーキ温度"), "laps"),
                Triple("同じ語句の下位候補は第1候補の項目を選ぶ", listOf("燃料", "燃料"), "fuel"),
            )
        cases.forEach { (name, candidates, expected) ->
            assertEquals(expected, matchManualReadoutItemKey(candidates, phrases), "$name: candidates=$candidates")
        }
    }

    @Test
    fun `一致しない・空の候補はnull`() {
        assertNull(matchManualReadoutItemKey(emptyList(), phrases))
        assertNull(matchManualReadoutItemKey(listOf("", "  "), phrases))
        assertNull(matchManualReadoutItemKey(listOf("こんにちは"), phrases))
        assertNull(matchManualReadoutItemKey(listOf("燃料"), emptyMap()))
    }

    @Test
    fun `空や空白だけの登録語句はどの発話にも一致しない`() {
        val withBlankPhrases = mapOf("blank" to listOf("", "  "), "fuel" to listOf("燃料"))
        assertEquals(ManualReadoutPhraseMatch("fuel", "燃料"), matchManualReadoutPhrase(listOf("燃料"), withBlankPhrases))
        assertNull(matchManualReadoutPhrase(listOf("こんにちは"), withBlankPhrases))
    }

    @Test
    fun `一致した語句は登録されている表記のまま項目キーとともに返す`() {
        assertEquals(ManualReadoutPhraseMatch("fuel", "ガソリン"), matchManualReadoutPhrase(listOf("ガソリン を教えて"), phrases))
        assertEquals(ManualReadoutPhraseMatch("ve", "VE"), matchManualReadoutPhrase(listOf("v e"), phrases))
    }

    @Test
    fun `最も長い語句の項目とその語句を返し一致がなければnullを返す`() {
        assertEquals(
            ManualReadoutPhraseMatch("laps", "燃料周回"),
            matchManualReadoutPhrase(listOf("燃料周回を教えて"), phrases),
        )
        assertNull(matchManualReadoutPhrase(listOf("関係ない発話"), phrases))
    }

    @Test
    fun `語句と完全に一致する発話は照合できる`() {
        assertEquals(ManualReadoutPhraseMatch("fuel", "燃料"), matchManualReadoutPhrase(listOf("燃料"), phrases))
    }

    private fun matchManualReadoutItemKey(
        candidates: List<String>,
        phrasesByItemKey: Map<String, List<String>>,
    ): String? = matchManualReadoutPhrase(candidates, phrasesByItemKey)?.itemKey
}
