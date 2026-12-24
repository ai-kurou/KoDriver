package kurou.kodriver.core.iracingwindowsdata.preferences

import androidx.datastore.core.Serializer

internal val IracingWindowsVehicleApproachReadoutTextPreferencesSerializer:
    Serializer<IracingWindowsVehicleApproachReadoutTextPreferences> =
    protoBufPreferencesSerializer(
        defaultValue = IracingWindowsVehicleApproachReadoutTextPreferences(),
        kSerializer = IracingWindowsVehicleApproachReadoutTextPreferences.serializer(),
    )
