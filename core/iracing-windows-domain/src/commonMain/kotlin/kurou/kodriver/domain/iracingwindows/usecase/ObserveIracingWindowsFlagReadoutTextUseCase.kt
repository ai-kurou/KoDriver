package kurou.kodriver.domain.iracingwindows.usecase

import kotlinx.coroutines.flow.Flow
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsFlagReadoutTextKey
import kurou.kodriver.domain.iracingwindows.repository.IracingWindowsFlagReadoutTextPreferencesRepository

/** フラッグごとのカスタム読み上げ文言を [IracingWindowsFlagReadoutTextKey] を指定して取得する。 */
public class ObserveIracingWindowsFlagReadoutTextUseCase(
    private val repository: IracingWindowsFlagReadoutTextPreferencesRepository,
) {
    public operator fun invoke(key: IracingWindowsFlagReadoutTextKey): Flow<String> = repository.observeText(key)
}
