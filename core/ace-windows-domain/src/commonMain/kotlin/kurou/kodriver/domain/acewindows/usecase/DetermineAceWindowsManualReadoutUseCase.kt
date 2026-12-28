package kurou.kodriver.domain.acewindows.usecase

import kurou.kodriver.domain.acewindows.model.ACE_WINDOWS_REMAINING_FUEL_LAPS_EMPTY_READOUT_TEXT_DEFAULT
import kurou.kodriver.domain.acewindows.model.AceWindowsCarGapData
import kurou.kodriver.domain.acewindows.model.aceWindowsManualReadoutItemDefinitions
import kurou.kodriver.domain.acewindows.model.aceWindowsManualReadoutItemName
import kurou.kodriver.domain.acewindows.model.formatAceWindowsBrakeOverheatReadoutText
import kurou.kodriver.domain.acewindows.model.formatAceWindowsCarGapReadoutText
import kurou.kodriver.domain.acewindows.model.formatAceWindowsMyBestLapReadoutText
import kurou.kodriver.domain.acewindows.model.formatAceWindowsRemainingFuelLapsReadoutText
import kurou.kodriver.domain.acewindows.model.formatAceWindowsRemainingFuelReadoutText
import kurou.kodriver.domain.acewindows.model.formatAceWindowsTyreOverheatReadoutText
import kurou.kodriver.domain.engine.AceWindowsBrakeTemperatureCurrentValue
import kurou.kodriver.domain.engine.AceWindowsCarGapCurrentValue
import kurou.kodriver.domain.engine.AceWindowsManualReadoutText
import kurou.kodriver.domain.engine.AceWindowsMyBestLapCurrentValue
import kurou.kodriver.domain.engine.AceWindowsRemainingFuelCurrentValue
import kurou.kodriver.domain.engine.AceWindowsRemainingFuelLapsCurrentValue
import kurou.kodriver.domain.engine.AceWindowsTyreTemperatureCurrentValue
import kurou.kodriver.domain.engine.ReadoutTextEvent
import kurou.kodriver.domain.model.AceWindowsManualReadoutItem
import kurou.kodriver.domain.model.AceWindowsReadoutItemKey
import kurou.kodriver.domain.model.Celsius
import kurou.kodriver.domain.model.MANUAL_READOUT_SET_ITEM_MAX
import kurou.kodriver.domain.model.ManualReadoutValue
import kurou.kodriver.domain.model.WheelIndex
import kurou.kodriver.domain.model.joinManualReadoutTexts
import kurou.kodriver.domain.model.manualReadoutNoDataText

/** ACE の手動読み上げ項目を、セットの保存順に連結した1つの読み上げ文言へまとめる UseCase。 */
public class DetermineAceWindowsManualReadoutUseCase {
    /** セットの対応項目を保存順に連結し、自動読み上げの警告済み状態を維持する。 */
    public fun determineManualReadout(
        state: AceWindowsNarratorState,
        items: List<AceWindowsManualReadoutItem>,
    ): AceWindowsNarratorReadoutDecision {
        val supportedEvents = items.mapNotNull { manualCurrentValue(it) }.take(MANUAL_READOUT_SET_ITEM_MAX)
        // 開始音・ログ・優先度のキーは先頭の対応項目から決める。対応項目がなければ燃料残量のキーを使う。
        val firstKey = items.firstOrNull { it.key in aceWindowsManualReadoutItemDefinitions }?.key
        val key =
            aceWindowsManualReadoutItemDefinitions[firstKey]?.eventKey as? AceWindowsReadoutItemKey
                ?: AceWindowsReadoutItemKey.RemainingFuel.Root
        val text = joinManualReadoutTexts(supportedEvents.map { event -> event.resolvedText ?: event.narratedText })
        return AceWindowsNarratorReadoutDecision(
            state = state,
            events = listOf(AceWindowsManualReadoutText(key, text)),
        )
    }

