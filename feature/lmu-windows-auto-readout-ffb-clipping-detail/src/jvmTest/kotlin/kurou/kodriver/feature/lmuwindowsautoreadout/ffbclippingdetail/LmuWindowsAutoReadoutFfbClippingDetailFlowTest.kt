package kurou.kodriver.feature.lmuwindowsautoreadout.ffbclippingdetail

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runTest
import kurou.kodriver.domain.lmuwindows.model.LMU_WINDOWS_FFB_CLIPPING_READOUT_TEXT_DEFAULT
import kurou.kodriver.domain.model.LmuWindowsReadoutItemKey
import kurou.kodriver.domain.model.ReadoutItemKey
import kotlin.test.Test
import kotlin.test.assertEquals

class LmuWindowsAutoReadoutFfbClippingDetailFlowTest {
    @Test
    fun `既定の入力から既定のUiStateを合成し更新を反映する`() =
        runTest {
            val enabledStates = MutableStateFlow<Map<ReadoutItemKey, Boolean>>(emptyMap())
            val readoutText = MutableStateFlow(LMU_WINDOWS_FFB_CLIPPING_READOUT_TEXT_DEFAULT)
            val isTextToSpeechAvailable = MutableStateFlow(false)
            val flow =
                LmuWindowsAutoReadoutFfbClippingDetailFlow(enabledStates, readoutText, isTextToSpeechAvailable).uiState
            assertEquals(LmuWindowsAutoReadoutFfbClippingDetailUiState(), flow.first())

            val states = mutableListOf<LmuWindowsAutoReadoutFfbClippingDetailUiState>()
            backgroundScope.launch { flow.collect { states.add(it) } }
            testScheduler.runCurrent()

            enabledStates.update { mapOf(LmuWindowsReadoutItemKey.FfbClipping.DetailEnabled to false) }
            readoutText.update { "ステアリング限界" }
            isTextToSpeechAvailable.update { true }
            testScheduler.runCurrent()

            assertEquals(
                LmuWindowsAutoReadoutFfbClippingDetailUiState(
                    readoutText = "ステアリング限界",
                    isTextToSpeechAvailable = true,
                    enabled = false,
                ),
                states.last(),
            )
        }
}
