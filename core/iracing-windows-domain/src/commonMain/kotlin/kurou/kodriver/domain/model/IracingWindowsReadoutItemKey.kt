package kurou.kodriver.domain.model

public sealed interface IracingWindowsReadoutItemKey : ReadoutItemKey {
    public sealed interface TopLevel :
        IracingWindowsReadoutItemKey,
        ReadoutItemKey.TopLevel

    public sealed interface VehicleApproach : IracingWindowsReadoutItemKey {
        public data object Root : VehicleApproach, TopLevel {
            override val value: String = "iracing_windows_auto_vehicle_approach"
            override val autoReadoutEnabledDefault: Boolean = true

            // 車両接近は頻繁に再生されるため、開始音は既定でOFF。
            override val startSoundEnabledDefault: Boolean = false
            override val queueEnabledDefault: Boolean? = null
        }

        public data object StartReadout : VehicleApproach {
            override val value: String = "iracing_windows_auto_vehicle_approach_start_readout"
        }

        public data object Sustained : VehicleApproach {
            override val value: String = "iracing_windows_auto_vehicle_approach_sustained"
        }
    }

    public sealed interface MyBestLap : IracingWindowsReadoutItemKey {
        public data object Root : MyBestLap, TopLevel {
            override val value: String = "iracing_windows_auto_my_best_lap"
            override val autoReadoutEnabledDefault: Boolean = false
            override val startSoundEnabledDefault: Boolean = true
            override val queueEnabledDefault: Boolean? = false
        }

        public data object DetailEnabled : MyBestLap {
            override val value: String = "iracing_windows_auto_my_best_lap_detail_enabled"
        }
    }

    public sealed interface RemainingFuel : IracingWindowsReadoutItemKey {
        public data object Root : RemainingFuel, TopLevel {
            override val value: String = "iracing_windows_auto_remaining_fuel"
            override val autoReadoutEnabledDefault: Boolean = true
            override val startSoundEnabledDefault: Boolean = true
            override val queueEnabledDefault: Boolean? = true
        }

        public data object DetailEnabled : RemainingFuel {
            override val value: String = "iracing_windows_auto_remaining_fuel_detail_enabled"
        }
    }

    public sealed interface RemainingFuelLaps : IracingWindowsReadoutItemKey {
        public data object Root : RemainingFuelLaps, TopLevel {
            override val value: String = "iracing_windows_auto_remaining_fuel_laps"
            override val autoReadoutEnabledDefault: Boolean = true
            override val startSoundEnabledDefault: Boolean = true
            override val queueEnabledDefault: Boolean? = true
        }

        public data object DetailEnabled : RemainingFuelLaps {
            override val value: String = "iracing_windows_auto_remaining_fuel_laps_detail_enabled"
        }
    }

    public sealed interface EngineWarning : IracingWindowsReadoutItemKey {
        public data object Root : EngineWarning, TopLevel {
            override val value: String = "iracing_windows_auto_engine_warning"

            // エンジン警告は既定でOFF。読み上げとキューは利用者が有効にしたときだけ動く。
            override val autoReadoutEnabledDefault: Boolean = false
            override val startSoundEnabledDefault: Boolean = true
            override val queueEnabledDefault: Boolean? = false
        }

        public data object WaterTemperature : EngineWarning {
            override val value: String = "iracing_windows_auto_engine_warning_water_temperature"
        }

        public data object FuelPressure : EngineWarning {
            override val value: String = "iracing_windows_auto_engine_warning_fuel_pressure"
        }

        public data object OilPressure : EngineWarning {
            override val value: String = "iracing_windows_auto_engine_warning_oil_pressure"
        }

        public data object OilTemperature : EngineWarning {
            override val value: String = "iracing_windows_auto_engine_warning_oil_temperature"
        }
    }

    public sealed interface IncidentPoint : IracingWindowsReadoutItemKey {
        public data object Root : IncidentPoint, TopLevel {
            override val value: String = "iracing_windows_auto_incident_point"
            override val autoReadoutEnabledDefault: Boolean = true
            override val startSoundEnabledDefault: Boolean = true
            override val queueEnabledDefault: Boolean? = true
        }

        public data object DetailEnabled : IncidentPoint {
            override val value: String = "iracing_windows_auto_incident_point_detail_enabled"
        }
    }

    public sealed interface Flag : IracingWindowsReadoutItemKey {
        public data object Root : Flag, TopLevel {
            override val value: String = "iracing_windows_auto_flag"
            override val autoReadoutEnabledDefault: Boolean = true
            override val startSoundEnabledDefault: Boolean = true
            override val queueEnabledDefault: Boolean? = false
        }

        public data object CheckeredFlag : Flag {
            override val value: String = "iracing_windows_auto_checkered_flag"
        }

        public data object WhiteFlag : Flag {
            override val value: String = "iracing_windows_auto_white_flag"
        }

        public data object GreenFlag : Flag {
            override val value: String = "iracing_windows_auto_green_flag"
        }

        public data object YellowFlag : Flag {
            override val value: String = "iracing_windows_auto_yellow_flag"
        }

        public data object RedFlag : Flag {
            override val value: String = "iracing_windows_auto_red_flag"
        }

        public data object BlueFlag : Flag {
            override val value: String = "iracing_windows_auto_blue_flag"
        }

        public data object DebrisFlag : Flag {
            override val value: String = "iracing_windows_auto_debris_flag"
        }

        public data object CautionFlag : Flag {
            override val value: String = "iracing_windows_auto_caution_flag"
        }

        public data object BlackFlag : Flag {
            override val value: String = "iracing_windows_auto_black_flag"
        }

        public data object DisqualifyFlag : Flag {
            override val value: String = "iracing_windows_auto_disqualify_flag"
        }

        public data object RepairFlag : Flag {
            override val value: String = "iracing_windows_auto_repair_flag"
        }
    }

    public sealed interface FfbClipping : IracingWindowsReadoutItemKey {
        public data object Root : FfbClipping, TopLevel {
            override val value: String = "iracing_windows_auto_ffb_clipping"
            override val autoReadoutEnabledDefault: Boolean = false
            override val startSoundEnabledDefault: Boolean = false
            override val queueEnabledDefault: Boolean? = false
        }

        public data object DetailEnabled : FfbClipping {
            override val value: String = "iracing_windows_auto_ffb_clipping_detail_enabled"
        }
    }

    public sealed interface PitLimiter : IracingWindowsReadoutItemKey {
        public data object Root : PitLimiter, TopLevel {
            override val value: String = "iracing_windows_auto_pit_limiter"
            override val autoReadoutEnabledDefault: Boolean = true
            override val startSoundEnabledDefault: Boolean = true
            override val queueEnabledDefault: Boolean? = false
        }

        public data object DetailEnabled : PitLimiter {
            override val value: String = "iracing_windows_auto_pit_limiter_detail_enabled"
        }
    }
}
