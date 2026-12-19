package kurou.kodriver.domain.lmuwindows.repository

import kotlinx.coroutines.flow.Flow

/** LMU の FFB クリッピングアナウンスの読み上げ文言を保存する Repository。 */
public interface LmuWindowsFfbClippingPreferencesRepository {
    public suspend fun resetToDefault()

    public fun observeReadoutText(): Flow<String>

    public suspend fun saveReadoutText(text: String)
}
