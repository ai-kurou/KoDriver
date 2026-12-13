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

/** 手動読み上げセット一覧と画面内状態を合成する冷たい Flow。 */
@OptIn(ExperimentalCoroutinesApi::class)
internal class ManualReadoutListFlow(
    sets: Flow<List<ManualReadoutSet>>,
    selectedSetId: Flow<String?>,
    playButtonLayoutEnabled: Flow<Boolean>,
    startSoundEnabled: Flow<Boolean>,
    simulatorId: String,
    hotkeyRegistrationState: (setId: String) -> Flow<HotkeyRegistrationState> = ::unsupportedHotkeyRegistrationState,
) {
    private val canReadSets = simulatorId.canReadManualReadoutSets()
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
                            hotkeyRegistrationState(id).map { state -> id.takeIf { state.isRegistrationProblem() } }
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

internal fun String.canReadManualReadoutSets(): Boolean = ReadoutItemKeyRegistry.manualReadoutSpecOf(this) != null

@Suppress("UnusedParameter")
private fun unsupportedHotkeyRegistrationState(setId: String): Flow<HotkeyRegistrationState> =
    flowOf(HotkeyRegistrationState.Unsupported)

private fun HotkeyRegistrationState.isRegistrationProblem(): Boolean =
    this is HotkeyRegistrationState.Conflict || this is HotkeyRegistrationState.Failed
