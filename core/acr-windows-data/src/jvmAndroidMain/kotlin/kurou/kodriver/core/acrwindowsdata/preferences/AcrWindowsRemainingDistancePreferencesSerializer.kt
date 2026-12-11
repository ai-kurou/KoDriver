package kurou.kodriver.core.acrwindowsdata.preferences

import androidx.datastore.core.Serializer

internal val AcrWindowsRemainingDistancePreferencesSerializer: Serializer<AcrWindowsRemainingDistancePreferences> =
    protoBufPreferencesSerializer(
        defaultValue = AcrWindowsRemainingDistancePreferences(),
        kSerializer = AcrWindowsRemainingDistancePreferences.serializer(),
    )
