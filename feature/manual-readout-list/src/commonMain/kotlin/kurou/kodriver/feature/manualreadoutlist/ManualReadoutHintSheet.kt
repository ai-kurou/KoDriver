package kurou.kodriver.feature.manualreadoutlist

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.unit.dp
import dev.vicart.compose.material.symbols.MaterialSymbols
import kurou.kodriver.core.designsystem.KoDriverHintRow
import kurou.kodriver.core.designsystem.KoDriverHintSheetRow
import kurou.kodriver.core.designsystem.KoDriverSpacing
import kurou.kodriver.core.designsystem.KoDriverSymbol
import kurou.kodriver.core.designsystem.KoDriverSymbolStyle
import kurou.kodriver.domain.manualreadout.util.isManualReadoutHotkeySupported
import kurou.kodriver.feature.manualreadoutlist.generated.resources.Res
import kurou.kodriver.feature.manualreadoutlist.generated.resources.manual_readout_hint_delete_description
import kurou.kodriver.feature.manualreadoutlist.generated.resources.manual_readout_hint_delete_title
import kurou.kodriver.feature.manualreadoutlist.generated.resources.manual_readout_hint_help_description
import kurou.kodriver.feature.manualreadoutlist.generated.resources.manual_readout_hint_hotkey_description
import kurou.kodriver.feature.manualreadoutlist.generated.resources.manual_readout_hint_hotkey_guide_link
import kurou.kodriver.feature.manualreadoutlist.generated.resources.manual_readout_hint_hotkey_title
import kurou.kodriver.feature.manualreadoutlist.generated.resources.manual_readout_hint_label
import kurou.kodriver.feature.manualreadoutlist.generated.resources.manual_readout_hint_layout_description
import kurou.kodriver.feature.manualreadoutlist.generated.resources.manual_readout_hint_layout_title
import kurou.kodriver.feature.manualreadoutlist.generated.resources.manual_readout_hint_no_data_description
import kurou.kodriver.feature.manualreadoutlist.generated.resources.manual_readout_hint_no_data_title
import kurou.kodriver.feature.manualreadoutlist.generated.resources.manual_readout_hint_queue_description
import kurou.kodriver.feature.manualreadoutlist.generated.resources.manual_readout_hint_queue_title
import kurou.kodriver.feature.manualreadoutlist.generated.resources.manual_readout_hint_readout_description
import kurou.kodriver.feature.manualreadoutlist.generated.resources.manual_readout_hint_readout_title
import kurou.kodriver.feature.manualreadoutlist.generated.resources.manual_readout_list_set_count
import org.jetbrains.compose.resources.stringResource

private const val SIMHUB_HOTKEY_SETUP_URL =
    "https://github.com/ai-kurou/KoDriver/blob/main/docs/simhub-hotkey-setup.md"

@Composable
internal fun ManualReadoutHintRow(
    setCount: Int,
    showSimHubGuideLink: Boolean,
    playButtonLayoutEnabled: Boolean,
    onTogglePlayButtonLayout: () -> Unit,
    startSoundEnabled: Boolean,
    onToggleStartSound: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val uriHandler = LocalUriHandler.current
    Column(modifier = modifier) {
        KoDriverHintRow(
            label = stringResource(Res.string.manual_readout_hint_label),
            helpContentDescription = stringResource(Res.string.manual_readout_hint_help_description),
            trailingContent = {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(KoDriverSpacing.extraSmall),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Surface(shape = CircleShape, color = MaterialTheme.colorScheme.surfaceContainerHighest) {
                        Row(modifier = Modifier.selectableGroup()) {
                            ManualReadoutLayoutSegment(
                                playButtonLayout = false,
                                selected = !playButtonLayoutEnabled,
                                onClick = onTogglePlayButtonLayout,
                            )
                            ManualReadoutLayoutSegment(
                                playButtonLayout = true,
                                selected = playButtonLayoutEnabled,
                                onClick = onTogglePlayButtonLayout,
                            )
                        }
                    }
                }
            },
        ) {
            ManualReadoutHintSheetContent(
                showHotkeyHint = isManualReadoutHotkeySupported(),
                showSimHubGuideLink = showSimHubGuideLink,
                onOpenHotkeyGuide = { uriHandler.openUri(SIMHUB_HOTKEY_SETUP_URL) },
            )
        }
        if (setCount > 0) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(bottom = KoDriverSpacing.small),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(Res.string.manual_readout_list_set_count, setCount),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                ManualReadoutStartSoundToggle(enabled = startSoundEnabled, onToggle = onToggleStartSound)
            }
        }
    }
}

