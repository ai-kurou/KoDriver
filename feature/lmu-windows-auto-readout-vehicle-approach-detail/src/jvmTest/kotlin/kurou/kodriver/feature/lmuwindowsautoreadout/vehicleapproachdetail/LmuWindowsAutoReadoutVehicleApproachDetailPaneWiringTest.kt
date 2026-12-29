package kurou.kodriver.feature.lmuwindowsautoreadout.vehicleapproachdetail

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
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
class LmuWindowsAutoReadoutVehicleApproachDetailPaneWiringTest {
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

    private val viewModel: LmuWindowsAutoReadoutVehicleApproachDetailViewModel = mockk()
    private val readoutTextSettings: ReadoutTextSettingsStateHolder = mockk()

    @Test
    fun `ペインを破棄すると試聴を停止する`() {
        every { viewModel.uiState } returns MutableStateFlow(LmuWindowsAutoReadoutVehicleApproachDetailUiState())
        every { viewModel.readoutTextSettings } returns readoutTextSettings
        every { readoutTextSettings.onPreviewStopped() } returns Unit
        startKoin { modules(module { single { viewModel } }) }
        try {
            var showPane by mutableStateOf(true)
            rule.setContent {
                KoDriverTheme {
                    if (showPane) LmuWindowsAutoReadoutVehicleApproachDetailPane()
                }
            }
            rule.waitForIdle()
            showPane = false
            rule.waitForIdle()
            verify(exactly = 1) { viewModel.uiState }
            verify(exactly = 1) { viewModel.readoutTextSettings }
            verify(exactly = 1) { readoutTextSettings.onPreviewStopped() }
            confirmVerified(viewModel, readoutTextSettings)
        } finally {
            stopKoin()
        }
    }

    @Test
    fun `スリーワイド文言の試聴ボタンを押すと試聴する`() {
        every { viewModel.uiState } returns
            MutableStateFlow(LmuWindowsAutoReadoutVehicleApproachDetailUiState(isTextToSpeechAvailable = true))
        every { viewModel.readoutTextSettings } returns readoutTextSettings
        every { readoutTextSettings.onPreviewClicked("スリーワイド") } returns Unit
        every { readoutTextSettings.onPreviewStopped() } returns Unit
        startKoin { modules(module { single { viewModel } }) }
        try {
            var showPane by mutableStateOf(true)
            rule.setContent {
                KoDriverTheme {
                    if (showPane) LmuWindowsAutoReadoutVehicleApproachDetailPane()
                }
            }
            rule.onAllNodes(hasContentDescription("入力した文言を再生"))[2].performScrollTo().performClick()
            showPane = false
            rule.waitForIdle()
            verify(exactly = 1) { viewModel.uiState }
            verify(exactly = 1) { viewModel.readoutTextSettings }
            verify(exactly = 1) { readoutTextSettings.onPreviewClicked("スリーワイド") }
            verify(exactly = 1) { readoutTextSettings.onPreviewStopped() }
            confirmVerified(viewModel, readoutTextSettings)
        } finally {
            stopKoin()
        }
    }
}
