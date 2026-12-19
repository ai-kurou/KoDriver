package kurou.kodriver.domain.lmuwindows.usecase

import kurou.kodriver.domain.engine.LmuWindowsManualReadoutText
import kurou.kodriver.domain.lmuwindows.model.LMU_WINDOWS_MANUAL_READOUT_FUEL_LAPS_EMPTY_TEXT_DEFAULT
import kurou.kodriver.domain.lmuwindows.model.LMU_WINDOWS_MANUAL_READOUT_REMAINING_LAPS_MAX
import kurou.kodriver.domain.lmuwindows.model.LMU_WINDOWS_MANUAL_READOUT_REMAINING_LAPS_MAX_ROUNDING_TOLERANCE
import kurou.kodriver.domain.lmuwindows.model.LMU_WINDOWS_MANUAL_READOUT_TYRE_WEAR_LAPS_EMPTY_TEXT_DEFAULT
import kurou.kodriver.domain.lmuwindows.model.LMU_WINDOWS_MANUAL_READOUT_VIRTUAL_ENERGY_LAPS_EMPTY_TEXT_DEFAULT
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsClassCarGapData
import kurou.kodriver.domain.lmuwindows.model.formatClassCarGapSeconds
import kurou.kodriver.domain.lmuwindows.model.formatLmuWindowsBrakeOverheatReadoutText
import kurou.kodriver.domain.lmuwindows.model.formatLmuWindowsBrakeWearWarningReadoutText
import kurou.kodriver.domain.lmuwindows.model.formatLmuWindowsClassCarGapReadoutText
import kurou.kodriver.domain.lmuwindows.model.formatLmuWindowsFfbOutputReadoutText
import kurou.kodriver.domain.lmuwindows.model.formatLmuWindowsMyBestLapReadoutText
import kurou.kodriver.domain.lmuwindows.model.formatLmuWindowsPitTimingReadoutText
import kurou.kodriver.domain.lmuwindows.model.formatLmuWindowsRemainingFuelReadoutText
import kurou.kodriver.domain.lmuwindows.model.formatLmuWindowsRemainingVirtualEnergyReadoutText
import kurou.kodriver.domain.lmuwindows.model.formatLmuWindowsTyreOverheatReadoutText
import kurou.kodriver.domain.lmuwindows.model.formatLmuWindowsTyreWearWarningReadoutText
import kurou.kodriver.domain.lmuwindows.model.lmuWindowsManualReadoutItemDefinitions
import kurou.kodriver.domain.lmuwindows.model.lmuWindowsManualReadoutItemKeys
import kurou.kodriver.domain.lmuwindows.model.lmuWindowsManualReadoutItemName
import kurou.kodriver.domain.model.LmuWindowsManualReadoutItem
import kurou.kodriver.domain.model.LmuWindowsManualReadoutValue
import kurou.kodriver.domain.model.LmuWindowsReadoutItemKey
import kurou.kodriver.domain.model.MANUAL_READOUT_SET_ITEM_MAX
import kurou.kodriver.domain.model.isLmuWindowsManualReadoutClassCarGapItem
import kurou.kodriver.domain.model.joinManualReadoutTexts
import kurou.kodriver.domain.model.manualReadoutNoDataText
import kotlin.math.roundToInt

private const val LMU_WINDOWS_PERCENTAGE_SCALE = 100.0
private const val FFB_OUTPUT_PERCENT_BELOW_CLIPPING_MAX = 99

public class DetermineLmuWindowsManualReadoutUseCase {
    /** 対応項目の現在値を保存順に連結し、警告済み状態を維持する。 */
    public fun determineManualReadout(
        state: LmuWindowsNarratorState,
        items: List<LmuWindowsManualReadoutItem>,
    ): LmuWindowsNarratorReadoutDecision {
        val supportedItems =
            items.filter { it.key in lmuWindowsManualReadoutItemKeys() }.take(MANUAL_READOUT_SET_ITEM_MAX)
        val firstKey = supportedItems.firstOrNull()?.key
        val key =
            lmuWindowsManualReadoutItemDefinitions[firstKey]?.eventKey as? LmuWindowsReadoutItemKey
                ?: LmuWindowsReadoutItemKey.RemainingVirtualEnergy.Root
        val text = joinManualReadoutTexts(supportedItems.map { item -> manualReadoutItemText(item) })
        return LmuWindowsNarratorReadoutDecision(
            state = state,
            events = listOf(LmuWindowsManualReadoutText(key, text)),
        )
    }

    /** 自動判定の条件や状態を変更せず、蓄積済みのエネルギー消費量から残り周回数を読む。 */
    public fun manualPitTimingVirtualEnergyRemainingLaps(state: LmuWindowsNarratorState): Int? =
        manualPitTimingRemainingLaps(state.pitTimingVirtualEnergy.trackingState)

