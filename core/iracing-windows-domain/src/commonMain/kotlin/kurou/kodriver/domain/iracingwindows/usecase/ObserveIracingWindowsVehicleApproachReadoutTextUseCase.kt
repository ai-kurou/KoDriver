package kurou.kodriver.domain.iracingwindows.usecase

import kotlinx.coroutines.flow.Flow
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsVehicleApproachReadoutTextKey
import kurou.kodriver.domain.iracingwindows.repository.IracingWindowsVehicleApproachReadoutTextPreferencesRepository

/** 車両接近のカスタム読み上げ文言を [IracingWindowsVehicleApproachReadoutTextKey] を指定して取得する。 */
public class ObserveIracingWindowsVehicleApproachReadoutTextUseCase(
    private val repository: IracingWindowsVehicleApproachReadoutTextPreferencesRepository,
) {
    public operator fun invoke(key: IracingWindowsVehicleApproachReadoutTextKey): Flow<String> =
        repository.observeText(key)
}
