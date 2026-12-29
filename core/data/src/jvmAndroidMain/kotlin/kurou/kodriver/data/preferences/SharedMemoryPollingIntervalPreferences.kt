package kurou.kodriver.data.preferences

import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.Serializable
import kotlinx.serialization.protobuf.ProtoNumber
import kurou.kodriver.domain.model.SHARED_MEMORY_POLLING_INTERVAL_MS_DEFAULT

@OptIn(ExperimentalSerializationApi::class)
@Serializable
internal data class SharedMemoryPollingIntervalPreferences(
    @ProtoNumber(1) val intervalMs: Long = SHARED_MEMORY_POLLING_INTERVAL_MS_DEFAULT,
)