    /** 自動判定の条件や状態を変更せず、蓄積済みのタイヤ摩耗量から残り周回数を読む。 */
    public fun manualPitTimingTyreWearRemainingLaps(state: LmuWindowsNarratorState): Int? =
        manualPitTimingRemainingLaps(state.pitTimingTyreWear.trackingState)

    /** 自動判定の条件や状態を変更せず、蓄積済みの燃料消費量から残り周回数を読む。 */
    public fun manualFuelRemainingLaps(state: LmuWindowsNarratorState): Int? =
        manualPitTimingRemainingLaps(state.pitTimingFuel.trackingState)

    private fun manualPitTimingRemainingLaps(tracking: LmuWindowsPitTimingTrackingState): Int? {
        if (tracking.currentLap == -1) return null
        val consumption = tracking.lastValidLapConsumption ?: return null
        if (!consumption.isFinite() || consumption <= 0.0) return null
        if (!tracking.currentValue.isFinite() || tracking.currentValue < 0.0) return null
        val remainingLaps = tracking.currentValue / consumption
        if (!remainingLaps.isFinite()) return null
        val maximumLaps = LMU_WINDOWS_MANUAL_READOUT_REMAINING_LAPS_MAX.toDouble()
        if (remainingLaps > maximumLaps) {
            val roundingExcess = remainingLaps - maximumLaps
            if (roundingExcess > LMU_WINDOWS_MANUAL_READOUT_REMAINING_LAPS_MAX_ROUNDING_TOLERANCE) return null
            return LMU_WINDOWS_MANUAL_READOUT_REMAINING_LAPS_MAX
        }
        return remainingLaps.toInt()
    }

    private fun isManualRemainingLapsItem(key: String): Boolean =
        key == LmuWindowsReadoutItemKey.PitTiming.VirtualEnergy.value ||
            key == LmuWindowsReadoutItemKey.PitTiming.TyreWear.value ||
            key == LmuWindowsReadoutItemKey.RemainingFuel.Laps.value

    private fun manualRemainingLapsText(
        item: LmuWindowsManualReadoutItem,
        remainingLaps: Int,
    ): String? =
        remainingLaps.takeIf { it >= 0 }?.let {
            if (it == 0 && item.textTemplate.isNotBlank()) {
                if (item.key == LmuWindowsReadoutItemKey.PitTiming.TyreWear.value) {
                    LMU_WINDOWS_MANUAL_READOUT_TYRE_WEAR_LAPS_EMPTY_TEXT_DEFAULT
                } else if (item.key == LmuWindowsReadoutItemKey.RemainingFuel.Laps.value) {
                    LMU_WINDOWS_MANUAL_READOUT_FUEL_LAPS_EMPTY_TEXT_DEFAULT
                } else {
                    LMU_WINDOWS_MANUAL_READOUT_VIRTUAL_ENERGY_LAPS_EMPTY_TEXT_DEFAULT
                }
            } else {
                formatLmuWindowsPitTimingReadoutText(item.textTemplate, it)
            }
        }

    /**
     * クラス内前後車とのギャップの文。前方の後に後方を読む。先頭・最後尾は固定文言（空欄テンプレートは空文字）。
     * 先頭・最後尾でない側の秒差が欠けている・不正な場合は null（データ無し）にする。
     */
    private fun manualClassCarGapText(
        item: LmuWindowsManualReadoutItem,
        data: LmuWindowsClassCarGapData,
    ): String? {
        val isTop = data.classPosition == 1
        val isLast = data.classPosition != null && data.classPosition == data.classVehicleCount
        // 先頭・最後尾は車なし（null）として固定文言に置き換える。それ以外の欠けた秒差はデータ無しにする。
        val aheadSeconds = if (isTop) null else formattedClassCarGapSeconds(data.gapAheadSeconds)
        val behindSeconds = if (isLast) null else formattedClassCarGapSeconds(data.gapBehindSeconds)
        if (!isTop && aheadSeconds == null) return null
        if (!isLast && behindSeconds == null) return null
        if (item.textTemplate.isBlank()) return ""
        return formatLmuWindowsClassCarGapReadoutText(item.textTemplate, aheadSeconds, behindSeconds)
    }

    private fun formattedClassCarGapSeconds(seconds: Double?): String? =
        seconds?.takeIf { it.isFinite() && it >= 0.0 }?.let(::formatClassCarGapSeconds)

