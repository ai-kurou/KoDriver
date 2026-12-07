package kurou.kodriver.feature.acrwindowsdebugstatedetail

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import kurou.kodriver.domain.acrwindows.model.AcrWindowsStatusData
import kurou.kodriver.domain.acrwindows.model.AcrWindowsStatusType
import kurou.kodriver.domain.acrwindows.model.AcrWindowsVehicleData
import kurou.kodriver.domain.acrwindows.repository.AcrWindowsStatusRepository
import kurou.kodriver.domain.acrwindows.repository.AcrWindowsVehicleRepository
import kurou.kodriver.domain.debug.repository.DebugStateCardOrderPreferencesRepository
import kurou.kodriver.domain.model.Simulator
import org.junit.Rule
import org.junit.Test
import org.junit.rules.ExternalResource
import org.junit.rules.RuleChain
import org.junit.rules.TestRule
import org.koin.core.context.startKoin
import org.koin.core.context.stopKoin
import org.koin.core.qualifier.named
import org.koin.dsl.module

@OptIn(ExperimentalCoroutinesApi::class)
class AcrWindowsDebugStateDetailPaneTest {
    private val rule = createComposeRule()

    @get:Rule
    val rules: TestRule =
        RuleChain
            .outerRule(
                object : ExternalResource() {
                    override fun before() {
                        Dispatchers.setMain(UnconfinedTestDispatcher())
                    }

                    override fun after() {
                        Dispatchers.resetMain()
                    }
                },
            ).around(rule)

    @Test
    fun `車両の状態とステータスの値に応じた表示に切り替わる`() {
        val state = mutableStateOf(AcrWindowsDebugStateDetailUiState())
        rule.setContent {
            MaterialTheme {
                AcrWindowsDebugStateDetailPaneContent(uiState = state.value, canNavigateBack = false, onBack = {})
            }
        }

        listOf(-1 to "R", 0 to "N", 3 to "3").forEach { (gear, label) ->
            state.value =
                AcrWindowsDebugStateDetailUiState(
                    vehicle = AcrWindowsVehicleData(isActive = true, speedKmh = 81.26f, engineRpm = 5000, gear = gear),
                    enabledCardKeys = AcrWindowsDebugStateCardKey.entries.toSet(),
                )
            rule.onNodeWithText("速度: 81.3 km/h").assertIsDisplayed()
            rule.onNodeWithText("回転数: 5000 rpm").assertIsDisplayed()
            rule.onNodeWithText("ギア: $label").assertIsDisplayed()
        }

        mapOf(
            AcrWindowsStatusType.OFF to "Off（未起動）",
            AcrWindowsStatusType.REPLAY to "Replay（リプレイ中）",
            AcrWindowsStatusType.LIVE to "Live（走行中）",
            AcrWindowsStatusType.PAUSE to "Pause（ポーズ中）",
            AcrWindowsStatusType.UNKNOWN to "不明",
        ).forEach { (type, label) ->
            state.value =
                AcrWindowsDebugStateDetailUiState(
                    vehicle = AcrWindowsVehicleData(isActive = false, speedKmh = 0f, engineRpm = 0, gear = 0),
                    status = AcrWindowsStatusData(type),
                    enabledCardKeys = AcrWindowsDebugStateCardKey.entries.toSet(),
                )
            rule.onNodeWithText("走行していません").assertIsDisplayed()
            rule.onNodeWithText(label).assertIsDisplayed()
        }
    }

    @Test
    fun `Koinモジュールから解決したViewModelで画面を表示する`() {
        val vehicleRepository = FakeAcrWindowsVehicleRepository()
        vehicleRepository.vehicle.tryEmit(
            AcrWindowsVehicleData(isActive = true, speedKmh = 10f, engineRpm = 900, gear = 1),
        )
        startKoin {
            modules(
                acrWindowsDebugStateDetailModule,
                module {
                    single<AcrWindowsVehicleRepository> { vehicleRepository }
                    single<AcrWindowsStatusRepository> { FakeAcrWindowsStatusRepository() }
                    single<DebugStateCardOrderPreferencesRepository>(named(Simulator.AcrWindows.id)) {
                        FakeCardOrderRepository()
                    }
                },
            )
        }
        try {
            rule.setContent {
                MaterialTheme {
                    AcrWindowsDebugStateDetailPane(canNavigateBack = false, onBack = {})
                }
            }

            rule.onNodeWithText("回転数: 900 rpm").assertIsDisplayed()
        } finally {
            stopKoin()
        }
    }
}
