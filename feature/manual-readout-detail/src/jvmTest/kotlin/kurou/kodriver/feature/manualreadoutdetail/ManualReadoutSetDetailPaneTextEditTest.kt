package kurou.kodriver.feature.manualreadoutdetail

import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInputSelection
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.text.TextRange
import kurou.kodriver.core.designsystem.KoDriverTheme
import kurou.kodriver.domain.acewindows.model.aceWindowsManualReadoutItemDefinitions
import kurou.kodriver.domain.acewindows.model.aceWindowsManualReadoutItemTextDefault
import kurou.kodriver.domain.gt7ps5.model.gt7Ps5ManualReadoutItemDefinitions
import kurou.kodriver.domain.gt7ps5.model.gt7Ps5ManualReadoutItemTextDefault
import kurou.kodriver.domain.lmuwindows.model.lmuWindowsManualReadoutItemKeys
import kurou.kodriver.domain.lmuwindows.model.lmuWindowsManualReadoutItemTextDefault
import kurou.kodriver.domain.model.AceWindowsReadoutItemKey
import kurou.kodriver.domain.model.AcrWindowsReadoutItemKey
import kurou.kodriver.domain.model.Gt7Ps5ReadoutItemKey
import kurou.kodriver.domain.model.IracingWindowsReadoutItemKey
import kurou.kodriver.domain.model.LmuWindowsReadoutItemKey
import kurou.kodriver.domain.model.READOUT_CUSTOM_TEXT_MAX_LENGTH
import kurou.kodriver.domain.model.Simulator
import org.junit.Rule
import org.junit.Test
import kotlin.test.assertEquals

@Suppress("TooManyFunctions")
class ManualReadoutSetDetailPaneTextEditTest {
    init {
        registerAllManualReadoutSimulators()
    }

    @get:Rule
    val rule = createComposeRule()

    @Test
    fun `数値挿入型の文言欄はキーごとに挿入と警告とリセットと文字数上限を扱う`() {
        val cases = itemTextEditCases()
        val caseIndex = mutableStateOf(0)
        val states =
            cases.map {
                mutableStateOf(
                    ManualReadoutSetDetailUiState(
                        simulator = it.simulator,
                        setNumber = 1,
                        availableItemKeys = listOf(it.itemKey),
                    ),
                )
            }
        val saved = cases.map { mutableListOf<Pair<String, String>>() }
        rule.setContent {
            KoDriverTheme {
                val index = caseIndex.value
                key(index) {
                    ManualReadoutSetDetailPane(
                        uiState = states[index].value,
                        onAddItem = {
                            states[index].value = states[index].value.copy(selectedItemKeys = listOf(it))
                        },
                        onRemoveItem = {
                            states[index].value = states[index].value.copy(selectedItemKeys = emptyList())
                        },
                        onDelete = {},
                        showHotkey = false,
                        onItemTextChanged = { itemKey, text ->
                            saved[index].add(itemKey to text)
                            val current = states[index].value
                            states[index].value =
                                current.copy(itemTexts = current.itemTexts + (itemKey to text.trim()))
                        },
                    )
                }
            }
        }
        cases.forEachIndexed { index, testCase ->
            rule.runOnIdle { caseIndex.value = index }
            driveItemTextEdit(testCase)
            rule.runOnIdle {
                assertEquals(expectedSavedTexts(testCase), saved[index], "文言欄の保存履歴: ${testCase.itemLabel}")
            }
        }
    }

    private fun driveItemTextEdit(testCase: ItemTextEditCase) {
        rule.onNode(hasSetTextAction()).assertDoesNotExist()
        rule.onNodeWithText("＋ 項目を追加").performClick()
        rule.onNodeWithText(testCase.itemLabel).performScrollTo().performClick()
        rule.onNodeWithText(testCase.defaultText).assertExists()
        testCase.hint?.let { rule.onNodeWithText(it).assertExists() }
        rule.onNodeWithText("未対応のプレースホルダー: ${testCase.placeholder}（そのまま読み上げます）").assertDoesNotExist()
        rule.onNode(hasSetTextAction()).performTextReplacement("")
        rule.onNodeWithText("空欄のままなら読み上げません").assertExists()
        rule.onNodeWithText("${testCase.placeholder}を挿入").performClick()
        rule.onNodeWithText(testCase.placeholder).assertExists()
        rule.onNode(hasSetTextAction()).performTextReplacement(testCase.invalidInput)
        rule.onNodeWithText(testCase.invalidWarning).assertExists()
        rule.onNodeWithContentDescription("文言をデフォルトに戻す").performClick()
        rule.onNodeWithText(testCase.defaultText).assertExists()
        rule.onNode(hasSetTextAction()).performTextReplacement("あ".repeat(READOUT_CUSTOM_TEXT_MAX_LENGTH + 1))
        rule.onNodeWithText("${testCase.placeholder}を挿入").performClick()
        rule.onNodeWithText("$READOUT_CUSTOM_TEXT_MAX_LENGTH/$READOUT_CUSTOM_TEXT_MAX_LENGTH").assertExists()
        rule.onNodeWithContentDescription(testCase.deleteDescription).performClick()
        rule.onNode(hasSetTextAction()).assertDoesNotExist()
    }

