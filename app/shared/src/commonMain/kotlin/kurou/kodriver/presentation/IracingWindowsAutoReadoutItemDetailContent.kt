package kurou.kodriver.presentation

import androidx.compose.runtime.Composable
import kurou.kodriver.feature.autoreadoutlist.IracingWindowsAutoReadoutListItemType
import kurou.kodriver.feature.iracingwindowsautoreadout.flagdetail.IracingWindowsAutoReadoutFlagDetailPane

@Composable
internal fun IracingWindowsAutoReadoutItemDetailContent(itemType: IracingWindowsAutoReadoutListItemType) {
    when (itemType) {
        IracingWindowsAutoReadoutListItemType.Flag -> {
            IracingWindowsAutoReadoutFlagDetailPane()
        }
    }
}
