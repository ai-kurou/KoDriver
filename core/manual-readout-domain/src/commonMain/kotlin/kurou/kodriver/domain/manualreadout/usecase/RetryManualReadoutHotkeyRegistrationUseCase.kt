package kurou.kodriver.domain.manualreadout.usecase

import kurou.kodriver.domain.manualreadout.repository.ManualReadoutHotkeyRepository
import kurou.kodriver.domain.model.Simulator

public class RetryManualReadoutHotkeyRegistrationUseCase(
    private val repository: ManualReadoutHotkeyRepository,
) {
    public suspend operator fun invoke(
        simulator: Simulator,
        setId: String,
    ): Unit = repository.retryRegistration(simulator, setId)
}