    private fun expectedSavedTexts(testCase: ItemTextEditCase): List<Pair<String, String>> =
        listOf(
            testCase.itemKey to "",
            testCase.itemKey to testCase.placeholder,
            testCase.itemKey to testCase.invalidInput,
            testCase.itemKey to testCase.defaultText,
            testCase.itemKey to "あ".repeat(READOUT_CUSTOM_TEXT_MAX_LENGTH),
        )

    private fun itemTextEditCases(): List<ItemTextEditCase> =
        lapsItemTextEditCases() + temperatureItemTextEditCases() + distanceAndFfbItemTextEditCases()

    private fun lapsItemTextEditCases(): List<ItemTextEditCase> {
        val lapsHintFuel =
            "{laps} は残り燃料で走れる周回数に置き換わります。" +
                "1周未満のときは「燃料は残り1周未満」と読み上げます。"
        val percentWarning = "未対応のプレースホルダー: {percent}（そのまま読み上げます）"
        val otherWarning = "未対応のプレースホルダー: {other}（そのまま読み上げます）"
        val virtualEnergy = LmuWindowsReadoutItemKey.PitTiming.VirtualEnergy.value
        val tyreWear = LmuWindowsReadoutItemKey.PitTiming.TyreWear.value
        val lmuFuelLaps = LmuWindowsReadoutItemKey.RemainingFuel.Laps.value
        val gt7FuelLaps = Gt7Ps5ReadoutItemKey.RemainingFuelLaps.Root.value
        val aceTyre = AceWindowsReadoutItemKey.TyreTemperature.Root.value
        return listOf(
            ItemTextEditCase(
                simulator = Simulator.LmuWindows,
                itemKey = virtualEnergy,
                itemLabel = "バーチャルエネルギーの残り周回数",
                defaultText = lmuWindowsManualReadoutItemTextDefault(virtualEnergy),
                hint =
                    "{laps} は残りエネルギーで走れる周回数に置き換わります。" +
                        "1周未満のときは「バーチャルエネルギーは残り1周未満」と読み上げます。",
                placeholder = "{laps}",
                invalidInput = "あと{percent}",
                invalidWarning = percentWarning,
                deleteDescription = "バーチャルエネルギーの残り周回数を削除",
            ),
            ItemTextEditCase(
                simulator = Simulator.LmuWindows,
                itemKey = tyreWear,
                itemLabel = "タイヤ摩耗の残り周回数",
                defaultText = lmuWindowsManualReadoutItemTextDefault(tyreWear),
                hint =
                    "{laps} は残りタイヤ摩耗で走れる周回数に置き換わります。" +
                        "1周未満のときは「タイヤは残り1周未満」と読み上げます。",
                placeholder = "{laps}",
                invalidInput = "あと{percent}",
                invalidWarning = percentWarning,
                deleteDescription = "タイヤ摩耗の残り周回数を削除",
            ),
            ItemTextEditCase(
                simulator = Simulator.LmuWindows,
                itemKey = lmuFuelLaps,
                itemLabel = "燃料残り周回数",
                defaultText = lmuWindowsManualReadoutItemTextDefault(lmuFuelLaps),
                hint =
                    "{laps} は残り燃料で走れる周回数に置き換わります。" +
                        "1周未満のときは「燃料は残り1周未満」と読み上げます。",
                placeholder = "{laps}",
                invalidInput = "あと{percent}",
                invalidWarning = percentWarning,
                deleteDescription = "燃料残り周回数を削除",
            ),
            ItemTextEditCase(
                simulator = Simulator.Gt7Ps5,
                itemKey = gt7FuelLaps,
                itemLabel = "燃料残り周回数",
                defaultText = gt7Ps5ManualReadoutItemTextDefault(gt7FuelLaps),
                hint = lapsHintFuel,
                placeholder = "{laps}",
                invalidInput = "温度{other}℃",
                invalidWarning = otherWarning,
                deleteDescription = "燃料残り周回数を削除",
            ),
            ItemTextEditCase(
                simulator = Simulator.AceWindows,
                itemKey = aceTyre,
                itemLabel = "タイヤ温度",
                defaultText = aceWindowsManualReadoutItemTextDefault(aceTyre),
                hint = "{wheel} は最も高温の輪の名前（フロントレフトなど）、{celsius} はその温度（℃）に置き換わります",
                placeholder = "{celsius}",
                invalidInput = "温度{other}℃",
                invalidWarning = otherWarning,
                deleteDescription = "タイヤ温度を削除",
            ),
        )
    }

