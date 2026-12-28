package kurou.kodriver.core.iracingwindowsdata.preferences

import androidx.datastore.core.Serializer

internal val IracingWindowsRemainingFuelLapsPreferencesSerializer:
    Serializer<IracingWindowsRemainingFuelLapsPreferences> =
    protoBufPreferencesSerializer(
        defaultValue = IracingWindowsRemainingFuelLapsPreferences(),
        kSerializer = IracingWindowsRemainingFuelLapsPreferences.serializer(),
    )
