package kurou.kodriver.domain.acrwindows.usecase

import kurou.kodriver.domain.acrwindows.model.ACR_WINDOWS_MANUAL_READOUT_BRAKE_TEMPERATURE_TEXT_DEFAULT
import kurou.kodriver.domain.acrwindows.model.ACR_WINDOWS_MANUAL_READOUT_REMAINING_DISTANCE_TEXT_DEFAULT
import kurou.kodriver.domain.acrwindows.model.ACR_WINDOWS_MANUAL_READOUT_TYRE_PRESSURE_TEXT_DEFAULT
import kurou.kodriver.domain.acrwindows.model.AcrWindowsStageProgressData
import kurou.kodriver.domain.acrwindows.model.AcrWindowsVehicleData
import kurou.kodriver.domain.acrwindows.model.acrWindowsManualReadoutItemDefinitions
import kurou.kodriver.domain.acrwindows.model.formatAcrWindowsBrakeOverheatReadoutText
import kurou.kodriver.domain.acrwindows.model.formatAcrWindowsManualRemainingDistanceText
import kurou.kodriver.domain.acrwindows.model.formatAcrWindowsTyrePressureWarningReadoutText
import kurou.kodriver.domain.engine.AcrWindowsManualReadoutText
import kurou.kodriver.domain.model.AcrWindowsReadoutItemKey
import kurou.kodriver.domain.model.MANUAL_READOUT_SET_ITEM_MAX
import kurou.kodriver.domain.model.ManualReadoutSet
import kurou.kodriver.domain.model.joinManualReadoutTexts
import kurou.kodriver.domain.model.manualReadoutNoDataText
import kotlin.math.roundToInt

/** ACR の手動読み上げ項目を、セットの保存順に連結した1つの読み上げ文言へまとめる UseCase。自動読み上げの警告済み状態は変更しない。 */
public class DetermineAcrWindowsManualReadoutUseCase {
    /**
     * [vehicle]・[stageProgress] は鮮度判定済みの値で、未受信・鮮度切れは null。ブレーキ温度は最も高温の輪、タイヤ空気圧は最も空気圧が低い輪の輪名と値、
     * 残り距離はステージ長から走行距離を引いた値を、[set] に保存した文言（未保存なら既定文言）で読む。
     * 有効な値がなければデータ無しの文言にする。対応外の項目は含めない。
     */
    public fun determineManualReadout(
        set: ManualReadoutSet,
        vehicle: AcrWindowsVehicleData?,
        stageProgress: AcrWindowsStageProgressData? = null,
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
                        AcrWindowsReadoutItemKey.TyrePressure.Root.value -> {
                            tyrePressureText(set.itemTexts[it], vehicle)
                        }

                        AcrWindowsReadoutItemKey.RemainingDistance.Root.value -> {
                            remainingDistanceText(set.itemTexts[it], stageProgress)
                        }

                        else -> {
                            brakeTemperatureText(set.itemTexts[it], vehicle)
                        }
                    }
                }
        return AcrWindowsManualReadoutText(joinManualReadoutTexts(texts), key)
    }

    private fun remainingDistanceText(
        savedTemplate: String?,
        stageProgress: AcrWindowsStageProgressData?,
    ): String {
        val template = savedTemplate ?: ACR_WINDOWS_MANUAL_READOUT_REMAINING_DISTANCE_TEXT_DEFAULT
        val meters = stageProgress?.remainingMeters()
        return when {
            template.isBlank() -> ""
            meters == null -> manualReadoutNoDataText("残り距離")
            else -> formatAcrWindowsManualRemainingDistanceText(template, meters)
        }
    }

    // ステージ長が取得できない（0以下）・走行距離が不正・走行距離がステージ長を超える（ステージ長の誤り）ときは残り距離を出さない。
    private fun AcrWindowsStageProgressData.remainingMeters(): Float? {
        val remaining = stageLengthMeters - distanceTraveledMeters
        val valid =
            distanceTraveledMeters.isFinite() && distanceTraveledMeters >= 0f && stageLengthMeters > 0f &&
                remaining >= 0f
        return if (valid) remaining else null
    }

    private fun tyrePressureText(
        savedTemplate: String?,
        vehicle: AcrWindowsVehicleData?,
    ): String {
        val template = savedTemplate ?: ACR_WINDOWS_MANUAL_READOUT_TYRE_PRESSURE_TEXT_DEFAULT
        val lowest =
            vehicle?.let { data ->
                data.tyrePressures.entries
                    .filter { it.value.value.isFinite() }
                    .minByOrNull { it.value.value }
            }
        return when {
            template.isBlank() -> {
                ""
            }

            lowest == null -> {
                manualReadoutNoDataText("タイヤ空気圧")
            }

            else -> {
                val kpa = lowest.value.value.roundToInt()
                formatAcrWindowsTyrePressureWarningReadoutText(template, lowest.key, kpa)
            }
        }
    }

    private fun brakeTemperatureText(
        savedTemplate: String?,
        vehicle: AcrWindowsVehicleData?,
    ): String {
        val template = savedTemplate ?: ACR_WINDOWS_MANUAL_READOUT_BRAKE_TEMPERATURE_TEXT_DEFAULT
        val hottest =
            vehicle?.let { data ->
                data.brakeTemperatures.entries
                    .filter { it.value.value.isFinite() }
                    .maxByOrNull { it.value.value }
            }
        return when {
            template.isBlank() -> {
                ""
            }

            hottest == null -> {
                manualReadoutNoDataText("ブレーキ温度")
            }

            else -> {
                val celsius = hottest.value.value.roundToInt()
                formatAcrWindowsBrakeOverheatReadoutText(template, hottest.key, celsius)
            }
        }
    }
}

private val SUPPORTED_ITEM_KEYS =
    setOf(
        AcrWindowsReadoutItemKey.BrakeTemperature.Root.value,
        AcrWindowsReadoutItemKey.TyrePressure.Root.value,
        AcrWindowsReadoutItemKey.RemainingDistance.Root.value,
    )
