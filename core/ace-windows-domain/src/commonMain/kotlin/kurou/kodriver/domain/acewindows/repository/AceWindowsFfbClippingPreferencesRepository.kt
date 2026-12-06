package kurou.kodriver.domain.acewindows.repository

import kotlinx.coroutines.flow.Flow

/** ACE の FFB クリッピングアナウンスの読み上げ文言を保存する Repository。 */
public interface AceWindowsFfbClippingPreferencesRepository {
    public suspend fun resetToDefault()

    public fun observeReadoutText(): Flow<String>

    public suspend fun saveReadoutText(text: String)
}
