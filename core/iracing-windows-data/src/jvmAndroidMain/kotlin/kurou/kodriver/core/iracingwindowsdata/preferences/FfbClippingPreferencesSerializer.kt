package kurou.kodriver.core.iracingwindowsdata.preferences

import androidx.datastore.core.Serializer
import kotlinx.serialization.ExperimentalSerializationApi

@OptIn(ExperimentalSerializationApi::class)
internal val FfbClippingPreferencesSerializer: Serializer<FfbClippingPreferences> =
    protoBufPreferencesSerializer(
        defaultValue = FfbClippingPreferences(),
        kSerializer = FfbClippingPreferences.serializer(),
    )
