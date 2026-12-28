package kurou.kodriver.feature.main

import kotlinx.coroutines.flow.Flow

/**
 * LmuWindowsBanner の接続状態を監視するインターフェース。
 */
internal interface LmuWindowsBannerConnectionChecker {
    public fun statusFlow(): Flow<ConnectionBannerVmStatus>
}