    private fun temperatureItemTextEditCases(): List<ItemTextEditCase> {
        val percentWarning = "未対応のプレースホルダー: {percent}（そのまま読み上げます）"
        val otherWarning = "未対応のプレースホルダー: {other}（そのまま読み上げます）"
        val lapTimeHint = "{laptime} はセッションの自己ベストラップタイムに置き換わります"
        val gt7Tyre = Gt7Ps5ReadoutItemKey.TyreTemperature.Root.value
        val lmuTyre = LmuWindowsReadoutItemKey.TyreTemperature.Root.value
        val lmuBrake = LmuWindowsReadoutItemKey.BrakeTemperature.Root.value
        val lmuTyreWear = LmuWindowsReadoutItemKey.TyreWear.Root.value
        val lmuBest = LmuWindowsReadoutItemKey.MyBestLap.Root.value
        val gt7Best = Gt7Ps5ReadoutItemKey.MyBestLap.Root.value
        return listOf(
            ItemTextEditCase(
                simulator = Simulator.Gt7Ps5,
                itemKey = gt7Tyre,
                itemLabel = "タイヤ温度",
                defaultText = gt7Ps5ManualReadoutItemTextDefault(gt7Tyre),
                hint = "{wheel} は最も高温の輪の名前（フロントレフトなど）、{celsius} はその温度（℃）に置き換わります",
                placeholder = "{celsius}",
                invalidInput = "温度{other}℃",
                invalidWarning = otherWarning,
                deleteDescription = "タイヤ温度を削除",
            ),
            ItemTextEditCase(
                simulator = Simulator.LmuWindows,
                itemKey = lmuTyre,
                itemLabel = "タイヤ温度",
                defaultText = lmuWindowsManualReadoutItemTextDefault(lmuTyre),
                hint = "{wheel} は最も高温の輪の名前（フロントレフトなど）、{celsius} はその温度（℃）に置き換わります",
                placeholder = "{celsius}",
                invalidInput = "温度{other}℃",
                invalidWarning = otherWarning,
                deleteDescription = "タイヤ温度を削除",
            ),
            ItemTextEditCase(
                simulator = Simulator.LmuWindows,
                itemKey = lmuTyreWear,
                itemLabel = "タイヤ摩耗",
                defaultText = lmuWindowsManualReadoutItemTextDefault(lmuTyreWear),
                hint = "{wheel} は最も摩耗した輪の名前（フロントレフトなど）、{percent} はその残量（%）に置き換わります",
                placeholder = "{percent}",
                invalidInput = "残り{other}",
                invalidWarning = otherWarning,
                deleteDescription = "タイヤ摩耗を削除",
            ),
            ItemTextEditCase(
                simulator = Simulator.LmuWindows,
                itemKey = lmuBrake,
                itemLabel = "ブレーキ温度",
                defaultText = lmuWindowsManualReadoutItemTextDefault(lmuBrake),
                hint = null,
                placeholder = "{celsius}",
                invalidInput = "温度{other}℃",
                invalidWarning = otherWarning,
                deleteDescription = "ブレーキ温度を削除",
            ),
            ItemTextEditCase(
                simulator = Simulator.LmuWindows,
                itemKey = lmuBest,
                itemLabel = "自己ベストラップ",
                defaultText = lmuWindowsManualReadoutItemTextDefault(lmuBest),
                hint = lapTimeHint,
                placeholder = "{laptime}",
                invalidInput = "記録{percent}",
                invalidWarning = percentWarning,
                deleteDescription = "自己ベストラップを削除",
            ),
            ItemTextEditCase(
                simulator = Simulator.Gt7Ps5,
                itemKey = gt7Best,
                itemLabel = "自己ベストラップ",
                defaultText = gt7Ps5ManualReadoutItemTextDefault(gt7Best),
                hint = lapTimeHint,
                placeholder = "{laptime}",
                invalidInput = "記録{percent}",
                invalidWarning = percentWarning,
                deleteDescription = "自己ベストラップを削除",
            ),
        )
    }

