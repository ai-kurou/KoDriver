package kurou.kodriver.domain.iracingwindows.usecase

import kurou.kodriver.domain.engine.IracingWindowsManualReadoutText
import kurou.kodriver.domain.iracingwindows.model.IRACING_WINDOWS_MANUAL_READOUT_ENGINE_WARNING_TEXT_DEFAULT
import kurou.kodriver.domain.iracingwindows.model.IRACING_WINDOWS_MANUAL_READOUT_FFB_CLIPPING_TEXT_DEFAULT
import kurou.kodriver.domain.iracingwindows.model.IRACING_WINDOWS_MANUAL_READOUT_INCIDENT_POINT_TEXT_DEFAULT
import kurou.kodriver.domain.iracingwindows.model.IRACING_WINDOWS_MANUAL_READOUT_MY_BEST_LAP_TEXT_DEFAULT
import kurou.kodriver.domain.iracingwindows.model.IRACING_WINDOWS_MANUAL_READOUT_REMAINING_FUEL_LAPS_MAX
import kurou.kodriver.domain.iracingwindows.model.IRACING_WINDOWS_MANUAL_READOUT_REMAINING_FUEL_LAPS_TEXT_DEFAULT
import kurou.kodriver.domain.iracingwindows.model.IRACING_WINDOWS_MANUAL_READOUT_REMAINING_FUEL_TEXT_DEFAULT
import kurou.kodriver.domain.iracingwindows.model.IRACING_WINDOWS_REMAINING_FUEL_LAPS_EMPTY_READOUT_TEXT_DEFAULT
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsEngineWarningData
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsTelemetryData
import kurou.kodriver.domain.iracingwindows.model.formatIracingWindowsEngineWarningReadoutText
import kurou.kodriver.domain.iracingwindows.model.formatIracingWindowsFfbOutputReadoutText
import kurou.kodriver.domain.iracingwindows.model.formatIracingWindowsIncidentPointReadoutText
import kurou.kodriver.domain.iracingwindows.model.formatIracingWindowsMyBestLapReadoutText
import kurou.kodriver.domain.iracingwindows.model.formatIracingWindowsRemainingFuelLapsReadoutText
import kurou.kodriver.domain.iracingwindows.model.formatIracingWindowsRemainingFuelReadoutText
import kurou.kodriver.domain.iracingwindows.model.iracingWindowsManualReadoutItemDefinitions
import kurou.kodriver.domain.model.IracingWindowsReadoutItemKey
import kurou.kodriver.domain.model.MANUAL_READOUT_SET_ITEM_MAX
import kurou.kodriver.domain.model.ManualReadoutSet
import kurou.kodriver.domain.model.joinManualReadoutTexts
import kurou.kodriver.domain.model.manualReadoutNoDataText
import kotlin.math.roundToInt

private const val MILLIS_PER_SECOND = 1000
private const val PERCENT_PER_RATIO = 100f
private const val FFB_OUTPUT_PERCENT_BELOW_CLIPPING_MAX = 99

