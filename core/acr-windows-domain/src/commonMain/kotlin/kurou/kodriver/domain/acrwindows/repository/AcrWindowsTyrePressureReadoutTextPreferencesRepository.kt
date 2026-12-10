package kurou.kodriver.domain.acrwindows.repository

import kotlinx.coroutines.flow.Flow

/** ACR のタイヤ空気圧警告の読み上げ文言を永続化する。 */
public interface AcrWindowsTyrePressureReadoutTextPreferencesRepository {
    public fun observeLowReadoutText(): Flow<String>

    public suspend fun saveLowReadoutText(text: String)

    public fun observeHighReadoutText(): Flow<String>

    public suspend fun saveHighReadoutText(text: String)
}
