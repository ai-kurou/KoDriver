package kurou.kodriver.feature.othersharedmemorypollingintervaldetail

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kurou.kodriver.core.designsystem.DetailPaneDescription
import kurou.kodriver.core.designsystem.DetailPaneScaffold
import kurou.kodriver.core.designsystem.KoDriverRadioRow
import kurou.kodriver.core.designsystem.KoDriverScrollableColumn
import kurou.kodriver.core.designsystem.KoDriverSpacing
import kurou.kodriver.core.designsystem.KoDriverTheme
import kurou.kodriver.domain.model.SHARED_MEMORY_POLLING_INTERVAL_MS_DEFAULT
import kurou.kodriver.domain.model.SHARED_MEMORY_POLLING_INTERVAL_MS_OPTIONS
import kurou.kodriver.feature.othersharedmemorypollingintervaldetail.generated.resources.Res
import kurou.kodriver.feature.othersharedmemorypollingintervaldetail.generated.resources.polling_interval_description
import kurou.kodriver.feature.othersharedmemorypollingintervaldetail.generated.resources.polling_interval_option
import kurou.kodriver.feature.othersharedmemorypollingintervaldetail.generated.resources.polling_interval_option_default
import kurou.kodriver.feature.othersharedmemorypollingintervaldetail.generated.resources.polling_interval_option_fastest
import kurou.kodriver.feature.othersharedmemorypollingintervaldetail.generated.resources.polling_interval_option_slowest
import kurou.kodriver.feature.othersharedmemorypollingintervaldetail.generated.resources.polling_interval_title
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

/**
 * OtherSharedMemoryPollingIntervalDetail の画面を表示する Composable。デスクトップ版だけで使う。
 */
@Composable
public fun OtherSharedMemoryPollingIntervalDetailPane(
    canNavigateBack: Boolean,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val viewModel: OtherSharedMemoryPollingIntervalDetailViewModel = koinViewModel()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    OtherSharedMemoryPollingIntervalDetailPaneContent(
        uiState = uiState,
        onIntervalSelected = viewModel::onIntervalSelected,
        canNavigateBack = canNavigateBack,
        onBack = onBack,
        modifier = modifier,
    )
}

/**
 * OtherSharedMemoryPollingIntervalDetail の画面本体を表示する Composable。
 */
@Composable
internal fun OtherSharedMemoryPollingIntervalDetailPaneContent(
    uiState: OtherSharedMemoryPollingIntervalDetailUiState,
    onIntervalSelected: (Long) -> Unit = {},
    canNavigateBack: Boolean = true,
    onBack: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    DetailPaneScaffold(
        title = stringResource(Res.string.polling_interval_title),
        canNavigateBack = canNavigateBack,
        onBack = onBack,
        modifier = modifier,
    ) {
        KoDriverScrollableColumn {
            DetailPaneDescription(
                text = stringResource(Res.string.polling_interval_description),
            )
            Column(
                modifier =
                    Modifier
                        .padding(horizontal = KoDriverSpacing.large)
                        .selectableGroup(),
            ) {
                SHARED_MEMORY_POLLING_INTERVAL_MS_OPTIONS.forEach { intervalMs ->
                    KoDriverRadioRow(
                        selected = uiState.intervalMs == intervalMs,
                        label = optionLabel(intervalMs),
                        onClick = { onIntervalSelected(intervalMs) },
                    )
                }
            }
        }
    }
}

@Composable
private fun optionLabel(intervalMs: Long): String {
    val label =
        when (intervalMs) {
            SHARED_MEMORY_POLLING_INTERVAL_MS_DEFAULT -> Res.string.polling_interval_option_default
            SHARED_MEMORY_POLLING_INTERVAL_MS_OPTIONS.first() -> Res.string.polling_interval_option_fastest
            SHARED_MEMORY_POLLING_INTERVAL_MS_OPTIONS.last() -> Res.string.polling_interval_option_slowest
            else -> Res.string.polling_interval_option
        }
    return stringResource(label, intervalMs)
}

@Preview(showBackground = true)
@Composable
private fun OtherSharedMemoryPollingIntervalDetailPanePreview() {
    KoDriverTheme {
        OtherSharedMemoryPollingIntervalDetailPaneContent(uiState = OtherSharedMemoryPollingIntervalDetailUiState())
    }
}
