package kurou.kodriver.domain.iracingwindows.repository

import kotlinx.coroutines.flow.Flow
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsStatusData

public interface IracingWindowsStatusRepository {
    public fun statusStream(): Flow<IracingWindowsStatusData>

    /** 共有メモリの接続ビットが立ち、かつ `tickCount` が進んでいる間だけ true を返す。 */
    public suspend fun isConnected(): Boolean
}
