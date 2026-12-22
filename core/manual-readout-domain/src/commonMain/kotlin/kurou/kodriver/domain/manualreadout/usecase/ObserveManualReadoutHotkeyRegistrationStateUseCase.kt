package kurou.kodriver.domain.manualreadout.usecase

import kotlinx.coroutines.flow.Flow
import kurou.kodriver.domain.manualreadout.repository.ManualReadoutHotkeyRepository
import kurou.kodriver.domain.model.HotkeyRegistrationState
import kurou.kodriver.domain.model.Simulator

public class ObserveManualReadoutHotkeyRegistrationStateUseCase(
    private val repository: ManualReadoutHotkeyRepository,
) {
    public operator fun invoke(
        simulator: Simulator,
        setId: String,
    ): Flow<HotkeyRegistrationState> = repository.registrationStateStream(simulator, setId)
}
