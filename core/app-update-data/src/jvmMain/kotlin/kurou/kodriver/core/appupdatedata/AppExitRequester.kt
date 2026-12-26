package kurou.kodriver.core.appupdatedata

import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.receiveAsFlow

/**
 * アプリの終了を依頼する。インストーラーの起動後に、アプリ側（`Main.kt` の `exitApplication`）へ終了を伝えるために使う。
 */
public class AppExitRequester {
    private val channel = Channel<Unit>(Channel.CONFLATED)

    /** 終了の依頼。購読側が `exitApplication()` を呼ぶ。 */
    public val requests: Flow<Unit> = channel.receiveAsFlow()

    public fun request() {
        channel.trySend(Unit)
    }
}
