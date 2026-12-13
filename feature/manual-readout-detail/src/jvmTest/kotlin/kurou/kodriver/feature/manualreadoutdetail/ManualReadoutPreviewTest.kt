package kurou.kodriver.feature.manualreadoutdetail

import kurou.kodriver.domain.acewindows.model.ACE_WINDOWS_MY_BEST_LAP_LAPTIME_PLACEHOLDER
import kurou.kodriver.domain.lmuwindows.model.lmuWindowsManualReadoutItemKeys
import kurou.kodriver.domain.model.AceWindowsReadoutItemKey
import kurou.kodriver.domain.model.AcrWindowsReadoutItemKey
import kurou.kodriver.domain.model.Gt7Ps5ReadoutItemKey
import kurou.kodriver.domain.model.LmuWindowsReadoutItemKey
import kurou.kodriver.domain.model.Simulator
import org.junit.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@Suppress("TooManyFunctions")
class ManualReadoutPreviewTest {
    init {
        registerAllManualReadoutSimulators()
    }

    @Test
    fun `各シミュレーターの全項目にプレースホルダー挿入と未知検出定義があり未知キーは空になる`() {
        Simulator.entries.forEach { simulator ->
            manualReadoutItemKeys(simulator.id).forEach { key ->
                val definition = requireNotNull(manualReadoutItemDefinition(simulator.id, key))
                assertTrue(definition.placeholder.isNotEmpty())
                assertEquals(definition.placeholder, insertPlaceholder(simulator.id, key))
                assertEquals(emptyList(), unknownPlaceholders(simulator.id, key, definition.placeholder))
            }
        }
        assertEquals("", insertPlaceholder("unknown", "unknown"))
        assertEquals(emptyList(), unknownPlaceholders("unknown", "unknown", "{unknown}"))
        val aceKey = AceWindowsReadoutItemKey.MyBestLap.Root.value
        assertEquals("", insertPlaceholder("", aceKey))
        assertEquals(emptyList(), unknownPlaceholders("", aceKey, "{laptime}"))
    }

    @Test
    fun `同名項目キーの変換はシミュレーター別に分離される`() {
        val aceKey = AceWindowsReadoutItemKey.MyBestLap.Root.value
        assertEquals(ACE_WINDOWS_MY_BEST_LAP_LAPTIME_PLACEHOLDER, insertPlaceholder(Simulator.AceWindows.id, aceKey))
        assertEquals(emptyList(), unknownPlaceholders(Simulator.Gt7Ps5.id, aceKey, "{laptime}"))
        assertEquals(
            "記録{laptime}",
            manualReadoutPreview(
                ManualReadoutSetDetailUiState(
                    simulatorId = Simulator.Gt7Ps5.id,
                    selectedItemKeys = listOf(aceKey),
                    itemTexts = mapOf(aceKey to "記録{laptime}"),
                ),
            ),
        )
    }

    private data class PreviewCase(
        val name: String,
        val simulatorId: String,
        val key: String,
        val defaultText: String,
        val edits: List<Pair<String, String>> = emptyList(),
        val appendedKey: String? = null,
        val expectedWithAppended: String? = null,
    )

