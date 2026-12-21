package kurou.kodriver.domain.lmuwindows.usecase

import kurou.kodriver.domain.engine.LmuWindowsFfbClipping
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsFfbClippingData
import kurou.kodriver.domain.model.LmuWindowsReadoutItemKey
import kurou.kodriver.domain.model.readoutEnabled

/** LMU の FFB クリッピングが発生した瞬間（非クリッピングからクリッピングへの変化）に読み上げるイベントを決定する UseCase。 */
public class DetermineLmuWindowsFfbClippingReadoutUseCase {
    public fun determineFfbClipping(
        state: LmuWindowsNarratorState,
        data: LmuWindowsFfbClippingData,
        settings: LmuWindowsNarratorReadoutSettings,
    ): LmuWindowsNarratorReadoutDecision {
        val shouldAnnounce =
            !state.ffbClipping && data.isClipping &&
                settings.enabledStates.readoutEnabled(LmuWindowsReadoutItemKey.FfbClipping.Root) &&
                settings.enabledStates.readoutEnabled(LmuWindowsReadoutItemKey.FfbClipping.DetailEnabled)
        return LmuWindowsNarratorReadoutDecision(
            state = state.copy(ffbClipping = data.isClipping),
            events = if (shouldAnnounce) listOf(LmuWindowsFfbClipping()) else emptyList(),
        )
    }
}
