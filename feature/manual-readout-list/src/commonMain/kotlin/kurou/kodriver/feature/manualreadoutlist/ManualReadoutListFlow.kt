package kurou.kodriver.feature.manualreadoutlist

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kurou.kodriver.domain.model.HotkeyRegistrationState
import kurou.kodriver.domain.model.ManualReadoutSet
import kurou.kodriver.domain.model.ReadoutItemKeyRegistry
import kurou.kodriver.domain.model.Simulator

/** 手動読み上げセット一覧と画面内状態を合成する冷たい Flow。 */
@OptIn(ExperimentalCoroutinesApi::class)
internal class ManualReadoutListFlow(
    sets: Flow<List<ManualReadoutSet>>,
    selectedSetId: Flow<String?>,
    playButtonLayoutEnabled: Flow<Boolean>,
    startSoundEnabled: Flow<Boolean>,
    simulator: Simulator,
    hotkeyRegistrationState: (setId: String) -> Flow<HotkeyRegistrationState>,
) {
    private val canReadSets = simulator.canReadManualReadoutSets()
    val initialUiState = ManualReadoutListUiState(canReadSets = canReadSets)

    // 競合・失敗は OS 側の理由で起動後に分かるため、ホットキーを割り当てたセットだけ登録状態を購読する。
    private val hotkeyProblemSetIds: Flow<Set<String>> =
        sets
            .map { list -> list.filter { it.hotkeyVirtualKeyCode != null }.map { it.id } }
            .distinctUntilChanged()
            .flatMapLatest { ids ->
                if (ids.isEmpty()) {
                    flowOf(emptySet())
                } else {
                    combine(
                        ids.map { id ->
                            hotkeyRegistrationState(id).map { state -> id.takeIf { state.isProblem } }
                        },
                    ) { problems -> problems.filterNotNull().toSet() }
                }
            }

    val uiState: Flow<ManualReadoutListUiState> =
        combine(
            sets,
            selectedSetId,
            playButtonLayoutEnabled,
            startSoundEnabled,
            hotkeyProblemSetIds,
        ) { sets, selectedId, enabled, soundEnabled, problemIds ->
            ManualReadoutListUiState(
                sets = sets,
                canReadSets = canReadSets,
                selectedSetId = selectedId?.takeIf { id -> sets.any { it.id == id } },
                playButtonLayoutEnabled = enabled,
                startSoundEnabled = soundEnabled,
                hotkeyProblemSetIds = problemIds,
            )
        }
}

internal fun Simulator.canReadManualReadoutSets(): Boolean = ReadoutItemKeyRegistry.manualReadoutSpecOf(id) != null
