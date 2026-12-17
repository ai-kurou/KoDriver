package kurou.kodriver.feature.otherconsoleipdetail

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.test.runTest
import kurou.kodriver.domain.serverconnection.model.DiscoveredConsole
import kurou.kodriver.domain.serverconnection.model.DiscoveredConsoleStatus
import kurou.kodriver.domain.serverconnection.model.Ps5Game
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse

class OtherConsoleIpDetailFlowTest {
    private val savedAddress = MutableStateFlow<String?>("192.168.1.1")
    private val savedPort = MutableStateFlow(33740)
    private val mutableState = MutableStateFlow(OtherConsoleIpDetailMutableState())
    private val discovery = MutableStateFlow(Ps5Discovery())
    private val permissionGranted = MutableStateFlow(true)

    // 既定のポート33740・許可あり・検索済みで見つかっていない状態の画面状態
    private fun uiState(
        inputAddress: String = "",
        isInputValid: Boolean = true,
        ps5SearchState: Ps5SearchState = Ps5SearchState.NotFound,
    ) = OtherConsoleIpDetailUiState(
        inputAddress = inputAddress,
        isInputValid = isInputValid,
        ps5SearchState = ps5SearchState,
    )

    private fun createFlow() =
        OtherConsoleIpDetailFlow(
            savedAddress = savedAddress,
            savedPort = savedPort,
            mutableState = mutableState,
            discovery = discovery,
            accessLocalNetworkPermissionGranted = permissionGranted,
        )

    private val ps5Ready = DiscoveredConsole("PS5-001", "192.168.1.20", DiscoveredConsoleStatus.Ready)
    private val ps5Standby = DiscoveredConsole("PS5-002", "192.168.1.21", DiscoveredConsoleStatus.Standby)

    @Test
    fun `初期状態と保存済みIPのフォールバックを返す`() =
        runTest {
            val flow = createFlow()
            assertEquals(OtherConsoleIpDetailUiState(), flow.initialUiState)
            assertEquals(uiState(inputAddress = "192.168.1.1"), flow.uiState.first())
            savedAddress.update { "" }
            assertEquals(uiState(), flow.uiState.first())
            savedAddress.update { "10.0.0.1" }
            assertEquals("10.0.0.1", flow.uiState.first().inputAddress)
            savedAddress.update { "invalid" }
            assertFalse(flow.uiState.first().isInputValid)
        }

    @Test
    fun `保存済みIPがnullなら空文字へフォールバックする`() =
        runTest {
            savedAddress.update { null }
            val flow = createFlow()

            assertEquals(uiState(), flow.uiState.first())
            mutableState.update { it.copy(userInput = "10.0.0.1") }
            assertEquals(uiState(inputAddress = "10.0.0.1"), flow.uiState.first())
            mutableState.update { it.copy(userInput = null) }
            assertEquals(uiState(), flow.uiState.first())
            savedAddress.update { "192.168.1.2" }
            assertEquals(uiState(inputAddress = "192.168.1.2"), flow.uiState.first())
            savedAddress.update { null }
            assertEquals(uiState(), flow.uiState.first())
        }

    @Test
    fun `入力を優先して空文字と不正IPと境界値を検証する`() =
        runTest {
            val flow = createFlow()
            val inputs =
                listOf(
                    "" to true,
                    "invalid" to false,
                    "1.2.3" to false,
                    "1.2.3.4.5" to false,
                    "1..3.4" to false,
                    "-1.0.0.1" to false,
                    "256.0.0.1" to false,
                    "+1.+2.+3.+4" to false,
                    "-0.0.0.0" to false,
                    "１９２.168.1.2" to false,
                    "010.0.0.1" to false,
                    "0.0.0.0" to true,
                    "255.255.255.255" to true,
                )
            for ((input, valid) in inputs) {
                mutableState.update { it.copy(userInput = input) }
                assertEquals(uiState(inputAddress = input, isInputValid = valid), flow.uiState.first())
                assertEquals(input.isNotEmpty() && valid, isValidConsoleIpAddress(input))
            }
            savedAddress.update { "10.0.0.2" }
            assertEquals("255.255.255.255", flow.uiState.first().inputAddress)
            mutableState.update { it.copy(userInput = null) }
            assertEquals("10.0.0.2", flow.uiState.first().inputAddress)
        }

