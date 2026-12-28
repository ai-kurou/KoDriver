package kurou.kodriver.feature.main

import kotlinx.coroutines.flow.Flow

/**
 * AceWindowsBanner の接続状態を監視するインターフェース。
 */
internal interface AceWindowsBannerConnectionChecker {
    public fun statusFlow(): Flow<ConnectionBannerVmStatus>
}
