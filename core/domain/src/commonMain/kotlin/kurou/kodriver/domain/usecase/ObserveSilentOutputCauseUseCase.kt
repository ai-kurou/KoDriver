package kurou.kodriver.domain.usecase

import kotlinx.coroutines.flow.Flow
import kurou.kodriver.domain.model.SilentOutputCause
import kurou.kodriver.domain.repository.AudioOutputStatusRepository

public class ObserveSilentOutputCauseUseCase(
    private val repository: AudioOutputStatusRepository,
) {
    public operator fun invoke(): Flow<SilentOutputCause?> = repository.observeSilentCause()
}
