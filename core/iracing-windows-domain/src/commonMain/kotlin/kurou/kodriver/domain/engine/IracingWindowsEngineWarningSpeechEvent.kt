package kurou.kodriver.domain.engine

import kurou.kodriver.domain.iracingwindows.model.IRACING_WINDOWS_FUEL_PRESSURE_WARNING_READOUT_TEXT_DEFAULT
import kurou.kodriver.domain.iracingwindows.model.IRACING_WINDOWS_OIL_PRESSURE_WARNING_READOUT_TEXT_DEFAULT
import kurou.kodriver.domain.iracingwindows.model.IRACING_WINDOWS_OIL_TEMPERATURE_WARNING_READOUT_TEXT_DEFAULT
import kurou.kodriver.domain.iracingwindows.model.IRACING_WINDOWS_WATER_TEMPERATURE_WARNING_READOUT_TEXT_DEFAULT
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsEngineWarningType
import kurou.kodriver.domain.model.IracingWindowsReadoutItemKey
import kurou.kodriver.domain.model.ReadoutItemKey

/**
 * iRacing のエンジン警告の読み上げイベント。[warning] ごとの保存文言を発話する。
 * 優先度・キュー・開始音の判定は、種類ごとのキーではなく [IracingWindowsReadoutItemKey.EngineWarning.Root] で行う。
 * [resolvedText] は判定時に解決済みの文言で、キュー待機中に設定が変わってもログと発話を一致させる。
 */
public data class IracingWindowsEngineWarningSpeechEvent(
    val warning: IracingWindowsEngineWarningType,
    override val resolvedText: String? = null,
) : ReadoutTextEvent {
    override val readoutItemKey: ReadoutItemKey = IracingWindowsReadoutItemKey.EngineWarning.Root
    override val narratedText: String =
        when (warning) {
            IracingWindowsEngineWarningType.WATER_TEMPERATURE -> {
                IRACING_WINDOWS_WATER_TEMPERATURE_WARNING_READOUT_TEXT_DEFAULT
            }

            IracingWindowsEngineWarningType.FUEL_PRESSURE -> {
                IRACING_WINDOWS_FUEL_PRESSURE_WARNING_READOUT_TEXT_DEFAULT
            }

            IracingWindowsEngineWarningType.OIL_PRESSURE -> {
                IRACING_WINDOWS_OIL_PRESSURE_WARNING_READOUT_TEXT_DEFAULT
            }

            IracingWindowsEngineWarningType.OIL_TEMPERATURE -> {
                IRACING_WINDOWS_OIL_TEMPERATURE_WARNING_READOUT_TEXT_DEFAULT
            }
        }

    override fun withResolvedText(text: String): IracingWindowsEngineWarningSpeechEvent = copy(resolvedText = text)
}
