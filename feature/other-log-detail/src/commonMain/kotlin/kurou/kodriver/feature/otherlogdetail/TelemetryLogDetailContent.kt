package kurou.kodriver.feature.otherlogdetail

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.vicart.compose.material.symbols.MaterialSymbols
import kurou.kodriver.core.designsystem.KoDriverSpacing
import kurou.kodriver.core.designsystem.KoDriverSymbol
import kurou.kodriver.core.designsystem.KoDriverTheme
import kurou.kodriver.core.designsystem.koDriverMonospaceTextStyle
import kurou.kodriver.feature.otherlogdetail.generated.resources.Res
import kurou.kodriver.feature.otherlogdetail.generated.resources.telemetry_log_detail_narrated_text
import kurou.kodriver.feature.otherlogdetail.generated.resources.telemetry_log_detail_previous
import kurou.kodriver.feature.otherlogdetail.generated.resources.telemetry_log_detail_selected
import kurou.kodriver.feature.otherlogdetail.generated.resources.telemetry_log_detail_skip_no_text_description
import kurou.kodriver.feature.otherlogdetail.generated.resources.telemetry_log_detail_skip_no_text_title
import kurou.kodriver.feature.otherlogdetail.generated.resources.telemetry_log_detail_skip_priority_description
import kurou.kodriver.feature.otherlogdetail.generated.resources.telemetry_log_detail_skip_priority_title
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

/**
 * TelemetryLogDetail のコンテンツを表示する Composable。
 */
@Composable
public fun TelemetryLogDetailContent(
    id: Long,
    modifier: Modifier = Modifier,
) {
    val viewModel: TelemetryLogDetailViewModel = koinViewModel()
    SideEffect(id) {
        viewModel.setLogId(id)
    }
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    TelemetryLogDetailContent(
        uiState = uiState,
        modifier = modifier,
    )
}

@Composable
internal fun TelemetryLogDetailContent(
    uiState: TelemetryLogDetailUiState,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
    ) {
        uiState.skipReason?.let { reason ->
            item(key = "SKIP_REASON") {
                TelemetryLogDetailSkipReasonItem(reason = reason)
            }
        }
        uiState.narratedText?.let { text ->
            item(key = "NARRATED_TEXT") {
                TelemetryLogDetailNarratedText(text = text)
                HorizontalDivider()
            }
        }
        items(uiState.items, key = { it.kind.name }) { item ->
            TelemetryLogDetailItem(item = item)
            HorizontalDivider()
        }
    }
}

@Composable
private fun TelemetryLogDetailSkipReasonItem(
    reason: TelemetryLogDetailSkipReason,
    modifier: Modifier = Modifier,
) {
    val (title, description) =
        when (reason) {
            TelemetryLogDetailSkipReason.PRIORITY -> {
                Res.string.telemetry_log_detail_skip_priority_title to
                    Res.string.telemetry_log_detail_skip_priority_description
            }

            TelemetryLogDetailSkipReason.NO_TEXT -> {
                Res.string.telemetry_log_detail_skip_no_text_title to
                    Res.string.telemetry_log_detail_skip_no_text_description
            }
        }
    ListItem(
        content = { Text(stringResource(title)) },
        supportingContent = { Text(stringResource(description)) },
        leadingContent = { KoDriverSymbol(icon = MaterialSymbols.VOLUME_OFF, contentDescription = null) },
        colors =
            ListItemDefaults.colors(
                containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                supportingContentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                leadingContentColor = MaterialTheme.colorScheme.onTertiaryContainer,
            ),
        modifier =
            modifier
                .fillMaxWidth()
                .padding(KoDriverSpacing.small)
                .clip(MaterialTheme.shapes.medium),
    )
}

@Composable
private fun TelemetryLogDetailNarratedText(
    text: String,
    modifier: Modifier = Modifier,
) {
    ListItem(
        content = { Text(stringResource(Res.string.telemetry_log_detail_narrated_text)) },
        supportingContent = { Text(text) },
        modifier = modifier.fillMaxWidth(),
    )
}

@Composable
private fun TelemetryLogDetailItem(
    item: TelemetryLogDetailItemUiState,
    modifier: Modifier = Modifier,
) {
    ListItem(
        content = {
            Text(
                text =
                    stringResource(
                        when (item.kind) {
                            TelemetryLogDetailItemKind.SELECTED -> Res.string.telemetry_log_detail_selected
                            TelemetryLogDetailItemKind.PREVIOUS -> Res.string.telemetry_log_detail_previous
                        },
                    ),
            )
        },
        supportingContent = {
            Text(
                text = item.telemetryJson,
                style = koDriverMonospaceTextStyle(),
                overflow = TextOverflow.Visible,
            )
        },
        modifier = modifier.fillMaxWidth(),
    )
}

@Preview(showBackground = true)
@Composable
private fun TelemetryLogDetailContentPreview() {
    KoDriverTheme {
        TelemetryLogDetailContent(
            uiState =
                TelemetryLogDetailUiState(
                    skipReason = TelemetryLogDetailSkipReason.PRIORITY,
                    narratedText = "イエローフラッグ",
                    items =
                        listOf(
                            TelemetryLogDetailItemUiState(
                                kind = TelemetryLogDetailItemKind.SELECTED,
                                telemetryJson = """{"speed":120,"gear":4}""",
                            ),
                            TelemetryLogDetailItemUiState(
                                kind = TelemetryLogDetailItemKind.PREVIOUS,
                                telemetryJson = """{"speed":118,"gear":4}""",
                            ),
                        ),
                ),
        )
    }
}
