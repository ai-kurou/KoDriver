package kurou.kodriver.feature.otherloglist

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.computedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import dev.vicart.compose.material.symbols.MaterialSymbols
import kotlinx.coroutines.launch
import kurou.kodriver.core.designsystem.KoDriverListEntrance
import kurou.kodriver.core.designsystem.KoDriverSpacing
import kurou.kodriver.core.designsystem.KoDriverSymbol
import kurou.kodriver.core.designsystem.KoDriverSymbolStyle
import kurou.kodriver.core.designsystem.KoDriverTheme
import kurou.kodriver.core.designsystem.KoDriverTopFloatingVisibility
import kurou.kodriver.core.designsystem.KoDriverVerticalScrollbar
import kurou.kodriver.core.designsystem.ScrollToTopEffect
import kurou.kodriver.core.designsystem.simulatorDisplayName
import kurou.kodriver.domain.model.Simulator
import kurou.kodriver.feature.otherloglist.generated.resources.Res
import kurou.kodriver.feature.otherloglist.generated.resources.new_telemetry_logs
import kurou.kodriver.feature.otherloglist.generated.resources.telemetry_log_empty_description
import kurou.kodriver.feature.otherloglist.generated.resources.telemetry_log_empty_title
import kurou.kodriver.feature.otherloglist.generated.resources.telemetry_log_empty_title_for_simulator
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun TelemetryLogListPane(
    uiState: TelemetryLogListUiState = TelemetryLogListUiState(),
    modifier: Modifier = Modifier,
    onLogClick: (Long) -> Unit = {},
    onFeedbackClick: (Long) -> Unit = {},
    onDeleteClick: (Long) -> Unit = {},
    scrollToTopRequest: Int = 0,
) {
    KoDriverListEntrance(modifier = modifier.fillMaxSize()) {
        // 空の状態と一覧が入れ替わるときだけフェードする。退場する側は切り替え前の uiState を表示し続ける。
        AnimatedContent(
            targetState = uiState,
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            contentKey = { it.logs.isEmpty() },
            label = "telemetryLogListEmptyState",
        ) { animatedUiState ->
            if (animatedUiState.logs.isEmpty()) {
                TelemetryLogEmptyState(
                    selectedSimulator = animatedUiState.selectedSimulator,
                    modifier = Modifier.fillMaxSize(),
                )
            } else {
                key(animatedUiState.selectedSimulator) {
                    TelemetryLogListContent(
                        uiState = animatedUiState,
                        onLogClick = onLogClick,
                        onFeedbackClick = onFeedbackClick,
                        onDeleteClick = onDeleteClick,
                        scrollToTopRequest = scrollToTopRequest,
                    )
                }
            }
        }
    }
}

@Composable
private fun TelemetryLogListContent(
    uiState: TelemetryLogListUiState,
    onLogClick: (Long) -> Unit,
    onFeedbackClick: (Long) -> Unit,
    onDeleteClick: (Long) -> Unit,
    scrollToTopRequest: Int,
) {
    val listState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()
    var showNewLogsButton by rememberSaveable { mutableStateOf(false) }
    val isAtTop by remember {
        computedStateOf {
            listState.firstVisibleItemIndex == 0 && listState.firstVisibleItemScrollOffset == 0
        }
    }

    NewLogsAutoScrollEffect(
        firstLogId = uiState.logs.first().id,
        listState = listState,
        onNewLogsOutOfView = { showNewLogsButton = true },
    )

    ScrollToTopEffect(scrollToTopRequest = scrollToTopRequest) {
        listState.animateScrollToItem(0)
        showNewLogsButton = false
    }

    LaunchedEffect(isAtTop) {
        if (isAtTop) {
            showNewLogsButton = false
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        TelemetryLogLazyList(
            uiState = uiState,
            listState = listState,
            onLogClick = onLogClick,
            onFeedbackClick = onFeedbackClick,
            onDeleteClick = onDeleteClick,
        )

        KoDriverVerticalScrollbar(
            listState = listState,
            modifier = Modifier.align(Alignment.CenterEnd).fillMaxHeight(),
        )

        KoDriverTopFloatingVisibility(
            visible = showNewLogsButton,
            modifier =
                Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = KoDriverSpacing.large),
        ) {
            NewTelemetryLogsButton(
                onClick = {
                    coroutineScope.launch {
                        listState.animateScrollToItem(0)
                        showNewLogsButton = false
                    }
                },
            )
        }
    }
}

