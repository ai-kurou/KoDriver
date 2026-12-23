package kurou.kodriver.domain.iracingwindows.usecase

import kurou.kodriver.domain.engine.IracingWindowsFlagSpeechEvent
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsFlagData
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsFlagReadoutTextKey
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsFlagType
import kurou.kodriver.domain.model.IracingWindowsReadoutItemKey
import kurou.kodriver.domain.model.ReadoutItemKey
import kurou.kodriver.domain.model.readoutEnabled

/** iRacing のフラッグ状態の変化から、今回読み上げるべき音声イベントを決定する UseCase。 */
public class DetermineIracingWindowsFlagReadoutUseCase {
    /**
     * [previous] から [current] で新しく立ったフラッグだけを読み上げる。
     * 黄旗の点灯・振動、コーションの点灯・振動は同じフラッグとして扱い、点灯から振動への切り替えでは読み上げない。
     * 初回（[previous] が null）・フラッグ項目全体が無効・個別のフラッグが無効な場合は読み上げない。
     */
    public fun determineFlag(
        previous: IracingWindowsFlagData?,
        current: IracingWindowsFlagData,
        enabledStates: Map<ReadoutItemKey, Boolean>,
    ): List<IracingWindowsFlagSpeechEvent> {
        if (previous == null) return emptyList()
        if (!enabledStates.readoutEnabled(IracingWindowsReadoutItemKey.Flag.Root)) return emptyList()
        val before = previous.readoutFlags()
        return current
            .readoutFlags()
            .filter { it !in before }
            .filter { enabledStates.readoutEnabled(ITEM_KEYS.getValue(it)) }
            .map { IracingWindowsFlagSpeechEvent(it) }
    }

    /** 立っているフラッグを、読み上げ文言のキー（列挙順）に畳み込む。 */
    private fun IracingWindowsFlagData.readoutFlags(): List<IracingWindowsFlagReadoutTextKey> {
        val keys = activeFlags.map { TEXT_KEYS.getValue(it) }.toSet()
        return IracingWindowsFlagReadoutTextKey.entries.filter { it in keys }
    }

    private companion object {
        /** 黄旗の点灯・振動、コーションの点灯・振動は、それぞれ同じ文言キーに対応させる。 */
        val TEXT_KEYS: Map<IracingWindowsFlagType, IracingWindowsFlagReadoutTextKey> =
            mapOf(
                IracingWindowsFlagType.CHECKERED to IracingWindowsFlagReadoutTextKey.CHECKERED,
                IracingWindowsFlagType.WHITE to IracingWindowsFlagReadoutTextKey.WHITE,
                IracingWindowsFlagType.GREEN to IracingWindowsFlagReadoutTextKey.GREEN,
                IracingWindowsFlagType.YELLOW to IracingWindowsFlagReadoutTextKey.YELLOW,
                IracingWindowsFlagType.YELLOW_WAVING to IracingWindowsFlagReadoutTextKey.YELLOW,
                IracingWindowsFlagType.RED to IracingWindowsFlagReadoutTextKey.RED,
                IracingWindowsFlagType.BLUE to IracingWindowsFlagReadoutTextKey.BLUE,
                IracingWindowsFlagType.DEBRIS to IracingWindowsFlagReadoutTextKey.DEBRIS,
                IracingWindowsFlagType.CAUTION to IracingWindowsFlagReadoutTextKey.CAUTION,
                IracingWindowsFlagType.CAUTION_WAVING to IracingWindowsFlagReadoutTextKey.CAUTION,
                IracingWindowsFlagType.BLACK to IracingWindowsFlagReadoutTextKey.BLACK,
                IracingWindowsFlagType.DISQUALIFY to IracingWindowsFlagReadoutTextKey.DISQUALIFY,
                IracingWindowsFlagType.REPAIR to IracingWindowsFlagReadoutTextKey.REPAIR,
            )

        val ITEM_KEYS: Map<IracingWindowsFlagReadoutTextKey, ReadoutItemKey> =
            mapOf(
                IracingWindowsFlagReadoutTextKey.CHECKERED to IracingWindowsReadoutItemKey.Flag.CheckeredFlag,
                IracingWindowsFlagReadoutTextKey.WHITE to IracingWindowsReadoutItemKey.Flag.WhiteFlag,
                IracingWindowsFlagReadoutTextKey.GREEN to IracingWindowsReadoutItemKey.Flag.GreenFlag,
                IracingWindowsFlagReadoutTextKey.YELLOW to IracingWindowsReadoutItemKey.Flag.YellowFlag,
                IracingWindowsFlagReadoutTextKey.RED to IracingWindowsReadoutItemKey.Flag.RedFlag,
                IracingWindowsFlagReadoutTextKey.BLUE to IracingWindowsReadoutItemKey.Flag.BlueFlag,
                IracingWindowsFlagReadoutTextKey.DEBRIS to IracingWindowsReadoutItemKey.Flag.DebrisFlag,
                IracingWindowsFlagReadoutTextKey.CAUTION to IracingWindowsReadoutItemKey.Flag.CautionFlag,
                IracingWindowsFlagReadoutTextKey.BLACK to IracingWindowsReadoutItemKey.Flag.BlackFlag,
                IracingWindowsFlagReadoutTextKey.DISQUALIFY to IracingWindowsReadoutItemKey.Flag.DisqualifyFlag,
                IracingWindowsFlagReadoutTextKey.REPAIR to IracingWindowsReadoutItemKey.Flag.RepairFlag,
            )
    }
}
