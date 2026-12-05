package kurou.kodriver.core.designsystem

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color

private const val VALUE_CHANGE_HIGHLIGHT_ALPHA = 0.3f
private const val VALUE_CHANGE_HIGHLIGHT_MILLIS = 800

/** [text] が変わった瞬間だけ背景を一瞬光らせる。未取得（null）から最初の値が届いたときは光らせない。 */
@Composable
private fun Modifier.valueChangeHighlight(text: String?): Modifier {
    val highlightColor = MaterialTheme.colorScheme.primary
    val alpha = remember { Animatable(0f) }
    val hasShownValue = remember { booleanArrayOf(false) }
    LaunchedEffect(text) {
        if (text != null) {
            if (hasShownValue[0]) {
                alpha.snapTo(VALUE_CHANGE_HIGHLIGHT_ALPHA)
                alpha.animateTo(0f, tween(VALUE_CHANGE_HIGHLIGHT_MILLIS))
            }
            hasShownValue[0] = true
        }
    }
    return drawBehind { drawRect(Color(highlightColor.red, highlightColor.green, highlightColor.blue, alpha.value)) }
}

/** 数値を大きく表示する。[text] が null の場合は未取得表示にする。値が変わると背景を一瞬光らせる。 */
@Composable
public fun DebugStateHeadlineValueContent(text: String?) {
    Box(modifier = Modifier.valueChangeHighlight(text)) {
        if (text == null) {
            DebugStateUnavailableContent()
        } else {
            Text(
                text = text,
                style = koDriverNumericTextStyle(MaterialTheme.typography.headlineMedium),
            )
        }
    }
}

/** 文字列をそのまま表示する。[text] が null または空の場合は未取得表示にする。 */
@Composable
public fun DebugStateTextValueContent(text: String?) {
    if (text.isNullOrEmpty()) {
        DebugStateUnavailableContent()
    } else {
        Text(text = text)
    }
}

/**
 * [state] の表示内容が変わったときだけフェードで切り替える。
 *
 * 表示内容が変わらないテレメトリの更新ではフェードし直さないよう、[contentKey] で表示内容だけをキーにする。
 */
@Composable
public fun <S, K> DebugStateFadeContent(
    state: S,
    contentKey: (S) -> K,
    content: @Composable (S) -> Unit,
) {
    AnimatedContent(
        targetState = state,
        transitionSpec = { fadeIn() togetherWith fadeOut() },
        contentKey = contentKey,
    ) { target ->
        content(target)
    }
}
