package kurou.kodriver.core.iracingwindowsdata.preferences

import androidx.datastore.core.Serializer
import kotlinx.serialization.ExperimentalSerializationApi

@OptIn(ExperimentalSerializationApi::class)
internal val IncidentPointPreferencesSerializer: Serializer<IncidentPointPreferences> =
    protoBufPreferencesSerializer(
        defaultValue = IncidentPointPreferences(),
        kSerializer = IncidentPointPreferences.serializer(),
    )
