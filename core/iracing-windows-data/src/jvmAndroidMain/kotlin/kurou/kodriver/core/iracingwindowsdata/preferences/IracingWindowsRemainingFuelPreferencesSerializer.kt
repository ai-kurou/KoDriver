package kurou.kodriver.core.iracingwindowsdata.preferences

import androidx.datastore.core.Serializer

internal val IracingWindowsRemainingFuelPreferencesSerializer: Serializer<IracingWindowsRemainingFuelPreferences> =
    protoBufPreferencesSerializer(
        defaultValue = IracingWindowsRemainingFuelPreferences(),
        kSerializer = IracingWindowsRemainingFuelPreferences.serializer(),
    )