    private val lmu = Simulator.LmuWindows.id
    private val tyre = LmuWindowsReadoutItemKey.TyreTemperature.Root.value
    private val previewCases =
        listOf(
            PreviewCase(
                "ACEタイヤ温度",
                Simulator.AceWindows.id,
                AceWindowsReadoutItemKey.TyreTemperature.Root.value,
                "フロントレフトのタイヤ温度は90℃",
                listOf("温度{celsius} {other}" to "温度90 {other}"),
            ),
            PreviewCase(
                "ACEブレーキ温度",
                Simulator.AceWindows.id,
                AceWindowsReadoutItemKey.BrakeTemperature.Root.value,
                "フロントレフトのブレーキ温度は500℃",
                listOf("温度{celsius} {other}" to "温度500 {other}"),
            ),
            PreviewCase(
                "ACRブレーキ温度",
                Simulator.AcrWindows.id,
                AcrWindowsReadoutItemKey.BrakeTemperature.Root.value,
                "フロントレフトのブレーキ温度は500℃",
                listOf("{wheel}温度{celsius} {other}" to "フロントレフト温度500 {other}"),
            ),
            PreviewCase(
                "ACRタイヤ空気圧",
                Simulator.AcrWindows.id,
                AcrWindowsReadoutItemKey.TyrePressure.Root.value,
                "フロントレフトのタイヤ空気圧は190キロパスカル",
                listOf("{wheel}空気圧{kpa} {other}" to "フロントレフト空気圧190 {other}"),
            ),
            PreviewCase(
                "ACE前後車ギャップ",
                Simulator.AceWindows.id,
                AceWindowsReadoutItemKey.CarGap.Root.value,
                "前方1.5秒、後方2.3秒",
                listOf("{behind} {other}" to "2.3 {other}"),
            ),
            PreviewCase(
                "ACE自己ベストラップ",
                Simulator.AceWindows.id,
                AceWindowsReadoutItemKey.MyBestLap.Root.value,
                "自己ベストラップ 1分23秒456",
            ),
            PreviewCase(
                "エネルギー周回数",
                lmu,
                LmuWindowsReadoutItemKey.PitTiming.VirtualEnergy.value,
                "バーチャルエネルギーは残り約3周",
                listOf("エネルギーは残り約{laps}周" to "エネルギーは残り約3周", "あと{laps} {unknown}" to "あと3 {unknown}"),
                tyre,
                "バーチャルエネルギーは残り約3周、フロントレフトのタイヤ温度は90℃",
            ),
            PreviewCase(
                "タイヤ摩耗周回数",
                lmu,
                LmuWindowsReadoutItemKey.PitTiming.TyreWear.value,
                "タイヤは残り約3周",
                listOf("あと{laps} {unknown}" to "あと3 {unknown}"),
                tyre,
                "タイヤは残り約3周、フロントレフトのタイヤ温度は90℃",
            ),
            PreviewCase(
                "燃料周回数",
                lmu,
                LmuWindowsReadoutItemKey.RemainingFuel.Laps.value,
                "燃料は残り約3周",
                listOf("あと{laps} {unknown}" to "あと3 {unknown}"),
                tyre,
                "燃料は残り約3周、フロントレフトのタイヤ温度は90℃",
            ),
            PreviewCase(
                "クラス内ギャップ",
                lmu,
                LmuWindowsReadoutItemKey.ClassCarGap.Root.value,
                "前方1.5秒、後方1.5秒",
                listOf("後ろ{behind} 前{ahead} {unknown}" to "後ろ1.5 前1.5 {unknown}"),
                tyre,
                "前方1.5秒、後方1.5秒、フロントレフトのタイヤ温度は90℃",
            ),
            PreviewCase(
                "LMU自己ベスト",
                lmu,
                LmuWindowsReadoutItemKey.MyBestLap.Root.value,
                "自己ベストラップ 1分23秒456",
                listOf("記録{laptime} {unknown}" to "記録1分23秒456 {unknown}"),
                tyre,
                "自己ベストラップ 1分23秒456、フロントレフトのタイヤ温度は90℃",
            ),
            PreviewCase(
                "GT7自己ベスト",
                Simulator.Gt7Ps5.id,
                Gt7Ps5ReadoutItemKey.MyBestLap.Root.value,
                "自己ベストラップ 1分23秒456",
                listOf("記録{laptime} {unknown}" to "記録1分23秒456 {unknown}"),
                Gt7Ps5ReadoutItemKey.TyreTemperature.Root.value,
                "自己ベストラップ 1分23秒456、フロントレフトのタイヤ温度は90℃",
            ),
            PreviewCase(
                "GT7タイヤ温度",
                Simulator.Gt7Ps5.id,
                Gt7Ps5ReadoutItemKey.TyreTemperature.Root.value,
                "フロントレフトのタイヤ温度は90℃",
                listOf("{wheel}温度{celsius}℃ {unknown}" to "フロントレフト温度90℃ {unknown}"),
                Gt7Ps5ReadoutItemKey.RemainingFuelLaps.Root.value,
                "フロントレフトのタイヤ温度は90℃、燃料は残り約3周",
            ),
            PreviewCase(
                "LMUタイヤ温度",
                lmu,
                tyre,
                "フロントレフトのタイヤ温度は90℃",
                listOf("{wheel}温度{celsius}℃ {unknown}" to "フロントレフト温度90℃ {unknown}"),
                LmuWindowsReadoutItemKey.BrakeTemperature.Root.value,
                "フロントレフトのタイヤ温度は90℃、フロントレフトのブレーキ温度は500℃",
            ),
            PreviewCase(
                "LMUブレーキ温度",
                lmu,
                LmuWindowsReadoutItemKey.BrakeTemperature.Root.value,
                "フロントレフトのブレーキ温度は500℃",
                listOf("{wheel}温度{celsius}℃ {unknown}" to "フロントレフト温度500℃ {unknown}"),
            ),
            PreviewCase(
                "LMUブレーキ残量",
                lmu,
                LmuWindowsReadoutItemKey.BrakeWear.Root.value,
                "フロントレフトのブレーキは残り50%",
                listOf("{wheel}残り{percent}% {unknown}" to "フロントレフト残り50% {unknown}"),
            ),
            PreviewCase(
                "LMUタイヤ摩耗",
                lmu,
                LmuWindowsReadoutItemKey.TyreWear.Root.value,
                "フロントレフトのタイヤは残り50%",
                listOf("残り{percent}%" to "残り50%"),
            ),
        )

