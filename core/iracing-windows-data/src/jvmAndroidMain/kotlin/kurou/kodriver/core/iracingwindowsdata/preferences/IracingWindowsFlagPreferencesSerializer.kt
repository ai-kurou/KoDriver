package kurou.kodriver.core.iracingwindowsdata.preferences

import androidx.datastore.core.Serializer

internal val IracingWindowsFlagPreferencesSerializer: Serializer<IracingWindowsFlagPreferences> =
    protoBufPreferencesSerializer(
        defaultValue = IracingWindowsFlagPreferences(),
        kSerializer = IracingWindowsFlagPreferences.serializer(),
    )
