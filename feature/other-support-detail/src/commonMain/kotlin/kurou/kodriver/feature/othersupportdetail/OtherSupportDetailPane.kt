package kurou.kodriver.feature.othersupportdetail

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import kurou.kodriver.core.designsystem.DetailPaneScaffold
import kurou.kodriver.core.designsystem.KoDriverScrollableColumn
import kurou.kodriver.core.designsystem.KoDriverSpacing
import kurou.kodriver.feature.othersupportdetail.generated.resources.Res
import kurou.kodriver.feature.othersupportdetail.generated.resources.kofi_cup
import kurou.kodriver.feature.othersupportdetail.generated.resources.kofi_support_button
import kurou.kodriver.feature.othersupportdetail.generated.resources.support_button
import kurou.kodriver.feature.othersupportdetail.generated.resources.support_description
import kurou.kodriver.feature.othersupportdetail.generated.resources.support_heading
import kurou.kodriver.feature.othersupportdetail.generated.resources.support_note
import kurou.kodriver.feature.othersupportdetail.generated.resources.support_title
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

private const val KOFI_URL = "https://ko-fi.com/saitouyusuke"
private val CUP_SIZE = 96.dp
private val BUTTON_WIDTH = 280.dp

/**
 * 開発支援の詳細画面を表示する Composable。
 */
@Composable
public fun OtherSupportDetailPane(
    canNavigateBack: Boolean,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val uriHandler = LocalUriHandler.current
    val haptic = LocalHapticFeedback.current
    DetailPaneScaffold(
        title = stringResource(Res.string.support_title),
        canNavigateBack = canNavigateBack,
        onBack = onBack,
        modifier = modifier,
    ) {
        KoDriverScrollableColumn(contentPadding = PaddingValues(KoDriverSpacing.large)) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(KoDriverSpacing.medium),
            ) {
                Image(
                    painter = painterResource(Res.drawable.kofi_cup),
                    contentDescription = null,
                    modifier = Modifier.size(CUP_SIZE),
                )
                Text(
                    text = stringResource(Res.string.support_heading),
                    style = MaterialTheme.typography.titleLarge,
                    textAlign = TextAlign.Center,
                )
                Text(
                    text = stringResource(Res.string.support_description),
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center,
                )
                Image(
                    painter = painterResource(Res.drawable.kofi_support_button),
                    contentDescription = stringResource(Res.string.support_button),
                    modifier =
                        Modifier
                            .width(BUTTON_WIDTH)
                            .clip(MaterialTheme.shapes.medium)
                            .clickable(role = Role.Button) {
                                haptic.performHapticFeedback(HapticFeedbackType.ContextClick)
                                uriHandler.openUri(KOFI_URL)
                            },
                )
                Text(
                    text = stringResource(Res.string.support_note),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}
