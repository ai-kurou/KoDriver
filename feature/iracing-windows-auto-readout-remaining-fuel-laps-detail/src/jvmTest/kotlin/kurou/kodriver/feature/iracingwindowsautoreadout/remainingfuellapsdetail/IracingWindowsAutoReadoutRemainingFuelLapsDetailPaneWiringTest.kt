package kurou.kodriver.feature.iracingwindowsautoreadout.remainingfuellapsdetail

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.hasProgressBarRangeInfo
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performSemanticsAction
import io.mockk.confirmVerified
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import kurou.kodriver.core.designsystem.KoDriverTheme
import kurou.kodriver.domain.iracingwindows.model.IRACING_WINDOWS_REMAINING_FUEL_LAPS_READOUT_TEXT_DEFAULT
import org.junit.Rule
import org.junit.Test
import org.junit.rules.ExternalResource
import org.junit.rules.RuleChain
import org.junit.rules.TestRule
import org.koin.core.context.startKoin
import org.koin.core.context.stopKoin
import org.koin.dsl.module

@OptIn(ExperimentalCoroutinesApi::class)
class IracingWindowsAutoReadoutRemainingFuelLapsDetailPaneWiringTest {
    private val rule = createComposeRule()

    @get:Rule
    val rules: TestRule =
        RuleChain
            .outerRule(
                object : ExternalResource() {
                    override fun before() {
                        Dispatchers.setMain(UnconfinedTestDispatcher())
                    }

                    override fun after() {
                        Dispatchers.resetMain()
                    }
                },
            ).around(rule)

    private val viewModel: IracingWindowsAutoReadoutRemainingFuelLapsDetailViewModel = mockk()

    @Test
    fun `Paneは保存通知を待たず表示中の閾値をViewModelの試聴へ渡す`() {
        every { viewModel.uiState } returns
            MutableStateFlow(IracingWindowsAutoReadoutRemainingFuelLapsDetailUiState(isTextToSpeechAvailable = true))
        every { viewModel.onRemainingFuelLapsChanged(5) } returns Unit
        every {
            viewModel.onReadoutTextPreviewClicked(IRACING_WINDOWS_REMAINING_FUEL_LAPS_READOUT_TEXT_DEFAULT, 5)
        } returns Unit
        every { viewModel.onPreviewStopped() } returns Unit
        startKoin { modules(module { single { viewModel } }) }
        try {
            var showPane by mutableStateOf(true)
            rule.setContent {
                KoDriverTheme { if (showPane) IracingWindowsAutoReadoutRemainingFuelLapsDetailPane() }
            }
            rule
                .onNode(hasProgressBarRangeInfo(ProgressBarRangeInfo(3f, 1f..5f, 3)))
                .performScrollTo()
                .performSemanticsAction(SemanticsActions.SetProgress) { it(5f) }
            rule.onAllNodesWithContentDescription("入力した文言を再生")[0].performScrollTo().performClick()
            showPane = false
            rule.waitForIdle()
            verify(exactly = 1) { viewModel.onPreviewStopped() }
            verify(exactly = 1) { viewModel.uiState }
            verify(exactly = 1) { viewModel.onRemainingFuelLapsChanged(5) }
            verify(
                exactly = 1,
            ) { viewModel.onReadoutTextPreviewClicked(IRACING_WINDOWS_REMAINING_FUEL_LAPS_READOUT_TEXT_DEFAULT, 5) }
            confirmVerified(viewModel)
        } finally {
            stopKoin()
        }
    }

    @Test
    fun `ペインを破棄すると試聴を停止する`() {
        every { viewModel.uiState } returns MutableStateFlow(IracingWindowsAutoReadoutRemainingFuelLapsDetailUiState())
        every { viewModel.onPreviewStopped() } returns Unit
        startKoin { modules(module { single { viewModel } }) }
        try {
            var showPane by mutableStateOf(true)
            rule.setContent {
                KoDriverTheme {
                    if (showPane) IracingWindowsAutoReadoutRemainingFuelLapsDetailPane()
                }
            }
            rule.waitForIdle()
            showPane = false
            rule.waitForIdle()
            verify(exactly = 1) { viewModel.uiState }
            verify(exactly = 1) { viewModel.onPreviewStopped() }
            confirmVerified(viewModel)
        } finally {
            stopKoin()
        }
    }
}
