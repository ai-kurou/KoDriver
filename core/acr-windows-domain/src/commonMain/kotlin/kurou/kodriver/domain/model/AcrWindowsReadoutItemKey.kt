package kurou.kodriver.domain.model

public sealed interface AcrWindowsReadoutItemKey : ReadoutItemKey {
    public sealed interface TopLevel :
        AcrWindowsReadoutItemKey,
        ReadoutItemKey.TopLevel

    public sealed interface BrakeTemperature : AcrWindowsReadoutItemKey {
        public data object Root : BrakeTemperature, TopLevel {
            override val value: String = "acr_windows_auto_brake_temperature"
            override val autoReadoutEnabledDefault: Boolean = false
            override val startSoundEnabledDefault: Boolean = true
            override val queueEnabledDefault: Boolean? = true
        }

        public data object OverheatWarning : BrakeTemperature {
            override val value: String = "acr_windows_auto_brake_temperature_overheat_warning"
        }
    }

    public sealed interface RemainingDistance : AcrWindowsReadoutItemKey {
        public data object Root : RemainingDistance, TopLevel {
            override val value: String = "acr_windows_auto_remaining_distance"
            override val autoReadoutEnabledDefault: Boolean = false
            override val startSoundEnabledDefault: Boolean = true
            override val queueEnabledDefault: Boolean? = true
        }

        public data object DetailEnabled : RemainingDistance {
            override val value: String = "acr_windows_auto_remaining_distance_detail_enabled"
        }
    }

    public sealed interface TyrePressure : AcrWindowsReadoutItemKey {
        public data object Root : TyrePressure, TopLevel {
            override val value: String = "acr_windows_auto_tyre_pressure"
            override val autoReadoutEnabledDefault: Boolean = false
            override val startSoundEnabledDefault: Boolean = true
            override val queueEnabledDefault: Boolean? = true
        }

        public data object LowWarning : TyrePressure {
            override val value: String = "acr_windows_auto_tyre_pressure_low_warning"
        }

        public data object HighWarning : TyrePressure {
            override val value: String = "acr_windows_auto_tyre_pressure_high_warning"
        }
    }
}
