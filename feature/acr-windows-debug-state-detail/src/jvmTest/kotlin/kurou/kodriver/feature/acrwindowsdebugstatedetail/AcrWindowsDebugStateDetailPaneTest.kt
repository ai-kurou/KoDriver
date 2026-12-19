package kurou.kodriver.feature.acrwindowsdebugstatedetail

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import kurou.kodriver.domain.acrwindows.model.AcrWindowsStageProgressData
import kurou.kodriver.domain.acrwindows.model.AcrWindowsVehicleData
import kurou.kodriver.domain.acrwindows.repository.AcrWindowsStageProgressRepository
import kurou.kodriver.domain.acrwindows.repository.AcrWindowsVehicleRepository
import kurou.kodriver.domain.debug.repository.DebugStateCardOrderPreferencesRepository
import kurou.kodriver.domain.model.CelsiusReading
import kurou.kodriver.domain.model.PressureKpa
import kurou.kodriver.domain.model.Simulator
import kurou.kodriver.domain.model.WheelIndex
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
    fun `車両の状態の値に応じた表示に切り替わる`() {
        val state = mutableStateOf(AcrWindowsDebugStateDetailUiState())
        rule.setContent {
            MaterialTheme {
                AcrWindowsDebugStateDetailPaneContent(uiState = state.value, canNavigateBack = false, onBack = {})
            }
        }

        listOf(-1 to "R", 0 to "N", 3 to "3").forEach { (gear, label) ->
            state.value =
                AcrWindowsDebugStateDetailUiState(
                    vehicle =
                        AcrWindowsVehicleData(
                            isActive = true,
                            speedKmh = 81.26f,
                            engineRpm = 5000,
                            gear = gear,
                            brakeTemperatures = emptyMap(),
                            tyrePressures = emptyMap(),
                        ),
                    enabledCardKeys = AcrWindowsDebugStateCardKey.entries.toSet(),
                )
            rule.onNodeWithText("速度: 81.3 km/h").assertIsDisplayed()
            rule.onNodeWithText("回転数: 5000 rpm").assertIsDisplayed()
            rule.onNodeWithText("ギア: $label").assertIsDisplayed()
        }

        state.value =
            AcrWindowsDebugStateDetailUiState(
                vehicle =
                    AcrWindowsVehicleData(
                        isActive = false,
                        speedKmh = 0f,
                        engineRpm = 0,
                        gear = 0,
                        brakeTemperatures = emptyMap(),
                        tyrePressures = emptyMap(),
                    ),
                enabledCardKeys = AcrWindowsDebugStateCardKey.entries.toSet(),
            )
        rule.onNodeWithText("走行していません").assertIsDisplayed()
    }

    @Test
    fun `ブレーキ温度と空気圧を4輪分表示し値がないホイールはハイフンにする`() {
        rule.setContent {
            MaterialTheme {
                // 縦に並ぶカードがすべて画面内に収まる大きさにする。
                Box(modifier = Modifier.requiredSize(1560.dp, 1080.dp)) {
                    AcrWindowsDebugStateDetailPaneContent(
                        uiState = wheelUiState,
                        canNavigateBack = false,
                        onBack = {},
                    )
                }
            }
        }

        listOf(
            "FL 100.3℃",
            "FR 200.0℃",
            "RL 300.0℃",
            "RR -℃",
            "FL 206.8 kPa",
            "FR 213.7 kPa",
            "RL 220.6 kPa",
            "RR 227.5 kPa",
        ).forEach { rule.onNodeWithText(it).assertExists() }
    }

    @Test
    fun `ステージ進捗の残り距離・走行距離・ステージ長を表示し、ステージ長が0なら未取得にする`() {
        val state = mutableStateOf(stageUiState(distance = 4200f, length = 5000f))
        rule.setContent {
            MaterialTheme {
                Box(modifier = Modifier.requiredSize(1560.dp, 1080.dp)) {
                    AcrWindowsDebugStateDetailPaneContent(uiState = state.value, canNavigateBack = false, onBack = {})
                }
            }
        }

        listOf("残り距離: 800.0 m", "走行距離: 4200.0 m", "ステージ長: 5000.0 m")
            .forEach { rule.onNodeWithText(it).assertExists() }

        state.value = stageUiState(distance = 100f, length = 0f)
        rule.onNodeWithText("残り距離: -100.0 m").assertDoesNotExist()
        rule.onNodeWithText("ステージ長: 0.0 m").assertDoesNotExist()
    }

    private fun stageUiState(
        distance: Float,
        length: Float,
    ) = AcrWindowsDebugStateDetailUiState(
        stageProgress = AcrWindowsStageProgressData(distance, length),
        enabledCardKeys = AcrWindowsDebugStateCardKey.entries.toSet(),
    )

    private val wheelUiState =
        AcrWindowsDebugStateDetailUiState(
            vehicle =
                AcrWindowsVehicleData(
                    isActive = true,
                    speedKmh = 0f,
                    engineRpm = 0,
                    gear = 0,
                    brakeTemperatures =
                        mapOf(
                            WheelIndex.FRONT_LEFT to CelsiusReading(100.26f),
                            WheelIndex.FRONT_RIGHT to CelsiusReading(200f),
                            WheelIndex.REAR_LEFT to CelsiusReading(300f),
                        ),
                    tyrePressures =
                        WheelIndex.entries.zip(listOf(206.84, 213.74, 220.63, 227.53).map(::PressureKpa)).toMap(),
                ),
            enabledCardKeys = AcrWindowsDebugStateCardKey.entries.toSet(),
        )

    @Test
    fun `Koinモジュールから解決したViewModelで画面を表示する`() {
        val vehicleRepository = FakeAcrWindowsVehicleRepository()
        val stageProgressRepository = FakeAcrWindowsStageProgressRepository()
        vehicleRepository.vehicle.tryEmit(
            AcrWindowsVehicleData(
                isActive = true,
                speedKmh = 10f,
                engineRpm = 900,
                gear = 1,
                brakeTemperatures = emptyMap(),
                tyrePressures = emptyMap(),
            ),
        )
        startKoin {
            modules(
                acrWindowsDebugStateDetailModule,
                module {
                    single<AcrWindowsVehicleRepository> { vehicleRepository }
                    single<AcrWindowsStageProgressRepository> { stageProgressRepository }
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
