package kurou.kodriver.feature.iracingwindowsdebugstatedetail

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.unit.dp
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import kurou.kodriver.domain.debug.repository.DebugReadoutRequestRepository
import kurou.kodriver.domain.debug.repository.DebugStateCardOrderPreferencesRepository
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsCarLeftRight
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsEngineWarningData
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsFlagData
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsSessionState
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsStatusData
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsTelemetryData
import kurou.kodriver.domain.iracingwindows.repository.IracingWindowsStatusRepository
import kurou.kodriver.domain.iracingwindows.repository.IracingWindowsTelemetryRepository
import kurou.kodriver.domain.iracingwindows.usecase.ObserveIracingWindowsStatusUseCase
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
class IracingWindowsDebugStateDetailPaneTest {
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
    fun `未取得のときは各カードを未取得表示にする`() {
        rule.setContent {
            MaterialTheme {
                Box(modifier = Modifier.requiredSize(1560.dp, 1080.dp)) {
                    IracingWindowsDebugStateDetailPaneContent(
                        uiState =
                            IracingWindowsDebugStateDetailUiState(
                                enabledCardKeys = IracingWindowsDebugStateCardKey.entries.toSet(),
                            ),
                        canNavigateBack = false,
                        onBack = {},
                    )
                }
            }
        }

        rule.onNodeWithText("速度・RPM・ギア").assertExists()
        rule.onNodeWithText("速度: 180.0 km/h").assertDoesNotExist()
    }

    @Test
    fun `状態とテレメトリの値を表示しギアとラップタイムとセッション状態を切り替える`() {
        val state = mutableStateOf(filledUiState())
        rule.setContent {
            MaterialTheme {
                Box(modifier = Modifier.requiredSize(1560.dp, 1080.dp)) {
                    IracingWindowsDebugStateDetailPaneContent(
                        uiState = state.value,
                        canNavigateBack = false,
                        onBack = {},
                    )
                }
            }
        }

        listOf(
            "接続中",
            "tickCount: 1234",
            "セッション状態: レース中",
            "速度: 180.0 km/h",
            "回転数: 6500.0 rpm",
            "ギア: 3",
            "周回: 4",
            "完了周回数: 3",
            "直前: 1:32.345",
            "ベスト: 1:31.500",
            "残量: 42.5 L",
            "残量: 42.5 %",
            "消費: 2.5 L/周",
            "残り: 17.0 周",
            "コース上: はい",
            "ガレージ: いいえ",
            "ピットロード: いいえ",
            "ピットリミッター: いいえ",
            "フラグ: 0xFFFFFFFF",
        ).forEach { rule.onNodeWithText(it).assertExists() }

        listOf(-1 to "R", 0 to "N").forEach { (gear, label) ->
            state.value = filledUiState(telemetry = telemetry(gear = gear))
            rule.onNodeWithText("ギア: $label").assertExists()
        }

        state.value =
            filledUiState(
                status =
                    status(isConnected = false, isOnTrack = false, isInGarage = true, onPitRoad = true)
                        .copy(engineWarnings = 0x0010),
                telemetry = telemetry(lastLapTimeSeconds = -1f, bestLapTimeSeconds = 0f),
            )
        rule.onNodeWithText("未接続").assertExists()
        rule.onNodeWithText("直前: -").assertExists()
        rule.onNodeWithText("ベスト: -").assertExists()
        rule.onNodeWithText("ガレージ: はい").assertExists()
        rule.onNodeWithText("ピットロード: はい").assertExists()
        rule.onNodeWithText("ピットリミッター: はい").assertExists()

        listOf(
            IracingWindowsSessionState.INVALID to "無効",
            IracingWindowsSessionState.GET_IN_CAR to "乗車待ち",
            IracingWindowsSessionState.WARMUP to "ウォームアップ",
            IracingWindowsSessionState.PARADE_LAPS to "パレードラップ",
            IracingWindowsSessionState.CHECKERED to "チェッカー",
            IracingWindowsSessionState.COOL_DOWN to "クールダウン",
            IracingWindowsSessionState.UNKNOWN to "不明",
        ).forEach { (sessionState, label) ->
            state.value = filledUiState(status = status(sessionState = sessionState))
            rule.onNodeWithText("セッション状態: $label").assertExists()
        }
    }

