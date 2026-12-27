package kurou.kodriver.feature.iracingwindowsautoreadout.enginewarningdetail

import kurou.kodriver.domain.iracingwindows.model.IRACING_WINDOWS_FUEL_PRESSURE_WARNING_READOUT_TEXT_DEFAULT
import kurou.kodriver.domain.iracingwindows.model.IRACING_WINDOWS_OIL_PRESSURE_WARNING_READOUT_TEXT_DEFAULT
import kurou.kodriver.domain.iracingwindows.model.IRACING_WINDOWS_OIL_TEMPERATURE_WARNING_READOUT_TEXT_DEFAULT
import kurou.kodriver.domain.iracingwindows.model.IRACING_WINDOWS_WATER_TEMPERATURE_WARNING_READOUT_TEXT_DEFAULT
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsEngineWarningType
import kurou.kodriver.domain.model.IracingWindowsReadoutItemKey
import kurou.kodriver.domain.model.ReadoutItemKey
import kurou.kodriver.feature.iracingwindowsautoreadout.enginewarningdetail.generated.resources.Res
import kurou.kodriver.feature.iracingwindowsautoreadout.enginewarningdetail.generated.resources.engine_warning_fuel_pressure
import kurou.kodriver.feature.iracingwindowsautoreadout.enginewarningdetail.generated.resources.engine_warning_oil_pressure
import kurou.kodriver.feature.iracingwindowsautoreadout.enginewarningdetail.generated.resources.engine_warning_oil_temperature
import kurou.kodriver.feature.iracingwindowsautoreadout.enginewarningdetail.generated.resources.engine_warning_water_temperature
import org.jetbrains.compose.resources.StringResource

/** 詳細ペインに並べるエンジン警告。 */
internal enum class EngineWarningReadoutItem(
    val type: IracingWindowsEngineWarningType,
    val key: ReadoutItemKey,
    val labelRes: StringResource,
    val defaultText: String,
) {
    WaterTemperature(
        type = IracingWindowsEngineWarningType.WATER_TEMPERATURE,
        key = IracingWindowsReadoutItemKey.EngineWarning.WaterTemperature,
        labelRes = Res.string.engine_warning_water_temperature,
        defaultText = IRACING_WINDOWS_WATER_TEMPERATURE_WARNING_READOUT_TEXT_DEFAULT,
    ),
    FuelPressure(
        type = IracingWindowsEngineWarningType.FUEL_PRESSURE,
        key = IracingWindowsReadoutItemKey.EngineWarning.FuelPressure,
        labelRes = Res.string.engine_warning_fuel_pressure,
        defaultText = IRACING_WINDOWS_FUEL_PRESSURE_WARNING_READOUT_TEXT_DEFAULT,
    ),
    OilPressure(
        type = IracingWindowsEngineWarningType.OIL_PRESSURE,
        key = IracingWindowsReadoutItemKey.EngineWarning.OilPressure,
        labelRes = Res.string.engine_warning_oil_pressure,
        defaultText = IRACING_WINDOWS_OIL_PRESSURE_WARNING_READOUT_TEXT_DEFAULT,
    ),
    OilTemperature(
        type = IracingWindowsEngineWarningType.OIL_TEMPERATURE,
        key = IracingWindowsReadoutItemKey.EngineWarning.OilTemperature,
        labelRes = Res.string.engine_warning_oil_temperature,
        defaultText = IRACING_WINDOWS_OIL_TEMPERATURE_WARNING_READOUT_TEXT_DEFAULT,
    ),
}
