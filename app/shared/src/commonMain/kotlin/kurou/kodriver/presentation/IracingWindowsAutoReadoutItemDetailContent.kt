package kurou.kodriver.presentation

import androidx.compose.runtime.Composable
import kurou.kodriver.feature.autoreadoutlist.IracingWindowsAutoReadoutListItemType
import kurou.kodriver.feature.iracingwindowsautoreadout.flagdetail.IracingWindowsAutoReadoutFlagDetailPane
import kurou.kodriver.feature.iracingwindowsautoreadout.mybestlapdetail.IracingWindowsAutoReadoutMyBestLapDetailPane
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

        // 残り燃料の詳細ペインは未実装。
        IracingWindowsAutoReadoutListItemType.RemainingFuel -> {}
    }
}
