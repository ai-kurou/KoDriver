package kurou.kodriver.domain.acewindows.usecase

import kotlinx.coroutines.flow.Flow
import kurou.kodriver.domain.acewindows.model.AceWindowsCarGapData
import kurou.kodriver.domain.acewindows.repository.AceWindowsCarGapRepository

public class ObserveAceWindowsCarGapUseCase(
    private val repository: AceWindowsCarGapRepository,
) {
    public operator fun invoke(): Flow<AceWindowsCarGapData> = repository.carGapStream()
}
