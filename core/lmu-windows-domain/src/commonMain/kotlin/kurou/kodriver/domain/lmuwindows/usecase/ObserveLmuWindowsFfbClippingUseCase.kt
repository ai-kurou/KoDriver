package kurou.kodriver.domain.lmuwindows.usecase

import kotlinx.coroutines.flow.Flow
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsFfbClippingData
import kurou.kodriver.domain.lmuwindows.repository.LmuWindowsFfbClippingRepository

public class ObserveLmuWindowsFfbClippingUseCase(
    private val repository: LmuWindowsFfbClippingRepository,
) {
    public operator fun invoke(): Flow<LmuWindowsFfbClippingData> = repository.ffbClippingStream()
}
