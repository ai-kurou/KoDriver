@file:Suppress("FunctionNaming")

package kurou.kodriver.presentation

import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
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
import org.junit.runner.RunWith
import org.koin.core.context.startKoin
import org.koin.core.context.stopKoin
import org.koin.dsl.module
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import kotlin.test.assertEquals

@OptIn(ExperimentalCoroutinesApi::class, ExperimentalMaterial3AdaptiveApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class OtherContentAccessLocalNetworkPermissionAndroidTest {
    private val rule = createAndroidComposeRule<ComponentActivity>()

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

    // アクティビティの破棄時に ViewModel の clear が呼ばれるため、relaxed にする
    private val viewModel: OtherListViewModel = mockk(relaxed = true)

    @Test
    fun `許可済みのローカルネットワーク権限の項目をクリックするとアプリ詳細設定画面を開き権限を要求しない`() {
        every { viewModel.uiState } returns
            MutableStateFlow(
                OtherListUiState(
                    items = listOf(OtherListItemType.AccessLocalNetworkPermission),
                    accessLocalNetworkPermissionGranted = true,
                ),
            )
        excludeRecords { viewModel.uiState }
        every { viewModel.checkUpdate() } returns Unit
        every { viewModel.checkStartupEnabled() } returns Unit
        every { viewModel.checkAccessLocalNetworkPermission() } returns Unit
        every { viewModel.checkRecordAudioPermission() } returns Unit
        every { viewModel.consumeResetResult() } returns Unit
        every { viewModel.consumeAutoReadoutSettingsResetResult() } returns Unit
        every { viewModel.consumeManualReadoutSettingsResetResult() } returns Unit
        var requestCount = 0
        startKoin { modules(module { single { viewModel } }) }
        try {
            rule.setContent {
                CompositionLocalProvider(LocalRequestAccessLocalNetworkPermission provides { requestCount++ }) {
                    AppTheme { OtherContent() }
                }
            }

            rule.onNodeWithText("ローカルネットワークへのアクセス許可").performClick()

            val startedIntent = shadowOf(rule.activity).nextStartedActivity
            assertEquals(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, startedIntent.action)
            assertEquals("package:${rule.activity.packageName}", startedIntent.data.toString())
            assertEquals(0, requestCount)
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
