package kurou.kodriver.domain.iracingwindows.repository

import kotlinx.coroutines.flow.Flow
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsFlagReadoutTextKey

/** iRacing のフラッグごとの自由文言を永続化する。空白文言では読み上げない。 */
public interface IracingWindowsFlagReadoutTextPreferencesRepository {
    public suspend fun resetToDefault()

    public fun observeText(key: IracingWindowsFlagReadoutTextKey): Flow<String>

    public suspend fun saveText(
        key: IracingWindowsFlagReadoutTextKey,
        text: String,
    )
}
