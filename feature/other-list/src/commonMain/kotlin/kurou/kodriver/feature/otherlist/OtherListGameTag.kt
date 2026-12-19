package kurou.kodriver.feature.otherlist

import androidx.compose.foundation.layout.FlexBox
import androidx.compose.foundation.layout.FlexBoxConfig
import androidx.compose.foundation.layout.FlexWrap
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import kurou.kodriver.core.designsystem.KoDriverSpacing
import kurou.kodriver.core.designsystem.SimulatorGameTag
import kurou.kodriver.domain.model.Simulator

/**
 * [simulators] のゲーム名タグを指定された順に左から右へ横に並べ、幅が足りなければ折り返す。
 * 対象ゲームは数件の固定リストのため、ImmutableList化のコストに見合わない。
 */
@Suppress("UnstableCollections")
@Composable
internal fun OtherListGameTags(
    simulators: List<Simulator>,
    isSelected: Boolean,
    modifier: Modifier = Modifier,
) {
    FlexBox(
        modifier = modifier.padding(top = KoDriverSpacing.extraSmall),
        config =
            FlexBoxConfig {
                wrap(FlexWrap.Wrap)
                gap(KoDriverSpacing.extraSmall)
            },
    ) {
        simulators.forEach { simulator ->
            SimulatorGameTag(simulatorId = simulator.id, isSelected = isSelected)
        }
    }
}
