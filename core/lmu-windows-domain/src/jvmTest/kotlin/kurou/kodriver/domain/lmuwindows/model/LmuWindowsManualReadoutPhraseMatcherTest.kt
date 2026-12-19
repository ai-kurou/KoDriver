package kurou.kodriver.domain.lmuwindows.model

import kurou.kodriver.domain.model.LmuWindowsReadoutItemKey
import kurou.kodriver.domain.model.registerLmuWindowsReadoutItemKeys
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class LmuWindowsManualReadoutPhraseMatcherTest {
    @BeforeTest
    fun `ReadoutItemKeyを登録する`() {
        registerLmuWindowsReadoutItemKeys()
    }

    @Test
    fun `語句に一致する発話は空白を無視して対応する項目キーを返す`() {
        assertEquals(
            LmuWindowsReadoutItemKey.RemainingFuel.Root.value,
            matchLmuWindowsManualReadoutItemKey(listOf("燃料残量を教えて")),
        )
        assertEquals(
            LmuWindowsReadoutItemKey.MyBestLap.Root.value,
            matchLmuWindowsManualReadoutItemKey(listOf("自己ベストを教えて")),
        )
        assertEquals(
            LmuWindowsReadoutItemKey.RemainingVirtualEnergy.Root.value,
            matchLmuWindowsManualReadoutItemKey(listOf("バーチャル エネルギー残量")),
        )
        assertEquals(
            LmuWindowsReadoutItemKey.TyreTemperature.Root.value,
            matchLmuWindowsManualReadoutItemKey(listOf("タイヤ 温度")),
        )
    }

    @Test
    fun `複数項目に一致する場合は最も長い語句の項目を選ぶ`() {
        assertEquals(
            LmuWindowsReadoutItemKey.RemainingFuel.Laps.value,
            matchLmuWindowsManualReadoutItemKey(listOf("燃料周回を教えて")),
        )
        assertEquals(
            LmuWindowsReadoutItemKey.PitTiming.VirtualEnergy.value,
            matchLmuWindowsManualReadoutItemKey(listOf("バーチャルエネルギー周回")),
        )
    }

    @Test
    fun `燃料はあと何周のような助詞付きの周回数の質問は燃料残量より優先する`() {
        assertEquals(
            LmuWindowsReadoutItemKey.RemainingFuel.Laps.value,
            matchLmuWindowsManualReadoutItemKey(listOf("燃料はあと何周")),
        )
    }

    @Test
    fun `英字だけの発話はLMUの語句に一致しない`() {
        assertNull(matchLmuWindowsManualReadoutItemKey(listOf("have a nice day")))
        assertNull(matchLmuWindowsManualReadoutItemKey(listOf("VE")))
    }

    @Test
    fun `候補は先頭から見て最初に一致した候補を採用する`() {
        assertEquals(
            LmuWindowsReadoutItemKey.BrakeTemperature.Root.value,
            matchLmuWindowsManualReadoutItemKey(listOf("関係ない言葉", "ブレーキ温度", "燃料")),
        )
    }

    @Test
    fun `残り系・周回数系の言い方は対応する摩耗や周回数の項目を選ぶ`() {
        mapOf(
            LmuWindowsReadoutItemKey.TyreWear.Root.value to listOf("タイヤ残り", "タイヤの残り", "タイヤの残量"),
            LmuWindowsReadoutItemKey.BrakeWear.Root.value to listOf("ブレーキ残り", "ブレーキの残り", "ブレーキの残量"),
            LmuWindowsReadoutItemKey.PitTiming.TyreWear.value to
                listOf(
                    "タイヤ残り周回",
                    "タイヤの残り周回",
                    "タイヤ残りあと何周",
                    "タイヤの残りあと何周",
                    "タイヤ残り何周",
                    "タイヤの残り何周",
                    "タイヤ残りは何周",
                    "タイヤの残りは何周",
                    "タイヤ残りラップ",
                    "タイヤの残りラップ",
                ),
        ).forEach { (expectedKey, phrases) ->
            phrases.forEach { phrase ->
                assertEquals(expectedKey, matchLmuWindowsManualReadoutItemKey(listOf(phrase)), phrase)
            }
        }
    }

    @Test
    fun `燃料の残量やガソリン残量は残量に一致し燃料や燃料は単独では一致しない`() {
        listOf("燃料の残量", "ガソリン残量").forEach { phrase ->
            assertEquals(
                LmuWindowsReadoutItemKey.RemainingFuel.Root.value,
                matchLmuWindowsManualReadoutItemKey(listOf(phrase)),
                phrase,
            )
        }
        listOf("燃料", "燃料は").forEach { phrase ->
            assertNull(matchLmuWindowsManualReadoutItemKey(listOf(phrase)), phrase)
        }
    }

    @Test
    fun `バーチャルエネルギーの残量系は残量に、周回数系は周回数項目に一致する`() {
        mapOf(
            LmuWindowsReadoutItemKey.RemainingVirtualEnergy.Root.value to
                listOf("バーチャルエネルギー残量", "バーチャルエネルギーの残量", "エネルギー残量", "エネルギーの残量"),
            LmuWindowsReadoutItemKey.PitTiming.VirtualEnergy.value to
                listOf(
                    "バーチャルエネルギー周回数",
                    "バーチャルエネルギーの残り周回数",
                    "エネルギーの残り周回数",
                    "エネルギー残り周回数",
                ),
        ).forEach { (expectedKey, phrases) ->
            phrases.forEach { phrase ->
                assertEquals(expectedKey, matchLmuWindowsManualReadoutItemKey(listOf(phrase)), phrase)
            }
        }
    }

    @Test
    fun `単独のバーチャルエネルギーやエネルギーは残量にも周回数にも一致しない`() {
        listOf("バーチャルエネルギー", "ばーちゃるえねるぎー", "エネルギー").forEach { phrase ->
            assertNull(matchLmuWindowsManualReadoutItemKey(listOf(phrase)), phrase)
        }
    }

    @Test
    fun `一致しない・空の候補はnull`() {
        assertNull(matchLmuWindowsManualReadoutItemKey(emptyList()))
        assertNull(matchLmuWindowsManualReadoutItemKey(listOf("", "  ")))
        assertNull(matchLmuWindowsManualReadoutItemKey(listOf("こんにちは")))
    }

    @Test
    fun `一致した語句と項目キーを返し一致がなければnullを返す`() {
        val match = matchLmuWindowsManualReadoutPhrase(listOf("自己ベストを教えて"))
        assertEquals(matchLmuWindowsManualReadoutItemKey(listOf("自己ベストを教えて")), match?.itemKey)
        assertEquals("自己ベスト", match?.phrase)
        assertNull(matchLmuWindowsManualReadoutPhrase(listOf("関係ない発話")))
    }

    private fun matchLmuWindowsManualReadoutItemKey(candidates: List<String>): String? =
        matchLmuWindowsManualReadoutPhrase(candidates)?.itemKey

    @Test
    fun `FFBは英字とカタカナの両方の言い方で項目を選び最も長い語句を決め手にする`() {
        val ffb = LmuWindowsReadoutItemKey.FfbClipping.Root.value
        listOf(
            "FFBを教えて" to "FFB",
            "ffb クリッピング" to "FFBクリッピング",
            "FFB出力は" to "FFB出力",
            "エフエフビーを教えて" to "エフエフビー",
            "エフエフビーのクリッピング" to "エフエフビー",
            "エフエフビークリッピング" to "エフエフビークリッピング",
            "エフエフビー出力" to "エフエフビー出力",
            "フォースフィードバック" to "フォースフィードバック",
        ).forEach { (spoken, phrase) ->
            val match = matchLmuWindowsManualReadoutPhrase(listOf(spoken))
            assertEquals(ffb, match?.itemKey, spoken)
            assertEquals(phrase, match?.phrase, spoken)
        }
        assertNull(matchLmuWindowsManualReadoutPhrase(listOf("effb")))
    }
}
