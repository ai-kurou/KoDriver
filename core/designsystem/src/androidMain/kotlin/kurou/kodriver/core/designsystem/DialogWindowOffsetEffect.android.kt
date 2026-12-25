package kurou.kodriver.core.designsystem

import android.view.Window
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.window.DialogWindowProvider

@Composable
internal actual fun DialogWindowOffsetEffect(offsetYPx: Int) {
    val window = (LocalView.current.parent as? DialogWindowProvider)?.window ?: return
    DisposableEffect(window, offsetYPx) {
        window.moveVertically(offsetYPx)
        onDispose { window.moveVertically(0) }
    }
}

private fun Window.moveVertically(offsetYPx: Int) {
    attributes = attributes.apply { y = offsetYPx }
}
