package kurou.kodriver.presentation

import androidx.compose.runtime.Composable
import kurou.kodriver.feature.acrwindowsautoreadout.braketemperaturedetail.AcrWindowsAutoReadoutBrakeTemperatureDetailPane
import kurou.kodriver.feature.acrwindowsautoreadout.remainingdistancedetail.AcrWindowsAutoReadoutRemainingDistanceDetailPane
import kurou.kodriver.feature.acrwindowsautoreadout.tyrepressuredetail.AcrWindowsAutoReadoutTyrePressureDetailPane
import kurou.kodriver.feature.autoreadoutlist.AcrWindowsAutoReadoutListItemType

@Composable
internal fun AcrWindowsAutoReadoutItemDetailContent(itemType: AcrWindowsAutoReadoutListItemType) {
    when (itemType) {
        AcrWindowsAutoReadoutListItemType.BrakeTemperature -> {
            AcrWindowsAutoReadoutBrakeTemperatureDetailPane()
        }

        AcrWindowsAutoReadoutListItemType.TyrePressure -> {
            AcrWindowsAutoReadoutTyrePressureDetailPane()
        }

        AcrWindowsAutoReadoutListItemType.RemainingDistance -> {
            AcrWindowsAutoReadoutRemainingDistanceDetailPane()
        }
    }
}