    /** 手動読み上げの対応外キーは null を返し、セットの件数や読み上げ文言に含めない。 */
    private fun manualCurrentValue(item: AceWindowsManualReadoutItem): ReadoutTextEvent? =
        when (item.key) {
            AceWindowsReadoutItemKey.RemainingFuel.Root.value -> manualRemainingFuelValue(item)
            AceWindowsReadoutItemKey.RemainingFuelLaps.Root.value -> manualRemainingFuelLapsValue(item)
            AceWindowsReadoutItemKey.MyBestLap.Root.value -> manualMyBestLapValue(item)
            AceWindowsReadoutItemKey.TyreTemperature.Root.value -> manualTyreTemperatureValue(item)
            AceWindowsReadoutItemKey.BrakeTemperature.Root.value -> manualBrakeTemperatureValue(item)
            AceWindowsReadoutItemKey.CarGap.Root.value -> manualCarGapValue(item)
            else -> null
        }

    private fun manualTyreTemperatureValue(item: AceWindowsManualReadoutItem): ReadoutTextEvent {
        val data = item.value as? ManualReadoutValue.WheelCelsius
        val celsius = data?.value ?: 0
        val wheel = data?.wheel ?: WheelIndex.FRONT_LEFT
        val event =
            AceWindowsTyreTemperatureCurrentValue(
                celsius,
                wheel,
                formatAceWindowsTyreOverheatReadoutText(item.textTemplate, wheel, celsius),
            )
        return withManualNoDataText(item, event, data != null)
    }

    private fun manualMyBestLapValue(item: AceWindowsManualReadoutItem): ReadoutTextEvent {
        val data = (item.value as? ManualReadoutValue.LapTimeMs)?.value
        val lapTimeMs = data ?: 0
        val event =
            AceWindowsMyBestLapCurrentValue(
                lapTimeMs,
                formatAceWindowsMyBestLapReadoutText(item.textTemplate, lapTimeMs),
            )
        return withManualNoDataText(item, event, data != null)
    }

    private fun manualRemainingFuelValue(item: AceWindowsManualReadoutItem): ReadoutTextEvent {
        val data = (item.value as? ManualReadoutValue.Percent)?.value
        val value = data ?: 0
        val event =
            AceWindowsRemainingFuelCurrentValue(
                value,
                formatAceWindowsRemainingFuelReadoutText(item.textTemplate, value),
            )
        return withManualNoDataText(item, event, data != null)
    }

    private fun manualRemainingFuelLapsValue(item: AceWindowsManualReadoutItem): ReadoutTextEvent {
        val data = (item.value as? ManualReadoutValue.RemainingLaps)?.value
        val laps = data ?: 0
        val event =
            AceWindowsRemainingFuelLapsCurrentValue(
                laps,
                if (laps <= 0) {
                    ACE_WINDOWS_REMAINING_FUEL_LAPS_EMPTY_READOUT_TEXT_DEFAULT
                } else {
                    formatAceWindowsRemainingFuelLapsReadoutText(item.textTemplate, laps)
                },
            )
        return withManualNoDataText(item, event, data != null)
    }

    private fun manualBrakeTemperatureValue(item: AceWindowsManualReadoutItem): ReadoutTextEvent {
        val data = item.value as? ManualReadoutValue.WheelCelsius
        val celsius = data?.value ?: 0
        val wheel = data?.wheel ?: WheelIndex.FRONT_LEFT
        val event =
            AceWindowsBrakeTemperatureCurrentValue(
                celsius,
                wheel,
                formatAceWindowsBrakeOverheatReadoutText(item.textTemplate, wheel, celsius),
            )
        return withManualNoDataText(item, event, data != null)
    }

    /** 前後車ギャップは前後2つの値を [AceWindowsManualReadoutItem.gap] で受け取る。未受信・鮮度切れ（null）はデータなし。 */
    private fun manualCarGapValue(item: AceWindowsManualReadoutItem): ReadoutTextEvent {
        val data = item.gap
        val event =
            AceWindowsCarGapCurrentValue(
                data ?: AceWindowsCarGapData(0f, 0f),
                data?.let { formatAceWindowsCarGapReadoutText(item.textTemplate, it) },
            )
        return withManualNoDataText(item, event, data != null)
    }

    private fun withManualNoDataText(
        item: AceWindowsManualReadoutItem,
        event: ReadoutTextEvent,
        hasData: Boolean,
    ): ReadoutTextEvent =
        when {
            item.textTemplate.isBlank() -> {
                event.withResolvedText("")
            }

            !hasData -> {
                event.withResolvedText(manualReadoutNoDataText(aceWindowsManualReadoutItemName(item.key)))
            }

            else -> {
                event
            }
        }
}
