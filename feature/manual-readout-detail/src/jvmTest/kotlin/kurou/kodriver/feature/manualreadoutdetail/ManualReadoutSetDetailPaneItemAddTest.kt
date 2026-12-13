package kurou.kodriver.feature.manualreadoutdetail

import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import kurou.kodriver.core.designsystem.KoDriverTheme
import kurou.kodriver.domain.acewindows.model.aceWindowsManualReadoutItemDefinitions
import kurou.kodriver.domain.gt7ps5.model.gt7Ps5ManualReadoutItemDefinitions
import kurou.kodriver.domain.lmuwindows.model.lmuWindowsManualReadoutItemKeys
import kurou.kodriver.domain.model.AceWindowsReadoutItemKey
import kurou.kodriver.domain.model.AcrWindowsReadoutItemKey
import kurou.kodriver.domain.model.LmuWindowsReadoutItemKey
import kurou.kodriver.domain.model.Simulator
import org.junit.Rule
import org.junit.Test
import kotlin.test.assertEquals

class ManualReadoutSetDetailPaneItemAddTest {
    init {
        registerAllManualReadoutSimulators()
    }

    @get:Rule
    val rule = createComposeRule()

    @Test
    fun `項目を追加すると既定文言とプレビューを表示する`() {
        val cases =
            listOf(
                AddItemCase(
                    itemLabel = "バーチャルエネルギーの残り周回数",
                    simulatorId = Simulator.LmuWindows.id,
                    availableItemKeys = lmuWindowsManualReadoutItemKeys(),
                    expectedPreview = "バーチャルエネルギーは残り約3周",
                ),
                AddItemCase(
                    itemLabel = "タイヤ摩耗の残り周回数",
                    simulatorId = Simulator.LmuWindows.id,
                    availableItemKeys = lmuWindowsManualReadoutItemKeys(),
                    expectedPreview = "タイヤは残り約3周",
                ),
                AddItemCase(
                    itemLabel = "燃料残り周回数",
                    simulatorId = Simulator.LmuWindows.id,
                    availableItemKeys = lmuWindowsManualReadoutItemKeys(),
                    expectedPreview = "燃料は残り約3周",
                ),
                AddItemCase(
                    itemLabel = "自己ベストラップ",
                    simulatorId = Simulator.LmuWindows.id,
                    availableItemKeys = lmuWindowsManualReadoutItemKeys(),
                    expectedPreview = "自己ベストラップ 1分23秒456",
                ),
                AddItemCase(
                    itemLabel = "タイヤ温度",
                    simulatorId = Simulator.LmuWindows.id,
                    availableItemKeys = lmuWindowsManualReadoutItemKeys(),
                    expectedPreview = "フロントレフトのタイヤ温度は90℃",
                ),
                AddItemCase(
                    itemLabel = "ブレーキ温度",
                    simulatorId = Simulator.LmuWindows.id,
                    availableItemKeys = lmuWindowsManualReadoutItemKeys(),
                    expectedPreview = "フロントレフトのブレーキ温度は500℃",
                ),
                AddItemCase(
                    itemLabel = "ブレーキ残量",
                    simulatorId = Simulator.LmuWindows.id,
                    availableItemKeys = lmuWindowsManualReadoutItemKeys(),
                    expectedPreview = "フロントレフトのブレーキは残り50%",
                ),
                AddItemCase(
                    itemLabel = "タイヤ温度",
                    simulatorId = Simulator.AceWindows.id,
                    availableItemKeys = aceWindowsManualReadoutItemDefinitions.keys.toList(),
                    expectedPreview = "フロントレフトのタイヤ温度は90℃",
                ),
                AddItemCase(
                    itemLabel = "自己ベストラップ",
                    simulatorId = Simulator.Gt7Ps5.id,
                    availableItemKeys = gt7Ps5ManualReadoutItemDefinitions.keys.toList(),
                    expectedPreview = "自己ベストラップ 1分23秒456",
                ),
            )
        val caseIndex = mutableStateOf(0)
        val state = mutableStateOf(cases.first().toUiState())
        rule.setContent {
            KoDriverTheme {
                // 項目ごとに Pane の状態（選択・スクロール位置など）を作り直すため key で区切る
                key(caseIndex.value) {
                    ManualReadoutSetDetailPane(
                        uiState = state.value,
                        onAddItem = { state.value = state.value.copy(selectedItemKeys = listOf(it)) },
                        onDelete = {},
                    )
                }
            }
        }
        cases.forEachIndexed { index, case ->
            rule.runOnIdle {
                caseIndex.value = index
                state.value = case.toUiState()
            }
            rule.onNodeWithText("＋ 項目を追加").performClick()
            rule.onNodeWithText(case.itemLabel).performScrollTo().performClick()
            val actualPreview =
                rule
                    .onNodeWithTag("manual_readout_preview_sentence")
                    .fetchSemanticsNode()
                    .config[SemanticsProperties.Text]
                    .joinToString(separator = "") { it.text }
            assertEquals(case.expectedPreview, actualPreview, "${case.itemLabel}（${case.simulatorId}）のプレビュー")
        }
    }

