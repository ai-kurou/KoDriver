package kurou.kodriver.feature.iracingwindowsautoreadout.vehicleapproachdetail

import kurou.kodriver.domain.iracingwindows.model.IRACING_WINDOWS_VEHICLE_APPROACH_LEFT_READOUT_TEXT_DEFAULT
import kurou.kodriver.domain.iracingwindows.model.IRACING_WINDOWS_VEHICLE_APPROACH_LEFT_RIGHT_READOUT_TEXT_DEFAULT
import kurou.kodriver.domain.iracingwindows.model.IRACING_WINDOWS_VEHICLE_APPROACH_RIGHT_READOUT_TEXT_DEFAULT
import kurou.kodriver.domain.iracingwindows.model.IRACING_WINDOWS_VEHICLE_APPROACH_SUSTAINED_LEFT_READOUT_TEXT_DEFAULT
import kurou.kodriver.domain.iracingwindows.model.IRACING_WINDOWS_VEHICLE_APPROACH_SUSTAINED_RIGHT_READOUT_TEXT_DEFAULT
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsVehicleApproachReadoutTextKey

/** 文言を設定できる読み上げ。宣言順に画面へ並べる。 */
internal enum class VehicleApproachReadoutItem(
    val textKey: IracingWindowsVehicleApproachReadoutTextKey,
    val defaultText: String,
) {
    Left(
        IracingWindowsVehicleApproachReadoutTextKey.LEFT,
        IRACING_WINDOWS_VEHICLE_APPROACH_LEFT_READOUT_TEXT_DEFAULT,
    ),
    Right(
        IracingWindowsVehicleApproachReadoutTextKey.RIGHT,
        IRACING_WINDOWS_VEHICLE_APPROACH_RIGHT_READOUT_TEXT_DEFAULT,
    ),
    LeftRight(
        IracingWindowsVehicleApproachReadoutTextKey.LEFT_RIGHT,
        IRACING_WINDOWS_VEHICLE_APPROACH_LEFT_RIGHT_READOUT_TEXT_DEFAULT,
    ),
    SustainedLeft(
        IracingWindowsVehicleApproachReadoutTextKey.SUSTAINED_LEFT,
        IRACING_WINDOWS_VEHICLE_APPROACH_SUSTAINED_LEFT_READOUT_TEXT_DEFAULT,
    ),
    SustainedRight(
        IracingWindowsVehicleApproachReadoutTextKey.SUSTAINED_RIGHT,
        IRACING_WINDOWS_VEHICLE_APPROACH_SUSTAINED_RIGHT_READOUT_TEXT_DEFAULT,
    ),
}
