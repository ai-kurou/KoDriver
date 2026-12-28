package kurou.kodriver.feature.otherlogdetail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kurou.kodriver.domain.telemetrylog.usecase.ObserveTelemetryLogDetailUseCase

internal class OtherLogDetailViewModel(
    observeTelemetryLogDetail: ObserveTelemetryLogDetailUseCase,
) : ViewModel() {
    private val selectedLogId = MutableStateFlow<Long?>(null)

    val uiState: StateFlow<OtherLogDetailUiState> =
        OtherLogDetailFlow(
            selectedLogId = selectedLogId,
            observeTelemetryLogDetail = observeTelemetryLogDetail,
        ).uiState.stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = OtherLogDetailUiState(),
        )

    fun setLogId(id: Long) {
        selectedLogId.update { id }
    }
}
