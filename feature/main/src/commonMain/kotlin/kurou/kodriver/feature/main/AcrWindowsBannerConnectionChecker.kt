package kurou.kodriver.feature.main

import kotlinx.coroutines.flow.Flow

/**
 * AcrWindowsBanner の接続状態を監視するインターフェース。
 */
internal interface AcrWindowsBannerConnectionChecker {
    public fun statusFlow(): Flow<ConnectionBannerVmStatus>
}
