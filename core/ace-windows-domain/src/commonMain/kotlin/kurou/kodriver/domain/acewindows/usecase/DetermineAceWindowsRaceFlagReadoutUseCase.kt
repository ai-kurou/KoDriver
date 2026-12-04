package kurou.kodriver.domain.acewindows.usecase

import kurou.kodriver.domain.acewindows.model.AceWindowsFlagData
import kurou.kodriver.domain.acewindows.model.AceWindowsFlagType
import kurou.kodriver.domain.engine.AceWindowsBlackFlag
import kurou.kodriver.domain.engine.AceWindowsBlackWhiteFlag
import kurou.kodriver.domain.engine.AceWindowsBlueFlag
import kurou.kodriver.domain.engine.AceWindowsCheckeredFlag
import kurou.kodriver.domain.engine.AceWindowsGreenFlag
import kurou.kodriver.domain.engine.AceWindowsOrangeCircleFlag
import kurou.kodriver.domain.engine.AceWindowsRedFlag
import kurou.kodriver.domain.engine.AceWindowsRedYellowStripesFlag
import kurou.kodriver.domain.engine.AceWindowsWhiteFlag
import kurou.kodriver.domain.engine.AceWindowsYellowFlag
import kurou.kodriver.domain.engine.ReadoutTextEvent
import kurou.kodriver.domain.model.AceWindowsReadoutItemKey
import kurou.kodriver.domain.model.ReadoutItemKey
import kurou.kodriver.domain.model.readoutEnabled

/** ACE のフラッグ状態の変化から、今回読み上げるべき音声イベントを決定する UseCase。 */
public class DetermineAceWindowsRaceFlagReadoutUseCase {
    public fun determineFlag(
        state: AceWindowsNarratorState,
        data: AceWindowsFlagData,
        settings: AceWindowsNarratorReadoutSettings,
    ): AceWindowsNarratorReadoutDecision {
        val previous = state.previousFlag
        val nextState = state.copy(previousFlag = data.flag)
        if (previous == null) return AceWindowsNarratorReadoutDecision(nextState, emptyList())
        if (!settings.enabledStates.readoutEnabled(AceWindowsReadoutItemKey.Flag.Root)) {
            return AceWindowsNarratorReadoutDecision(nextState, emptyList())
        }
        if (data.flag == previous) return AceWindowsNarratorReadoutDecision(nextState, emptyList())
        val event =
            flagEvent(data.flag)
                ?.takeIf { (itemKey, _) ->
                    settings.enabledStates.readoutEnabled(itemKey)
                }?.second
        return AceWindowsNarratorReadoutDecision(nextState, listOfNotNull(event))
    }

    private fun flagEvent(flag: AceWindowsFlagType): Pair<ReadoutItemKey, ReadoutTextEvent>? =
        when (flag) {
            AceWindowsFlagType.WHITE_FLAG -> {
                AceWindowsReadoutItemKey.Flag.WhiteFlag to AceWindowsWhiteFlag()
            }

            AceWindowsFlagType.GREEN_FLAG -> {
                AceWindowsReadoutItemKey.Flag.GreenFlag to AceWindowsGreenFlag()
            }

            AceWindowsFlagType.RED_FLAG -> {
                AceWindowsReadoutItemKey.Flag.RedFlag to AceWindowsRedFlag()
            }

            AceWindowsFlagType.BLUE_FLAG -> {
                AceWindowsReadoutItemKey.Flag.BlueFlag to AceWindowsBlueFlag()
            }

            AceWindowsFlagType.YELLOW_FLAG -> {
                AceWindowsReadoutItemKey.Flag.YellowFlag to AceWindowsYellowFlag()
            }

            AceWindowsFlagType.BLACK_FLAG -> {
                AceWindowsReadoutItemKey.Flag.BlackFlag to AceWindowsBlackFlag()
            }

            AceWindowsFlagType.BLACK_WHITE_FLAG -> {
                AceWindowsReadoutItemKey.Flag.BlackWhiteFlag to AceWindowsBlackWhiteFlag()
            }

            AceWindowsFlagType.CHECKERED_FLAG -> {
                AceWindowsReadoutItemKey.Flag.CheckeredFlag to AceWindowsCheckeredFlag()
            }

            AceWindowsFlagType.ORANGE_CIRCLE_FLAG -> {
                AceWindowsReadoutItemKey.Flag.OrangeCircleFlag to AceWindowsOrangeCircleFlag()
            }

            AceWindowsFlagType.RED_YELLOW_STRIPES_FLAG -> {
                AceWindowsReadoutItemKey.Flag.RedYellowStripesFlag to AceWindowsRedYellowStripesFlag()
            }

            AceWindowsFlagType.NO_FLAG, AceWindowsFlagType.UNKNOWN -> {
                null
            }
        }
}
