package kurou.kodriver.domain.iracingwindows.repository

import kotlinx.coroutines.flow.Flow
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsVehicleApproachReadoutTextKey

/** iRacing の車両接近の自由文言を永続化する。空白文言では読み上げない。 */
public interface IracingWindowsVehicleApproachReadoutTextPreferencesRepository {
    public suspend fun resetToDefault()

    public fun observeText(key: IracingWindowsVehicleApproachReadoutTextKey): Flow<String>

    public suspend fun saveText(
        key: IracingWindowsVehicleApproachReadoutTextKey,
        text: String,
    )
}
