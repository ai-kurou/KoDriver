package kurou.kodriver.core.iracingwindowsdata.preferences

import androidx.datastore.core.Serializer

internal val IracingWindowsFlagReadoutTextPreferencesSerializer: Serializer<IracingWindowsFlagReadoutTextPreferences> =
    protoBufPreferencesSerializer(
        defaultValue = IracingWindowsFlagReadoutTextPreferences(),
        kSerializer = IracingWindowsFlagReadoutTextPreferences.serializer(),
    )
