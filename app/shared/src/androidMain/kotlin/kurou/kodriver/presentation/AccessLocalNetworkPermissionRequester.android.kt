package kurou.kodriver.presentation

import android.Manifest
import android.annotation.SuppressLint
import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.app.ActivityCompat
import kurou.kodriver.feature.otherlist.rememberOpenAppPermissionSettings

/**
 * rememberAccessLocalNetworkPermissionRequester のこのプラットフォーム向け実装。
 * ACCESS_LOCAL_NETWORK は API 37 で追加された定数だが、コンパイル時に文字列へインライン展開されるため
 * 古い端末で参照しても実行時エラーにならない。権限が必要な端末（未許可時のみバナーや画面を開いたときから呼ばれる）でしか使われない。
 */
@SuppressLint("InlinedApi")
@Composable
internal actual fun rememberAccessLocalNetworkPermissionRequester(
    granted: Boolean,
    onResult: () -> Unit,
): (openSettingsWhenPermanentlyDenied: Boolean) -> Unit =
    rememberAndroidPermissionRequester(Manifest.permission.ACCESS_LOCAL_NETWORK, granted, onResult)