    private fun distanceAndFfbItemTextEditCases(): List<ItemTextEditCase> {
        val otherWarning = "未対応のプレースホルダー: {other}（そのまま読み上げます）"
        return listOf(
            ItemTextEditCase(
                simulator = Simulator.AcrWindows,
                itemKey = AcrWindowsReadoutItemKey.RemainingDistance.Root.value,
                itemLabel = "残り距離",
                defaultText = "残り距離は{distance}です",
                hint = "{distance} は残りのステージ距離に置き換わります（例「2.3キロ」）",
                placeholder = "{distance}",
                invalidInput = "残り{other}",
                invalidWarning = otherWarning,
                deleteDescription = "残り距離を削除",
            ),
            ItemTextEditCase(
                simulator = Simulator.LmuWindows,
                itemKey = LmuWindowsReadoutItemKey.FfbClipping.Root.value,
                itemLabel = "FFB出力",
                defaultText = lmuWindowsManualReadoutItemTextDefault(LmuWindowsReadoutItemKey.FfbClipping.Root.value),
                hint = "{percent} は現在のFFB出力（%）に置き換わります",
                placeholder = "{percent}",
                invalidInput = "出力{other}",
                invalidWarning = otherWarning,
                deleteDescription = "FFB出力を削除",
            ),
            ItemTextEditCase(
                simulator = Simulator.IracingWindows,
                itemKey = IracingWindowsReadoutItemKey.EngineWarning.Root.value,
                itemLabel = "エンジン警告",
                defaultText = "{warnings}",
                hint = "{warnings} は出ているエンジン警告の名前に置き換わります",
                placeholder = "{warnings}",
                invalidInput = "警告{other}",
                invalidWarning = otherWarning,
                deleteDescription = "エンジン警告を削除",
            ),
            ItemTextEditCase(
                simulator = Simulator.IracingWindows,
                itemKey = IracingWindowsReadoutItemKey.IncidentPoint.Root.value,
                itemLabel = "インシデントポイント",
                defaultText = "インシデント {points}ポイント",
                hint = "{points} はチームのインシデントポイントの累計に置き換わります",
                placeholder = "{points}",
                invalidInput = "点数{other}",
                invalidWarning = otherWarning,
                deleteDescription = "インシデントポイントを削除",
            ),
        )
    }

