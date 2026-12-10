package kurou.kodriver.feature.manualreadoutlist

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import dev.vicart.compose.material.symbols.MaterialSymbols
import kurou.kodriver.core.designsystem.KoDriverSpacing
import kurou.kodriver.core.designsystem.KoDriverSymbol
import kurou.kodriver.feature.manualreadoutlist.generated.resources.Res
import kurou.kodriver.feature.manualreadoutlist.generated.resources.manual_readout_start_sound_off
import kurou.kodriver.feature.manualreadoutlist.generated.resources.manual_readout_start_sound_on
import org.jetbrains.compose.resources.stringResource

/** 手動読み上げの開始音を鳴らすかを、手動タブ全体で切り替えるトグル。 */
@Composable
internal fun ManualReadoutStartSoundToggle(
    enabled: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptic = LocalHapticFeedback.current
    val label =
        stringResource(
            if (enabled) Res.string.manual_readout_start_sound_on else Res.string.manual_readout_start_sound_off,
        )
    Row(
        modifier =
            modifier
                .heightIn(min = 48.dp)
                .toggleable(
                    value = enabled,
                    role = Role.Switch,
                    onValueChange = {
                        haptic.performHapticFeedback(HapticFeedbackType.ContextClick)
                        onToggle()
                    },
                ).padding(horizontal = KoDriverSpacing.small),
        horizontalArrangement = Arrangement.spacedBy(KoDriverSpacing.extraSmall),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        KoDriverSymbol(
            icon = if (enabled) MaterialSymbols.VOLUME_UP else MaterialSymbols.VOLUME_OFF,
            contentDescription = null,
            size = 20.dp,
            tint =
                if (enabled) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
