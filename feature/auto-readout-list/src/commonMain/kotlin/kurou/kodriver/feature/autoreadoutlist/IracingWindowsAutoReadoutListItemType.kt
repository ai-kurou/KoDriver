package kurou.kodriver.feature.autoreadoutlist

import kurou.kodriver.domain.model.IracingWindowsReadoutItemKey
import kurou.kodriver.domain.model.ReadoutItemKey
import kurou.kodriver.domain.model.Simulator

public sealed class IracingWindowsAutoReadoutListItemType(
    id: ReadoutItemKey,
) : AutoReadoutListItemType(id, Simulator.IracingWindows) {
    public data object Flag : IracingWindowsAutoReadoutListItemType(IracingWindowsReadoutItemKey.Flag.Root)

    public data object VehicleApproach :
        IracingWindowsAutoReadoutListItemType(IracingWindowsReadoutItemKey.VehicleApproach.Root)

    public data object MyBestLap : IracingWindowsAutoReadoutListItemType(IracingWindowsReadoutItemKey.MyBestLap.Root)

    public data object RemainingFuel :
        IracingWindowsAutoReadoutListItemType(IracingWindowsReadoutItemKey.RemainingFuel.Root)

    public data object RemainingFuelLaps :
        IracingWindowsAutoReadoutListItemType(IracingWindowsReadoutItemKey.RemainingFuelLaps.Root)

    public data object EngineWarning :
        IracingWindowsAutoReadoutListItemType(IracingWindowsReadoutItemKey.EngineWarning.Root)

    public data object IncidentPoint :
        IracingWindowsAutoReadoutListItemType(IracingWindowsReadoutItemKey.IncidentPoint.Root)

    public data object FfbClipping :
        IracingWindowsAutoReadoutListItemType(IracingWindowsReadoutItemKey.FfbClipping.Root)

    public data object PitLimiter :
        IracingWindowsAutoReadoutListItemType(IracingWindowsReadoutItemKey.PitLimiter.Root)

    public companion object {
        public fun fromId(id: ReadoutItemKey): IracingWindowsAutoReadoutListItemType? =
            if (id is IracingWindowsReadoutItemKey.TopLevel) fromTopLevel(id) else null

        private fun fromTopLevel(id: IracingWindowsReadoutItemKey.TopLevel): IracingWindowsAutoReadoutListItemType =
            when (id) {
                IracingWindowsReadoutItemKey.Flag.Root -> Flag
                IracingWindowsReadoutItemKey.VehicleApproach.Root -> VehicleApproach
                IracingWindowsReadoutItemKey.MyBestLap.Root -> MyBestLap
                IracingWindowsReadoutItemKey.RemainingFuel.Root -> RemainingFuel
                IracingWindowsReadoutItemKey.RemainingFuelLaps.Root -> RemainingFuelLaps
                IracingWindowsReadoutItemKey.EngineWarning.Root -> EngineWarning
                IracingWindowsReadoutItemKey.IncidentPoint.Root -> IncidentPoint
                IracingWindowsReadoutItemKey.FfbClipping.Root -> FfbClipping
                IracingWindowsReadoutItemKey.PitLimiter.Root -> PitLimiter
            }
    }
}
