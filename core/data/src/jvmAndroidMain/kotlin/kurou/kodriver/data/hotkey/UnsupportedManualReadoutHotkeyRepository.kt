package kurou.kodriver.data.hotkey

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.flowOf
import kurou.kodriver.domain.manualreadout.model.ManualReadoutRequest
import kurou.kodriver.domain.manualreadout.repository.ManualReadoutHotkeyRepository
import kurou.kodriver.domain.model.HotkeyRegistrationState
import kurou.kodriver.domain.model.Simulator

internal class UnsupportedManualReadoutHotkeyRepository : ManualReadoutHotkeyRepository {
    override fun pressStream(): Flow<ManualReadoutRequest> = emptyFlow()

    override fun registrationStateStream(
        simulator: Simulator,
        setId: String,
    ): Flow<HotkeyRegistrationState> = flowOf(HotkeyRegistrationState.Unsupported)

    override suspend fun retryRegistration(
        simulator: Simulator,
        setId: String,
    ) = Unit
}
