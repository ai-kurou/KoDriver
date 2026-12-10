package kurou.kodriver.feature.acrwindowsautoreadout.remainingdistancedetail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kurou.kodriver.domain.acrwindows.model.ACR_WINDOWS_REMAINING_DISTANCE_METERS_DEFAULT
import kurou.kodriver.domain.acrwindows.usecase.ObserveAcrWindowsRemainingDistanceThresholdUseCase
import kurou.kodriver.domain.acrwindows.usecase.SaveAcrWindowsRemainingDistanceThresholdUseCase
import kurou.kodriver.domain.launchCapturingErrors

/**
 * ACR 残り距離アナウンス詳細設定の ViewModel。
 *
 * 読み上げ距離（メートル）を DataStore に永続化する。
 */
internal class AcrWindowsAutoReadoutRemainingDistanceDetailViewModel(
    observeThreshold: ObserveAcrWindowsRemainingDistanceThresholdUseCase,
    private val saveThreshold: SaveAcrWindowsRemainingDistanceThresholdUseCase,
) : ViewModel() {
    val uiState: StateFlow<AcrWindowsAutoReadoutRemainingDistanceDetailUiState> =
        observeThreshold()
            .map { AcrWindowsAutoReadoutRemainingDistanceDetailUiState(it) }
            .stateIn(
                viewModelScope,
                SharingStarted.WhileSubscribed(5_000),
                AcrWindowsAutoReadoutRemainingDistanceDetailUiState(),
            )

    fun onThresholdChanged(meters: Int) {
        viewModelScope.launchCapturingErrors { saveThreshold(meters) }
    }

    fun onThresholdReset() {
        onThresholdChanged(ACR_WINDOWS_REMAINING_DISTANCE_METERS_DEFAULT)
    }
}
