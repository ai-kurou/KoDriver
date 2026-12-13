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
 * 手動読み上げのホットキー登録に問題（競合・失敗）があるセットが、いずれかのシミュレーターにあるかを観測する冷たい Flow。
 * 手動タブ以外を開いていても気づけるよう、選択中以外のシミュレーターも集計する。
 * ホットキーを割り当てたセットだけ登録状態を購読する。
 */
@OptIn(ExperimentalCoroutinesApi::class)
internal class ManualReadoutHotkeyProblemFlow(
    simulatorIds: List<String>,
    sets: (simulatorId: String) -> Flow<List<ManualReadoutSet>>,
    registrationState: (simulatorId: String, setId: String) -> Flow<HotkeyRegistrationState>,
) {
    val hasProblem: Flow<Boolean> =
        if (simulatorIds.isEmpty()) {
            flowOf(false)
        } else {
            combine(
                simulatorIds.map { simulatorId ->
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
                },
            ) { problems -> problems.any { it } }
        }.distinctUntilChanged()
}
