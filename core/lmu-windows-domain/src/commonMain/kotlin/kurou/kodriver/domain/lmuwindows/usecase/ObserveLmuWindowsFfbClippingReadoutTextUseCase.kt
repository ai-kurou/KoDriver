package kurou.kodriver.domain.lmuwindows.usecase

import kotlinx.coroutines.flow.Flow
import kurou.kodriver.domain.lmuwindows.repository.LmuWindowsFfbClippingPreferencesRepository

public class ObserveLmuWindowsFfbClippingReadoutTextUseCase(
    private val repository: LmuWindowsFfbClippingPreferencesRepository,
) {
    public operator fun invoke(): Flow<String> = repository.observeReadoutText()
}
