package kurou.kodriver.feature.otherlist

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import kurou.kodriver.core.designsystem.KoDriverSpacing
import kurou.kodriver.core.designsystem.KoDriverSwitch
import kurou.kodriver.core.designsystem.listRowSelectionAnimationSpec
import kurou.kodriver.domain.microphone.model.MICROPHONE_CUT_QUIET_SOUND_LEVEL_MIN
import kurou.kodriver.domain.model.ReadoutStartSoundType
import kurou.kodriver.domain.model.Simulator
import kurou.kodriver.domain.model.ThemeMode
import kurou.kodriver.domain.model.VOICE_ID_UNSPECIFIED
import kurou.kodriver.feature.otherlist.generated.resources.Res
import kurou.kodriver.feature.otherlist.generated.resources.console_ip_not_configured
import kurou.kodriver.feature.otherlist.generated.resources.item_github_repository_star_request
import kurou.kodriver.feature.otherlist.generated.resources.item_keep_screen_on_summary
import kurou.kodriver.feature.otherlist.generated.resources.item_microphone_cut_quiet_sound_summary
import kurou.kodriver.feature.otherlist.generated.resources.item_microphone_cut_quiet_sound_summary_off
import kurou.kodriver.feature.otherlist.generated.resources.item_overlay_background_opacity_summary
import kurou.kodriver.feature.otherlist.generated.resources.item_overlay_visible_summary
import kurou.kodriver.feature.otherlist.generated.resources.item_shared_memory_polling_interval_summary
import kurou.kodriver.feature.otherlist.generated.resources.item_startup_disabled_by_os
import kurou.kodriver.feature.otherlist.generated.resources.item_voice_pitch_summary
import kurou.kodriver.feature.otherlist.generated.resources.item_voice_speed_summary
import kurou.kodriver.feature.otherlist.generated.resources.item_volume_summary
import kurou.kodriver.feature.otherlist.generated.resources.permission_granted
import kurou.kodriver.feature.otherlist.generated.resources.permission_not_granted
import kurou.kodriver.feature.otherlist.generated.resources.permission_tap_to_allow
import kurou.kodriver.feature.otherlist.generated.resources.readout_start_sound_electronic_noise
import kurou.kodriver.feature.otherlist.generated.resources.readout_start_sound_formula_radio
import kurou.kodriver.feature.otherlist.generated.resources.server_ip_not_configured
import kurou.kodriver.feature.otherlist.generated.resources.theme_dark
import kurou.kodriver.feature.otherlist.generated.resources.theme_light
import kurou.kodriver.feature.otherlist.generated.resources.theme_system
import kurou.kodriver.feature.otherlist.generated.resources.voice_system_default
import kurou.kodriver.feature.otherlist.generated.resources.wake_word_hotkey_problem
import org.jetbrains.compose.resources.stringResource
import kotlin.math.round

@Composable
internal fun OtherListSectionHeader(section: OtherListSection) {
    Text(
        text = otherListSectionTitle(section),
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.primary,
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(
                    start = KoDriverSpacing.large,
                    top = KoDriverSpacing.large,
                    end = KoDriverSpacing.large,
                    bottom = KoDriverSpacing.extraSmall,
                ),
    )
}

private fun otherSettingValueSupportingContent(
    item: OtherListItemType,
    uiState: OtherListUiState,
): @Composable () -> Unit =
    when (item) {
        OtherListItemType.Volume -> {
            { Text(stringResource(Res.string.item_volume_summary, uiState.soundVolume, uiState.deviceVolume)) }
        }

        OtherListItemType.VoiceSpeed -> {
            {
                val speed = (round(uiState.voiceSpeed * 10) / 10).toString()
                Text(stringResource(Res.string.item_voice_speed_summary, speed))
            }
        }

        OtherListItemType.AndroidAudioUsage -> {
            { Text(stringResource(uiState.androidAudioUsage.labelRes)) }
        }

        OtherListItemType.VoicePitch -> {
            {
                val pitch = (round(uiState.voicePitch * 10) / 10).toString()
                Text(stringResource(Res.string.item_voice_pitch_summary, pitch))
            }
        }

        OtherListItemType.Voice -> {
            {
                Text(
                    if (uiState.voiceId == VOICE_ID_UNSPECIFIED) {
                        stringResource(Res.string.voice_system_default)
                    } else {
                        uiState.voiceId
                    },
                )
            }
        }

        OtherListItemType.OverlayTextSize -> {
            {
                val label = uiState.overlayTextSize.labelResource()
                Text(stringResource(label))
            }
        }

        OtherListItemType.OverlayTextColor -> {
            { OtherListOverlayTextColorSummary(uiState.overlayTextColor) }
        }

        OtherListItemType.OverlayBackgroundOpacity -> {
            {
                val opacity = uiState.overlayBackgroundOpacity
                Text(stringResource(Res.string.item_overlay_background_opacity_summary, opacity))
            }
        }

        OtherListItemType.MicrophoneCutQuietSound -> {
            { OtherMicrophoneCutQuietSoundSummary(uiState.microphoneCutQuietSoundLevel) }
        }

        OtherListItemType.SharedMemoryPollingInterval -> {
            {
                val intervalMs = uiState.sharedMemoryPollingIntervalMs
                Text(stringResource(Res.string.item_shared_memory_polling_interval_summary, intervalMs))
            }
        }

        else -> {
            error("unexpected item type: $item")
        }
    }

