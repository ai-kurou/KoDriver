package kurou.kodriver.feature.iracingwindowsautoreadout.pitlimiterdetail

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runTest
import kurou.kodriver.domain.iracingwindows.model.IRACING_WINDOWS_PIT_LIMITER_READOUT_TEXT_DEFAULT
import kurou.kodriver.domain.model.IracingWindowsReadoutItemKey
import kurou.kodriver.domain.model.ReadoutItemKey
import kotlin.test.Test
import kotlin.test.assertEquals

class IracingWindowsAutoReadoutPitLimiterDetailFlowTest {
    @Test
    fun `既定の入力から既定のUiStateを合成し更新を反映する`() =
        runTest {
            val enabledStates = MutableStateFlow<Map<ReadoutItemKey, Boolean>>(emptyMap())
            val readoutText = MutableStateFlow(IRACING_WINDOWS_PIT_LIMITER_READOUT_TEXT_DEFAULT)
            val isTextToSpeechAvailable = MutableStateFlow(false)
            val flow =
                IracingWindowsAutoReadoutPitLimiterDetailFlow(enabledStates, readoutText, isTextToSpeechAvailable)
                    .uiState
            assertEquals(IracingWindowsAutoReadoutPitLimiterDetailUiState(), flow.first())

            val states = mutableListOf<IracingWindowsAutoReadoutPitLimiterDetailUiState>()
            backgroundScope.launch { flow.collect { states.add(it) } }
            testScheduler.runCurrent()

            enabledStates.update { mapOf(IracingWindowsReadoutItemKey.PitLimiter.DetailEnabled to false) }
            readoutText.update { "リミッター確認" }
            isTextToSpeechAvailable.update { true }
            testScheduler.runCurrent()

            assertEquals(
                IracingWindowsAutoReadoutPitLimiterDetailUiState(
                    readoutText = "リミッター確認",
                    isTextToSpeechAvailable = true,
                    enabled = false,
                ),
                states.last(),
            )
        }
}
