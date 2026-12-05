package kurou.kodriver.presentation

import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import kurou.kodriver.domain.serverconnection.repository.AccessLocalNetworkPermissionRepository
import kurou.kodriver.domain.serverconnection.repository.ServerConnectivityRepository
import kurou.kodriver.domain.serverconnection.repository.ServerIpPreferencesRepository
import kurou.kodriver.domain.serverconnection.repository.WindowsServerDiscoveryRepository
import kurou.kodriver.domain.serverconnection.usecase.CheckAccessLocalNetworkPermissionGrantedUseCase
import kurou.kodriver.feature.otherlist.OtherListItemType
import kurou.kodriver.feature.otherserveripdetail.otherServerIpDetailModule
import org.junit.Rule
import org.junit.Test
import org.junit.rules.ExternalResource
import org.junit.rules.RuleChain
import org.junit.rules.TestRule
import org.koin.core.context.startKoin
import org.koin.core.context.stopKoin
import org.koin.dsl.module

/**
 * Desktop では一覧から除外される ServerIp 項目の分岐を、DefaultOtherDetailContent 経由で検証する。
 */
@OptIn(ExperimentalCoroutinesApi::class)
class DefaultOtherDetailContentServerIpTest {
    private val rule = createComposeRule()

    @get:Rule
    val rules: TestRule =
        RuleChain
            .outerRule(
                object : ExternalResource() {
                    override fun before() {
                        Dispatchers.setMain(UnconfinedTestDispatcher())
                        startKoin {
                            modules(
                                otherServerIpDetailModule,
                                module {
                                    single<ServerIpPreferencesRepository> {
                                        object : ServerIpPreferencesRepository {
                                            override fun serverIp() = flowOf<String?>("")

                                            override suspend fun saveServerIp(ip: String) = Unit
                                        }
                                    }
                                    single { ServerConnectivityRepository { true } }
                                    single { WindowsServerDiscoveryRepository { flowOf(emptyList()) } }
                                    single {
                                        CheckAccessLocalNetworkPermissionGrantedUseCase(
                                            object : AccessLocalNetworkPermissionRepository {
                                                override fun isGranted() = true
                                            },
                                        )
                                    }
                                },
                            )
                        }
                    }

                    override fun after() {
                        stopKoin()
                        Dispatchers.resetMain()
                    }
                },
            ).around(rule)

    @Test
    fun `接続先サーバーを選択するとIPアドレスの設定を表示する`() {
        rule.setContent {
            MaterialTheme {
                DefaultOtherDetailContent(
                    itemType = OtherListItemType.ServerIp,
                    selectedSimulatorId = "",
                    canNavigateBack = false,
                    onBack = {},
                    feedbackTelemetryLogId = null,
                    feedbackAttachRequestId = 0L,
                )
            }
        }

        rule.onNodeWithText("インストールガイドを開く").assertIsDisplayed()
    }
}
