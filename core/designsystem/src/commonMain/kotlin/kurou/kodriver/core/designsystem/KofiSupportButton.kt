package kurou.kodriver.core.designsystem

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.semantics.Role
import kurou.kodriver.core.designsystem.generated.resources.Res
import kurou.kodriver.core.designsystem.generated.resources.kofi_support_button
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

private const val KOFI_URL = "https://ko-fi.com/saitouyusuke"

/**
 * Ko-fi 公式のブランド素材を使った開発支援ボタン。タップすると Ko-fi のページをブラウザで開く。
 *
 * 画像は公式素材をそのまま使うため色や形を加工しない。大きさは [modifier] で決める。
 */
@Composable
public fun KofiSupportButton(modifier: Modifier = Modifier) {
    val uriHandler = LocalUriHandler.current
    val haptic = LocalHapticFeedback.current
    Image(
        painter = painterResource(Res.drawable.kofi_support_button),
        contentDescription = stringResource(Res.string.kofi_support_button),
        modifier =
            modifier
                .clip(MaterialTheme.shapes.medium)
                .clickable(role = Role.Button) {
                    haptic.performHapticFeedback(HapticFeedbackType.ContextClick)
                    uriHandler.openUri(KOFI_URL)
                },
    )
}
