package kurou.kodriver.core.acrwindowsdata

import kurou.kodriver.domain.acrwindows.repository.AcrWindowsBrakeTemperaturePreferencesRepository
import kurou.kodriver.domain.acrwindows.repository.AcrWindowsRemainingDistancePreferencesRepository
import kurou.kodriver.domain.acrwindows.repository.AcrWindowsTyrePressurePreferencesRepository
import kurou.kodriver.domain.autoreadout.repository.AutoReadoutSettingsResetter

// 自動読み上げ設定の各 DataStore を明示的に列挙する。
internal class AcrWindowsAutoReadoutSettingsResetter(
    private val brakeTemperaturePreferencesRepository: AcrWindowsBrakeTemperaturePreferencesRepository,
    private val tyrePressurePreferencesRepository: AcrWindowsTyrePressurePreferencesRepository,
    private val remainingDistancePreferencesRepository: AcrWindowsRemainingDistancePreferencesRepository,
) : AutoReadoutSettingsResetter {
    override suspend fun resetToDefault() {
        brakeTemperaturePreferencesRepository.resetToDefault()
        tyrePressurePreferencesRepository.resetToDefault()
        remainingDistancePreferencesRepository.resetToDefault()
    }
}
