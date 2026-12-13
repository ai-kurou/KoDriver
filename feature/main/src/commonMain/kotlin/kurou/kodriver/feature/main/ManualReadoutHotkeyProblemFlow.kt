package kurou.kodriver.feature.main

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kurou.kodriver.domain.model.HotkeyRegistrationState
import kurou.kodriver.domain.model.ManualReadoutSet

/**
 * 選択中のシミュレーターの手動読み上げセットに、ホットキー登録の問題（競合・失敗）があるかを観測する冷たい Flow を作る。
 * 手動タブの一覧と同じく選択中のシミュレーターだけを対象にし、バッジがあるのに一覧で問題のセットが見つからない状態を避ける。
 * 手動読み上げ非対応（[simulatorIds] にない）シミュレーターでは問題なしとする。ホットキーを割り当てたセットだけ登録状態を購読する。
 */
@OptIn(ExperimentalCoroutinesApi::class)
internal class ManualReadoutHotkeyProblemFlow(
    private val simulatorIds: List<String>,
    private val sets: (simulatorId: String) -> Flow<List<ManualReadoutSet>>,
    private val registrationState: (simulatorId: String, setId: String) -> Flow<HotkeyRegistrationState>,
) {
    fun hasProblem(selectedSimulatorId: Flow<String>): Flow<Boolean> =
        selectedSimulatorId
            .distinctUntilChanged()
            .flatMapLatest { simulatorId ->
                if (simulatorId in simulatorIds) hasProblemOf(simulatorId) else flowOf(false)
            }.distinctUntilChanged()

    private fun hasProblemOf(simulatorId: String): Flow<Boolean> =
        sets(simulatorId)
            .map { list -> list.filter { it.hotkeyVirtualKeyCode != null }.map { it.id } }
            .distinctUntilChanged()
            .flatMapLatest { ids ->
                if (ids.isEmpty()) {
                    flowOf(false)
                } else {
                    combine(ids.map { id -> registrationState(simulatorId, id).map { it.isProblem } }) {
                        it.any { problem -> problem }
                    }
                }
            }
}