@Composable
private fun OtherServerIpSummary(serverIp: String?) {
    Text(serverIp ?: stringResource(Res.string.server_ip_not_configured))
}

@Composable
private fun OtherThemeSummary(themeMode: ThemeMode) {
    val label =
        when (themeMode) {
            ThemeMode.SYSTEM -> Res.string.theme_system
            ThemeMode.LIGHT -> Res.string.theme_light
            ThemeMode.DARK -> Res.string.theme_dark
        }
    Text(stringResource(label))
}

private fun otherAppSettingsSupportingContent(
    item: OtherListItemType,
    uiState: OtherListUiState,
): (@Composable () -> Unit)? =
    if (item == OtherListItemType.Theme) {
        { OtherThemeSummary(uiState.themeMode) }
    } else if (item == OtherListItemType.KeepScreenOn) {
        { Text(stringResource(Res.string.item_keep_screen_on_summary)) }
    } else if (item == OtherListItemType.Startup && uiState.startupStatus == StartupStatus.BlockedByOs) {
        { OtherStartupDisabledByOsSummary() }
    } else {
        null
    }

/** 権限の副テキスト。許可済みか、未許可でタップして許可できることを示す。 */
@Composable
private fun OtherPermissionSummary(granted: Boolean) {
    if (granted) {
        Text(stringResource(Res.string.permission_granted))
    } else {
        Column {
            Text(stringResource(Res.string.permission_not_granted))
            Text(stringResource(Res.string.permission_tap_to_allow))
        }
    }
}

@Composable
private fun OtherMicrophoneCutQuietSoundSummary(level: Int) {
    Text(
        if (level == MICROPHONE_CUT_QUIET_SOUND_LEVEL_MIN) {
            stringResource(Res.string.item_microphone_cut_quiet_sound_summary_off)
        } else {
            stringResource(Res.string.item_microphone_cut_quiet_sound_summary, level)
        },
    )
}

@Composable
private fun OtherStartupDisabledByOsSummary() {
    Text(
        text = stringResource(Res.string.item_startup_disabled_by_os),
        color = MaterialTheme.colorScheme.error,
    )
}

private fun otherListItemGameTagSimulators(item: OtherListItemType): List<Simulator>? =
    when (item) {
        OtherListItemType.ServerIp,
        OtherListItemType.AutoSwitchSimulator,
        OtherListItemType.SharedMemoryPollingInterval,
        -> Simulator.entries.filter { it.requiresKoDriverServer }

        OtherListItemType.ConsoleIp -> Simulator.entries.filterNot { it.requiresKoDriverServer }

        else -> null
    }

private fun otherListItemSupportingContentWithGameTags(
    item: OtherListItemType,
    uiState: OtherListUiState,
    isSelected: Boolean,
): (@Composable () -> Unit)? {
    val summary = otherListItemSupportingContent(item, uiState)
    val simulators = otherListItemGameTagSimulators(item) ?: return summary
    return {
        Column {
            summary?.invoke()
            OtherListGameTags(simulators = simulators, isSelected = isSelected)
        }
    }
}

private fun otherListItemSupportingContent(
    item: OtherListItemType,
    uiState: OtherListUiState,
): (@Composable () -> Unit)? =
    when (item) {
        OtherListItemType.ServerIp -> {
            { OtherServerIpSummary(uiState.serverIp) }
        }

        OtherListItemType.ConsoleIp -> {
            {
                Text(
                    if (uiState.consoleAddress.isNullOrBlank()) {
                        stringResource(Res.string.console_ip_not_configured)
                    } else {
                        "${uiState.consoleAddress}:${uiState.consolePort}"
                    },
                )
            }
        }

        OtherListItemType.AccessLocalNetworkPermission -> {
            { OtherPermissionSummary(uiState.accessLocalNetworkPermissionGranted) }
        }

        OtherListItemType.RecordAudioPermission -> {
            { OtherPermissionSummary(uiState.recordAudioPermissionGranted) }
        }

        OtherListItemType.GitHubRepository -> {
            { Text(stringResource(Res.string.item_github_repository_star_request)) }
        }

        OtherListItemType.OverlayVisible -> {
            { Text(stringResource(Res.string.item_overlay_visible_summary)) }
        }

        OtherListItemType.Volume,
        OtherListItemType.VoiceSpeed,
        OtherListItemType.VoicePitch,
        OtherListItemType.AndroidAudioUsage,
        OtherListItemType.Voice,
        OtherListItemType.OverlayTextSize,
        OtherListItemType.OverlayTextColor,
        OtherListItemType.OverlayBackgroundOpacity,
        OtherListItemType.MicrophoneCutQuietSound,
        OtherListItemType.SharedMemoryPollingInterval,
        -> {
            otherSettingValueSupportingContent(item, uiState)
        }

        OtherListItemType.KeepScreenOn,
        OtherListItemType.Theme,
        OtherListItemType.Startup,
        OtherListItemType.AutoSwitchSimulator,
        -> {
            otherAppSettingsSupportingContent(item, uiState)
        }

        OtherListItemType.ReadoutStartSound -> {
            {
                val label =
                    when (uiState.readoutStartSoundType) {
                        ReadoutStartSoundType.FORMULA_RADIO -> Res.string.readout_start_sound_formula_radio
                        ReadoutStartSoundType.ELECTRONIC_NOISE -> Res.string.readout_start_sound_electronic_noise
                    }
                Text(stringResource(label))
            }
        }

        else -> {
            otherWakeWordHotkeySupportingContent(item, uiState.wakeWordHotkeyProblem)
        }
    }