@Composable
internal fun ManualReadoutHintSheetContent(
    showHotkeyHint: Boolean,
    modifier: Modifier = Modifier,
    showSimHubGuideLink: Boolean = true,
    onOpenHotkeyGuide: () -> Unit = {},
) {
    val haptic = LocalHapticFeedback.current
    Column(
        modifier =
            modifier
                .verticalScroll(rememberScrollState())
                .padding(horizontal = KoDriverSpacing.large)
                .padding(bottom = KoDriverSpacing.extraLarge),
        verticalArrangement = Arrangement.spacedBy(KoDriverSpacing.medium),
    ) {
        KoDriverHintSheetRow(
            icon = MaterialSymbols.PLAY_ARROW,
            title = stringResource(Res.string.manual_readout_hint_readout_title),
            description = stringResource(Res.string.manual_readout_hint_readout_description),
        )
        KoDriverHintSheetRow(
            icon = MaterialSymbols.GRID_VIEW,
            title = stringResource(Res.string.manual_readout_hint_layout_title),
            description = stringResource(Res.string.manual_readout_hint_layout_description),
        )
        KoDriverHintSheetRow(
            icon = MaterialSymbols.PLAYLIST_ADD,
            title = stringResource(Res.string.manual_readout_hint_queue_title),
            description = stringResource(Res.string.manual_readout_hint_queue_description),
        )
        KoDriverHintSheetRow(
            icon = MaterialSymbols.INFO,
            iconStyle = KoDriverSymbolStyle.Outlined,
            title = stringResource(Res.string.manual_readout_hint_no_data_title),
            description = stringResource(Res.string.manual_readout_hint_no_data_description),
        )
        KoDriverHintSheetRow(
            icon = MaterialSymbols.DELETE,
            title = stringResource(Res.string.manual_readout_hint_delete_title),
            description = stringResource(Res.string.manual_readout_hint_delete_description),
        )
        if (showHotkeyHint) {
            Column(verticalArrangement = Arrangement.spacedBy(KoDriverSpacing.extraSmall)) {
                KoDriverHintSheetRow(
                    icon = MaterialSymbols.KEYBOARD,
                    title = stringResource(Res.string.manual_readout_hint_hotkey_title),
                    description = stringResource(Res.string.manual_readout_hint_hotkey_description),
                )
                if (showSimHubGuideLink) {
                    // KoDriverHintSheetRow のアイコン幅（24dp + 左右の余白）と行間隔に揃える。
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(KoDriverSpacing.extraSmall),
                        modifier =
                            Modifier
                                .padding(start = 24.dp + KoDriverSpacing.small * 2 + KoDriverSpacing.medium)
                                .clickable {
                                    haptic.performHapticFeedback(HapticFeedbackType.ContextClick)
                                    onOpenHotkeyGuide()
                                },
                    ) {
                        Text(
                            text = stringResource(Res.string.manual_readout_hint_hotkey_guide_link),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary,
                        )
                        KoDriverSymbol(
                            icon = MaterialSymbols.OPEN_IN_NEW,
                            contentDescription = null,
                            style = KoDriverSymbolStyle.Outlined,
                            size = 12.dp,
                            tint = MaterialTheme.colorScheme.primary,
                        )
                    }
                }
            }
        }
    }
}
