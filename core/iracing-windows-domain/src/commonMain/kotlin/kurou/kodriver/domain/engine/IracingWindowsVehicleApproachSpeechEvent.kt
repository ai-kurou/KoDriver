package kurou.kodriver.domain.engine

import kurou.kodriver.domain.iracingwindows.model.IRACING_WINDOWS_VEHICLE_APPROACH_LEFT_READOUT_TEXT_DEFAULT
import kurou.kodriver.domain.iracingwindows.model.IRACING_WINDOWS_VEHICLE_APPROACH_LEFT_RIGHT_READOUT_TEXT_DEFAULT
import kurou.kodriver.domain.iracingwindows.model.IRACING_WINDOWS_VEHICLE_APPROACH_RIGHT_READOUT_TEXT_DEFAULT
import kurou.kodriver.domain.iracingwindows.model.IRACING_WINDOWS_VEHICLE_APPROACH_SUSTAINED_LEFT_READOUT_TEXT_DEFAULT
import kurou.kodriver.domain.iracingwindows.model.IRACING_WINDOWS_VEHICLE_APPROACH_SUSTAINED_RIGHT_READOUT_TEXT_DEFAULT
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsVehicleApproachReadoutTextKey
import kurou.kodriver.domain.model.IracingWindowsReadoutItemKey
import kurou.kodriver.domain.model.ReadoutItemKey

/**
 * iRacing の車両接近読み上げイベント。[situation] ごとの保存文言を発話する。
 * [resolvedText] は判定時に解決済みの文言で、キュー待機中に設定が変わってもログと発話を一致させる。
 */
public data class IracingWindowsVehicleApproachSpeechEvent(
    val situation: IracingWindowsVehicleApproachReadoutTextKey,
    override val resolvedText: String? = null,
) : ReadoutTextEvent {
    override val readoutItemKey: ReadoutItemKey = IracingWindowsReadoutItemKey.VehicleApproach.Root
    override val narratedText: String = situation.defaultText()

    override fun withResolvedText(text: String): IracingWindowsVehicleApproachSpeechEvent = copy(resolvedText = text)
}

private fun IracingWindowsVehicleApproachReadoutTextKey.defaultText(): String =
    when (this) {
        IracingWindowsVehicleApproachReadoutTextKey.LEFT -> {
            IRACING_WINDOWS_VEHICLE_APPROACH_LEFT_READOUT_TEXT_DEFAULT
        }

        IracingWindowsVehicleApproachReadoutTextKey.RIGHT -> {
            IRACING_WINDOWS_VEHICLE_APPROACH_RIGHT_READOUT_TEXT_DEFAULT
        }

        IracingWindowsVehicleApproachReadoutTextKey.LEFT_RIGHT -> {
            IRACING_WINDOWS_VEHICLE_APPROACH_LEFT_RIGHT_READOUT_TEXT_DEFAULT
        }

        IracingWindowsVehicleApproachReadoutTextKey.SUSTAINED_LEFT -> {
            IRACING_WINDOWS_VEHICLE_APPROACH_SUSTAINED_LEFT_READOUT_TEXT_DEFAULT
        }

        IracingWindowsVehicleApproachReadoutTextKey.SUSTAINED_RIGHT -> {
            IRACING_WINDOWS_VEHICLE_APPROACH_SUSTAINED_RIGHT_READOUT_TEXT_DEFAULT
        }
    }
