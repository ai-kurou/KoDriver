package kurou.kodriver.feature.acrwindowsautoreadout.remainingdistancedetail

import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.hasProgressBarRangeInfo
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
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
            MutableStateFlow(AcrWindowsAutoReadoutRemainingDistanceDetailUiState(thresholdMeters = 2000))
        every { viewModel.onEnabledChanged(false) } returns Unit
        every { viewModel.onThresholdChanged(500) } returns Unit
        every { viewModel.onThresholdReset() } returns Unit
        startKoin { modules(module { single { viewModel } }) }
        try {
            rule.setContent { KoDriverTheme { AcrWindowsAutoReadoutRemainingDistanceDetailPane() } }
            rule.onNodeWithText("読み上げる距離").performClick()
            rule
                .onNode(hasProgressBarRangeInfo(ProgressBarRangeInfo(2000f, 500f..5000f, 44)))
                .performSemanticsAction(SemanticsActions.SetProgress) { it(500f) }
            rule.onNodeWithContentDescription("読み上げる距離をデフォルトに戻す").performClick()

            verify(exactly = 1) { viewModel.uiState }
            verify(exactly = 1) { viewModel.onEnabledChanged(false) }
            verify(exactly = 1) { viewModel.onThresholdChanged(500) }
            verify(exactly = 1) { viewModel.onThresholdReset() }
            confirmVerified(viewModel)
        } finally {
            stopKoin()
        }
    }
}
