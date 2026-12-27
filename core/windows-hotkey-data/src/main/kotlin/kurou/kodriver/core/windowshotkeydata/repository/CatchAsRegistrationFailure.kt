package kurou.kodriver.core.windowshotkeydata.repository

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kurou.kodriver.core.windowshotkeydata.GlobalHotkeyEvent
import kurou.kodriver.domain.captureError
import kurou.kodriver.domain.model.HotkeyRegistrationState

/**
 * 1件の登録の監視で起きた例外を記録し、再試行できる登録失敗として通知する。
 * 例外を共有の収集コルーチンへ伝えると他の登録まで止まるため、登録単位で適用する。
 */
internal fun Flow<GlobalHotkeyEvent>.catchAsRegistrationFailure(): Flow<GlobalHotkeyEvent> =
    catch { e ->
        captureError(e)
        emit(GlobalHotkeyEvent.Registration(HotkeyRegistrationState.Failed(errorCode = null)))
    }
