package kurou.kodriver.presentation

import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import io.mockk.confirmVerified
import io.mockk.every
import io.mockk.excludeRecords
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import kurou.kodriver.feature.otherlist.OtherListItemType
import kurou.kodriver.feature.otherlist.OtherListUiState
import kurou.kodriver.feature.otherlist.OtherListViewModel
import org.junit.Rule
import org.junit.Test
import org.junit.rules.ExternalResource
import org.junit.rules.RuleChain
import org.junit.rules.TestRule
import org.koin.core.context.startKoin
import org.koin.core.context.stopKoin
import org.koin.dsl.module

@OptIn(ExperimentalCoroutinesApi::class, ExperimentalMaterial3AdaptiveApi::class)
class OtherContentRecordAudioPermissionWiringTest {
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

    private val viewModel: OtherListViewModel = mockk()

    @Test
    fun `マイク権限の項目をクリックしても許可状態に関わらず例外なく動作し一覧復帰時に権限を再確認する`() {
        val state =
            MutableStateFlow(
                OtherListUiState(
                    items = listOf(OtherListItemType.RecordAudioPermission),
                    recordAudioPermissionGranted = false,
                ),
            )
        every { viewModel.uiState } returns state
        excludeRecords { viewModel.uiState }
        every { viewModel.checkUpdate() } returns Unit
        every { viewModel.checkStartupEnabled() } returns Unit
        every { viewModel.checkAccessLocalNetworkPermission() } returns Unit
        every { viewModel.checkRecordAudioPermission() } returns Unit
        every { viewModel.consumeResetResult() } returns Unit
        every { viewModel.consumeAutoReadoutSettingsResetResult() } returns Unit
        every { viewModel.consumeManualReadoutSettingsResetResult() } returns Unit
        startKoin { modules(module { single { viewModel } }) }
        try {
            rule.setContent { AppTheme { OtherContent() } }

            rule.onNodeWithText("マイクの権限").performClick()
            rule.onNodeWithText("許可されていません").assertExists()

            state.update { it.copy(recordAudioPermissionGranted = true) }
            rule.onNodeWithText("マイクの権限").performClick()
            rule.onNodeWithText("許可済み").assertExists()

            verify(exactly = 1) { viewModel.checkUpdate() }
            verify(exactly = 1) { viewModel.checkStartupEnabled() }
            verify(exactly = 1) { viewModel.checkAccessLocalNetworkPermission() }
            verify(exactly = 1) { viewModel.checkRecordAudioPermission() }
            confirmVerified(viewModel)
        } finally {
            stopKoin()
        }
    }
}
