package kurou.kodriver.presentation

import androidx.compose.runtime.Composable
import kurou.kodriver.feature.autoreadoutlist.IracingWindowsAutoReadoutListItemType
import kurou.kodriver.feature.iracingwindowsautoreadout.enginewarningdetail.IracingWindowsAutoReadoutEngineWarningDetailPane
import kurou.kodriver.feature.iracingwindowsautoreadout.ffbclippingdetail.IracingWindowsAutoReadoutFfbClippingDetailPane
import kurou.kodriver.feature.iracingwindowsautoreadout.flagdetail.IracingWindowsAutoReadoutFlagDetailPane
import kurou.kodriver.feature.iracingwindowsautoreadout.incidentpointdetail.IracingWindowsAutoReadoutIncidentPointDetailPane
import kurou.kodriver.feature.iracingwindowsautoreadout.mybestlapdetail.IracingWindowsAutoReadoutMyBestLapDetailPane
import kurou.kodriver.feature.iracingwindowsautoreadout.pitlimiterdetail.IracingWindowsAutoReadoutPitLimiterDetailPane
import kurou.kodriver.feature.iracingwindowsautoreadout.remainingfueldetail.IracingWindowsAutoReadoutRemainingFuelDetailPane
import kurou.kodriver.feature.iracingwindowsautoreadout.remainingfuellapsdetail.IracingWindowsAutoReadoutRemainingFuelLapsDetailPane
import kurou.kodriver.feature.iracingwindowsautoreadout.vehicleapproachdetail.IracingWindowsAutoReadoutVehicleApproachDetailPane

@Composable
internal fun IracingWindowsAutoReadoutItemDetailContent(itemType: IracingWindowsAutoReadoutListItemType) {
    when (itemType) {
        IracingWindowsAutoReadoutListItemType.Flag -> {
            IracingWindowsAutoReadoutFlagDetailPane()
        }

        IracingWindowsAutoReadoutListItemType.VehicleApproach -> {
            IracingWindowsAutoReadoutVehicleApproachDetailPane()
        }

        IracingWindowsAutoReadoutListItemType.MyBestLap -> {
            IracingWindowsAutoReadoutMyBestLapDetailPane()
        }

        IracingWindowsAutoReadoutListItemType.RemainingFuel -> {
            IracingWindowsAutoReadoutRemainingFuelDetailPane()
        }

        IracingWindowsAutoReadoutListItemType.RemainingFuelLaps -> {
            IracingWindowsAutoReadoutRemainingFuelLapsDetailPane()
        }

        IracingWindowsAutoReadoutListItemType.EngineWarning -> {
            IracingWindowsAutoReadoutEngineWarningDetailPane()
        }

        IracingWindowsAutoReadoutListItemType.IncidentPoint -> {
            IracingWindowsAutoReadoutIncidentPointDetailPane()
        }

        IracingWindowsAutoReadoutListItemType.FfbClipping -> {
            IracingWindowsAutoReadoutFfbClippingDetailPane()
        }

        IracingWindowsAutoReadoutListItemType.PitLimiter -> {
            IracingWindowsAutoReadoutPitLimiterDetailPane()
        }
    }
}