    /** 項目キーと値の種別が対応しない場合や値が無い場合は null（データ無し）にする。 */
    private fun manualReadoutItemText(item: LmuWindowsManualReadoutItem): String {
        val text =
            when (val value = item.value) {
                is LmuWindowsManualReadoutValue.Ratio -> {
                    manualRatioText(item, value.value)
                }

                is LmuWindowsManualReadoutValue.FfbOutputRatio -> {
                    manualFfbOutputText(item, value.value)
                }

                is LmuWindowsManualReadoutValue.WheelRatio -> {
                    manualWheelRatioText(item, value)
                }

                is LmuWindowsManualReadoutValue.WheelCelsius -> {
                    manualWheelCelsiusText(item, value)
                }

                is LmuWindowsManualReadoutValue.LapTimeMs -> {
                    manualLapTimeText(item, value.value)
                }

                is LmuWindowsManualReadoutValue.RemainingLaps -> {
                    manualRemainingLapsText(item, value.value).takeIf { isManualRemainingLapsItem(item.key) }
                }

                is LmuWindowsManualReadoutValue.ClassCarGap -> {
                    manualClassCarGapText(
                        item,
                        value.data,
                    ).takeIf { isLmuWindowsManualReadoutClassCarGapItem(item.key) }
                }

                null -> {
                    null
                }
            }
        return text ?: manualReadoutNoDataText(lmuWindowsManualReadoutItemName(item.key))
    }

    private fun manualFfbOutputText(
        item: LmuWindowsManualReadoutItem,
        ratio: Double,
    ): String? =
        ratio
            .takeIf { it.isFinite() && item.key == LmuWindowsReadoutItemKey.FfbClipping.Root.value }
            ?.let {
                val percent = (it * LMU_WINDOWS_PERCENTAGE_SCALE).roundToInt()
                // クリッピング未満（1.0 未満）が四捨五入で100％になり、クリッピングと区別できなくならないようにする。
                val capped = if (it < 1.0) percent.coerceAtMost(FFB_OUTPUT_PERCENT_BELOW_CLIPPING_MAX) else percent
                formatLmuWindowsFfbOutputReadoutText(item.textTemplate, capped)
            }

    private fun manualLapTimeText(
        item: LmuWindowsManualReadoutItem,
        lapTimeMs: Long,
    ): String? =
        lapTimeMs
            .takeIf { it > 0 && item.key == LmuWindowsReadoutItemKey.MyBestLap.Root.value }
            ?.let { formatLmuWindowsMyBestLapReadoutText(item.textTemplate, it) }

    private fun manualWheelCelsiusText(
        item: LmuWindowsManualReadoutItem,
        value: LmuWindowsManualReadoutValue.WheelCelsius,
    ): String? =
        when (item.key) {
            LmuWindowsReadoutItemKey.TyreTemperature.Root.value -> {
                formatLmuWindowsTyreOverheatReadoutText(item.textTemplate, value.wheel, value.value.roundToInt())
            }

            LmuWindowsReadoutItemKey.BrakeTemperature.Root.value -> {
                formatLmuWindowsBrakeOverheatReadoutText(item.textTemplate, value.wheel, value.value.roundToInt())
            }

            else -> {
                null
            }
        }

    private fun manualWheelRatioText(
        item: LmuWindowsManualReadoutItem,
        value: LmuWindowsManualReadoutValue.WheelRatio,
    ): String? =
        value.value
            .takeIf { it.isFinite() }
            ?.let { (it * LMU_WINDOWS_PERCENTAGE_SCALE).roundToInt() }
            ?.let { percent ->
                when (item.key) {
                    LmuWindowsReadoutItemKey.TyreWear.Root.value -> {
                        formatLmuWindowsTyreWearWarningReadoutText(item.textTemplate, value.wheel, percent)
                    }

                    LmuWindowsReadoutItemKey.BrakeWear.Root.value -> {
                        formatLmuWindowsBrakeWearWarningReadoutText(item.textTemplate, value.wheel, percent)
                    }

                    else -> {
                        null
                    }
                }
            }

    private fun manualRatioText(
        item: LmuWindowsManualReadoutItem,
        ratio: Double,
    ): String? {
        if (!ratio.isFinite()) return null
        val percentage = (ratio * LMU_WINDOWS_PERCENTAGE_SCALE).roundToInt()
        return when (item.key) {
            LmuWindowsReadoutItemKey.RemainingFuel.Root.value -> {
                formatLmuWindowsRemainingFuelReadoutText(item.textTemplate, percentage)
            }

            LmuWindowsReadoutItemKey.RemainingVirtualEnergy.Root.value -> {
                formatLmuWindowsRemainingVirtualEnergyReadoutText(item.textTemplate, percentage)
            }

            else -> {
                null
            }
        }
    }
}
