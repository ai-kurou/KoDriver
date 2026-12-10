package kurou.kodriver.data.preferences

import androidx.datastore.core.Serializer

internal val AutoSwitchSimulatorEnabledPreferencesSerializer: Serializer<AutoSwitchSimulatorEnabledPreferences> =
    protoBufPreferencesSerializer(
        defaultValue = AutoSwitchSimulatorEnabledPreferences(),
        kSerializer = AutoSwitchSimulatorEnabledPreferences.serializer(),
    )
