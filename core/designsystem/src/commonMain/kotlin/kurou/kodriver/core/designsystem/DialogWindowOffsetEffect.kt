package kurou.kodriver.core.designsystem

import androidx.compose.runtime.Composable

/**
 * 表示中のダイアログのウィンドウを、画面中央から縦に [offsetYPx] だけずらす。
 * ダイアログの内容の中で呼び出すこと。テーブルトップ姿勢が無い Android 以外では何もしない。
 */
@Composable
internal expect fun DialogWindowOffsetEffect(offsetYPx: Int)
