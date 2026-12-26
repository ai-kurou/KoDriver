package kurou.kodriver.presentation

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
 * 実行時権限を要求する関数を返す。通常は権限のダイアログを出す。恒久的に拒否されたと判断できる場合は、次回から設定画面を開く。
 * 返す関数の引数 `openSettingsWhenPermanentlyDenied` が false の場合、恒久拒否のときは何もしない。
 * [granted] が true になったとき（設定画面で許可し直した場合など）は、拒否の判定を最初の状態に戻す。
 */
@Composable
internal fun rememberAndroidPermissionRequester(
    permission: String,
    granted: Boolean,
    onResult: () -> Unit,
): (openSettingsWhenPermanentlyDenied: Boolean) -> Unit {
    val activity = LocalContext.current.findActivity()
    val currentOnResult by rememberUpdatedState(onResult)
    val openSettings = rememberOpenAppPermissionSettings()
    var permanentlyDenied by rememberSaveable { mutableStateOf(false) }
    var ambiguousDenials by rememberSaveable { mutableIntStateOf(0) }
    var rationaleBeforeLaunch by remember { mutableStateOf(false) }
    LaunchedEffect(granted) {
        if (granted) {
            permanentlyDenied = false
            ambiguousDenials = 0
        }
    }
    val launcher =
        rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted ->
            val rationaleAfter = activity.shouldShowRationale(permission)
            when {
                isGranted || rationaleAfter -> {
                    ambiguousDenials = 0
                }

                // 要求前は根拠の表示対象だったのに、拒否後は対象でなくなった。「今後表示しない」が選ばれた
                rationaleBeforeLaunch -> {
                    permanentlyDenied = true
                }

                // 初回のダイアログを閉じただけの場合も同じ状態になるため、2回続いたときに初めて恒久拒否とみなす
                else -> {
                    ambiguousDenials++
                    permanentlyDenied = ambiguousDenials >= AMBIGUOUS_DENIALS_FOR_PERMANENT_DENIAL
                }
            }
            currentOnResult()
        }
    return remember(launcher, openSettings, activity, permission) {
        val request: (Boolean) -> Unit = { openSettingsWhenPermanentlyDenied ->
            if (permanentlyDenied) {
                if (openSettingsWhenPermanentlyDenied) openSettings()
            } else {
                rationaleBeforeLaunch = activity.shouldShowRationale(permission)
                launcher.launch(permission)
            }
        }
        request
    }
}

private const val AMBIGUOUS_DENIALS_FOR_PERMANENT_DENIAL = 2

private fun Activity?.shouldShowRationale(permission: String): Boolean =
    this != null && ActivityCompat.shouldShowRequestPermissionRationale(this, permission)

private fun Context.findActivity(): Activity? {
    var current: Context? = this
    while (current is ContextWrapper) {
        if (current is Activity) return current
        current = current.baseContext
    }
    return null
}
