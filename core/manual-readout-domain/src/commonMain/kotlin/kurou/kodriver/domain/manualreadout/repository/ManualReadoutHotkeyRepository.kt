package kurou.kodriver.domain.manualreadout.repository

import kotlinx.coroutines.flow.Flow
import kurou.kodriver.domain.manualreadout.model.ManualReadoutRequest
import kurou.kodriver.domain.model.HotkeyRegistrationState
import kurou.kodriver.domain.model.Simulator

public interface ManualReadoutHotkeyRepository {
    public fun pressStream(): Flow<ManualReadoutRequest>

    public fun registrationStateStream(
        simulator: Simulator,
        setId: String,
    ): Flow<HotkeyRegistrationState>

    public suspend fun retryRegistration(
        simulator: Simulator,
        setId: String,
    )
}
