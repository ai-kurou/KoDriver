package kurou.kodriver.feature.otherlogdetail

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.ListItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.vicart.compose.material.symbols.MaterialSymbols
import kurou.kodriver.core.designsystem.DetailPaneStatusCard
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
 * ログ詳細画面のコンテンツを表示する Composable。
 */
@Composable
public fun OtherLogDetailContent(
    id: Long,
    modifier: Modifier = Modifier,
) {
    val viewModel: OtherLogDetailViewModel = koinViewModel()
    SideEffect(id) {
        viewModel.setLogId(id)
    }
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    OtherLogDetailContent(
        uiState = uiState,
        modifier = modifier,
    )
}

@Composable
internal fun OtherLogDetailContent(
    uiState: OtherLogDetailUiState,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
    ) {
        uiState.skipReason?.let { reason ->
            item(key = "SKIP_REASON") {
                OtherLogDetailSkipReasonItem(reason = reason)
            }
        }
        uiState.narratedText?.let { text ->
            item(key = "NARRATED_TEXT") {
                OtherLogDetailNarratedText(text = text)
                HorizontalDivider()
            }
        }
        items(uiState.items, key = { it.kind.name }) { item ->
            OtherLogDetailItem(item = item)
            HorizontalDivider()
        }
    }
}

@Composable
private fun OtherLogDetailSkipReasonItem(
    reason: OtherLogDetailSkipReason,
    modifier: Modifier = Modifier,
) {
    val (title, description) =
        when (reason) {
            OtherLogDetailSkipReason.PRIORITY -> {
                Res.string.telemetry_log_detail_skip_priority_title to
                    Res.string.telemetry_log_detail_skip_priority_description
            }

            OtherLogDetailSkipReason.NO_TEXT -> {
                Res.string.telemetry_log_detail_skip_no_text_title to
                    Res.string.telemetry_log_detail_skip_no_text_description
            }
        }
    DetailPaneStatusCard(
        icon = MaterialSymbols.VOLUME_OFF,
        title = stringResource(title),
        description = stringResource(description),
        modifier = modifier,
    )
}

@Composable
private fun OtherLogDetailNarratedText(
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
private fun OtherLogDetailItem(
    item: OtherLogDetailItemUiState,
    modifier: Modifier = Modifier,
) {
    ListItem(
        content = {
            Text(
                text =
                    stringResource(
                        when (item.kind) {
                            OtherLogDetailItemKind.SELECTED -> Res.string.telemetry_log_detail_selected
                            OtherLogDetailItemKind.PREVIOUS -> Res.string.telemetry_log_detail_previous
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
private fun OtherLogDetailContentPreview() {
    KoDriverTheme {
        OtherLogDetailContent(
            uiState =
                OtherLogDetailUiState(
                    skipReason = OtherLogDetailSkipReason.PRIORITY,
                    narratedText = "イエローフラッグ",
                    items =
                        listOf(
                            OtherLogDetailItemUiState(
                                kind = OtherLogDetailItemKind.SELECTED,
                                telemetryJson = """{"speed":120,"gear":4}""",
                            ),
                            OtherLogDetailItemUiState(
                                kind = OtherLogDetailItemKind.PREVIOUS,
                                telemetryJson = """{"speed":118,"gear":4}""",
                            ),
                        ),
                ),
        )
    }
}
