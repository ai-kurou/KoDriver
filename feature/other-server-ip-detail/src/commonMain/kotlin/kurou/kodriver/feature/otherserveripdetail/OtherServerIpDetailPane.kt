package kurou.kodriver.feature.otherserveripdetail

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.InlineTextContent
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.appendInlineContent
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.Placeholder
import androidx.compose.ui.text.PlaceholderVerticalAlign
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withLink
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.vicart.compose.material.symbols.MaterialSymbols
import kurou.kodriver.core.designsystem.DetailPaneScaffold
import kurou.kodriver.core.designsystem.KoDriverScrollableColumn
import kurou.kodriver.core.designsystem.KoDriverSpacing
import kurou.kodriver.core.designsystem.KoDriverSymbol
import kurou.kodriver.core.designsystem.KoDriverSymbolStyle
import kurou.kodriver.core.designsystem.KoDriverTheme
import kurou.kodriver.domain.serverconnection.model.DiscoveredServer
import kurou.kodriver.feature.otherserveripdetail.generated.resources.Res
import kurou.kodriver.feature.otherserveripdetail.generated.resources.server_ip_connectivity_warning
import kurou.kodriver.feature.otherserveripdetail.generated.resources.server_ip_description_link
import kurou.kodriver.feature.otherserveripdetail.generated.resources.server_ip_description_suffix
import kurou.kodriver.feature.otherserveripdetail.generated.resources.server_ip_discovering
import kurou.kodriver.feature.otherserveripdetail.generated.resources.server_ip_discovery_permission_required
import kurou.kodriver.feature.otherserveripdetail.generated.resources.server_ip_discovery_show_button
import kurou.kodriver.feature.otherserveripdetail.generated.resources.server_ip_guide_description
import kurou.kodriver.feature.otherserveripdetail.generated.resources.server_ip_guide_link
import kurou.kodriver.feature.otherserveripdetail.generated.resources.server_ip_invalid
import kurou.kodriver.feature.otherserveripdetail.generated.resources.server_ip_label
import kurou.kodriver.feature.otherserveripdetail.generated.resources.server_ip_placeholder
import kurou.kodriver.feature.otherserveripdetail.generated.resources.server_ip_save
import kurou.kodriver.feature.otherserveripdetail.generated.resources.server_ip_save_anyway
import kurou.kodriver.feature.otherserveripdetail.generated.resources.server_ip_title
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

private const val WINDOWS_INSTALL_GUIDE_URL =
    "https://github.com/ai-kurou/KoDriver/blob/main/docs/windows-install.md"
private const val WINDOWS_INSTALL_GUIDE_LINK_ICON_ID = "windows-install-guide-link-icon"

private const val SAVE_CHECKING_SPINNER_TEST_TAG = "save-checking-spinner"

private val BUTTON_CONTENT_HEIGHT = 20.dp

/**
 * OtherServerIpDetail の画面を表示する Composable。
 */
@Composable
public fun OtherServerIpDetailPane(
    canNavigateBack: Boolean,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val viewModel: OtherServerIpDetailViewModel = koinViewModel()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val uriHandler = LocalUriHandler.current
    LifecycleResumeEffect(viewModel) {
        viewModel.onResumed()
        onPauseOrDispose {}
    }
    OtherServerIpDetailPaneContent(
        uiState = uiState,
        onIpChanged = viewModel::onIpChanged,
        onSave = viewModel::onSave,
        onSaveAnyway = viewModel::onSaveAnyway,
        onDismiss = viewModel::onDismiss,
        onShowDiscoveredServers = viewModel::onShowDiscoveredServers,
        onDiscoveredServerSelected = viewModel::onDiscoveredServerSelected,
        onDiscoveryDialogConfirm = viewModel::onDiscoveryDialogConfirm,
        onDiscoveryDialogDismiss = viewModel::onDiscoveryDialogDismiss,
        onOpenGuide = { uriHandler.openUri(WINDOWS_INSTALL_GUIDE_URL) },
        canNavigateBack = canNavigateBack,
        onBack = onBack,
        modifier = modifier,
    )
}

/**
 * OtherServerIpDetail の画面本体を表示する Composable。
 */
