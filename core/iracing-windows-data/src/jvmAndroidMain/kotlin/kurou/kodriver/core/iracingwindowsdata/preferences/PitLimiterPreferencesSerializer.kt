package kurou.kodriver.core.iracingwindowsdata.preferences

import androidx.datastore.core.Serializer
import kotlinx.serialization.ExperimentalSerializationApi

@OptIn(ExperimentalSerializationApi::class)
internal val PitLimiterPreferencesSerializer: Serializer<PitLimiterPreferences> =
    protoBufPreferencesSerializer(
        defaultValue = PitLimiterPreferences(),
        kSerializer = PitLimiterPreferences.serializer(),
    )
