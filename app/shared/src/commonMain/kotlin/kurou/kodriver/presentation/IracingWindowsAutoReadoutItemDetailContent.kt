package kurou.kodriver.presentation

import androidx.compose.runtime.Composable
import kurou.kodriver.feature.autoreadoutlist.IracingWindowsAutoReadoutListItemType
import kurou.kodriver.feature.iracingwindowsautoreadout.flagdetail.IracingWindowsAutoReadoutFlagDetailPane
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

        // 自己ベストラップの詳細設定は未実装のため、何も表示しない。
        IracingWindowsAutoReadoutListItemType.MyBestLap -> {}
    }
}