    @Test
    fun `選択ポートを優先して未選択時は最新の保存ポートへ戻る`() =
        runTest {
            val flow = createFlow()
            assertEquals(33740, flow.uiState.first().selectedPort)
            savedPort.update { 33741 }
            assertEquals(33741, flow.uiState.first().selectedPort)
            mutableState.update { it.copy(userSelectedPort = 33740) }
            assertEquals(33740, flow.uiState.first().selectedPort)
            savedPort.update { 33740 }
            mutableState.update { it.copy(userSelectedPort = 33741) }
            assertEquals(33741, flow.uiState.first().selectedPort)
            mutableState.update { it.copy(userSelectedPort = null) }
            assertEquals(33740, flow.uiState.first().selectedPort)
        }

    @Test
    fun `保存状態を反映しリセットすると保存値へ戻る`() =
        runTest {
            val flow = createFlow()
            for (failed in listOf(false, true)) {
                for (saved in listOf(false, true)) {
                    mutableState.update {
                        it.copy(userInput = "10.0.0.1", userSelectedPort = 33741, saveFailed = failed, isSaved = saved)
                    }
                    assertEquals(
                        OtherConsoleIpDetailUiState(
                            inputAddress = "10.0.0.1",
                            selectedPort = 33741,
                            saveFailed = failed,
                            isSaved = saved,
                        ),
                        flow.uiState.first(),
                    )
                }
            }
            mutableState.update { OtherConsoleIpDetailMutableState() }
            assertEquals(uiState(inputAddress = "192.168.1.1"), flow.uiState.first())
        }

    @Test
    fun `PS5の検索状態をポート・許可・検索結果から決める`() =
        runTest {
            val flow = createFlow()
            val cases =
                listOf(
                    Triple(33741, true, Ps5Discovery(listOf(ps5Ready), isSearching = true)) to Ps5SearchState.Hidden,
                    Triple(33740, false, Ps5Discovery(listOf(ps5Ready))) to Ps5SearchState.PermissionRequired,
                    Triple(33740, true, Ps5Discovery(listOf(ps5Ready), isSearching = true)) to Ps5SearchState.Found,
                    Triple(33740, true, Ps5Discovery(listOf(ps5Ready))) to Ps5SearchState.Found,
                    Triple(33740, true, Ps5Discovery(isSearching = true)) to Ps5SearchState.Searching,
                    Triple(33740, true, Ps5Discovery()) to Ps5SearchState.NotFound,
                )
            for ((input, expected) in cases) {
                val (port, granted, found) = input
                mutableState.update { it.copy(userSelectedPort = port) }
                permissionGranted.update { granted }
                discovery.update { found }
                assertEquals(expected, flow.uiState.first().ps5SearchState, "$input")
            }
        }

    @Test
    fun `見つかったPS5を一覧にし、未選択なら先頭を選択中にして、選択を優先する`() =
        runTest {
            val flow = createFlow()
            discovery.update { Ps5Discovery(listOf(ps5Ready, ps5Standby)) }

            val found = flow.uiState.first()
            assertEquals(listOf(ps5Ready, ps5Standby), found.discoveredConsoles)
            assertEquals(ps5Ready, found.selectedDiscoveredConsole)

            mutableState.update { it.copy(selectedDiscoveredConsole = ps5Standby) }
            assertEquals(ps5Standby, flow.uiState.first().selectedDiscoveredConsole)

            // GT7 の確認結果で一覧の中身が更新されても、同じ IPアドレスの PS5 を選択中のままにする
            val standbyChecked = ps5Standby.copy(runningGames = setOf(Ps5Game.Gt7))
            discovery.update { Ps5Discovery(listOf(ps5Ready, standbyChecked)) }
            assertEquals(standbyChecked, flow.uiState.first().selectedDiscoveredConsole)
        }

    @Test
    fun `選択ダイアログはPS5が見つかっていて未保存かつ閉じられていない間だけ表示する`() =
        runTest {
            val flow = createFlow()
            val cases =
                listOf(
                    Triple(Ps5Discovery(), false, false) to false,
                    Triple(Ps5Discovery(listOf(ps5Ready)), false, false) to true,
                    Triple(Ps5Discovery(listOf(ps5Ready)), true, false) to false,
                    Triple(Ps5Discovery(listOf(ps5Ready)), false, true) to false,
                )
            for ((input, visible) in cases) {
                val (found, dismissed, saved) = input
                discovery.update { found }
                mutableState.update { it.copy(isDiscoveryDialogDismissed = dismissed, isSaved = saved) }
                assertEquals(visible, flow.uiState.first().isDiscoveryDialogVisible, "$input")
            }
        }
}
