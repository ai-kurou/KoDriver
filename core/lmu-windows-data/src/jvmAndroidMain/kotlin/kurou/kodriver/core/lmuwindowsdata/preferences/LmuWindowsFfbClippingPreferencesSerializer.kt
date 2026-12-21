package kurou.kodriver.core.lmuwindowsdata.preferences

import androidx.datastore.core.Serializer

internal val LmuWindowsFfbClippingPreferencesSerializer: Serializer<LmuWindowsFfbClippingPreferences> =
    protoBufPreferencesSerializer(
        defaultValue = LmuWindowsFfbClippingPreferences(),
        kSerializer = LmuWindowsFfbClippingPreferences.serializer(),
    )