    @Test
    fun `クラス内ギャップの文言欄は秒数の挿入と警告とリセットと文字数上限を扱う`() {
        val key = LmuWindowsReadoutItemKey.ClassCarGap.Root.value
        val defaultText = lmuWindowsManualReadoutItemTextDefault(key)
        val state =
            mutableStateOf(
                ManualReadoutSetDetailUiState(
                    simulator = Simulator.LmuWindows,
                    setNumber = 1,
                    availableItemKeys = listOf(key),
                ),
            )
        val saved = mutableListOf<Pair<String, String>>()
        rule.setContent {
            KoDriverTheme {
                ManualReadoutSetDetailPane(
                    uiState = state.value,
                    onAddItem = { state.value = state.value.copy(selectedItemKeys = listOf(it)) },
                    onRemoveItem = { state.value = state.value.copy(selectedItemKeys = emptyList()) },
                    onDelete = {},
                    showHotkey = false,
                    onItemTextChanged = { itemKey, text ->
                        saved.add(itemKey to text)
                        state.value = state.value.copy(itemTexts = state.value.itemTexts + (itemKey to text.trim()))
                    },
                )
            }
        }
        rule.onNode(hasSetTextAction()).assertDoesNotExist()
        rule.onNodeWithText("＋ 項目を追加").performClick()
        rule.onNodeWithText("クラス内前後車とのギャップ").performClick()
        rule.onNodeWithText(defaultText).assertExists()
        val classCarGapHint =
            "{ahead} は前の車との差の秒数（例「1.5」）、{behind} は後ろの車との差の秒数（例「2.3」）に置き換わります。" +
                "前に車がいないときは前方の節ごと「クラス内先頭です」、" +
                "後ろに車がいないときは後方の節ごと「クラス内最後尾です」と読み上げます。" +
                "節を含まない文言では「なし」と読み上げます。"
        rule.onNodeWithText(classCarGapHint).assertExists()
        rule.onNode(hasSetTextAction()).performTextReplacement("")
        rule.onNodeWithText("空欄のままなら読み上げません").assertExists()
        rule.onNodeWithText("前方{ahead}秒、後方{behind}秒を挿入").performClick()
        rule.onNodeWithText("前方{ahead}秒、後方{behind}秒").assertExists()
        rule.onNode(hasSetTextAction()).performTextReplacement("あと{percent}")
        rule.onNodeWithText("未対応のプレースホルダー: {percent}（そのまま読み上げます）").assertExists()
        rule.onNodeWithContentDescription("文言をデフォルトに戻す").performClick()
        rule.onNodeWithText(defaultText).assertExists()
        rule.onNode(hasSetTextAction()).performTextReplacement("あ".repeat(READOUT_CUSTOM_TEXT_MAX_LENGTH + 1))
        rule.onNodeWithText("前方{ahead}秒、後方{behind}秒を挿入").performClick()
        rule.onNodeWithText("$READOUT_CUSTOM_TEXT_MAX_LENGTH/$READOUT_CUSTOM_TEXT_MAX_LENGTH").assertExists()
        rule.onNodeWithContentDescription("クラス内前後車とのギャップを削除").performClick()
        rule.onNode(hasSetTextAction()).assertDoesNotExist()
        rule.runOnIdle {
            assertEquals(
                listOf(
                    key to "",
                    key to "前方{ahead}秒、後方{behind}秒",
                    key to "あと{percent}",
                    key to defaultText,
                    key to "あ".repeat(READOUT_CUSTOM_TEXT_MAX_LENGTH),
                ),
                saved,
            )
        }
    }

    @Test
    fun `ACEの前後車ギャップの文言欄は前後の挿入と警告とリセットと文字数上限を扱う`() {
        val key = AceWindowsReadoutItemKey.CarGap.Root.value
        val defaultText = aceWindowsManualReadoutItemTextDefault(key)
        val state =
            mutableStateOf(
                ManualReadoutSetDetailUiState(
                    simulator = Simulator.AceWindows,
                    setNumber = 1,
                    availableItemKeys = listOf(key),
                ),
            )
        val saved = mutableListOf<Pair<String, String>>()
        rule.setContent {
            KoDriverTheme {
                ManualReadoutSetDetailPane(
                    uiState = state.value,
                    onAddItem = { state.value = state.value.copy(selectedItemKeys = listOf(it)) },
                    onRemoveItem = { state.value = state.value.copy(selectedItemKeys = emptyList()) },
                    onDelete = {},
                    showHotkey = false,
                    onItemTextChanged = { itemKey, text ->
                        saved.add(itemKey to text)
                        state.value = state.value.copy(itemTexts = state.value.itemTexts + (itemKey to text.trim()))
                    },
                )
            }
        }
        rule.onNode(hasSetTextAction()).assertDoesNotExist()
        rule.onNodeWithText("＋ 項目を追加").performClick()
        rule.onNodeWithText("前後車とのギャップ").performClick()
        rule.onNodeWithText(defaultText).assertExists()
        val carGapHint =
            "{ahead} は前の車との差の秒数（例「1.5」）、{behind} は後ろの車との差の秒数（例「2.3」）に置き換わります。" +
                "差が0秒のときは「前方車なし」「後方車なし」と読み上げます。節を含まない文言では「なし」と読み上げます。"
        rule.onNodeWithText(carGapHint).assertExists()
        rule.onNode(hasSetTextAction()).performTextReplacement("")
        rule.onNodeWithText("空欄のままなら読み上げません").assertExists()
        rule.onNodeWithText("前方{ahead}秒、後方{behind}秒を挿入").performClick()
        rule.onNodeWithText("前方{ahead}秒、後方{behind}秒").assertExists()
        rule.onNode(hasSetTextAction()).performTextReplacement("あと{percent}")
        rule.onNodeWithText("未対応のプレースホルダー: {percent}（そのまま読み上げます）").assertExists()
        rule.onNodeWithContentDescription("文言をデフォルトに戻す").performClick()
        rule.onNodeWithText(defaultText).assertExists()
        rule.onNode(hasSetTextAction()).performTextReplacement("あ".repeat(READOUT_CUSTOM_TEXT_MAX_LENGTH + 1))
        rule.onNodeWithText("前方{ahead}秒、後方{behind}秒を挿入").performClick()
        rule.onNodeWithText("$READOUT_CUSTOM_TEXT_MAX_LENGTH/$READOUT_CUSTOM_TEXT_MAX_LENGTH").assertExists()
        rule.onNodeWithContentDescription("前後車とのギャップを削除").performClick()
        rule.onNode(hasSetTextAction()).assertDoesNotExist()
        rule.runOnIdle {
            assertEquals(
                listOf(
                    key to "",
                    key to "前方{ahead}秒、後方{behind}秒",
                    key to "あと{percent}",
                    key to defaultText,
                    key to "あ".repeat(READOUT_CUSTOM_TEXT_MAX_LENGTH),
                ),
                saved,
            )
        }
    }

