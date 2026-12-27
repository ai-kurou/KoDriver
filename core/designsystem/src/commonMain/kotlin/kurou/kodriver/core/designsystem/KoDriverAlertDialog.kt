package kurou.kodriver.core.designsystem

import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.material3.adaptive.Posture
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfoV2
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt

/** テーブルトップ姿勢で、ダイアログと上側の画面の端との間に残す余白（上下の合計）。 */
private val TABLETOP_DIALOG_VERTICAL_MARGIN = 96.dp

/**
 * 呼び出し元の [LocalHapticFeedback] を各スロットへ引き継ぐ AlertDialog。
 *
 * ダイアログの内容は別ウィンドウで組み立てられ LocalHapticFeedback が上書きされるおそれがあるため、
 * ハプティックのオフ設定を効かせられるよう、AlertDialog の外側で読んだ値を内容へ渡す。
 * 振動はこの部品自身では発生させない。
 *
 * テーブルトップ姿勢（[windowPosture]）では、ダイアログが折り目をまたがないように、
 * 高さを制限してウィンドウを上側の画面の中央へ移動する。
 */
@OptIn(ExperimentalMaterial3AdaptiveApi::class)
@Composable
public fun KoDriverAlertDialog(
    onDismissRequest: () -> Unit,
    confirmButton: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    dismissButton: (@Composable () -> Unit)? = null,
    title: (@Composable () -> Unit)? = null,
    text: (@Composable () -> Unit)? = null,
    windowPosture: Posture = currentWindowAdaptiveInfoV2().windowPosture,
) {
    val haptic = LocalHapticFeedback.current
    val provideHaptic: (@Composable () -> Unit) -> @Composable () -> Unit = { content ->
        {
            CompositionLocalProvider(LocalHapticFeedback provides haptic, content = content)
        }
    }
    val topPaneHeightPx = windowPosture.tabletopTopPaneHeightPx()
    var dialogModifier = modifier
    var confirmButtonContent = confirmButton
    if (topPaneHeightPx != null) {
        val topPaneHeight = with(LocalDensity.current) { topPaneHeightPx.toDp() }
        dialogModifier = modifier.heightIn(max = topPaneHeight - TABLETOP_DIALOG_VERTICAL_MARGIN)
        // ウィンドウは画面の中央に置かれるため、上側の画面の中央との差だけ上へずらす
        val offsetYPx = ((topPaneHeightPx - LocalWindowInfo.current.containerSize.height) / 2).roundToInt()
        confirmButtonContent = {
            // ダイアログのウィンドウを参照するため、ダイアログの内容の中で呼び出す
            DialogWindowOffsetEffect(offsetYPx)
            confirmButton()
        }
    }
    AlertDialog(
        onDismissRequest = onDismissRequest,
        confirmButton = provideHaptic(confirmButtonContent),
        modifier = dialogModifier,
        dismissButton = dismissButton?.let(provideHaptic),
        title = title?.let(provideHaptic),
        text = text?.let(provideHaptic),
    )
}
