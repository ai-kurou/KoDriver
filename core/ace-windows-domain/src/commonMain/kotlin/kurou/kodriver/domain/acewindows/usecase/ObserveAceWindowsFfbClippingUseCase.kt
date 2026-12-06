package kurou.kodriver.domain.acewindows.usecase

import kotlinx.coroutines.flow.Flow
import kurou.kodriver.domain.acewindows.model.AceWindowsFfbClippingData
import kurou.kodriver.domain.acewindows.repository.AceWindowsFfbClippingRepository

public class ObserveAceWindowsFfbClippingUseCase(
    private val repository: AceWindowsFfbClippingRepository,
) {
    public operator fun invoke(): Flow<AceWindowsFfbClippingData> = repository.ffbClippingStream()
}
