package kurou.kodriver.feature.manualreadoutlist

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import kurou.kodriver.core.designsystem.KoDriverTheme
import kurou.kodriver.domain.model.Gt7Ps5ReadoutItemKey
import kurou.kodriver.domain.model.IracingWindowsReadoutItemKey
import kurou.kodriver.domain.model.LmuWindowsReadoutItemKey
import kurou.kodriver.domain.model.ManualReadoutSet
import kurou.kodriver.domain.model.Simulator
import org.junit.Rule
import org.junit.Test

class ManualReadoutListPaneCategoryChipTest {
    init {
        registerAllManualReadoutSimulators()
    }

    @get:Rule
    val rule = createComposeRule()

    @Test
    fun `標準表示は全カテゴリのチップを表示し未知キーを無視する`() {
        rule.setContent {
            KoDriverTheme {
                ManualReadoutListPaneContent(
                    uiState =
                        ManualReadoutListUiState(
                            sets =
                                listOf(
                                    ManualReadoutSet(
                                        "categories",
                                        itemKeys =
                                            listOf(
                                                LmuWindowsReadoutItemKey.RemainingVirtualEnergy.Root.value,
                                                LmuWindowsReadoutItemKey.RemainingFuel.Root.value,
                                                LmuWindowsReadoutItemKey.TyreWear.Root.value,
                                                LmuWindowsReadoutItemKey.BrakeWear.Root.value,
                                                LmuWindowsReadoutItemKey.MyBestLap.Root.value,
                                                LmuWindowsReadoutItemKey.FfbClipping.Root.value,
                                                "unknown",
                                            ),
                                    ),
                                ),
                        ),
                    simulator = Simulator.LmuWindows,
                    simulatorName = "LMU",
                    onAddSet = {},
                    onReadSet = {},
                )
            }
        }
        listOf("バーチャルエネルギー 1", "燃料 1", "タイヤ 1", "ブレーキ 1", "タイム 1", "FFB 1").forEach {
            rule.onNodeWithText(it, useUnmergedTree = true).assertIsDisplayed()
        }
        rule.onNodeWithText("unknown", useUnmergedTree = true).assertDoesNotExist()
    }

    @Test
    fun `iRacingのエンジン警告とインシデントポイントはそれぞれのチップに数える`() {
        rule.setContent {
            KoDriverTheme {
                ManualReadoutListPaneContent(
                    uiState =
                        ManualReadoutListUiState(
                            sets =
                                listOf(
                                    ManualReadoutSet(
                                        "engine",
                                        itemKeys =
                                            listOf(
                                                IracingWindowsReadoutItemKey.EngineWarning.Root.value,
                                                IracingWindowsReadoutItemKey.IncidentPoint.Root.value,
                                            ),
                                    ),
                                ),
                        ),
                    simulator = Simulator.IracingWindows,
                    simulatorName = "iRacing",
                    onAddSet = {},
                    onReadSet = {},
                )
            }
        }
        rule.onNodeWithText("エンジン 1", useUnmergedTree = true).assertIsDisplayed()
        rule.onNodeWithText("インシデント 1", useUnmergedTree = true).assertIsDisplayed()
    }

    @Test
    fun `GT7の自己ベストはタイムのチップに数える`() {
        rule.setContent {
            KoDriverTheme {
                ManualReadoutListPaneContent(
                    uiState =
                        ManualReadoutListUiState(
                            sets =
                                listOf(
                                    ManualReadoutSet(
                                        "time",
                                        itemKeys = listOf(Gt7Ps5ReadoutItemKey.MyBestLap.Root.value),
                                    ),
                                ),
                        ),
                    simulator = Simulator.Gt7Ps5,
                    simulatorName = "GT7",
                    onAddSet = {},
                    onReadSet = {},
                )
            }
        }
        rule.onNodeWithText("タイム 1", useUnmergedTree = true).assertIsDisplayed()
    }

    @Test
    fun `不明なキーだけのセットは項目なしではなく項目数を表示する`() {
        rule.setContent {
            KoDriverTheme {
                ManualReadoutListPaneContent(
                    uiState =
                        ManualReadoutListUiState(
                            sets =
                                listOf(
                                    ManualReadoutSet("unknown-only", itemKeys = listOf("unknown-1", "unknown-2")),
                                ),
                        ),
                    simulator = Simulator.LmuWindows,
                    simulatorName = "LMU",
                    onAddSet = {},
                    onReadSet = {},
                )
            }
        }
        rule.onNodeWithText("2項目", useUnmergedTree = true).assertIsDisplayed()
        rule.onNodeWithText("項目なし", useUnmergedTree = true).assertDoesNotExist()
    }
}
