package kurou.kodriver.core.iracingwindowsdata.preferences

import androidx.datastore.core.DataStore
import kotlinx.coroutines.flow.Flow
import kurou.kodriver.core.datastore.observeProperty
import kurou.kodriver.core.datastore.saveProperty
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsFlagReadoutTextKey
import kurou.kodriver.domain.iracingwindows.repository.IracingWindowsFlagReadoutTextPreferencesRepository

internal class IracingWindowsFlagReadoutTextPreferencesRepositoryImpl(
    private val dataStore: DataStore<IracingWindowsFlagReadoutTextPreferences>,
) : IracingWindowsFlagReadoutTextPreferencesRepository {
    override suspend fun resetToDefault() {
        dataStore.updateData { IracingWindowsFlagReadoutTextPreferences() }
    }

    override fun observeText(key: IracingWindowsFlagReadoutTextKey): Flow<String> =
        dataStore.observeProperty { prefs ->
            when (key) {
                IracingWindowsFlagReadoutTextKey.CHECKERED -> prefs.checkeredFlagText
                IracingWindowsFlagReadoutTextKey.WHITE -> prefs.whiteFlagText
                IracingWindowsFlagReadoutTextKey.GREEN -> prefs.greenFlagText
                IracingWindowsFlagReadoutTextKey.YELLOW -> prefs.yellowFlagText
                IracingWindowsFlagReadoutTextKey.RED -> prefs.redFlagText
                IracingWindowsFlagReadoutTextKey.BLUE -> prefs.blueFlagText
                IracingWindowsFlagReadoutTextKey.DEBRIS -> prefs.debrisFlagText
                IracingWindowsFlagReadoutTextKey.CAUTION -> prefs.cautionFlagText
                IracingWindowsFlagReadoutTextKey.BLACK -> prefs.blackFlagText
                IracingWindowsFlagReadoutTextKey.DISQUALIFY -> prefs.disqualifyFlagText
                IracingWindowsFlagReadoutTextKey.REPAIR -> prefs.repairFlagText
            }
        }

    override suspend fun saveText(
        key: IracingWindowsFlagReadoutTextKey,
        text: String,
    ) {
        dataStore.saveProperty(text) { prefs, value ->
            when (key) {
                IracingWindowsFlagReadoutTextKey.CHECKERED -> prefs.copy(checkeredFlagText = value)
                IracingWindowsFlagReadoutTextKey.WHITE -> prefs.copy(whiteFlagText = value)
                IracingWindowsFlagReadoutTextKey.GREEN -> prefs.copy(greenFlagText = value)
                IracingWindowsFlagReadoutTextKey.YELLOW -> prefs.copy(yellowFlagText = value)
                IracingWindowsFlagReadoutTextKey.RED -> prefs.copy(redFlagText = value)
                IracingWindowsFlagReadoutTextKey.BLUE -> prefs.copy(blueFlagText = value)
                IracingWindowsFlagReadoutTextKey.DEBRIS -> prefs.copy(debrisFlagText = value)
                IracingWindowsFlagReadoutTextKey.CAUTION -> prefs.copy(cautionFlagText = value)
                IracingWindowsFlagReadoutTextKey.BLACK -> prefs.copy(blackFlagText = value)
                IracingWindowsFlagReadoutTextKey.DISQUALIFY -> prefs.copy(disqualifyFlagText = value)
                IracingWindowsFlagReadoutTextKey.REPAIR -> prefs.copy(repairFlagText = value)
            }
        }
    }
}
