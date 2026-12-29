package kurou.kodriver.domain.acewindows.repository

import kotlinx.coroutines.flow.Flow
import kurou.kodriver.domain.acewindows.model.AceWindowsCarGapData

/**
 * Assetto Corsa EVO の Windows 共有メモリから前車・後車とのギャップを読む Repository。
 */
public interface AceWindowsCarGapRepository {
    /** 前車・後車とのギャップを継続配信する cold Flow。 */
    public fun carGapStream(): Flow<AceWindowsCarGapData>
}
