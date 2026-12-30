package kurou.kodriver.core.iracingwindowsdata

import kurou.kodriver.domain.autoreadout.repository.AutoReadoutSettingsResetter
import kurou.kodriver.domain.iracingwindows.repository.IracingWindowsEngineWarningPreferencesRepository
import kurou.kodriver.domain.iracingwindows.repository.IracingWindowsFfbClippingPreferencesRepository
import kurou.kodriver.domain.iracingwindows.repository.IracingWindowsFlagPreferencesRepository
import kurou.kodriver.domain.iracingwindows.repository.IracingWindowsFlagReadoutTextPreferencesRepository
import kurou.kodriver.domain.iracingwindows.repository.IracingWindowsIncidentPointPreferencesRepository
import kurou.kodriver.domain.iracingwindows.repository.IracingWindowsMyBestLapPreferencesRepository
import kurou.kodriver.domain.iracingwindows.repository.IracingWindowsPitLimiterPreferencesRepository
import kurou.kodriver.domain.iracingwindows.repository.IracingWindowsRemainingFuelLapsPreferencesRepository
import kurou.kodriver.domain.iracingwindows.repository.IracingWindowsRemainingFuelPreferencesRepository
import kurou.kodriver.domain.iracingwindows.repository.IracingWindowsVehicleApproachPreferencesRepository
import kurou.kodriver.domain.iracingwindows.repository.IracingWindowsVehicleApproachReadoutTextPreferencesRepository

// 自動読み上げ設定の各 DataStore を明示的に列挙する。
@Suppress("LongParameterList")
internal class IracingWindowsAutoReadoutSettingsResetter(
    private val flagPreferencesRepository: IracingWindowsFlagPreferencesRepository,
    private val flagReadoutTextPreferencesRepository: IracingWindowsFlagReadoutTextPreferencesRepository,
    private val vehicleApproachPreferencesRepository: IracingWindowsVehicleApproachPreferencesRepository,
    private val vehicleApproachReadoutTextPreferencesRepository:
        IracingWindowsVehicleApproachReadoutTextPreferencesRepository,
    private val myBestLapPreferencesRepository: IracingWindowsMyBestLapPreferencesRepository,
    private val remainingFuelPreferencesRepository: IracingWindowsRemainingFuelPreferencesRepository,
    private val engineWarningPreferencesRepository: IracingWindowsEngineWarningPreferencesRepository,
    private val incidentPointPreferencesRepository: IracingWindowsIncidentPointPreferencesRepository,
    private val remainingFuelLapsPreferencesRepository: IracingWindowsRemainingFuelLapsPreferencesRepository,
    private val ffbClippingPreferencesRepository: IracingWindowsFfbClippingPreferencesRepository,
    private val pitLimiterPreferencesRepository: IracingWindowsPitLimiterPreferencesRepository,
) : AutoReadoutSettingsResetter {
    override suspend fun resetToDefault() {
        flagPreferencesRepository.resetToDefault()
        flagReadoutTextPreferencesRepository.resetToDefault()
        vehicleApproachPreferencesRepository.resetToDefault()
        vehicleApproachReadoutTextPreferencesRepository.resetToDefault()
        myBestLapPreferencesRepository.resetToDefault()
        remainingFuelPreferencesRepository.resetToDefault()
        engineWarningPreferencesRepository.resetToDefault()
        incidentPointPreferencesRepository.resetToDefault()
        remainingFuelLapsPreferencesRepository.resetToDefault()
        ffbClippingPreferencesRepository.resetToDefault()
        pitLimiterPreferencesRepository.resetToDefault()
    }
}
