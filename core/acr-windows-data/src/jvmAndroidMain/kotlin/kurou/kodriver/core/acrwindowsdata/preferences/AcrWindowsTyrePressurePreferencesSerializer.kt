package kurou.kodriver.core.acrwindowsdata.preferences

import androidx.datastore.core.Serializer

internal val AcrWindowsTyrePressurePreferencesSerializer: Serializer<AcrWindowsTyrePressurePreferences> =
    protoBufPreferencesSerializer(
        defaultValue = AcrWindowsTyrePressurePreferences(),
        kSerializer = AcrWindowsTyrePressurePreferences.serializer(),
    )
