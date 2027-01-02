package kurou.kodriver.feature.main

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kurou.kodriver.domain.launchCapturingErrors
import kurou.kodriver.domain.model.Simulator
import kurou.kodriver.domain.onEachCapturingErrors
import kurou.kodriver.domain.serverconnection.usecase.CheckAccessLocalNetworkPermissionGrantedUseCase
import kurou.kodriver.domain.speechrecognition.usecase.ObserveWakeWordHotkeyRegistrationStateUseCase
import kurou.kodriver.domain.usecase.CheckAppUpdateAvailableUseCase
import kurou.kodriver.domain.usecase.ObserveAutoSwitchSimulatorEnabledUseCase
import kurou.kodriver.domain.usecase.ObserveDynamicColorEnabledUseCase
import kurou.kodriver.domain.usecase.ObserveEffectiveKeepScreenOnUseCase
import kurou.kodriver.domain.usecase.ObserveHapticFeedbackEnabledUseCase
import kurou.kodriver.domain.usecase.ObserveLaunchedSimulatorUseCase
import kurou.kodriver.domain.usecase.ObserveSelectedSimulatorUseCase
import kurou.kodriver.domain.usecase.SaveSelectedSimulatorUseCase

internal data class AppScreenSettingsUseCases(
    val observeEffectiveKeepScreenOn: ObserveEffectiveKeepScreenOnUseCase,
    val observeDynamicColorEnabled: ObserveDynamicColorEnabledUseCase,
    val observeHapticFeedbackEnabled: ObserveHapticFeedbackEnabledUseCase,
    val observeSelectedSimulator: ObserveSelectedSimulatorUseCase,
    val saveSelectedSimulator: SaveSelectedSimulatorUseCase,
    val observeLaunchedSimulator: ObserveLaunchedSimulatorUseCase,
    val observeAutoSwitchSimulatorEnabled: ObserveAutoSwitchSimulatorEnabledUseCase,
)

/**
 * AppScreen 画面の状態管理とユーザー操作を扱う ViewModel。
 */
public class AppScreenViewModel internal constructor(
    private val checkAppUpdateAvailable: CheckAppUpdateAvailableUseCase,
    private val currentVersion: String,
    private val settingsUseCases: AppScreenSettingsUseCases,
    private val checkAccessLocalNetworkPermissionGranted: CheckAccessLocalNetworkPermissionGrantedUseCase,
    manualReadoutHotkeyProblemFlow: ManualReadoutHotkeyProblemFlow,
    observeWakeWordHotkeyRegistrationState: ObserveWakeWordHotkeyRegistrationStateUseCase,
) : ViewModel() {
    private var updateCheckStarted = false
    private val _hasAppUpdate = MutableStateFlow(false)
    private val _accessLocalNetworkPermissionGranted = MutableStateFlow(checkAccessLocalNetworkPermissionGranted())
    private val selectedSimulator = settingsUseCases.observeSelectedSimulator()
    public val uiState: StateFlow<AppScreenUiState> =
        AppScreenFlow(
            hasAppUpdate = _hasAppUpdate,
            accessLocalNetworkPermissionGranted = _accessLocalNetworkPermissionGranted,
            keepScreenOn = settingsUseCases.observeEffectiveKeepScreenOn(),
            dynamicColorEnabled = settingsUseCases.observeDynamicColorEnabled(),
            hapticFeedbackEnabled = settingsUseCases.observeHapticFeedbackEnabled(),
            selectedSimulator = selectedSimulator,
            manualReadoutHotkeyProblem = manualReadoutHotkeyProblemFlow.hasProblem(selectedSimulator.map { it.id }),
            wakeWordHotkeyProblem =
                observeWakeWordHotkeyRegistrationState()
                    .map {
                        it.isProblem
                    }.distinctUntilChanged(),
        ).uiState.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), AppScreenUiState())

    private val _autoSwitchedSimulatorId = Channel<String>(Channel.BUFFERED)

    /**
     * プロセス起動の検出により、選択中のシミュレーターが自動で切り替わったときに、切り替え先の [Simulator.id] を一度だけ流す。
     * 手動の切り替えや、すでに選択中のシミュレーターの起動では流さない。
     */
    public val autoSwitchedSimulatorId: Flow<String> = _autoSwitchedSimulatorId.receiveAsFlow()

    init {
        // シミュレーターのプロセスが起動したら、そのシミュレーターへ自動で切り替える（Windows デスクトップ版のみ起動を検出する）。
        // 設定が無効な間は起動検知を購読しない。
        @OptIn(ExperimentalCoroutinesApi::class)
        settingsUseCases
            .observeAutoSwitchSimulatorEnabled()
            .distinctUntilChanged()
            .flatMapLatest { enabled ->
                if (enabled) settingsUseCases.observeLaunchedSimulator() else emptyFlow()
            }.onEachCapturingErrors { simulator ->
                // 前の起動の処理中に届いた分は、設定を OFF にしても残るため、切り替える直前にも確認する。
                if (settingsUseCases.observeAutoSwitchSimulatorEnabled().first()) {
                    val changed = settingsUseCases.observeSelectedSimulator().first() != simulator
                    settingsUseCases.saveSelectedSimulator(simulator)
                    if (changed) _autoSwitchedSimulatorId.send(simulator.id)
                }
            }.launchIn(viewModelScope)
    }

    public fun checkUpdate() {
        if (currentVersion.isBlank() || updateCheckStarted) return
        updateCheckStarted = true
        viewModelScope.launchCapturingErrors {
            val hasUpdate = checkAppUpdateAvailable(currentVersion)
            _hasAppUpdate.update { hasUpdate }
        }
    }

    public fun checkAccessLocalNetworkPermission() {
        _accessLocalNetworkPermissionGranted.update { checkAccessLocalNetworkPermissionGranted() }
    }

    /**
     * app:shared など `:core:domain` に依存しないモジュールから呼び出せるよう、
     * [Simulator] 型ではなく [Simulator.id] の文字列を受け取る。不明な ID は無視する。
     */
    public fun selectSimulator(simulatorId: String) {
        val simulator = Simulator.fromId(simulatorId) ?: return
        viewModelScope.launchCapturingErrors {
            settingsUseCases.saveSelectedSimulator(simulator)
        }
    }
}
