package kurou.kodriver.domain.engine

import kurou.kodriver.domain.iracingwindows.model.IRACING_WINDOWS_BLACK_FLAG_READOUT_TEXT_DEFAULT
import kurou.kodriver.domain.iracingwindows.model.IRACING_WINDOWS_BLUE_FLAG_READOUT_TEXT_DEFAULT
import kurou.kodriver.domain.iracingwindows.model.IRACING_WINDOWS_CAUTION_FLAG_READOUT_TEXT_DEFAULT
import kurou.kodriver.domain.iracingwindows.model.IRACING_WINDOWS_CHECKERED_FLAG_READOUT_TEXT_DEFAULT
import kurou.kodriver.domain.iracingwindows.model.IRACING_WINDOWS_DEBRIS_FLAG_READOUT_TEXT_DEFAULT
import kurou.kodriver.domain.iracingwindows.model.IRACING_WINDOWS_DISQUALIFY_FLAG_READOUT_TEXT_DEFAULT
import kurou.kodriver.domain.iracingwindows.model.IRACING_WINDOWS_GREEN_FLAG_READOUT_TEXT_DEFAULT
import kurou.kodriver.domain.iracingwindows.model.IRACING_WINDOWS_RED_FLAG_READOUT_TEXT_DEFAULT
import kurou.kodriver.domain.iracingwindows.model.IRACING_WINDOWS_REPAIR_FLAG_READOUT_TEXT_DEFAULT
import kurou.kodriver.domain.iracingwindows.model.IRACING_WINDOWS_WHITE_FLAG_READOUT_TEXT_DEFAULT
import kurou.kodriver.domain.iracingwindows.model.IRACING_WINDOWS_YELLOW_FLAG_READOUT_TEXT_DEFAULT
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsFlagReadoutTextKey
import kurou.kodriver.domain.model.IracingWindowsReadoutItemKey
import kurou.kodriver.domain.model.ReadoutItemKey

/**
 * iRacing のフラッグ読み上げイベント。[flag] ごとの保存文言を発話する。
 * 優先度・キュー・開始音の判定は、フラッグ個別のキーではなくトップレベルの [IracingWindowsReadoutItemKey.Flag.Root] で行う。
 * [resolvedText] は判定時に解決済みの文言で、キュー待機中に設定が変わってもログと発話を一致させる。
 */
public data class IracingWindowsFlagSpeechEvent(
    val flag: IracingWindowsFlagReadoutTextKey,
    override val resolvedText: String? = null,
) : ReadoutTextEvent {
    override val readoutItemKey: ReadoutItemKey = IracingWindowsReadoutItemKey.Flag.Root
    override val narratedText: String = flag.defaultText()

    override fun withResolvedText(text: String): IracingWindowsFlagSpeechEvent = copy(resolvedText = text)
}

private fun IracingWindowsFlagReadoutTextKey.defaultText(): String = IRACING_FLAG_DEFAULT_TEXTS.getValue(this)

private val IRACING_FLAG_DEFAULT_TEXTS: Map<IracingWindowsFlagReadoutTextKey, String> =
    mapOf(
        IracingWindowsFlagReadoutTextKey.CHECKERED to IRACING_WINDOWS_CHECKERED_FLAG_READOUT_TEXT_DEFAULT,
        IracingWindowsFlagReadoutTextKey.WHITE to IRACING_WINDOWS_WHITE_FLAG_READOUT_TEXT_DEFAULT,
        IracingWindowsFlagReadoutTextKey.GREEN to IRACING_WINDOWS_GREEN_FLAG_READOUT_TEXT_DEFAULT,
        IracingWindowsFlagReadoutTextKey.YELLOW to IRACING_WINDOWS_YELLOW_FLAG_READOUT_TEXT_DEFAULT,
        IracingWindowsFlagReadoutTextKey.RED to IRACING_WINDOWS_RED_FLAG_READOUT_TEXT_DEFAULT,
        IracingWindowsFlagReadoutTextKey.BLUE to IRACING_WINDOWS_BLUE_FLAG_READOUT_TEXT_DEFAULT,
        IracingWindowsFlagReadoutTextKey.DEBRIS to IRACING_WINDOWS_DEBRIS_FLAG_READOUT_TEXT_DEFAULT,
        IracingWindowsFlagReadoutTextKey.CAUTION to IRACING_WINDOWS_CAUTION_FLAG_READOUT_TEXT_DEFAULT,
        IracingWindowsFlagReadoutTextKey.BLACK to IRACING_WINDOWS_BLACK_FLAG_READOUT_TEXT_DEFAULT,
        IracingWindowsFlagReadoutTextKey.DISQUALIFY to IRACING_WINDOWS_DISQUALIFY_FLAG_READOUT_TEXT_DEFAULT,
        IracingWindowsFlagReadoutTextKey.REPAIR to IRACING_WINDOWS_REPAIR_FLAG_READOUT_TEXT_DEFAULT,
    )
