package kurou.kodriver.presentation

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onChildren
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import kurou.kodriver.domain.microphone.repository.MicrophoneCutQuietSoundPreferencesRepository
import kurou.kodriver.domain.model.ReadoutItemKey
import kurou.kodriver.domain.model.Simulator
import kurou.kodriver.domain.repository.SharedMemoryPollingIntervalPreferencesRepository
import kurou.kodriver.domain.repository.SimulatorPreferencesRepository
import kurou.kodriver.domain.telemetrylog.model.NarrationOutcome
import kurou.kodriver.domain.telemetrylog.model.NarrationSource
import kurou.kodriver.domain.telemetrylog.model.TelemetryLog
import kurou.kodriver.feature.otherandroidaudiousagedetail.otherAndroidAudioUsageDetailModule
import kurou.kodriver.feature.otherlist.OtherListItemType
import kurou.kodriver.feature.otherlist.fakeOtherListModule
import kurou.kodriver.feature.otherloglist.fakeOtherLogListModule
import kurou.kodriver.feature.otherloglist.fakeTelemetryLogRepository
import kurou.kodriver.feature.otherloglist.otherLogListModule
import kurou.kodriver.feature.othermicrophonecutquietsounddetail.otherMicrophoneCutQuietSoundDetailModule
import kurou.kodriver.feature.othersharedmemorypollingintervaldetail.otherSharedMemoryPollingIntervalDetailModule
import kurou.kodriver.feature.otherwakewordhotkeydetail.fakeOtherWakeWordHotkeyDetailModule
import kurou.kodriver.feature.otherwakewordhotkeydetail.otherWakeWordHotkeyDetailModule
import org.junit.Rule
import org.junit.Test
import org.junit.rules.ExternalResource
import org.junit.rules.RuleChain
import org.junit.rules.TestRule
import org.koin.core.context.startKoin
import org.koin.core.context.stopKoin
import org.koin.dsl.module
import kotlin.test.assertEquals

@OptIn(ExperimentalCoroutinesApi::class)
class DefaultOtherDetailContentTest {
    private val rule = createComposeRule()

    @get:Rule
    val rules: TestRule =
        RuleChain
            .outerRule(
                object : ExternalResource() {
                    override fun before() {
                        Dispatchers.setMain(UnconfinedTestDispatcher())
                        startKoin {
                            modules(
                                otherAndroidAudioUsageDetailModule,
                                otherMicrophoneCutQuietSoundDetailModule,
                                otherSharedMemoryPollingIntervalDetailModule,
                                fakeOtherListModule,
                                otherWakeWordHotkeyDetailModule,
                                fakeOtherWakeWordHotkeyDetailModule,
                                otherLogListModule,
                                fakeOtherLogListModule,
                                module {
                                    single<SharedMemoryPollingIntervalPreferencesRepository> {
                                        object : SharedMemoryPollingIntervalPreferencesRepository {
                                            override fun intervalMs() = flowOf(100L)

                                            override suspend fun saveIntervalMs(intervalMs: Long) = Unit
                                        }
                                    }
                                    single<MicrophoneCutQuietSoundPreferencesRepository> {
                                        FakeCutQuietSoundRepository()
                                    }
                                    single<SimulatorPreferencesRepository> {
                                        object : SimulatorPreferencesRepository {
                                            override fun selectedSimulator() = flowOf<Simulator>(Simulator.LmuWindows)

                                            override suspend fun saveSelectedSimulator(simulator: Simulator) = Unit
                                        }
                                    }
                                },
                            )
                        }
                    }

                    override fun after() {
                        fakeTelemetryLogRepository.clear()
                        stopKoin()
                        Dispatchers.resetMain()
                    }
                },
            ).around(rule)

    @Test
    fun `詳細ペインを持たない項目を選択しても何も表示しない`() {
        val noDetailTypes =
            listOf(
                OtherListItemType.DeleteAllLogs,
                OtherListItemType.ResetAutoReadoutSettings,
                OtherListItemType.ResetManualReadoutSettings,
                OtherListItemType.OverlayTextColor,
                OtherListItemType.OverlayVisible,
                OtherListItemType.KeepScreenOn,
                OtherListItemType.ReadoutStartSound,
                OtherListItemType.Theme,
                OtherListItemType.OverlayTextSize,
                OtherListItemType.DynamicColor,
                OtherListItemType.HapticFeedback,
                OtherListItemType.Startup,
                OtherListItemType.GitHubRepository,
                OtherListItemType.ReleasePage,
                OtherListItemType.AccessLocalNetworkPermission,
                OtherListItemType.TtsEngineMissing,
                OtherListItemType.TtsLanguageDataMissing,
                OtherListItemType.WindowsSpeechUnavailable,
            )
        var itemType by mutableStateOf<OtherListItemType>(noDetailTypes.first())
        var onBackCount = 0
        rule.setContent {
            MaterialTheme {
                DefaultOtherDetailContent(
                    itemType = itemType,
                    selectedSimulatorId = "",
                    canNavigateBack = false,
                    onBack = { onBackCount++ },
                    feedbackTelemetryLogId = null,
                    feedbackAttachRequestId = 0L,
                )
            }
        }

        noDetailTypes.forEach { type ->
            rule.runOnIdle { itemType = type }
            rule.waitForIdle()
            rule.onRoot().onChildren().assertCountEquals(0)
        }
        assertEquals(0, onBackCount)
    }

