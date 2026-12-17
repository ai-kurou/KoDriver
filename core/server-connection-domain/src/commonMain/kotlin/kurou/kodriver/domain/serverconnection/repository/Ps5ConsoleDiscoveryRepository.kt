package kurou.kodriver.domain.serverconnection.repository

import kotlinx.coroutines.flow.Flow
import kurou.kodriver.domain.serverconnection.model.DiscoveredConsole

/**
 * LAN 内の PS5 を検出する。購読している間だけ検索し、見つかった PS5 の一覧を配信する。
 * 一定時間検索したあとは、新しい一覧を流さずに Flow を完了する。
 */
public fun interface Ps5ConsoleDiscoveryRepository {
    public fun discover(): Flow<List<DiscoveredConsole>>
}
