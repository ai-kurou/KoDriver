package kurou.kodriver.core.iracingwindowsdata.preferences

import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.Serializable
import kotlinx.serialization.protobuf.ProtoNumber
import kurou.kodriver.domain.iracingwindows.model.IRACING_WINDOWS_FUEL_PRESSURE_WARNING_READOUT_TEXT_DEFAULT
import kurou.kodriver.domain.iracingwindows.model.IRACING_WINDOWS_OIL_PRESSURE_WARNING_READOUT_TEXT_DEFAULT
import kurou.kodriver.domain.iracingwindows.model.IRACING_WINDOWS_OIL_TEMPERATURE_WARNING_READOUT_TEXT_DEFAULT
import kurou.kodriver.domain.iracingwindows.model.IRACING_WINDOWS_WATER_TEMPERATURE_WARNING_READOUT_TEXT_DEFAULT

@OptIn(ExperimentalSerializationApi::class)
@Serializable
internal data class IracingWindowsEngineWarningPreferences(
    @ProtoNumber(1) val enabledStates: Map<String, Boolean> = emptyMap(),
    @ProtoNumber(2) val waterTemperatureText: String =
        IRACING_WINDOWS_WATER_TEMPERATURE_WARNING_READOUT_TEXT_DEFAULT,
    @ProtoNumber(3) val fuelPressureText: String = IRACING_WINDOWS_FUEL_PRESSURE_WARNING_READOUT_TEXT_DEFAULT,
    @ProtoNumber(4) val oilPressureText: String = IRACING_WINDOWS_OIL_PRESSURE_WARNING_READOUT_TEXT_DEFAULT,
    @ProtoNumber(5) val oilTemperatureText: String = IRACING_WINDOWS_OIL_TEMPERATURE_WARNING_READOUT_TEXT_DEFAULT,
)