    @Test
    fun `並走車カードはCarLeftRightの値ごとの表示にする`() {
        val state = mutableStateOf(filledUiState())
        rule.setContent {
            MaterialTheme {
                Box(modifier = Modifier.requiredSize(1560.dp, 1080.dp)) {
                    IracingWindowsDebugStateDetailPaneContent(
                        uiState = state.value.copy(cardOrder = listOf(IracingWindowsDebugStateCardKey.CAR_LEFT_RIGHT)),
                        canNavigateBack = false,
                        onBack = {},
                    )
                }
            }
        }

        listOf(
            IracingWindowsCarLeftRight.OFF to "スポッター無効",
            IracingWindowsCarLeftRight.CLEAR to "周囲に車なし",
            IracingWindowsCarLeftRight.CAR_LEFT to "左に1台",
            IracingWindowsCarLeftRight.CAR_RIGHT to "右に1台",
            IracingWindowsCarLeftRight.CAR_LEFT_RIGHT to "左右に1台ずつ",
            IracingWindowsCarLeftRight.TWO_CARS_LEFT to "左に2台",
            IracingWindowsCarLeftRight.TWO_CARS_RIGHT to "右に2台",
            IracingWindowsCarLeftRight.UNKNOWN to "不明",
        ).forEach { (value, label) ->
            state.value = filledUiState(status = status(carLeftRight = value))
            rule.onNodeWithText(label).assertExists()
        }
    }

    @Test
    fun `フラッグカードは立っているフラッグをすべて表示しなければフラッグなしにする`() {
        val state = mutableStateOf(filledUiState(status = status(sessionFlags = -1)))
        rule.setContent {
            MaterialTheme {
                Box(modifier = Modifier.requiredSize(1560.dp, 1080.dp)) {
                    IracingWindowsDebugStateDetailPaneContent(
                        uiState = state.value.copy(cardOrder = listOf(IracingWindowsDebugStateCardKey.FLAG)),
                        canNavigateBack = false,
                        onBack = {},
                    )
                }
            }
        }

        listOf(
            "チェッカー",
            "ホワイト",
            "グリーン",
            "イエロー",
            "イエロー（振動）",
            "レッド",
            "ブルー",
            "デブリ",
            "コーション",
            "コーション（振動）",
            "ブラック",
            "失格",
            "リペア",
        ).forEach { rule.onNodeWithText(it).assertExists() }
        rule.onNodeWithText("フラッグなし").assertDoesNotExist()

        state.value = filledUiState(status = status(sessionFlags = 0))
        rule.onNodeWithText("フラッグなし").assertExists()
        rule.onNodeWithText("グリーン").assertDoesNotExist()
    }

    @Test
    fun `エンジン警告カードは立っている警告をすべて表示しなければ警告なしにする`() {
        val state = mutableStateOf(filledUiState(status = status().copy(engineWarnings = -1)))
        rule.setContent {
            MaterialTheme {
                Box(modifier = Modifier.requiredSize(1560.dp, 1080.dp)) {
                    IracingWindowsDebugStateDetailPaneContent(
                        uiState = state.value.copy(cardOrder = listOf(IracingWindowsDebugStateCardKey.ENGINE_WARNING)),
                        canNavigateBack = false,
                        onBack = {},
                    )
                }
            }
        }

        listOf("水温警告", "燃圧警告", "油圧警告", "油温警告").forEach { rule.onNodeWithText(it).assertExists() }
        rule.onNodeWithText("警告なし").assertDoesNotExist()

        state.value = filledUiState(status = status().copy(engineWarnings = 0))
        rule.onNodeWithText("警告なし").assertExists()
        rule.onNodeWithText("水温警告").assertDoesNotExist()
    }

