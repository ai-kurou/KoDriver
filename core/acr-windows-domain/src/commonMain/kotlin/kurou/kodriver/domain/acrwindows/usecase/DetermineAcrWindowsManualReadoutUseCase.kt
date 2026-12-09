package kurou.kodriver.domain.acrwindows.usecase

import kurou.kodriver.domain.acrwindows.model.ACR_WINDOWS_MANUAL_READOUT_BRAKE_TEMPERATURE_TEXT_DEFAULT
import kurou.kodriver.domain.acrwindows.model.ACR_WINDOWS_MANUAL_READOUT_TYRE_PRESSURE_TEXT_DEFAULT
import kurou.kodriver.domain.acrwindows.model.AcrWindowsVehicleData
import kurou.kodriver.domain.acrwindows.model.acrWindowsManualReadoutItemDefinitions
import kurou.kodriver.domain.acrwindows.model.formatAcrWindowsBrakeTemperatureReadoutText
import kurou.kodriver.domain.acrwindows.model.formatAcrWindowsTyrePressureReadoutText
import kurou.kodriver.domain.engine.AcrWindowsManualReadoutText
import kurou.kodriver.domain.model.AcrWindowsReadoutItemKey
import kurou.kodriver.domain.model.MANUAL_READOUT_SET_ITEM_MAX
import kurou.kodriver.domain.model.ManualReadoutSet
import kurou.kodriver.domain.model.finiteCelsius
import kurou.kodriver.domain.model.joinManualReadoutTexts
import kurou.kodriver.domain.model.manualReadoutNoDataText
import kotlin.math.roundToInt

/** ACR の手動読み上げ項目を、セットの保存順に連結した1つの読み上げ文言へまとめる UseCase。自動読み上げの警告済み状態は変更しない。 */
public class DetermineAcrWindowsManualReadoutUseCase {
    /**
     * [vehicle] は鮮度判定済みの値で、未受信・鮮度切れは null。ブレーキ温度は4輪の最高値、タイヤ空気圧は4輪の最低値を、
     * [set] に保存した文言（未保存なら既定文言）で読む。有効な値がなければデータ無しの文言にする。対応外の項目は含めない。
     */
    public fun determineManualReadout(
        set: ManualReadoutSet,
        vehicle: AcrWindowsVehicleData?,
    ): AcrWindowsManualReadoutText {
        val supportedKeys = set.itemKeys.filter { it in SUPPORTED_ITEM_KEYS }.take(MANUAL_READOUT_SET_ITEM_MAX)
        // 開始音・ログ・優先度のキーは先頭の対応項目から決める。対応項目がなければブレーキ温度のキーを使う。
        val key =
            acrWindowsManualReadoutItemDefinitions[supportedKeys.firstOrNull()]?.eventKey as? AcrWindowsReadoutItemKey
                ?: AcrWindowsReadoutItemKey.BrakeTemperature.Root
        val texts =
            supportedKeys
                .map {
                    when (it) {
                        AcrWindowsReadoutItemKey.TyrePressure.Root.value -> tyrePressureText(set.itemTexts[it], vehicle)
                        else -> brakeTemperatureText(set.itemTexts[it], vehicle)
                    }
                }
        return AcrWindowsManualReadoutText(joinManualReadoutTexts(texts), key)
    }

    private fun tyrePressureText(
        savedTemplate: String?,
        vehicle: AcrWindowsVehicleData?,
    ): String {
        val template = savedTemplate ?: ACR_WINDOWS_MANUAL_READOUT_TYRE_PRESSURE_TEXT_DEFAULT
        val kpa =
            vehicle
                ?.tyrePressures
                ?.values
                ?.map { it.value }
                ?.filter { it.isFinite() }
                ?.minOrNull()
                ?.roundToInt()
        return when {
            template.isBlank() -> ""
            kpa == null -> manualReadoutNoDataText("タイヤ空気圧")
            else -> formatAcrWindowsTyrePressureReadoutText(template, kpa)
        }
    }

    private fun brakeTemperatureText(
        savedTemplate: String?,
        vehicle: AcrWindowsVehicleData?,
    ): String {
        val template = savedTemplate ?: ACR_WINDOWS_MANUAL_READOUT_BRAKE_TEMPERATURE_TEXT_DEFAULT
        val celsius =
            vehicle
                ?.brakeTemperatures
                ?.values
                ?.finiteCelsius()
                ?.maxOrNull()
                ?.roundToInt()
        return when {
            template.isBlank() -> ""
            celsius == null -> manualReadoutNoDataText("ブレーキ温度")
            else -> formatAcrWindowsBrakeTemperatureReadoutText(template, celsius)
        }
    }
}

private val SUPPORTED_ITEM_KEYS =
    setOf(
        AcrWindowsReadoutItemKey.BrakeTemperature.Root.value,
        AcrWindowsReadoutItemKey.TyrePressure.Root.value,
    )
