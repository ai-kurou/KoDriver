package kurou.kodriver.core.iracingwindowsdata.preferences

import androidx.datastore.core.DataStore
import kotlinx.coroutines.flow.Flow
import kurou.kodriver.core.datastore.observeProperty
import kurou.kodriver.core.datastore.saveProperty
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsVehicleApproachReadoutTextKey
import kurou.kodriver.domain.iracingwindows.repository.IracingWindowsVehicleApproachReadoutTextPreferencesRepository

internal class IracingWindowsVehicleApproachReadoutTextPreferencesRepositoryImpl(
    private val dataStore: DataStore<IracingWindowsVehicleApproachReadoutTextPreferences>,
) : IracingWindowsVehicleApproachReadoutTextPreferencesRepository {
    override suspend fun resetToDefault() {
        dataStore.updateData { IracingWindowsVehicleApproachReadoutTextPreferences() }
    }

    override fun observeText(key: IracingWindowsVehicleApproachReadoutTextKey): Flow<String> =
        dataStore.observeProperty { prefs ->
            when (key) {
                IracingWindowsVehicleApproachReadoutTextKey.LEFT -> prefs.leftText
                IracingWindowsVehicleApproachReadoutTextKey.RIGHT -> prefs.rightText
                IracingWindowsVehicleApproachReadoutTextKey.LEFT_RIGHT -> prefs.leftRightText
                IracingWindowsVehicleApproachReadoutTextKey.SUSTAINED_LEFT -> prefs.sustainedLeftText
                IracingWindowsVehicleApproachReadoutTextKey.SUSTAINED_RIGHT -> prefs.sustainedRightText
            }
        }

    override suspend fun saveText(
        key: IracingWindowsVehicleApproachReadoutTextKey,
        text: String,
    ) {
        dataStore.saveProperty(text) { prefs, value ->
            when (key) {
                IracingWindowsVehicleApproachReadoutTextKey.LEFT -> prefs.copy(leftText = value)
                IracingWindowsVehicleApproachReadoutTextKey.RIGHT -> prefs.copy(rightText = value)
                IracingWindowsVehicleApproachReadoutTextKey.LEFT_RIGHT -> prefs.copy(leftRightText = value)
                IracingWindowsVehicleApproachReadoutTextKey.SUSTAINED_LEFT -> prefs.copy(sustainedLeftText = value)
                IracingWindowsVehicleApproachReadoutTextKey.SUSTAINED_RIGHT -> prefs.copy(sustainedRightText = value)
            }
        }
    }
}
