package kurou.kodriver.domain.acrwindows.repository

import kotlinx.coroutines.flow.Flow
import kurou.kodriver.domain.model.PressureKpa
import kurou.kodriver.domain.model.ReadoutItemKey

/** ACR のタイヤ空気圧警告の閾値と有効状態を永続化する。 */
public interface AcrWindowsTyrePressurePreferencesRepository {
    public suspend fun resetToDefault()

    public fun observeLowThresholdKpa(): Flow<PressureKpa>

    public suspend fun saveLowThresholdKpa(pressure: PressureKpa)

    public fun observeHighThresholdKpa(): Flow<PressureKpa>

    public suspend fun saveHighThresholdKpa(pressure: PressureKpa)

    public fun observeEnabledStates(): Flow<Map<ReadoutItemKey, Boolean>>

    public suspend fun saveEnabledState(
        key: ReadoutItemKey,
        enabled: Boolean,
    )
}