    @Test
    fun `項目ごとの既定文言と編集文言はサンプル値に置換し空欄は読まず保存順に連結する`() {
        previewCases.forEach { case ->
            val state =
                ManualReadoutSetDetailUiState(simulatorId = case.simulatorId, selectedItemKeys = listOf(case.key))
            assertEquals(case.defaultText, manualReadoutPreview(state), "${case.name} の既定文言")
            case.edits.forEach { (text, expected) ->
                assertEquals(
                    expected,
                    manualReadoutPreview(state.copy(itemTexts = mapOf(case.key to text))),
                    "${case.name} の編集文言 $text",
                )
            }
            assertEquals(
                "",
                manualReadoutPreview(state.copy(itemTexts = mapOf(case.key to ""))),
                "${case.name} の空欄",
            )
            case.appendedKey?.let { appended ->
                assertEquals(
                    case.expectedWithAppended,
                    manualReadoutPreview(state.copy(selectedItemKeys = listOf(case.key, appended))),
                    "${case.name} の連結",
                )
            }
        }
    }

    @Test
    fun `燃料残量の既定文言と編集文言はサンプル値に置換する`() {
        val cases =
            listOf(
                Triple(Simulator.LmuWindows.id, LmuWindowsReadoutItemKey.RemainingFuel.Root.value, "LMU"),
                Triple(Simulator.AceWindows.id, AceWindowsReadoutItemKey.RemainingFuel.Root.value, "ACE"),
                Triple(Simulator.Gt7Ps5.id, Gt7Ps5ReadoutItemKey.RemainingFuel.Root.value, "GT7"),
            )
        cases.forEach { (simulatorId, key, label) ->
            val state = ManualReadoutSetDetailUiState(simulatorId = simulatorId, selectedItemKeys = listOf(key))
            assertEquals("燃料は残り50%", manualReadoutPreview(state), "$label の既定文言")
            assertEquals(
                "残り50% {unknown}",
                manualReadoutPreview(state.copy(itemTexts = mapOf(key to "残り{percent}% {unknown}"))),
                "$label の編集文言",
            )
            assertEquals("", manualReadoutPreview(state.copy(itemTexts = mapOf(key to ""))), "$label の空欄")
        }
    }

    @Test
    fun `燃料残り周回数の既定文言と編集文言はサンプル値に置換し空欄は読まない`() {
        val cases =
            listOf(
                Triple(Simulator.AceWindows.id, AceWindowsReadoutItemKey.RemainingFuelLaps.Root.value, "5"),
                Triple(Simulator.Gt7Ps5.id, Gt7Ps5ReadoutItemKey.RemainingFuelLaps.Root.value, "3"),
            )
        cases.forEach { (simulatorId, key, laps) ->
            val state = ManualReadoutSetDetailUiState(simulatorId = simulatorId, selectedItemKeys = listOf(key))
            assertEquals("燃料は残り約${laps}周", manualReadoutPreview(state), "$simulatorId の既定文言")
            assertEquals(
                "あと${laps}周",
                manualReadoutPreview(state.copy(itemTexts = mapOf(key to "あと{laps}周"))),
                "$simulatorId の編集文言",
            )
            assertEquals("", manualReadoutPreview(state.copy(itemTexts = mapOf(key to ""))), "$simulatorId の空欄")
        }
    }

    @Test
    fun `未選択と空欄はプレビューに含めない`() {
        assertEquals("", manualReadoutPreview(ManualReadoutSetDetailUiState(simulatorId = Simulator.LmuWindows.id)))
        val key = lmuWindowsManualReadoutItemKeys().first()
        assertEquals(
            "",
            manualReadoutPreview(
                ManualReadoutSetDetailUiState(
                    simulatorId = Simulator.LmuWindows.id,
                    selectedItemKeys = listOf(key),
                    itemTexts =
                        mapOf(key to "  "),
                ),
            ),
        )
    }

    @Test
    fun `既定文言と編集文言の残量はサンプル値に置換し未知トークンは保持する`() {
        val key = lmuWindowsManualReadoutItemKeys().first()
        val state = ManualReadoutSetDetailUiState(simulatorId = Simulator.LmuWindows.id, selectedItemKeys = listOf(key))
        assertEquals("バーチャルエネルギーは残り50%", manualReadoutPreview(state))
        assertEquals(
            "残り50% {unknown}",
            manualReadoutPreview(state.copy(itemTexts = mapOf(key to "残り{percent}% {unknown}"))),
        )
    }

    @Test
    fun `保存済みの選択順に空欄以外を連結する`() {
        assertEquals(
            "後、先",
            manualReadoutPreview(
                ManualReadoutSetDetailUiState(
                    simulatorId = Simulator.LmuWindows.id,
                    selectedItemKeys = listOf("second", "blank", "first", "missing"),
                    itemTexts = mapOf("first" to "先", "second" to "後", "blank" to ""),
                ),
            ),
        )
    }
}
