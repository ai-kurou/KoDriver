package kurou.kodriver.domain.acewindows.usecase

import kotlinx.coroutines.flow.Flow
import kurou.kodriver.domain.acewindows.model.AceWindowsMyBestLapData
import kurou.kodriver.domain.acewindows.repository.AceWindowsMyBestLapRepository

public class ObserveAceWindowsMyBestLapUseCase(
    private val repository: AceWindowsMyBestLapRepository,
) {
    public operator fun invoke(): Flow<AceWindowsMyBestLapData> = repository.myBestLapStream()
}