    @Test
    fun `LMUの燃料残量を追加して文言を編集し既定文言に戻せる`() {
        val key = LmuWindowsReadoutItemKey.RemainingFuel.Root.value
        val state =
            mutableStateOf(
                ManualReadoutSetDetailUiState(
                    simulator = Simulator.LmuWindows,
                    setNumber = 1,
                    availableItemKeys = lmuWindowsManualReadoutItemKeys(),
                ),
            )
        rule.setContent {
            KoDriverTheme {
                ManualReadoutSetDetailPane(
                    uiState = state.value,
                    onAddItem = { state.value = state.value.copy(selectedItemKeys = listOf(it)) },
                    onItemTextChanged = { item, text ->
                        state.value = state.value.copy(itemTexts = mapOf(item to text))
                    },
                    onDelete = {},
                    showHotkey = false,
                )
            }
        }
        rule.onNodeWithText("＋ 項目を追加").performClick()
        rule.onNodeWithText("燃料残量").performScrollTo().performClick()
        rule.onNodeWithTag("manual_readout_preview_sentence").assertTextEquals("燃料は残り50%")
        rule.onNodeWithText("{percent} は現在の残量（%）に置き換わります").assertExists()
        rule.onNode(hasSetTextAction()).performTextReplacement("残り{percent}%")
        rule.onNodeWithTag("manual_readout_preview_sentence").assertTextEquals("残り50%")
        assertEquals("残り{percent}%", state.value.itemTexts[key])
        rule.onNode(hasSetTextAction()).performTextReplacement("残り{other}%")
        rule.onNodeWithText("未対応のプレースホルダー: {other}（そのまま読み上げます）").assertExists()
        rule.onNode(hasSetTextAction()).performTextReplacement("")
        rule.onNodeWithText("{percent}を挿入").performClick()
        rule.onNodeWithText("{percent}").assertExists()
        rule.onNodeWithTag("manual_readout_preview_sentence").assertTextEquals("50")
        rule.onNodeWithContentDescription("文言をデフォルトに戻す").performClick()
        rule.onNodeWithTag("manual_readout_preview_sentence").assertTextEquals("燃料は残り50%")
    }

