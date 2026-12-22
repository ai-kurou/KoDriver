package kurou.kodriver.domain.iracingwindows.usecase

import kurou.kodriver.domain.iracingwindows.repository.IracingWindowsStatusRepository

public class CheckIracingWindowsConnectionUseCase(
    private val repository: IracingWindowsStatusRepository,
) {
    public suspend operator fun invoke(): Boolean = repository.isConnected()
}