@Composable
private fun NewLogsAutoScrollEffect(
    firstLogId: Long,
    listState: LazyListState,
    onNewLogsOutOfView: () -> Unit,
) {
    var previousFirstLogId by remember { mutableLongStateOf(firstLogId) }
    LaunchedEffect(firstLogId) {
        if (previousFirstLogId != firstLogId) {
            if (listState.firstVisibleItemIndex <= FIRST_VISIBLE_ITEM_INDEX_WITH_HINT_ROW_FOR_AUTO_SCROLL) {
                listState.animateScrollToItem(0)
            } else {
                onNewLogsOutOfView()
            }
            previousFirstLogId = firstLogId
        }
    }
}

@Composable
private fun TelemetryLogLazyList(
    uiState: TelemetryLogListUiState,
    listState: LazyListState,
    onLogClick: (Long) -> Unit,
    onFeedbackClick: (Long) -> Unit,
    onDeleteClick: (Long) -> Unit,
) {
    LazyColumn(
        state = listState,
        modifier =
            Modifier
                .testTag(TELEMETRY_LOG_LIST_TEST_TAG)
                .fillMaxSize()
                .padding(vertical = KoDriverSpacing.small),
    ) {
        item(key = NARRATION_OUTCOME_HINT_ITEM_KEY) {
            TelemetryLogNarrationOutcomeHintRow(
                modifier = Modifier.padding(horizontal = KoDriverSpacing.small),
            )
        }
        items(
            items = uiState.logs,
            key = { it.id },
        ) { log ->
            TelemetryLogListItem(
                log = log,
                isSelected = log.id == uiState.selectedLogId,
                modifier = Modifier.animateItem(),
                onClick = { onLogClick(log.id) },
                onFeedbackClick = { onFeedbackClick(log.id) },
                onDeleteClick = { onDeleteClick(log.id) },
            )
            HorizontalDivider()
        }
    }
}

@Composable
private fun NewTelemetryLogsButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptic = LocalHapticFeedback.current
    TextButton(
        onClick = {
            haptic.performHapticFeedback(HapticFeedbackType.ContextClick)
            onClick()
        },
        modifier = modifier,
        colors =
            ButtonDefaults.textButtonColors(
                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
            ),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 3.dp),
    ) {
        Text(stringResource(Res.string.new_telemetry_logs))
    }
}

@Composable
private fun TelemetryLogEmptyState(
    selectedSimulator: Simulator?,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier.padding(KoDriverSpacing.extraLarge),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(KoDriverSpacing.small),
        ) {
            KoDriverSymbol(
                icon = MaterialSymbols.INBOX,
                contentDescription = null,
                style = KoDriverSymbolStyle.Outlined,
                size = TELEMETRY_LOG_EMPTY_STATE_ICON_SIZE,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text =
                    if (selectedSimulator != null) {
                        stringResource(
                            Res.string.telemetry_log_empty_title_for_simulator,
                            simulatorDisplayName(selectedSimulator.id),
                        )
                    } else {
                        stringResource(Res.string.telemetry_log_empty_title)
                    },
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
            )
            Text(
                text = stringResource(Res.string.telemetry_log_empty_description),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        }
    }
}

/** ヒント行が先頭の index 0 を占めるため、ヒント行が見えている間(index 0)のみ自動スクロール対象とする。 */
private const val FIRST_VISIBLE_ITEM_INDEX_WITH_HINT_ROW_FOR_AUTO_SCROLL = 0
private const val NARRATION_OUTCOME_HINT_ITEM_KEY = "telemetry_log_narration_outcome_hint"
internal const val TELEMETRY_LOG_LIST_TEST_TAG = "telemetryLogList"
private val TELEMETRY_LOG_EMPTY_STATE_ICON_SIZE = 48.dp

@Preview(showBackground = true)
@Composable
private fun TelemetryLogListPanePreview() {
    KoDriverTheme {
        TelemetryLogListPane(
            uiState = previewTelemetryLogListUiState,
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun TelemetryLogListPaneEmptyPreview() {
    KoDriverTheme {
        TelemetryLogListPane()
    }
}
