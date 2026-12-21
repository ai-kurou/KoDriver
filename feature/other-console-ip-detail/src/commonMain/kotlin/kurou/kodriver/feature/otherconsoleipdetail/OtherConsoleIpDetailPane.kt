package kurou.kodriver.feature.otherconsoleipdetail

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalUriHandler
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
import kurou.kodriver.core.designsystem.KoDriverRadioRow
import kurou.kodriver.core.designsystem.KoDriverScrollableColumn
import kurou.kodriver.core.designsystem.KoDriverSpacing
import kurou.kodriver.core.designsystem.KoDriverSymbol
import kurou.kodriver.core.designsystem.KoDriverSymbolStyle
import kurou.kodriver.core.designsystem.KoDriverTheme
import kurou.kodriver.domain.gt7ps5.model.GT7_PS5_UDP_PORT_ALTERNATE
import kurou.kodriver.domain.gt7ps5.model.GT7_PS5_UDP_PORT_DEFAULT
import kurou.kodriver.domain.serverconnection.model.DiscoveredConsole
import kurou.kodriver.feature.otherconsoleipdetail.generated.resources.Res
import kurou.kodriver.feature.otherconsoleipdetail.generated.resources.console_ip_description_prefix
import kurou.kodriver.feature.otherconsoleipdetail.generated.resources.console_ip_description_simhub_link
import kurou.kodriver.feature.otherconsoleipdetail.generated.resources.console_ip_description_suffix
import kurou.kodriver.feature.otherconsoleipdetail.generated.resources.console_ip_discovering
import kurou.kodriver.feature.otherconsoleipdetail.generated.resources.console_ip_discovery_not_found
import kurou.kodriver.feature.otherconsoleipdetail.generated.resources.console_ip_discovery_permission_required
import kurou.kodriver.feature.otherconsoleipdetail.generated.resources.console_ip_discovery_show_button
import kurou.kodriver.feature.otherconsoleipdetail.generated.resources.console_ip_guide_description
import kurou.kodriver.feature.otherconsoleipdetail.generated.resources.console_ip_guide_link
import kurou.kodriver.feature.otherconsoleipdetail.generated.resources.console_ip_invalid
import kurou.kodriver.feature.otherconsoleipdetail.generated.resources.console_ip_label
import kurou.kodriver.feature.otherconsoleipdetail.generated.resources.console_ip_placeholder
import kurou.kodriver.feature.otherconsoleipdetail.generated.resources.console_ip_port_33740_label
import kurou.kodriver.feature.otherconsoleipdetail.generated.resources.console_ip_port_33741_label
import kurou.kodriver.feature.otherconsoleipdetail.generated.resources.console_ip_port_label
import kurou.kodriver.feature.otherconsoleipdetail.generated.resources.console_ip_save
import kurou.kodriver.feature.otherconsoleipdetail.generated.resources.console_ip_save_failed
import kurou.kodriver.feature.otherconsoleipdetail.generated.resources.console_ip_title
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

private const val GT7_CONNECTION_SETUP_URL =
    "https://github.com/ai-kurou/KoDriver/blob/main/docs/gt7-ps5-connection-setup.md"
private const val SIMHUB_URL = "https://www.simhubdash.com/"
private const val SIMHUB_LINK_ICON_ID = "simhub-link-icon"
private val BUTTON_CONTENT_HEIGHT = 20.dp

/**
 * OtherConsoleIpDetail の画面を表示する Composable。
 */
@Composable
public fun OtherConsoleIpDetailPane(
    canNavigateBack: Boolean,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val viewModel: OtherConsoleIpDetailViewModel = koinViewModel()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val uriHandler = LocalUriHandler.current
    LifecycleResumeEffect(viewModel) {
        viewModel.onResumed()
        onPauseOrDispose {}
    }
    OtherConsoleIpDetailPaneContent(
        uiState = uiState,
        onAddressChanged = viewModel::onAddressChanged,
        onPortSelected = viewModel::onPortSelected,
        onShowDiscoveredConsoles = viewModel::onShowDiscoveredConsoles,
        onRetrySearch = viewModel::onRetrySearch,
        onDiscoveredConsoleSelected = viewModel::onDiscoveredConsoleSelected,
        onDiscoveryDialogConfirm = viewModel::onDiscoveryDialogConfirm,
        onDiscoveryDialogDismiss = viewModel::onDiscoveryDialogDismiss,
        onSave = viewModel::onSave,
        onDismiss = viewModel::onDismiss,
        onOpenGuide = { uriHandler.openUri(GT7_CONNECTION_SETUP_URL) },
        onOpenSimHub = { uriHandler.openUri(SIMHUB_URL) },
        canNavigateBack = canNavigateBack,
        onBack = onBack,
        modifier = modifier,
    )
}