    @Test
    fun `ACEの燃料残量を追加して文言を編集し既定文言に戻せる`() {
        val key = AceWindowsReadoutItemKey.RemainingFuel.Root.value
        val state =
            mutableStateOf(
                ManualReadoutSetDetailUiState(
                    simulator = Simulator.AceWindows,
                    setNumber = 1,
                    availableItemKeys = aceWindowsManualReadoutItemDefinitions.keys.toList(),
                ),
            )
        rule.setContent {
            KoDriverTheme {
                ManualReadoutSetDetailPane(
                    uiState = state.value,
                    onAddItem = { state.value = state.value.copy(selectedItemKeys = listOf(it)) },
                    onItemTextChanged = { item, text ->
                        state.value = state.value.copy(itemTexts = mapOf(item to text))
                    },
                    onDelete = {},
                    showHotkey = false,
                )
            }
        }
        rule.onNodeWithText("＋ 項目を追加").performClick()
        rule.onNodeWithText("燃料残量").performScrollTo().performClick()
        rule.onNodeWithTag("manual_readout_preview_sentence").assertTextEquals("燃料は残り50%")
        rule.onNodeWithText("{percent} は現在の残量（%）に置き換わります").assertExists()
        rule.onNode(hasSetTextAction()).performTextReplacement("残り{percent}%")
        rule.onNodeWithTag("manual_readout_preview_sentence").assertTextEquals("残り50%")
        assertEquals("残り{percent}%", state.value.itemTexts[key])
        rule.onNode(hasSetTextAction()).performTextReplacement("残り{other}%")
        rule.onNodeWithText("未対応のプレースホルダー: {other}（そのまま読み上げます）").assertExists()
        rule.onNode(hasSetTextAction()).performTextReplacement("")
        rule.onNodeWithText("{percent}を挿入").performClick()
        rule.onNodeWithText("{percent}").assertExists()
        rule.onNodeWithTag("manual_readout_preview_sentence").assertTextEquals("50")
        rule.onNodeWithContentDescription("文言をデフォルトに戻す").performClick()
        rule.onNodeWithTag("manual_readout_preview_sentence").assertTextEquals("燃料は残り50%")
    }

    @Test
    fun `GT7の燃料残量を追加して文言を編集し既定文言に戻せる`() {
        val key = Gt7Ps5ReadoutItemKey.RemainingFuel.Root.value
        val state =
            mutableStateOf(
                ManualReadoutSetDetailUiState(
                    simulator = Simulator.Gt7Ps5,
                    setNumber = 1,
                    availableItemKeys = gt7Ps5ManualReadoutItemDefinitions.keys.toList(),
                ),
            )
        rule.setContent {
            KoDriverTheme {
                ManualReadoutSetDetailPane(
                    uiState = state.value,
                    onAddItem = { state.value = state.value.copy(selectedItemKeys = listOf(it)) },
                    onItemTextChanged = { item, text ->
                        state.value = state.value.copy(itemTexts = mapOf(item to text))
                    },
                    onDelete = {},
                    showHotkey = false,
                )
            }
        }
        rule.onNodeWithText("＋ 項目を追加").performClick()
        rule.onNodeWithText("燃料残量").performScrollTo().performClick()
        rule.onNodeWithTag("manual_readout_preview_sentence").assertTextEquals("燃料は残り50%")
        rule.onNodeWithText("{percent} は現在の残量（%）に置き換わります").assertExists()
        rule.onNode(hasSetTextAction()).performTextReplacement("残り{percent}%")
        rule.onNodeWithTag("manual_readout_preview_sentence").assertTextEquals("残り50%")
        assertEquals("残り{percent}%", state.value.itemTexts[key])
        rule.onNodeWithContentDescription("文言をデフォルトに戻す").performClick()
        rule.onNodeWithTag("manual_readout_preview_sentence").assertTextEquals("燃料は残り50%")
    }

