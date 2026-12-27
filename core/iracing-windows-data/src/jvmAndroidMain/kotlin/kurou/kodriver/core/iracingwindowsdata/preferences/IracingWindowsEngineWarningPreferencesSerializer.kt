package kurou.kodriver.core.iracingwindowsdata.preferences

import androidx.datastore.core.Serializer

internal val IracingWindowsEngineWarningPreferencesSerializer: Serializer<IracingWindowsEngineWarningPreferences> =
    protoBufPreferencesSerializer(
        defaultValue = IracingWindowsEngineWarningPreferences(),
        kSerializer = IracingWindowsEngineWarningPreferences.serializer(),
    )