    @Test
    fun `インシデントカードはチームと現ドライバーと自分の数を表示する`() {
        rule.setContent {
            MaterialTheme {
                Box(modifier = Modifier.requiredSize(1560.dp, 1080.dp)) {
                    IracingWindowsDebugStateDetailPaneContent(
                        uiState =
                            filledUiState(
                                status =
                                    status().copy(
                                        myIncidentCount = 1,
                                        driverIncidentCount = 2,
                                        teamIncidentCount = 3,
                                    ),
                            ).copy(cardOrder = listOf(IracingWindowsDebugStateCardKey.INCIDENT)),
                        canNavigateBack = false,
                        onBack = {},
                    )
                }
            }
        }

        listOf("チーム: 3 x", "ドライバー: 2 x", "自分: 1 x").forEach { rule.onNodeWithText(it).assertExists() }
    }

    @Test
    fun `FFBカードは出力割合を表示し100パーセント以上ならクリッピング中にする`() {
        val state = mutableStateOf(filledUiState(telemetry = telemetry().copy(steeringWheelPctTorque = 0.999f)))
        rule.setContent {
            MaterialTheme {
                Box(modifier = Modifier.requiredSize(1560.dp, 1080.dp)) {
                    IracingWindowsDebugStateDetailPaneContent(
                        uiState = state.value.copy(cardOrder = listOf(IracingWindowsDebugStateCardKey.FFB_CLIPPING)),
                        canNavigateBack = false,
                        onBack = {},
                    )
                }
            }
        }

        rule.onNodeWithText("クリッピングなし").assertExists()
        rule.onNodeWithText("強度 99.9%").assertExists()

        state.value = filledUiState(telemetry = telemetry().copy(steeringWheelPctTorque = 1f))
        rule.onNodeWithText("クリッピング中").assertExists()
        rule.onNodeWithText("強度 100.0%").assertExists()
    }

    @Test
    fun `Koinモジュールから解決したViewModelで画面を表示する`() {
        val statusRepository = FakeIracingWindowsStatusRepository()
        val telemetryRepository = FakeIracingWindowsTelemetryRepository()
        telemetryRepository.telemetry.tryEmit(telemetry())
        startKoin {
            modules(
                iracingWindowsDebugStateDetailModule,
                module {
                    single<IracingWindowsStatusRepository> { statusRepository }
                    single<DebugReadoutRequestRepository> { mockk() }
                    single<IracingWindowsTelemetryRepository> { telemetryRepository }
                    factory { ObserveIracingWindowsStatusUseCase(get()) }
                    single<DebugStateCardOrderPreferencesRepository>(named(Simulator.IracingWindows.id)) {
                        FakeCardOrderRepository()
                    }
                },
            )
        }
        try {
            rule.setContent {
                MaterialTheme {
                    IracingWindowsDebugStateDetailPane(canNavigateBack = false, onBack = {})
                }
            }

            rule.onNodeWithText("回転数: 6500.0 rpm").assertIsDisplayed()
            rule.onNodeWithTag("debug_readout_request_card").assertExists()
        } finally {
            stopKoin()
        }
    }

    private fun filledUiState(
        status: IracingWindowsStatusData = status(sessionFlags = -1),
        telemetry: IracingWindowsTelemetryData = telemetry(),
    ) = IracingWindowsDebugStateDetailUiState(
        status = status,
        flag = IracingWindowsFlagData.fromSessionFlags(status.sessionFlags),
        engineWarning = IracingWindowsEngineWarningData.fromEngineWarnings(status.engineWarnings),
        telemetry = telemetry,
        fuelConsumptionLiters = 2.5f,
        enabledCardKeys = IracingWindowsDebugStateCardKey.entries.toSet(),
    )
}