    @Test
    fun `選択時だけ文言欄を表示し入力と挿入と警告とリセットと文字数上限を扱う`() {
        val key = lmuWindowsManualReadoutItemKeys().first()
        val defaultText = lmuWindowsManualReadoutItemTextDefault(key)
        val state =
            mutableStateOf(
                ManualReadoutSetDetailUiState(
                    simulator = Simulator.LmuWindows,
                    setNumber = 1,
                    availableItemKeys = listOf(key),
                ),
            )
        val saved = mutableListOf<Pair<String, String>>()
        rule.setContent {
            KoDriverTheme {
                ManualReadoutSetDetailPane(
                    uiState = state.value,
                    onAddItem = {
                        state.value =
                            state.value.copy(
                                selectedItemKeys = listOf(it),
                            )
                    },
                    onRemoveItem = { state.value = state.value.copy(selectedItemKeys = emptyList()) },
                    onDelete = {},
                    showHotkey = false,
                    onItemTextChanged = { itemKey, text ->
                        saved.add(itemKey to text)
                        state.value = state.value.copy(itemTexts = state.value.itemTexts + (itemKey to text.trim()))
                    },
                )
            }
        }
        rule.onNode(hasSetTextAction()).assertDoesNotExist()
        rule.onNodeWithText("＋ 項目を追加").performClick()
        rule.onNodeWithText("バーチャルエネルギー残量").performScrollTo().performClick()
        rule.onNodeWithText(defaultText).assertExists()
        rule.onNode(hasSetTextAction()).performTextReplacement("")
        rule.onNodeWithText("空欄のままなら読み上げません").assertExists()
        rule.onNodeWithText("{percent}を挿入").performClick()
        rule.onNodeWithText("{percent}").assertExists()
        rule.onNode(hasSetTextAction()).performTextReplacement("残量{other}%")
        rule.onNodeWithText("未対応のプレースホルダー: {other}（そのまま読み上げます）").assertExists()
        rule.onNodeWithContentDescription("文言をデフォルトに戻す").performClick()
        rule.onNodeWithText(defaultText).assertExists()
        rule.onNode(hasSetTextAction()).performTextReplacement("あ".repeat(READOUT_CUSTOM_TEXT_MAX_LENGTH + 1))
        rule.onNodeWithText("{percent}を挿入").performClick()
        rule.onNodeWithText("$READOUT_CUSTOM_TEXT_MAX_LENGTH/$READOUT_CUSTOM_TEXT_MAX_LENGTH").assertExists()
        rule.onNodeWithContentDescription("バーチャルエネルギー残量を削除").performClick()
        rule.onNode(hasSetTextAction()).assertDoesNotExist()
        rule.runOnIdle {
            assertEquals(
                listOf(
                    key to "",
                    key to "{percent}",
                    key to "残量{other}%",
                    key to defaultText,
                    key to "あ".repeat(READOUT_CUSTOM_TEXT_MAX_LENGTH),
                ),
                saved,
            )
        }
    }

    @Test
    fun `プレースホルダーはカーソル位置に挿入し選択範囲を置換する`() {
        val text = mutableStateOf("前後")
        rule.setContent {
            KoDriverTheme {
                ManualReadoutItemTextField(
                    text.value,
                    "既定",
                    { text.value = it },
                    LmuWindowsReadoutItemKey.RemainingVirtualEnergy.Root.value,
                    Simulator.LmuWindows,
                )
            }
        }
        rule.onNode(hasSetTextAction()).performTextInputSelection(TextRange(1))
        rule.onNodeWithText("{percent}を挿入").performClick()
        rule.runOnIdle { assertEquals("前{percent}後", text.value) }
        assertEquals(
            TextRange(10),
            rule.onNode(hasSetTextAction()).fetchSemanticsNode().config[SemanticsProperties.TextSelectionRange],
        )
        rule.onNode(hasSetTextAction()).performTextInputSelection(TextRange(1, 10))
        rule.onNodeWithText("{percent}を挿入").performClick()
        rule.runOnIdle { assertEquals("前{percent}後", text.value) }
        rule.onNode(hasSetTextAction()).performTextInputSelection(TextRange(0, 11))
        rule.onNodeWithText("{percent}を挿入").performClick()
        rule.runOnIdle { assertEquals("{percent}", text.value) }
    }

    @Test
    fun `文字数上限では挿入せず選択範囲の置換で収まる場合は挿入する`() {
        val full = "あ".repeat(READOUT_CUSTOM_TEXT_MAX_LENGTH)
        val text = mutableStateOf(full)
        rule.setContent {
            KoDriverTheme {
                ManualReadoutItemTextField(
                    text.value,
                    "既定",
                    { text.value = it },
                    LmuWindowsReadoutItemKey.RemainingVirtualEnergy.Root.value,
                    Simulator.LmuWindows,
                )
            }
        }
        rule.onNodeWithText("{percent}を挿入").performClick()
        rule.runOnIdle { assertEquals(full, text.value) }
        rule.onNode(hasSetTextAction()).performTextInputSelection(TextRange(0, 9))
        rule.onNodeWithText("{percent}を挿入").performClick()
        rule.runOnIdle { assertEquals("{percent}" + "あ".repeat(READOUT_CUSTOM_TEXT_MAX_LENGTH - 9), text.value) }
    }
}

private data class ItemTextEditCase(
    val simulator: Simulator,
    val itemKey: String,
    val itemLabel: String,
    val defaultText: String,
    val hint: String?,
    val placeholder: String,
    val invalidInput: String,
    val invalidWarning: String,
    val deleteDescription: String,
)
