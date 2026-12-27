package kurou.kodriver.domain.iracingwindows.model

import kurou.kodriver.domain.model.IracingWindowsReadoutItemKey
import kurou.kodriver.domain.model.ReadoutItemKey

/** iRacing のエンジン警告の種類ごとの有効状態の初期値。 */
public val IRACING_WINDOWS_ENGINE_WARNING_ENABLED_STATE_DEFAULT: Map<ReadoutItemKey, Boolean> =
    mapOf(
        IracingWindowsReadoutItemKey.EngineWarning.WaterTemperature to true,
        IracingWindowsReadoutItemKey.EngineWarning.FuelPressure to true,
        IracingWindowsReadoutItemKey.EngineWarning.OilPressure to true,
        IracingWindowsReadoutItemKey.EngineWarning.OilTemperature to true,
    )

/** iRacing のエンジン警告の読み上げ文言の初期値。空白文言の場合は読み上げない。 */
public const val IRACING_WINDOWS_WATER_TEMPERATURE_WARNING_READOUT_TEXT_DEFAULT: String = "水温警告"
public const val IRACING_WINDOWS_FUEL_PRESSURE_WARNING_READOUT_TEXT_DEFAULT: String = "燃圧警告"
public const val IRACING_WINDOWS_OIL_PRESSURE_WARNING_READOUT_TEXT_DEFAULT: String = "油圧警告"
public const val IRACING_WINDOWS_OIL_TEMPERATURE_WARNING_READOUT_TEXT_DEFAULT: String = "油温警告"