private fun otherWakeWordHotkeySupportingContent(
    item: OtherListItemType,
    hasProblem: Boolean,
): (@Composable () -> Unit)? =
    if (item == OtherListItemType.WakeWordHotkey && hasProblem) {
        {
            Text(
                stringResource(Res.string.wake_word_hotkey_problem),
                color = MaterialTheme.colorScheme.error,
            )
        }
    } else {
        null
    }

@Composable
internal fun OtherListItem(
    item: OtherListItemType,
    uiState: OtherListUiState,
    switchCallbacks: OtherListSwitchCallbacks,
    onItemClick: (OtherListItemType) -> Unit,
    rowFocusRequester: FocusRequester,
    modifier: Modifier = Modifier,
    onStartAppUpdate: () -> Unit = {},
) {
    val haptic = LocalHapticFeedback.current
    val openTtsSettings = rememberOpenTtsSettings()
    val isSelected = item == uiState.selectedItem
    val switchBinding = switchCallbacks.bindingFor(item, uiState)
    val containerColor by animateColorAsState(
        targetValue =
            if (isSelected) {
                MaterialTheme.colorScheme.secondaryContainer
            } else {
                MaterialTheme.colorScheme.surface
            },
        animationSpec = listRowSelectionAnimationSpec(),
        label = "otherListItemContainerColor",
    )
    val isDestructive = item.isDestructive()
    val headlineColor by animateColorAsState(
        targetValue =
            when {
                isSelected -> MaterialTheme.colorScheme.onSecondaryContainer
                isDestructive -> MaterialTheme.colorScheme.error
                else -> MaterialTheme.colorScheme.onSurface
            },
        animationSpec = listRowSelectionAnimationSpec(),
        label = "otherListItemHeadlineColor",
    )
    val iconColor by animateColorAsState(
        targetValue =
            when {
                isSelected -> MaterialTheme.colorScheme.onSecondaryContainer
                isDestructive -> MaterialTheme.colorScheme.error
                else -> MaterialTheme.colorScheme.onSurfaceVariant
            },
        animationSpec = listRowSelectionAnimationSpec(),
        label = "otherListItemIconColor",
    )

    CenteredListItem(
        headlineContent = { Text(otherItemDisplayName(item)) },
        supportingContent =
            if (item == OtherListItemType.ReleasePage) {
                otherListAppUpdateSupportingContent(uiState)
            } else {
                otherListItemSupportingContentWithGameTags(item, uiState, isSelected)
            },
        leadingContent = {
            OtherListItemLeadingIcon(item, uiState.hasAppUpdate, uiState.accessLocalNetworkPermissionGranted)
        },
        trailingContent = {
            if (item == OtherListItemType.ReleasePage && uiState.hasAppUpdate && uiState.inAppUpdateSupported) {
                OtherListAppUpdateButton(uiState, isSelected, onStartAppUpdate)
            } else if (switchBinding != null) {
                KoDriverSwitch(
                    checked = switchBinding.checked,
                    onCheckedChange = switchBinding.onCheckedChange,
                )
            } else {
                OtherListItemTrailingIcon(item)
            }
        },
        containerColor = containerColor,
        headlineColor = headlineColor,
        iconColor = iconColor,
        modifier =
            modifier
                .fillMaxWidth()
                .semantics { selected = isSelected }
                .focusRequester(rowFocusRequester)
                .clickable {
                    haptic.performHapticFeedback(HapticFeedbackType.ContextClick)
                    handleOtherListItemClick(
                        item = item,
                        switchBinding = switchBinding,
                        openTtsSettings = openTtsSettings,
                        onItemClick = onItemClick,
                    )
                },
    )
}

private fun handleOtherListItemClick(
    item: OtherListItemType,
    switchBinding: OtherListSwitchBinding?,
    openTtsSettings: () -> Unit,
    onItemClick: (OtherListItemType) -> Unit,
) {
    when {
        // スイッチ付きの項目は、行のタップでもスイッチを切り替える
        switchBinding != null -> switchBinding.onCheckedChange(!switchBinding.checked)

        item == OtherListItemType.TtsLanguageDataMissing -> openTtsSettings()

        else -> onItemClick(item)
    }
}
