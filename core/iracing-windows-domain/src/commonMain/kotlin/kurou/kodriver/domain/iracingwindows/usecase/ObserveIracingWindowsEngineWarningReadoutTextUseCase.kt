package kurou.kodriver.domain.iracingwindows.usecase

import kotlinx.coroutines.flow.Flow
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsEngineWarningType
import kurou.kodriver.domain.iracingwindows.repository.IracingWindowsEngineWarningPreferencesRepository

/** エンジン警告のカスタム読み上げ文言を [IracingWindowsEngineWarningType] を指定して取得する。 */
public class ObserveIracingWindowsEngineWarningReadoutTextUseCase(
    private val repository: IracingWindowsEngineWarningPreferencesRepository,
) {
    public operator fun invoke(type: IracingWindowsEngineWarningType): Flow<String> =
        repository.observeReadoutText(type)
}
