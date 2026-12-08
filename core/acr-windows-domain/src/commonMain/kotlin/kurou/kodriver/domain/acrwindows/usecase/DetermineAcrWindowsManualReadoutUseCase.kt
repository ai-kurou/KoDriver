package kurou.kodriver.domain.acrwindows.usecase

import kurou.kodriver.domain.acrwindows.model.ACR_WINDOWS_MANUAL_READOUT_BRAKE_TEMPERATURE_TEXT_DEFAULT
import kurou.kodriver.domain.acrwindows.model.AcrWindowsVehicleData
import kurou.kodriver.domain.acrwindows.model.formatAcrWindowsBrakeTemperatureReadoutText
import kurou.kodriver.domain.engine.AcrWindowsManualReadoutText
import kurou.kodriver.domain.model.AcrWindowsReadoutItemKey
import kurou.kodriver.domain.model.finiteCelsius
import kurou.kodriver.domain.model.manualReadoutNoDataText
import kotlin.math.roundToInt

/** ACR の手動読み上げ項目の現在値を読み上げ文言にする UseCase。自動読み上げの警告済み状態は変更しない。 */
public class DetermineAcrWindowsManualReadoutUseCase {
    /**
     * [vehicle] は鮮度判定済みの値で、未受信・鮮度切れは null。ブレーキ温度は4輪の最高値を読み、
     * 有効な値がなければデータ無しの文言にする。対応外の [itemKey] は null。
     */
    public fun determineManualReadout(
        itemKey: String,
        vehicle: AcrWindowsVehicleData?,
    ): AcrWindowsManualReadoutText? {
        if (itemKey != AcrWindowsReadoutItemKey.BrakeTemperature.Root.value) return null
        val celsius =
            vehicle
                ?.brakeTemperatures
                ?.values
                ?.finiteCelsius()
                ?.maxOrNull()
                ?.roundToInt()
        return AcrWindowsManualReadoutText(
            if (celsius == null) {
                manualReadoutNoDataText("ブレーキ温度")
            } else {
                formatAcrWindowsBrakeTemperatureReadoutText(
                    ACR_WINDOWS_MANUAL_READOUT_BRAKE_TEMPERATURE_TEXT_DEFAULT,
                    celsius,
                )
            },
        )
    }
}