/**
 * OtherConsoleIpDetail の画面本体を表示する Composable。
 */
@Composable
public fun OtherConsoleIpDetailPaneContent(
    uiState: OtherConsoleIpDetailUiState,
    onAddressChanged: (String) -> Unit = {},
    onPortSelected: (Int) -> Unit = {},
    onShowDiscoveredConsoles: () -> Unit = {},
    onRetrySearch: () -> Unit = {},
    onDiscoveredConsoleSelected: (DiscoveredConsole) -> Unit = {},
    onDiscoveryDialogConfirm: () -> Unit = {},
    onDiscoveryDialogDismiss: () -> Unit = {},
    onSave: () -> Unit = {},
    onDismiss: () -> Unit = {},
    onOpenGuide: () -> Unit = {},
    onOpenSimHub: () -> Unit = {},
    canNavigateBack: Boolean = true,
    onBack: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val haptic = LocalHapticFeedback.current
    val onOpenGuideWithHaptic: () -> Unit = {
        haptic.performHapticFeedback(HapticFeedbackType.ContextClick)
        onOpenGuide()
    }
    val onOpenSimHubWithHaptic: () -> Unit = {
        haptic.performHapticFeedback(HapticFeedbackType.ContextClick)
        onOpenSimHub()
    }
    val onSaveWithHaptic: () -> Unit = {
        haptic.performHapticFeedback(HapticFeedbackType.ContextClick)
        onSave()
    }
    val onSaveConfirmedByKeyboard: () -> Unit = {
        if (uiState.isInputValid && uiState.inputAddress.isNotEmpty()) {
            onSaveWithHaptic()
        }
    }
    // onDismiss は状態を初期化するため、ダイアログを閉じた記録も消えて表示条件が戻る。
    // 画面が退場アニメーションで消えるまでの間にダイアログが一瞬出ないよう、離れる操作の後は出さない
    var isLeaving by remember { mutableStateOf(false) }
    val leave: () -> Unit = {
        isLeaving = true
        onDismiss()
    }
    val currentLeave by rememberUpdatedState(leave)
    val currentOnBack by rememberUpdatedState(onBack)
    SideEffect(uiState.isSaved) {
        if (uiState.isSaved) {
            currentLeave()
            currentOnBack()
        }
    }
    if (uiState.isDiscoveryDialogVisible && !isLeaving) {
        OtherConsoleIpDiscoveryDialog(
            discoveredConsoles = uiState.discoveredConsoles,
            selectedDiscoveredConsole = uiState.selectedDiscoveredConsole,
            onConsoleSelected = onDiscoveredConsoleSelected,
            onConfirm = onDiscoveryDialogConfirm,
            onDismiss = onDiscoveryDialogDismiss,
        )
    }
    DetailPaneScaffold(
        title = stringResource(Res.string.console_ip_title),
        canNavigateBack = canNavigateBack,
        onBack = {
            leave()
            onBack()
        },
        modifier = modifier,
    ) {
        KoDriverScrollableColumn(contentPadding = PaddingValues(KoDriverSpacing.large)) {
            Text(
                text =
                    buildAnnotatedString {
                        append(stringResource(Res.string.console_ip_description_prefix))
                        withLink(
                            LinkAnnotation.Clickable(
                                tag = "simhub",
                                styles =
                                    TextLinkStyles(
                                        style =
                                            SpanStyle(
                                                color = MaterialTheme.colorScheme.primary,
                                                textDecoration = TextDecoration.Underline,
                                            ),
                                    ),
                                linkInteractionListener = { onOpenSimHubWithHaptic() },
                            ),
                        ) {
                            append(stringResource(Res.string.console_ip_description_simhub_link))
                            appendInlineContent(SIMHUB_LINK_ICON_ID)
                        }
                        append(stringResource(Res.string.console_ip_description_suffix))
                    },
                style = MaterialTheme.typography.bodyMedium,
                inlineContent =
                    mapOf(
                        SIMHUB_LINK_ICON_ID to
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
            Spacer(modifier = Modifier.height(KoDriverSpacing.medium))
            TextField(
                value = uiState.inputAddress,
                onValueChange = onAddressChanged,
                label = { Text(stringResource(Res.string.console_ip_label)) },
                placeholder = { Text(stringResource(Res.string.console_ip_placeholder)) },
                isError = !uiState.isInputValid,
                supportingText =
                    if (!uiState.isInputValid) {
                        { Text(stringResource(Res.string.console_ip_invalid)) }
                    } else {
                        null
                    },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { onSaveConfirmedByKeyboard() }),
                modifier = Modifier.fillMaxWidth().animateContentSize(),
            )
            Ps5DiscoveryButton(
                state = uiState.ps5SearchState,
                onShowDiscoveredConsoles = onShowDiscoveredConsoles,
                onRetrySearch = onRetrySearch,
            )
            Spacer(modifier = Modifier.height(KoDriverSpacing.large))
            Text(
                text = stringResource(Res.string.console_ip_port_label),
                style = MaterialTheme.typography.bodyMedium,
            )
            Spacer(modifier = Modifier.height(KoDriverSpacing.extraSmall))
            KoDriverRadioRow(
                selected = uiState.selectedPort == GT7_PS5_UDP_PORT_DEFAULT,
                label = stringResource(Res.string.console_ip_port_33740_label),
                onClick = { onPortSelected(GT7_PS5_UDP_PORT_DEFAULT) },
            )
            KoDriverRadioRow(
                selected = uiState.selectedPort == GT7_PS5_UDP_PORT_ALTERNATE,
                label = stringResource(Res.string.console_ip_port_33741_label),
                onClick = { onPortSelected(GT7_PS5_UDP_PORT_ALTERNATE) },
            )
            AnimatedVisibility(visible = uiState.saveFailed) {
                Column {
                    Spacer(modifier = Modifier.height(KoDriverSpacing.small))
                    Text(
                        text = stringResource(Res.string.console_ip_save_failed),
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
            }
            Spacer(modifier = Modifier.height(KoDriverSpacing.large))
            Button(
                onClick = onSaveWithHaptic,
                enabled = uiState.isInputValid && uiState.inputAddress.isNotEmpty(),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(stringResource(Res.string.console_ip_save))
            }
            Spacer(modifier = Modifier.height(KoDriverSpacing.extraLarge))
            Text(
                text = stringResource(Res.string.console_ip_guide_description),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(KoDriverSpacing.extraSmall))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.clickable(onClick = onOpenGuideWithHaptic),
            ) {
                Text(
                    text = stringResource(Res.string.console_ip_guide_link),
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
    }
}

@Composable
private fun Ps5DiscoveryButton(
    state: Ps5SearchState,
    onShowDiscoveredConsoles: () -> Unit,
    onRetrySearch: () -> Unit,
) {
    if (state == Ps5SearchState.Hidden) return
    val haptic = LocalHapticFeedback.current
    Spacer(modifier = Modifier.height(KoDriverSpacing.small))
    OutlinedButton(
        onClick = {
            haptic.performHapticFeedback(HapticFeedbackType.ContextClick)
            if (state == Ps5SearchState.Found) onShowDiscoveredConsoles() else onRetrySearch()
        },
        enabled = state.isButtonEnabled(),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.heightIn(min = BUTTON_CONTENT_HEIGHT),
        ) {
            DiscoveryButtonLabel(state = state)
        }
    }
}

private fun Ps5SearchState.isButtonEnabled(): Boolean = this == Ps5SearchState.Found || this == Ps5SearchState.NotFound

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun DiscoveryButtonLabel(state: Ps5SearchState) {
    AnimatedContent(
        targetState = state,
        transitionSpec = { fadeIn() togetherWith fadeOut() },
    ) { current ->
        Row(verticalAlignment = Alignment.CenterVertically) {
            when (current) {
                Ps5SearchState.Searching -> {
                    LoadingIndicator(
                        modifier = Modifier.size(16.dp),
                        color = LocalContentColor.current,
                    )
                    Spacer(modifier = Modifier.width(KoDriverSpacing.small))
                    Text(stringResource(Res.string.console_ip_discovering))
                }

                Ps5SearchState.Found -> {
                    Text(stringResource(Res.string.console_ip_discovery_show_button))
                }

                Ps5SearchState.NotFound -> {
                    Text(stringResource(Res.string.console_ip_discovery_not_found))
                }

                // Hidden は呼び出し側で表示しないため、残りは許可が必要な状態
                else -> {
                    Text(stringResource(Res.string.console_ip_discovery_permission_required))
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun OtherConsoleIpDetailPaneDefaultPreview() {
    KoDriverTheme {
        OtherConsoleIpDetailPaneContent(
            uiState = OtherConsoleIpDetailUiState(inputAddress = "192.168.1.100"),
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun OtherConsoleIpDetailPaneInvalidPreview() {
    KoDriverTheme {
        OtherConsoleIpDetailPaneContent(
            uiState = OtherConsoleIpDetailUiState(inputAddress = "invalid", isInputValid = false),
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun OtherConsoleIpDetailPaneSaveFailedPreview() {
    KoDriverTheme {
        OtherConsoleIpDetailPaneContent(
            uiState =
                OtherConsoleIpDetailUiState(
                    inputAddress = "192.168.1.100",
                    saveStatus = ConsoleIpSaveStatus.Failed,
                ),
        )
    }
}
