package kurou.kodriver.domain.acewindows.repository

import kotlinx.coroutines.flow.Flow
import kurou.kodriver.domain.acewindows.model.AceWindowsFfbClippingData

/**
 * Assetto Corsa EVO の Windows 共有メモリから FFB 強度（クリッピング状態）を読む Repository。
 */
public interface AceWindowsFfbClippingRepository {
    /** FFB 強度を継続配信する cold Flow。 */
    public fun ffbClippingStream(): Flow<AceWindowsFfbClippingData>
}