/** iRacing の手動読み上げ項目を、セットの保存順に連結した1つの読み上げ文言へまとめる UseCase。自動読み上げの判定状態は変更しない。 */
public class DetermineIracingWindowsManualReadoutUseCase {
    /**
     * [lastTelemetry] は最後に受信した値、[freshTelemetry] はそのうち鮮度が有効なもの（未受信・鮮度切れは null）。
     * 自己ベストラップは値が変化するまで再送されない場合があるため [lastTelemetry] を使い、0以下（未計測）はデータ無しの文言にする。
     * エンジン警告は値が変化するまで再送されないため最後に受信した [engineWarning] を使い、[freshTelemetry] がないときは
     * データ無し、警告が出ていないときは「エンジン警告はありません」にする。
     * インシデントポイントは値が変化するまで再送されないため最後に受信した累計 [incidentPoints] を使い、
     * [freshTelemetry] がないか未受信ならデータ無しの文言にする。
     * 燃料残り周回数は [freshTelemetry] の残量を直近の有効な1周の消費量 [fuelConsumptionLiters] で割って切り捨て、
     * 1周未満は専用の文言にする。どちらかがないか、残量が0以下、1,000周を超える場合はデータ無しの文言にする。
     * FFB 出力は [freshTelemetry] の瞬間値を整数パーセントにし、クリッピング未満は99%を上限にする。
     * テレメトリがないか値が負・非有限ならデータ無しの文言にする。
     * 燃料残量は [freshTelemetry] を使い、0以下・100%超・非有限はデータ無しの文言にする。対応外の項目は含めない。
     * 開始音・ログ・優先度のキーは先頭の対応項目から決め、対応項目がなければ燃料残量のキーを使う。
     */
    public fun determineManualReadout(
        set: ManualReadoutSet,
        lastTelemetry: IracingWindowsTelemetryData?,
        freshTelemetry: IracingWindowsTelemetryData?,
        engineWarning: IracingWindowsEngineWarningData?,
        incidentPoints: Int?,
        fuelConsumptionLiters: Float?,
    ): IracingWindowsManualReadoutText {
        val supportedKeys = set.itemKeys.filter { it in iracingWindowsManualReadoutItemDefinitions }
        val texts =
            supportedKeys
                .take(MANUAL_READOUT_SET_ITEM_MAX)
                .map { itemKey ->
                    val template = set.itemTexts[itemKey]
                    when (itemKey) {
                        IracingWindowsReadoutItemKey.MyBestLap.Root.value -> {
                            myBestLapText(template, lastTelemetry)
                        }

                        IracingWindowsReadoutItemKey.EngineWarning.Root.value -> {
                            engineWarningText(template, engineWarning.takeIf { freshTelemetry != null })
                        }

                        IracingWindowsReadoutItemKey.IncidentPoint.Root.value -> {
                            incidentPointText(template, incidentPoints.takeIf { freshTelemetry != null })
                        }

                        IracingWindowsReadoutItemKey.RemainingFuelLaps.Root.value -> {
                            remainingFuelLapsText(template, freshTelemetry, fuelConsumptionLiters)
                        }

                        IracingWindowsReadoutItemKey.FfbClipping.Root.value -> {
                            ffbOutputText(template, freshTelemetry)
                        }

                        else -> {
                            remainingFuelText(template, freshTelemetry)
                        }
                    }
                }
        val eventKey =
            iracingWindowsManualReadoutItemDefinitions[supportedKeys.firstOrNull()]?.eventKey
                as? IracingWindowsReadoutItemKey
                ?: IracingWindowsReadoutItemKey.RemainingFuel.Root
        return IracingWindowsManualReadoutText(joinManualReadoutTexts(texts), eventKey)
    }

    private fun myBestLapText(
        savedTemplate: String?,
        telemetry: IracingWindowsTelemetryData?,
    ): String {
        val template = savedTemplate ?: IRACING_WINDOWS_MANUAL_READOUT_MY_BEST_LAP_TEXT_DEFAULT
        val lapTimeMs = telemetry?.let { (it.bestLapTimeSeconds * MILLIS_PER_SECOND).roundToInt() } ?: 0
        return when {
            template.isBlank() -> ""
            lapTimeMs <= 0 -> manualReadoutNoDataText("自己ベストラップ")
            else -> formatIracingWindowsMyBestLapReadoutText(template, lapTimeMs)
        }
    }

    private fun engineWarningText(
        savedTemplate: String?,
        engineWarning: IracingWindowsEngineWarningData?,
    ): String {
        val template = savedTemplate ?: IRACING_WINDOWS_MANUAL_READOUT_ENGINE_WARNING_TEXT_DEFAULT
        return when {
            template.isBlank() -> ""
            engineWarning == null -> manualReadoutNoDataText("エンジン警告")
            engineWarning.activeWarnings.isEmpty() -> "エンジン警告はありません"
            else -> formatIracingWindowsEngineWarningReadoutText(template, engineWarning.activeWarnings)
        }
    }

