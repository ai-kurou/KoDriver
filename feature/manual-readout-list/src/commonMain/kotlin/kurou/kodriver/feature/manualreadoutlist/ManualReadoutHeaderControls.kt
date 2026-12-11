package kurou.kodriver.feature.manualreadoutlist

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import dev.vicart.compose.material.symbols.MaterialSymbols
import kurou.kodriver.core.designsystem.KoDriverSymbol
import kurou.kodriver.feature.manualreadoutlist.generated.resources.Res
import kurou.kodriver.feature.manualreadoutlist.generated.resources.manual_readout_layout_play_buttons
import kurou.kodriver.feature.manualreadoutlist.generated.resources.manual_readout_layout_standard
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun ManualReadoutLayoutSegment(
    playButtonLayout: Boolean,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val haptic = LocalHapticFeedback.current
    val containerColor by animateColorAsState(
        // 透明の黒を経由して濁らないよう、非選択時は同じ色の透明にする
        targetValue = MaterialTheme.colorScheme.primaryContainer.copy(alpha = if (selected) 1f else 0f),
        label = "manualReadoutLayoutSegmentContainer",
    )
    val contentColor by animateColorAsState(
        targetValue =
            if (selected) {
                MaterialTheme.colorScheme.onPrimaryContainer
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant
            },
        label = "manualReadoutLayoutSegmentContent",
    )
    Box(
        modifier =
            Modifier
                .size(width = 36.dp, height = 32.dp)
                .clip(CircleShape)
                .background(containerColor)
                .selectable(
                    selected = selected,
                    role = Role.RadioButton,
                    onClick = {
                        if (!selected) {
                            haptic.performHapticFeedback(HapticFeedbackType.ContextClick)
                            onClick()
                        }
                    },
                ),
        contentAlignment = Alignment.Center,
    ) {
        KoDriverSymbol(
            icon = if (playButtonLayout) MaterialSymbols.GRID_VIEW else MaterialSymbols.VIEW_LIST,
            contentDescription =
                stringResource(
                    if (playButtonLayout) {
                        Res.string.manual_readout_layout_play_buttons
                    } else {
                        Res.string.manual_readout_layout_standard
                    },
                ),
            size = 20.dp,
            tint = contentColor,
        )
    }
}
