package kurou.kodriver.core.lmuwindowsdata.preferences

import androidx.datastore.core.DataStore
import kotlinx.coroutines.flow.Flow
import kurou.kodriver.core.datastore.observeProperty
import kurou.kodriver.core.datastore.saveProperty
import kurou.kodriver.domain.lmuwindows.repository.LmuWindowsVehicleApproachThresholdsPreferencesRepository

internal class LmuWindowsVehicleApproachThresholdsPreferencesRepositoryImpl(
    private val dataStore: DataStore<LmuWindowsVehicleApproachThresholdsPreferences>,
) : LmuWindowsVehicleApproachThresholdsPreferencesRepository {
    override suspend fun resetToDefault() {
        dataStore.updateData { LmuWindowsVehicleApproachThresholdsPreferences() }
    }

    override fun observeLongitudinalThresholdMeters(): Flow<Double> =
        dataStore.observeProperty { it.longitudinalThresholdMeters }

    override fun observeLateralThresholdMeters(): Flow<Double> = dataStore.observeProperty { it.lateralThresholdMeters }

    override fun observeSustainedApproachDurationSeconds(): Flow<Int> =
        dataStore.observeProperty { it.sustainedApproachDurationSeconds }

    override suspend fun saveLongitudinalThresholdMeters(meters: Double) {
        dataStore.saveProperty(meters) { prefs, value -> prefs.copy(longitudinalThresholdMeters = value) }
    }

    override suspend fun saveLateralThresholdMeters(meters: Double) {
        dataStore.saveProperty(meters) { prefs, value -> prefs.copy(lateralThresholdMeters = value) }
    }

    override suspend fun saveSustainedApproachDurationSeconds(seconds: Int) {
        dataStore.saveProperty(seconds) { prefs, value -> prefs.copy(sustainedApproachDurationSeconds = value) }
    }
}
