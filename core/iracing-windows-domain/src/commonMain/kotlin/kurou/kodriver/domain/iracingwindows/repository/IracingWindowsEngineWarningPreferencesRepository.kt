package kurou.kodriver.domain.iracingwindows.repository

import kotlinx.coroutines.flow.Flow
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsEngineWarningType
import kurou.kodriver.domain.model.ReadoutItemKey

/** iRacing のエンジン警告の種類ごとの有効状態と自由文言を永続化する。空白文言では読み上げない。 */
public interface IracingWindowsEngineWarningPreferencesRepository {
    public suspend fun resetToDefault()

    public fun observeEnabledStates(): Flow<Map<ReadoutItemKey, Boolean>>

    public suspend fun saveEnabledState(
        key: ReadoutItemKey,
        enabled: Boolean,
    )

    public fun observeReadoutText(type: IracingWindowsEngineWarningType): Flow<String>

    public suspend fun saveReadoutText(
        type: IracingWindowsEngineWarningType,
        text: String,
    )
}
