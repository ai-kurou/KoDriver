package kurou.kodriver.core.iracingwindowsdata.preferences

import androidx.datastore.core.Serializer

internal val IracingWindowsVehicleApproachPreferencesSerializer: Serializer<IracingWindowsVehicleApproachPreferences> =
    protoBufPreferencesSerializer(
        defaultValue = IracingWindowsVehicleApproachPreferences(),
        kSerializer = IracingWindowsVehicleApproachPreferences.serializer(),
    )
