package kurou.kodriver.domain.model

public sealed interface IracingWindowsReadoutItemKey : ReadoutItemKey {
    public sealed interface TopLevel :
        IracingWindowsReadoutItemKey,
        ReadoutItemKey.TopLevel

    public sealed interface Flag : IracingWindowsReadoutItemKey {
        public data object Root : Flag, TopLevel {
            override val value: String = "iracing_windows_auto_flag"
            override val autoReadoutEnabledDefault: Boolean = true
            override val startSoundEnabledDefault: Boolean = true
            override val queueEnabledDefault: Boolean? = false
        }
    }
}
