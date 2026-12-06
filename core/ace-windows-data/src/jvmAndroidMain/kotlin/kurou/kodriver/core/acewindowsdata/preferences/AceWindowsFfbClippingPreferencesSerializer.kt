package kurou.kodriver.core.acewindowsdata.preferences

import androidx.datastore.core.Serializer

internal val AceWindowsFfbClippingPreferencesSerializer: Serializer<AceWindowsFfbClippingPreferences> =
    protoBufPreferencesSerializer(
        defaultValue = AceWindowsFfbClippingPreferences(),
        kSerializer = AceWindowsFfbClippingPreferences.serializer(),
    )
