package kurou.kodriver.feature.othersharedmemorypollingintervaldetail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kurou.kodriver.domain.launchCapturingErrors
import kurou.kodriver.domain.usecase.ObserveSharedMemoryPollingIntervalUseCase
import kurou.kodriver.domain.usecase.SaveSharedMemoryPollingIntervalUseCase

internal class OtherSharedMemoryPollingIntervalDetailViewModel(
    observeSharedMemoryPollingInterval: ObserveSharedMemoryPollingIntervalUseCase,
    private val saveSharedMemoryPollingInterval: SaveSharedMemoryPollingIntervalUseCase,
) : ViewModel() {
    val uiState: StateFlow<OtherSharedMemoryPollingIntervalDetailUiState> =
        observeSharedMemoryPollingInterval()
            .map { OtherSharedMemoryPollingIntervalDetailUiState(intervalMs = it) }
            .stateIn(
                viewModelScope,
                SharingStarted.WhileSubscribed(5_000),
                OtherSharedMemoryPollingIntervalDetailUiState(),
            )

    fun onIntervalSelected(intervalMs: Long) {
        viewModelScope.launchCapturingErrors { saveSharedMemoryPollingInterval(intervalMs) }
    }
}