@Composable
public fun OtherServerIpDetailPaneContent(
    uiState: OtherServerIpDetailUiState,
    onIpChanged: (String) -> Unit = {},
    onSave: () -> Unit = {},
    onSaveAnyway: () -> Unit = {},
    onDismiss: () -> Unit = {},
    onShowDiscoveredServers: () -> Unit = {},
    onDiscoveredServerSelected: (DiscoveredServer) -> Unit = {},
    onDiscoveryDialogConfirm: () -> Unit = {},
    onDiscoveryDialogDismiss: () -> Unit = {},
    onOpenGuide: () -> Unit = {},
    canNavigateBack: Boolean = true,
    onBack: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val haptic = LocalHapticFeedback.current
    val onOpenGuideWithHaptic: () -> Unit = {
        haptic.performHapticFeedback(HapticFeedbackType.ContextClick)
        onOpenGuide()
    }
    val onSaveWithHaptic: () -> Unit = {
        haptic.performHapticFeedback(HapticFeedbackType.ContextClick)
        onSave()
    }
    val onSaveAnywayWithHaptic: () -> Unit = {
        haptic.performHapticFeedback(HapticFeedbackType.ContextClick)
        onSaveAnyway()
    }
    val onShowDiscoveredServersWithHaptic: () -> Unit = {
        haptic.performHapticFeedback(HapticFeedbackType.ContextClick)
        onShowDiscoveredServers()
    }
    val onSaveConfirmedByKeyboard: () -> Unit = {
        when {
            uiState.connectivityWarning -> onSaveAnywayWithHaptic()
            uiState.canSave() -> onSaveWithHaptic()
        }
    }
    val currentOnDismiss by rememberUpdatedState(onDismiss)
    val currentOnBack by rememberUpdatedState(onBack)
    SideEffect(uiState.isSaved) {
        if (uiState.isSaved) {
            currentOnDismiss()
            currentOnBack()
        }
    }
    if (uiState.isDiscoveryDialogVisible) {
        OtherServerIpDiscoveryDialog(
            discoveredServers = uiState.discoveredServers,
            selectedDiscoveredServer = uiState.selectedDiscoveredServer,
            onServerSelected = onDiscoveredServerSelected,
            onConfirm = onDiscoveryDialogConfirm,
            onDismiss = onDiscoveryDialogDismiss,
        )
    }
    DetailPaneScaffold(
        title = stringResource(Res.string.server_ip_title),
        canNavigateBack = canNavigateBack,
        onBack = {
            onDismiss()
            onBack()
        },
        modifier = modifier,
    ) {
        KoDriverScrollableColumn(contentPadding = PaddingValues(KoDriverSpacing.large)) {
            ServerIpDescription(onOpenGuide = onOpenGuideWithHaptic)
            Spacer(modifier = Modifier.height(KoDriverSpacing.medium))
            TextField(
                value = uiState.inputIp,
                onValueChange = onIpChanged,
                label = { Text(stringResource(Res.string.server_ip_label)) },
                placeholder = { Text(stringResource(Res.string.server_ip_placeholder)) },
                isError = !uiState.isInputValid,
                supportingText =
                    if (!uiState.isInputValid) {
                        { Text(stringResource(Res.string.server_ip_invalid)) }
                    } else {
                        null
                    },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { onSaveConfirmedByKeyboard() }),
                modifier = Modifier.fillMaxWidth().animateContentSize(),
            )
            AnimatedVisibility(visible = uiState.connectivityWarning) {
                Column {
                    Spacer(modifier = Modifier.height(KoDriverSpacing.small))
                    Text(
                        text = stringResource(Res.string.server_ip_connectivity_warning),
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
            }
            Spacer(modifier = Modifier.height(KoDriverSpacing.small))
            OutlinedButton(
                onClick = onShowDiscoveredServersWithHaptic,
                enabled = uiState.accessLocalNetworkPermissionGranted && uiState.discoveredServers.isNotEmpty(),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.height(BUTTON_CONTENT_HEIGHT),
                ) {
                    DiscoveryButtonLabel(
                        permissionGranted = uiState.accessLocalNetworkPermissionGranted,
                        hasDiscoveredServers = uiState.discoveredServers.isNotEmpty(),
                    )
                }
            }
            Spacer(modifier = Modifier.height(KoDriverSpacing.large))
            ServerIpSaveButton(
                uiState = uiState,
                onSave = onSaveWithHaptic,
                onSaveAnyway = onSaveAnywayWithHaptic,
            )
            Spacer(modifier = Modifier.height(KoDriverSpacing.extraLarge))
            ServerIpGuideSection(onOpenGuide = onOpenGuideWithHaptic)
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun OtherServerIpDetailPanePreview() {
    KoDriverTheme {
        OtherServerIpDetailPaneContent(
            uiState = OtherServerIpDetailUiState(inputIp = "192.168.1.100"),
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun OtherServerIpDetailPaneEmptyInputPreview() {
    KoDriverTheme {
        OtherServerIpDetailPaneContent(
            uiState = OtherServerIpDetailUiState(inputIp = ""),
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun OtherServerIpDetailPaneInvalidPreview() {
    KoDriverTheme {
        OtherServerIpDetailPaneContent(
            uiState = OtherServerIpDetailUiState(inputIp = "invalid", isInputValid = false),
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun OtherServerIpDetailPaneConnectivityWarningPreview() {
    KoDriverTheme {
        OtherServerIpDetailPaneContent(
            uiState =
                OtherServerIpDetailUiState(
                    inputIp = "192.168.1.100",
                    saveStatus = ServerIpSaveStatus.Unreachable,
                ),
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun OtherServerIpDetailPaneCheckingConnectivityPreview() {
    KoDriverTheme {
        OtherServerIpDetailPaneContent(
            uiState =
                OtherServerIpDetailUiState(
                    inputIp = "192.168.1.100",
                    saveStatus = ServerIpSaveStatus.Checking,
                ),
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun OtherServerIpDetailPaneDiscoveringPreview() {
    KoDriverTheme {
        OtherServerIpDetailPaneContent(
            uiState = OtherServerIpDetailUiState(inputIp = "192.168.1.100", discoveredServers = emptyList()),
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun OtherServerIpDetailPaneDiscoveredServersPreview() {
    KoDriverTheme {
        OtherServerIpDetailPaneContent(
            uiState =
                OtherServerIpDetailUiState(
                    inputIp = "192.168.1.100",
                    discoveredServers =
                        listOf(
                            DiscoveredServer(hostName = "DESKTOP-ABC123", ipAddress = "192.168.1.10"),
                            DiscoveredServer(hostName = "DESKTOP-XYZ999", ipAddress = "192.168.1.20"),
                        ),
                    isDiscoveryDialogVisible = false,
                ),
        )
    }
}

/** 検出ボタンの文言。権限がなければ許可が必要な旨、検出結果がなければ検出中、あれば選択を促す文言を出す。 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun DiscoveryButtonLabel(
    permissionGranted: Boolean,
    hasDiscoveredServers: Boolean,
) {
    AnimatedContent(
        targetState = DiscoveryButtonLabelState.of(permissionGranted, hasDiscoveredServers),
        transitionSpec = { fadeIn() togetherWith fadeOut() },
    ) { state ->
        Row(verticalAlignment = Alignment.CenterVertically) {
            when (state) {
                DiscoveryButtonLabelState.PermissionRequired -> {
                    Text(stringResource(Res.string.server_ip_discovery_permission_required))
                }

                DiscoveryButtonLabelState.Discovering -> {
                    LoadingIndicator(
                        modifier = Modifier.size(16.dp),
                        color = LocalContentColor.current,
                    )
                    Spacer(modifier = Modifier.width(KoDriverSpacing.small))
                    Text(stringResource(Res.string.server_ip_discovering))
                }

                DiscoveryButtonLabelState.Found -> {
                    Text(stringResource(Res.string.server_ip_discovery_show_button))
                }
            }
        }
    }
}

private enum class DiscoveryButtonLabelState {
    PermissionRequired,
    Discovering,
    Found,
    ;

    companion object {
        fun of(
            permissionGranted: Boolean,
            hasDiscoveredServers: Boolean,
        ): DiscoveryButtonLabelState =
            when {
                !permissionGranted -> PermissionRequired
                hasDiscoveredServers -> Found
                else -> Discovering
            }
    }
}

private fun OtherServerIpDetailUiState.canSave(): Boolean =
    isInputValid && inputIp.isNotEmpty() && !isCheckingConnectivity

/** Windows版インストールガイドへのリンク付き説明文。 */
@Composable
private fun ServerIpDescription(onOpenGuide: () -> Unit) {
    Text(
        text =
            buildAnnotatedString {
                withLink(
                    LinkAnnotation.Clickable(
                        tag = "windows-install-guide",
                        styles =
                            TextLinkStyles(
                                style =
                                    SpanStyle(
                                        color = MaterialTheme.colorScheme.primary,
                                        textDecoration = TextDecoration.Underline,
                                    ),
                            ),
                        linkInteractionListener = { onOpenGuide() },
                    ),
                ) {
                    append(stringResource(Res.string.server_ip_description_link))
                    appendInlineContent(WINDOWS_INSTALL_GUIDE_LINK_ICON_ID)
                }
                append(stringResource(Res.string.server_ip_description_suffix))
            },
        style = MaterialTheme.typography.bodyMedium,
        inlineContent =
            mapOf(
                WINDOWS_INSTALL_GUIDE_LINK_ICON_ID to
                    InlineTextContent(
                        placeholder =
                            Placeholder(
                                width = 12.sp,
                                height = 12.sp,
                                placeholderVerticalAlign = PlaceholderVerticalAlign.TextCenter,
                            ),
                    ) {
                        KoDriverSymbol(
                            icon = MaterialSymbols.OPEN_IN_NEW,
                            contentDescription = null,
                            style = KoDriverSymbolStyle.Outlined,
                            size = 12.dp,
                            tint = MaterialTheme.colorScheme.primary,
                        )
                    },
            ),
    )
}

/** 保存ボタン。接続警告中は「このまま保存」、それ以外は接続確認中のスピナー付き保存ボタンを出す。 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun ServerIpSaveButton(
    uiState: OtherServerIpDetailUiState,
    onSave: () -> Unit,
    onSaveAnyway: () -> Unit,
) {
    AnimatedContent(
        targetState = uiState.connectivityWarning,
        transitionSpec = { fadeIn() togetherWith fadeOut() },
    ) { connectivityWarning ->
        if (connectivityWarning) {
            Button(onClick = onSaveAnyway, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(Res.string.server_ip_save_anyway))
            }
        } else {
            Button(
                onClick = onSave,
                enabled = uiState.canSave(),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.height(BUTTON_CONTENT_HEIGHT),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        AnimatedVisibility(
                            visible = uiState.isCheckingConnectivity,
                            enter = expandHorizontally() + fadeIn(),
                            exit = shrinkHorizontally() + fadeOut(),
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                LoadingIndicator(
                                    modifier = Modifier.size(16.dp).testTag(SAVE_CHECKING_SPINNER_TEST_TAG),
                                    color = LocalContentColor.current,
                                )
                                Spacer(modifier = Modifier.width(KoDriverSpacing.small))
                            }
                        }
                        Text(stringResource(Res.string.server_ip_save))
                    }
                }
            }
        }
    }
}

/** ガイドの説明文とリンク。 */
@Composable
private fun ServerIpGuideSection(onOpenGuide: () -> Unit) {
    Text(
        text = stringResource(Res.string.server_ip_guide_description),
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    Spacer(modifier = Modifier.height(KoDriverSpacing.extraSmall))
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.clickable(onClick = onOpenGuide),
    ) {
        Text(
            text = stringResource(Res.string.server_ip_guide_link),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.primary,
        )
        Spacer(modifier = Modifier.size(KoDriverSpacing.extraSmall))
        KoDriverSymbol(
            icon = MaterialSymbols.OPEN_IN_NEW,
            contentDescription = null,
            style = KoDriverSymbolStyle.Outlined,
            size = 12.dp,
            tint = MaterialTheme.colorScheme.primary,
        )
    }
}
