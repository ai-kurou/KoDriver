package kurou.kodriver.domain.acewindows.usecase

import kotlinx.coroutines.flow.Flow
import kurou.kodriver.domain.acewindows.repository.AceWindowsFfbClippingPreferencesRepository

public class ObserveAceWindowsFfbClippingReadoutTextUseCase(
    private val repository: AceWindowsFfbClippingPreferencesRepository,
) {
    public operator fun invoke(): Flow<String> = repository.observeReadoutText()
}
