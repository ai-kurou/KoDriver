package kurou.kodriver.feature.iracingwindowsnarrator

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.flatMapLatest
import kurou.kodriver.domain.model.ReadoutItemKey
import kurou.kodriver.domain.model.Simulator

/** iRacing の購読切り替えと設定の合成を担う cold Flow。共有・初期値・イベント処理は ViewModel が管理する。 */
@OptIn(ExperimentalCoroutinesApi::class)
internal class IracingWindowsNarratorFlow(
    private val selectedSimulator: Flow<Simulator>,
) {
    fun listEnabledStates(
        observeEnabledStates: (String) -> Flow<Map<ReadoutItemKey, Boolean>>,
    ): Flow<Map<ReadoutItemKey, Boolean>> =
        selectedSimulator.flatMapLatest { simulator -> observeEnabledStates(simulator.id) }

    fun autoReadoutOrder(observeOrder: (Simulator) -> Flow<List<ReadoutItemKey>>): Flow<List<ReadoutItemKey>> =
        selectedSimulator.flatMapLatest { simulator -> observeOrder(simulator) }

    // 一覧と詳細のスイッチを統合する。同じキーは詳細の設定を優先する。
    fun mergedEnabledStates(
        listEnabledStates: Flow<Map<ReadoutItemKey, Boolean>>,
        flagEnabledStates: Flow<Map<ReadoutItemKey, Boolean>>,
        vehicleApproachEnabledStates: Flow<Map<ReadoutItemKey, Boolean>>,
        engineWarningEnabledStates: Flow<Map<ReadoutItemKey, Boolean>>,
    ): Flow<Map<ReadoutItemKey, Boolean>> =
        combine(
            listEnabledStates,
            flagEnabledStates,
            vehicleApproachEnabledStates,
            engineWarningEnabledStates,
        ) { list, flag, vehicleApproach, engineWarning ->
            list + flag + vehicleApproach + engineWarning
        }

    /** iRacing 非選択時は値を補完せず、購読中のテレメトリをキャンセルする。 */
    fun <T> telemetry(observeTelemetry: () -> Flow<T>): Flow<T> =
        selectedSimulator.flatMapLatest { simulator ->
            if (simulator != Simulator.IracingWindows) emptyFlow() else observeTelemetry()
        }
}
