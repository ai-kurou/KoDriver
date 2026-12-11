package kurou.kodriver.feature.acrwindowsautoreadout.remainingdistancedetail

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.hasProgressBarRangeInfo
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTextReplacement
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
import org.junit.Rule
import org.junit.Test
import org.junit.rules.ExternalResource
import org.junit.rules.RuleChain
import org.junit.rules.TestRule
import org.koin.core.context.startKoin
import org.koin.core.context.stopKoin
import org.koin.dsl.module

@OptIn(ExperimentalCoroutinesApi::class)
class AcrWindowsAutoReadoutRemainingDistanceDetailPaneWiringTest {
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

    private val viewModel: AcrWindowsAutoReadoutRemainingDistanceDetailViewModel = mockk()

    @Test
    fun `ペインの操作をViewModelへ渡す`() {
        every { viewModel.uiState } returns
            MutableStateFlow(
                AcrWindowsAutoReadoutRemainingDistanceDetailUiState(
                    thresholdMeters = 2000,
                    distanceReadoutText = "距離文言",
                    progressDivisions = 3,
                    progressReadoutText = "区切り文言",
                    isTextToSpeechAvailable = true,
                ),
            )
        every { viewModel.onEnabledChanged(false) } returns Unit
        every { viewModel.onThresholdChanged(500) } returns Unit
        every { viewModel.onThresholdReset() } returns Unit
        every { viewModel.onProgressEnabledChanged(false) } returns Unit
        every { viewModel.onProgressDivisionsChanged(5) } returns Unit
        every { viewModel.onProgressDivisionsReset() } returns Unit
        every { viewModel.onDistanceReadoutTextChanged("距離新") } returns Unit
        every { viewModel.onDistancePreviewClicked("距離新", 2000) } returns Unit
        every { viewModel.onProgressReadoutTextChanged("区切り新") } returns Unit
        every { viewModel.onProgressPreviewClicked("区切り新", 3) } returns Unit
        every { viewModel.onPreviewStopped() } returns Unit
        startKoin { modules(module { single { viewModel } }) }
        try {
            rule.setContent { KoDriverTheme { AcrWindowsAutoReadoutRemainingDistanceDetailPane() } }
            rule.onNodeWithText("読み上げる距離").performClick()
            rule
                .onNode(hasSetTextAction() and hasText("距離文言"))
                .performScrollTo()
                .performTextReplacement("距離新")
            rule.onNodeWithContentDescription("残り距離の文言を再生").performScrollTo().performClick()
            rule
                .onNode(hasProgressBarRangeInfo(ProgressBarRangeInfo(2000f, 500f..5000f, 44)))
                .performSemanticsAction(SemanticsActions.SetProgress) { it(500f) }
            rule.onNodeWithContentDescription("読み上げる距離をデフォルトに戻す").performClick()
            rule.onNodeWithText("コースの区切り").performScrollTo().performClick()
            rule
                .onNode(hasSetTextAction() and hasText("区切り文言"))
                .performScrollTo()
                .performTextReplacement("区切り新")
            rule.onNodeWithContentDescription("コースの区切りの文言を再生").performScrollTo().performClick()
            rule
                .onNode(hasProgressBarRangeInfo(ProgressBarRangeInfo(3f, 2f..5f, 2)))
                .performScrollTo()
                .performSemanticsAction(SemanticsActions.SetProgress) { it(5f) }
            rule.onNodeWithContentDescription("区切りの等分数をデフォルトに戻す").performScrollTo().performClick()

            verify(exactly = 1) { viewModel.uiState }
            verify(exactly = 1) { viewModel.onEnabledChanged(false) }
            verify(exactly = 1) { viewModel.onThresholdChanged(500) }
            verify(exactly = 1) { viewModel.onThresholdReset() }
            verify(exactly = 1) { viewModel.onProgressEnabledChanged(false) }
            verify(exactly = 1) { viewModel.onProgressDivisionsChanged(5) }
            verify(exactly = 1) { viewModel.onProgressDivisionsReset() }
            verify(exactly = 1) { viewModel.onDistanceReadoutTextChanged("距離新") }
            verify(exactly = 1) { viewModel.onDistancePreviewClicked("距離新", 2000) }
            verify(exactly = 1) { viewModel.onProgressReadoutTextChanged("区切り新") }
            verify(exactly = 1) { viewModel.onProgressPreviewClicked("区切り新", 3) }
            confirmVerified(viewModel)
        } finally {
            stopKoin()
        }
    }

    @Test
    fun `ペインを破棄すると試聴を停止する`() {
        every { viewModel.uiState } returns MutableStateFlow(AcrWindowsAutoReadoutRemainingDistanceDetailUiState())
        every { viewModel.onPreviewStopped() } returns Unit
        startKoin { modules(module { single { viewModel } }) }
        try {
            var showPane by mutableStateOf(true)
            rule.setContent {
                KoDriverTheme {
                    if (showPane) AcrWindowsAutoReadoutRemainingDistanceDetailPane()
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