    @Test
    fun `ACEとACRのブレーキ温度を追加すると既定文言とプレビューと摂氏の挿入を表示する`() {
        fun uiState(
            simulator: Simulator,
            key: String,
        ) = ManualReadoutSetDetailUiState(simulatorId = simulator.id, setNumber = 1, availableItemKeys = listOf(key))

        val aceHint = "{wheel} は最も高温の輪の名前（フロントレフトなど）、{celsius} はその温度（℃）に置き換わります"
        val cases =
            listOf(
                Triple(
                    uiState(Simulator.AceWindows, AceWindowsReadoutItemKey.BrakeTemperature.Root.value),
                    "フロントレフトのブレーキ温度は500℃",
                    aceHint,
                ),
                Triple(
                    uiState(Simulator.AcrWindows, AcrWindowsReadoutItemKey.BrakeTemperature.Root.value),
                    "フロントレフトのブレーキ温度は500℃",
                    aceHint,
                ),
            )
        val state = mutableStateOf(cases.first().first)
        rule.setContent {
            KoDriverTheme {
                ManualReadoutSetDetailPane(
                    uiState = state.value,
                    onAddItem = { state.value = state.value.copy(selectedItemKeys = listOf(it)) },
                    onDelete = {},
                )
            }
        }
        cases.forEach { (case, preview, hint) ->
            state.value = case
            rule.onNodeWithText("＋ 項目を追加").performClick()
            rule.onNodeWithText("ブレーキ温度").performScrollTo().performClick()
            rule.onNodeWithTag("manual_readout_preview_sentence").assertTextEquals(preview)
            rule.onNodeWithText("{celsius}を挿入").assertExists()
            rule.onNodeWithText(hint).assertExists()
        }
    }

    @Test
    fun `ACRのタイヤ空気圧を追加するとキロパスカルの挿入を表示する`() {
        val state =
            mutableStateOf(
                ManualReadoutSetDetailUiState(
                    simulatorId = Simulator.AcrWindows.id,
                    setNumber = 1,
                    availableItemKeys = listOf(AcrWindowsReadoutItemKey.TyrePressure.Root.value),
                ),
            )
        rule.setContent {
            KoDriverTheme {
                ManualReadoutSetDetailPane(
                    uiState = state.value,
                    onAddItem = { state.value = state.value.copy(selectedItemKeys = listOf(it)) },
                    onDelete = {},
                )
            }
        }
        rule.onNodeWithText("＋ 項目を追加").performClick()
        rule.onNodeWithText("タイヤ空気圧").performScrollTo().performClick()
        rule.onNodeWithTag("manual_readout_preview_sentence").assertTextEquals("フロントレフトのタイヤ空気圧は190キロパスカル")
        rule.onNodeWithText("{kpa}を挿入").assertExists()
        rule.onNodeWithText("{wheel}を挿入").assertExists()
        rule.onNodeWithText("{wheel} は最も空気圧が低い輪の名前（フロントレフトなど）、{kpa} はその空気圧（kPa）に置き換わります").assertExists()
    }

    @Test
    fun `クラス内ギャップを追加すると既定文言とプレビューを表示する`() {
        val state =
            mutableStateOf(
                ManualReadoutSetDetailUiState(
                    simulatorId = Simulator.LmuWindows.id,
                    setNumber = 1,
                    availableItemKeys = listOf(LmuWindowsReadoutItemKey.ClassCarGap.Root.value),
                ),
            )
        rule.setContent {
            KoDriverTheme {
                ManualReadoutSetDetailPane(
                    uiState = state.value,
                    onAddItem = { state.value = state.value.copy(selectedItemKeys = listOf(it)) },
                    onDelete = {},
                )
            }
        }
        rule.onNodeWithText("＋ 項目を追加").performClick()
        rule.onNodeWithText("クラス内前後車とのギャップ").performClick()
        rule.onNodeWithTag("manual_readout_preview_sentence").assertTextEquals("前方1.5秒、後方1.5秒")
    }

    private data class AddItemCase(
        val itemLabel: String,
        val simulatorId: String,
        val availableItemKeys: List<String>,
        val expectedPreview: String,
    ) {
        fun toUiState(): ManualReadoutSetDetailUiState =
            ManualReadoutSetDetailUiState(
                simulatorId = simulatorId,
                setNumber = 1,
                availableItemKeys = availableItemKeys,
            )
    }
}
