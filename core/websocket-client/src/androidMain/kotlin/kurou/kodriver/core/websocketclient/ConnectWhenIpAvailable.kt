package kurou.kodriver.core.websocketclient

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.flatMapLatest

/**
 * サーバーの IP の [Flow] を、[connect] が返す接続の [Flow] へつなぐ。
 *
 * IP が null の間は [connect] を呼ばず何も流さない。IP が変わると前の接続を打ち切り、
 * 新しい値があれば接続し直す。
 */
@OptIn(ExperimentalCoroutinesApi::class)
public fun <T> Flow<String?>.connectWhenIpAvailable(connect: (ip: String) -> Flow<T>): Flow<T> =
    flatMapLatest { ip ->
        if (ip == null) emptyFlow() else connect(ip)
    }