    private fun incidentPointText(
        savedTemplate: String?,
        points: Int?,
    ): String {
        val template = savedTemplate ?: IRACING_WINDOWS_MANUAL_READOUT_INCIDENT_POINT_TEXT_DEFAULT
        return when {
            template.isBlank() -> ""
            points == null -> manualReadoutNoDataText("インシデントポイント")
            else -> formatIracingWindowsIncidentPointReadoutText(template, points)
        }
    }

    private fun remainingFuelLapsText(
        savedTemplate: String?,
        telemetry: IracingWindowsTelemetryData?,
        consumptionLiters: Float?,
    ): String {
        val template = savedTemplate ?: IRACING_WINDOWS_MANUAL_READOUT_REMAINING_FUEL_LAPS_TEXT_DEFAULT
        val laps = remainingFuelLaps(telemetry, consumptionLiters)
        return when {
            template.isBlank() -> ""
            laps == null -> manualReadoutNoDataText("燃料残り周回数")
            laps == 0 -> IRACING_WINDOWS_REMAINING_FUEL_LAPS_EMPTY_READOUT_TEXT_DEFAULT
            else -> formatIracingWindowsRemainingFuelLapsReadoutText(template, laps)
        }
    }

    private fun remainingFuelLaps(
        telemetry: IracingWindowsTelemetryData?,
        consumptionLiters: Float?,
    ): Int? {
        val fuel = telemetry?.fuelLevelLiters?.takeIf { it.isFinite() && it > 0f }
        if (fuel == null || consumptionLiters == null) return null
        return (fuel / consumptionLiters).toInt().takeIf {
            it <= IRACING_WINDOWS_MANUAL_READOUT_REMAINING_FUEL_LAPS_MAX
        }
    }

    private fun ffbOutputText(
        savedTemplate: String?,
        telemetry: IracingWindowsTelemetryData?,
    ): String {
        val template = savedTemplate ?: IRACING_WINDOWS_MANUAL_READOUT_FFB_CLIPPING_TEXT_DEFAULT
        val ratio = telemetry?.steeringWheelPctTorque?.takeIf { it.isFinite() && it >= 0f }
        return when {
            template.isBlank() -> {
                ""
            }

            ratio == null -> {
                manualReadoutNoDataText("FFB出力")
            }

            else -> {
                val percent = (ratio * PERCENT_PER_RATIO).roundToInt()
                // クリッピング未満が四捨五入で100％になり、クリッピングと区別できなくならないようにする。
                val capped =
                    if (ratio < DetermineIracingWindowsFfbClippingReadoutUseCase.CLIPPING_THRESHOLD) {
                        percent.coerceAtMost(FFB_OUTPUT_PERCENT_BELOW_CLIPPING_MAX)
                    } else {
                        percent
                    }
                formatIracingWindowsFfbOutputReadoutText(template, capped)
            }
        }
    }

    private fun remainingFuelText(
        savedTemplate: String?,
        telemetry: IracingWindowsTelemetryData?,
    ): String {
        val template = savedTemplate ?: IRACING_WINDOWS_MANUAL_READOUT_REMAINING_FUEL_TEXT_DEFAULT
        val percent = telemetry?.let { it.fuelLevelPercent * PERCENT_PER_RATIO }
        return when {
            template.isBlank() -> {
                ""
            }

            percent == null || !percent.isFinite() || percent <= 0f || percent > PERCENT_PER_RATIO -> {
                manualReadoutNoDataText("燃料残量")
            }

            else -> {
                formatIracingWindowsRemainingFuelReadoutText(template, percent.roundToInt())
            }
        }
    }
}
