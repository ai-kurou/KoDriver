package kurou.kodriver.core.acrwindowsdata.preferences

import androidx.datastore.core.Serializer

internal val AcrWindowsBrakeTemperaturePreferencesSerializer: Serializer<AcrWindowsBrakeTemperaturePreferences> =
    protoBufPreferencesSerializer(
        defaultValue = AcrWindowsBrakeTemperaturePreferences(),
        kSerializer = AcrWindowsBrakeTemperaturePreferences.serializer(),
    )
