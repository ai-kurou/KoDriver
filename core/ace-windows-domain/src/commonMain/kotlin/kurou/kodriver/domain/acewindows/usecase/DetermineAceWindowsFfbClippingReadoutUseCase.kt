package kurou.kodriver.domain.acewindows.usecase

import kurou.kodriver.domain.acewindows.model.AceWindowsFfbClippingData
import kurou.kodriver.domain.engine.AceWindowsFfbClipping
import kurou.kodriver.domain.model.AceWindowsReadoutItemKey
import kurou.kodriver.domain.model.readoutEnabled

/** ACE の FFB クリッピングが発生した瞬間（非クリッピングからクリッピングへの変化）に読み上げるイベントを決定する UseCase。 */
public class DetermineAceWindowsFfbClippingReadoutUseCase {
    public fun determineFfbClipping(
        state: AceWindowsNarratorState,
        data: AceWindowsFfbClippingData,
        settings: AceWindowsNarratorReadoutSettings,
    ): AceWindowsNarratorReadoutDecision {
        val shouldAnnounce =
            !state.ffbClipping && data.isClipping &&
                settings.enabledStates.readoutEnabled(AceWindowsReadoutItemKey.FfbClipping.Root) &&
                settings.enabledStates.readoutEnabled(AceWindowsReadoutItemKey.FfbClipping.DetailEnabled)
        return AceWindowsNarratorReadoutDecision(
            state = state.copy(ffbClipping = data.isClipping),
            events = if (shouldAnnounce) listOf(AceWindowsFfbClipping()) else emptyList(),
        )
    }
}
