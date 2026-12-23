package kurou.kodriver.core.iracingwindowsdata

import kurou.kodriver.domain.autoreadout.repository.AutoReadoutSettingsResetter
import kurou.kodriver.domain.iracingwindows.repository.IracingWindowsFlagPreferencesRepository
import kurou.kodriver.domain.iracingwindows.repository.IracingWindowsFlagReadoutTextPreferencesRepository

// 自動読み上げ設定の各 DataStore を明示的に列挙する。
internal class IracingWindowsAutoReadoutSettingsResetter(
    private val flagPreferencesRepository: IracingWindowsFlagPreferencesRepository,
    private val flagReadoutTextPreferencesRepository: IracingWindowsFlagReadoutTextPreferencesRepository,
) : AutoReadoutSettingsResetter {
    override suspend fun resetToDefault() {
        flagPreferencesRepository.resetToDefault()
        flagReadoutTextPreferencesRepository.resetToDefault()
    }
}
