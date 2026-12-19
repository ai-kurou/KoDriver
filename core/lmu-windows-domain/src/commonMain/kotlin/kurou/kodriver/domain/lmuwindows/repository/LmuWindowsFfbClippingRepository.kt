package kurou.kodriver.domain.lmuwindows.repository

import kotlinx.coroutines.flow.Flow
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsFfbClippingData

/**
 * Le Mans Ultimate の共有メモリから FFB の出力値（クリッピング状態）を読む Repository。
 */
public interface LmuWindowsFfbClippingRepository {
    /** FFB の出力値を継続配信する cold Flow。 */
    public fun ffbClippingStream(): Flow<LmuWindowsFfbClippingData>
}