    @Test
    fun `設定方法・ヘルプを選択するとドキュメントへのリンクを表示する`() {
        rule.setContent {
            MaterialTheme {
                DefaultOtherDetailContent(
                    itemType = OtherListItemType.Help,
                    selectedSimulatorId = "",
                    canNavigateBack = false,
                    onBack = {},
                    feedbackTelemetryLogId = null,
                    feedbackAttachRequestId = 0L,
                )
            }
        }

        rule.onNodeWithText("GT7 (PS5) 接続設定").assertIsDisplayed()
    }

    @Test
    fun `開発を支援を選択すると支援の案内を表示する`() {
        rule.setContent {
            MaterialTheme {
                DefaultOtherDetailContent(
                    itemType = OtherListItemType.Support,
                    selectedSimulatorId = "",
                    canNavigateBack = false,
                    onBack = {},
                    feedbackTelemetryLogId = null,
                    feedbackAttachRequestId = 0L,
                )
            }
        }

        rule.onNodeWithText("KoDriver の開発を支援する").assertIsDisplayed()
    }

    @Test
    fun `音声の用途を選択すると用途の選択肢を表示する`() {
        rule.setContent {
            MaterialTheme {
                DefaultOtherDetailContent(
                    itemType = OtherListItemType.AndroidAudioUsage,
                    selectedSimulatorId = "",
                    canNavigateBack = false,
                    onBack = {},
                    feedbackTelemetryLogId = null,
                    feedbackAttachRequestId = 0L,
                )
            }
        }

        rule.onNodeWithText("メディア").assertIsDisplayed()
        rule.onNodeWithText("音声の用途").assertIsDisplayed()
        rule.onNodeWithText("読み上げ音声を、メディアや通話などどの用途の音声として扱うか設定します。右の再生ボタンで、その用途で試聴できます。").assertIsDisplayed()
    }

    @Test
    fun `小さい音をカットを選択すると段階の設定を表示する`() {
        rule.setContent {
            MaterialTheme {
                DefaultOtherDetailContent(
                    itemType = OtherListItemType.MicrophoneCutQuietSound,
                    selectedSimulatorId = "",
                    canNavigateBack = false,
                    onBack = {},
                    feedbackTelemetryLogId = null,
                    feedbackAttachRequestId = 0L,
                )
            }
        }

        rule.onNodeWithText("小さい音をカット").assertIsDisplayed()
        rule.onNodeWithText("レベル 6").assertIsDisplayed()
    }

    @Test
    fun `共有メモリの読み出し間隔を選択すると間隔の選択肢を表示する`() {
        rule.setContent {
            MaterialTheme {
                DefaultOtherDetailContent(
                    itemType = OtherListItemType.SharedMemoryPollingInterval,
                    selectedSimulatorId = "",
                    canNavigateBack = false,
                    onBack = {},
                    feedbackTelemetryLogId = null,
                    feedbackAttachRequestId = 0L,
                )
            }
        }

        rule.onNodeWithText("100ms（標準）").assertIsDisplayed()
    }

    @Test
    fun `ウェイクワードホットキーを選択すると説明を表示する`() {
        rule.setContent {
            MaterialTheme {
                DefaultOtherDetailContent(
                    itemType = OtherListItemType.WakeWordHotkey,
                    selectedSimulatorId = "",
                    canNavigateBack = false,
                    onBack = {},
                    feedbackTelemetryLogId = null,
                    feedbackAttachRequestId = 0L,
                )
            }
        }

        rule.onNodeWithText("ウェイクワードホットキー").assertIsDisplayed()
        rule.onNodeWithText("ホットキーを押すことで、ウェイクワードを話したときと同じようにコマンドの受付を始める機能の設定です。").assertIsDisplayed()
    }

    @Test
    fun `ログを表示でフィードバック送信を選ぶとonFeedbackSelectedにログIDを渡す`() {
        fakeTelemetryLogRepository.emit(
            listOf(
                TelemetryLog(
                    id = 7L,
                    createdAt = 100L,
                    simulator = Simulator.LmuWindows,
                    readoutItemKey =
                        object : ReadoutItemKey {
                            override val value = "lmu_windows_auto_sector_yellow_flag"
                        },
                    narratedText = "イエローフラッグ",
                    narrationOutcome = NarrationOutcome.INTERRUPTED,
                    narrationSource = NarrationSource.AUTO,
                    telemetryJson = "{}",
                ),
            ),
        )
        var selectedLogId: Long? = null
        rule.setContent {
            MaterialTheme {
                DefaultOtherDetailContent(
                    itemType = OtherListItemType.ShowLogs,
                    selectedSimulatorId = "",
                    canNavigateBack = false,
                    onBack = {},
                    feedbackTelemetryLogId = null,
                    feedbackAttachRequestId = 0L,
                    onFeedbackSelected = { selectedLogId = it },
                )
            }
        }

        rule.onNodeWithContentDescription("その他の操作").performClick()
        rule.onNodeWithText("フィードバック送信").performClick()

        assertEquals(7L, selectedLogId)
    }
}

private class FakeCutQuietSoundRepository : MicrophoneCutQuietSoundPreferencesRepository {
    override fun observeMicrophoneCutQuietSoundLevel() = flowOf(6)

    override suspend fun saveMicrophoneCutQuietSoundLevel(level: Int) = Unit

    override fun observeMicrophoneCutQuietSoundInCommand() = flowOf(false)

    override suspend fun saveMicrophoneCutQuietSoundInCommand(enabled: Boolean) = Unit
}
