package kurou.kodriver.core.acrwindowsdata.preferences

import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.Serializable
import kotlinx.serialization.protobuf.ProtoNumber
import kurou.kodriver.domain.acrwindows.model.ACR_WINDOWS_TYRE_PRESSURE_HIGH_READOUT_TEXT_DEFAULT
import kurou.kodriver.domain.acrwindows.model.ACR_WINDOWS_TYRE_PRESSURE_HIGH_THRESHOLD_KPA_DEFAULT
import kurou.kodriver.domain.acrwindows.model.ACR_WINDOWS_TYRE_PRESSURE_LOW_READOUT_TEXT_DEFAULT
import kurou.kodriver.domain.acrwindows.model.ACR_WINDOWS_TYRE_PRESSURE_LOW_THRESHOLD_KPA_DEFAULT

@OptIn(ExperimentalSerializationApi::class)
@Serializable
internal data class AcrWindowsTyrePressurePreferences(
    @ProtoNumber(1) val lowThresholdKpa: Double = ACR_WINDOWS_TYRE_PRESSURE_LOW_THRESHOLD_KPA_DEFAULT.value,
    @ProtoNumber(2) val highThresholdKpa: Double = ACR_WINDOWS_TYRE_PRESSURE_HIGH_THRESHOLD_KPA_DEFAULT.value,
    @ProtoNumber(3) val enabledStates: Map<String, Boolean> = emptyMap(),
    @ProtoNumber(4) val lowReadoutText: String = ACR_WINDOWS_TYRE_PRESSURE_LOW_READOUT_TEXT_DEFAULT,
    @ProtoNumber(5) val highReadoutText: String = ACR_WINDOWS_TYRE_PRESSURE_HIGH_READOUT_TEXT_DEFAULT,
)
