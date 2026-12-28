package kurou.kodriver.feature.speechrecognitionlist

import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotDisplayed
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performScrollToIndex
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeUp
import kurou.kodriver.core.designsystem.KoDriverTheme
import kurou.kodriver.core.designsystem.LAP_ESTIMATE_NOTE_TEST_TAG
import kurou.kodriver.domain.model.LapEstimateNote
import kurou.kodriver.domain.model.ManualReadoutItemCategory
import kurou.kodriver.domain.speechrecognition.model.SpeechCommandGuideGroup
import kurou.kodriver.domain.speechrecognition.model.SpeechCommandGuideItem
import org.junit.Rule
import org.junit.Test

class SpeechRecognitionListPaneTest {
    @get:Rule
    val rule = createComposeRule()

    private companion object {
        const val AFTER_LAUNCH_NOTE = "起動後に1周以上走行すると読み上げできます。値は起動後の消費量からの推定です。"
        const val EXCLUDING_PIT_NOTE = "補給・タイヤ交換をした周は計測に使いません。"
        const val SAY_TO_END_NOTE =
            "語句の一部だけでなく、できるだけ最後まではっきり言ってください。"
    }

    private val fuelGroup =
        SpeechCommandGuideGroup(
            category = ManualReadoutItemCategory.FUEL,
            items = listOf(SpeechCommandGuideItem("fuel", "燃料残量", listOf("残り燃料", "ガス"))),
        )

    @Test
    fun `項目がなくても呼びかけの案内を表示する`() {
        rule.setContent { KoDriverTheme { SpeechRecognitionListPaneContent(SpeechRecognitionListUiState()) } }

        rule.onNodeWithTag(SPEECH_RECOGNITION_LIST_PANE_TEST_TAG).assertIsDisplayed()
        rule.onNodeWithText("まずはこう呼びかけます").assertIsDisplayed()
        rule.onNodeWithText("「コドライバー」").assertIsDisplayed()
        listOf("確認音", "下の語句を言う", "読み上げ").forEach { rule.onNodeWithText(it).assertIsDisplayed() }
        rule.onNodeWithText("確認音のあと約6秒以内に言ってください。時間切れになると下降音が鳴ります。").assertIsDisplayed()
        rule.onNodeWithText(SAY_TO_END_NOTE).assertIsDisplayed()
        rule.onNodeWithText("自動読み上げの再生中は止めて先に読み、手動・音声の再生中は順番待ちになります。").assertIsDisplayed()
        rule.onNodeWithText("読み上げる文言は固定です。手動タブで編集した文言は使われません。").assertIsDisplayed()
    }

    @Test
    fun `正式リリース前のシミュレーターの選択中は最上部に正式リリース前の案内を表示する`() {
        rule.setContent {
            KoDriverTheme {
                SpeechRecognitionListPaneContent(SpeechRecognitionListUiState(preReleaseSimulatorId = "ace_windows"))
            }
        }

        rule
            .onNodeWithText(
                "Assetto Corsa EVO（Windows版）は現在正式リリース前のため、シミュレーターとKoDriverのバージョンの組み合わせによっては正しく動作しない場合があります。",
            ).assertIsDisplayed()
    }

    @Test
    fun `正式リリース前でないシミュレーターでは正式リリース前の案内を表示しない`() {
        rule.setContent { KoDriverTheme { SpeechRecognitionListPaneContent(SpeechRecognitionListUiState()) } }

        rule
            .onNodeWithText(
                "Assetto Corsa EVO（Windows版）は現在正式リリース前のため、シミュレーターとKoDriverのバージョンの組み合わせによっては正しく動作しない場合があります。",
            ).assertDoesNotExist()
    }

    @Test
    fun `GT7の案内を出す指示の間はPCから再生しPCのマイクで認識することを表示する`() {
        rule.setContent {
            KoDriverTheme {
                SpeechRecognitionListPaneContent(SpeechRecognitionListUiState(showsGt7Ps5PcAudioHint = true))
            }
        }

        rule.onNodeWithText("読み上げ音声はWindows PCから再生されます。PS5からは再生されません。").assertIsDisplayed()
        rule.onNodeWithText("呼びかけはPCのマイクで認識します。PS5側のマイクは使われません。").assertIsDisplayed()
    }

    @Test
    fun `渡された音声認識のカードを呼びかけの案内の下に表示する`() {
        rule.setContent {
            KoDriverTheme {
                SpeechRecognitionListPaneContent(
                    SpeechRecognitionListUiState(),
                    recognitionCard = { Text("認識カード") },
                )
            }
        }

        rule.onNodeWithText("まずはこう呼びかけます").assertIsDisplayed()
        rule.onNodeWithText("認識カード").assertIsDisplayed()
    }

    @Test
    fun `起動後の走行を求める注記を対象の項目にだけ表示する`() {
        rule.setContent {
            KoDriverTheme {
                SpeechRecognitionListPaneContent(
                    SpeechRecognitionListUiState(
                        groups =
                            listOf(
                                SpeechCommandGuideGroup(
                                    ManualReadoutItemCategory.FUEL,
                                    listOf(
                                        SpeechCommandGuideItem("fuel", "燃料残量", listOf("ガス")),
                                        SpeechCommandGuideItem(
                                            "laps",
                                            "燃料残り周回数",
                                            listOf("燃料周回"),
                                            LapEstimateNote.AFTER_LAUNCH,
                                        ),
                                    ),
                                ),
                            ),
                    ),
                )
            }
        }

        rule.onAllNodesWithTag(LAP_ESTIMATE_NOTE_TEST_TAG).assertCountEquals(1)
        rule.onNodeWithText(AFTER_LAUNCH_NOTE).assertIsDisplayed()
        rule.onNodeWithText(EXCLUDING_PIT_NOTE, substring = true).assertDoesNotExist()
    }

    @Test
    fun `補給とタイヤ交換を除く注記は起動後の走行の案内に続けて表示する`() {
        rule.setContent {
            KoDriverTheme {
                SpeechRecognitionListPaneContent(
                    SpeechRecognitionListUiState(
                        groups =
                            listOf(
                                SpeechCommandGuideGroup(
                                    ManualReadoutItemCategory.TYRE,
                                    listOf(
                                        SpeechCommandGuideItem(
                                            "tyre_laps",
                                            "タイヤ摩耗の残り周回数",
                                            listOf("タイヤ周回"),
                                            LapEstimateNote.AFTER_LAUNCH_EXCLUDING_PIT,
                                        ),
                                    ),
                                ),
                            ),
                    ),
                )
            }
        }

        rule.onNodeWithText(AFTER_LAUNCH_NOTE + EXCLUDING_PIT_NOTE).assertIsDisplayed()
    }

    @Test
    fun `種類の見出しと項目名と語句をすべて表示する`() {
        rule.setContent {
            KoDriverTheme {
                SpeechRecognitionListPaneContent(
                    SpeechRecognitionListUiState(
                        groups =
                            listOf(
                                fuelGroup,
                                SpeechCommandGuideGroup(
                                    ManualReadoutItemCategory.VIRTUAL_ENERGY,
                                    listOf(SpeechCommandGuideItem("ve", "VE残量", listOf("エネルギー"))),
                                ),
                                SpeechCommandGuideGroup(
                                    ManualReadoutItemCategory.TYRE,
                                    listOf(SpeechCommandGuideItem("tyre", "タイヤ温度", listOf("ゴム"))),
                                ),
                                SpeechCommandGuideGroup(
                                    ManualReadoutItemCategory.BRAKE,
                                    listOf(SpeechCommandGuideItem("brake", "ブレーキ温度", listOf("ディスク"))),
                                ),
                                SpeechCommandGuideGroup(
                                    ManualReadoutItemCategory.TIME,
                                    listOf(SpeechCommandGuideItem("lap", "ベストラップ", listOf("ベスト"))),
                                ),
                            ),
                    ),
                )
            }
        }

        listOf("燃料", "タイヤ", "ブレーキ", "タイム", "燃料残量", "残り燃料", "ガス", "ゴム", "ディスク", "バーチャルエネルギー", "VE残量")
            .forEach { rule.onNodeWithText(it, useUnmergedTree = true).assertExists() }
        // 末尾の項目は画面外で未配置になるため、スクロールしてから確認する
        rule.onNodeWithTag(SPEECH_RECOGNITION_LIST_PANE_TEST_TAG).performScrollToNode(hasText("ベストラップ"))
        rule.onNodeWithText("ベストラップ", useUnmergedTree = true).assertExists()
    }

    @Test
    fun `タイムの見出しと項目名と語句を表示する`() {
        rule.setContent {
            KoDriverTheme {
                SpeechRecognitionListPaneContent(
                    SpeechRecognitionListUiState(
                        groups =
                            listOf(
                                SpeechCommandGuideGroup(
                                    ManualReadoutItemCategory.TIME,
                                    listOf(SpeechCommandGuideItem("time", "自己ベストラップ", listOf("自己ベスト"))),
                                ),
                            ),
                    ),
                )
            }
        }

        listOf("タイム", "自己ベストラップ", "自己ベスト").forEach {
            rule.onNodeWithText(it, useUnmergedTree = true).assertExists()
        }
    }

    @Test
    fun `FFBとエンジンとインシデントの見出しと項目名と語句を表示する`() {
        rule.setContent {
            KoDriverTheme {
                SpeechRecognitionListPaneContent(
                    SpeechRecognitionListUiState(
                        groups =
                            listOf(
                                SpeechCommandGuideGroup(
                                    ManualReadoutItemCategory.FORCE_FEEDBACK,
                                    listOf(SpeechCommandGuideItem("ffb", "FFB出力", listOf("エフエフビー"))),
                                ),
                                SpeechCommandGuideGroup(
                                    ManualReadoutItemCategory.ENGINE,
                                    listOf(SpeechCommandGuideItem("engine", "エンジン警告", listOf("エンジンの状態"))),
                                ),
                                SpeechCommandGuideGroup(
                                    ManualReadoutItemCategory.INCIDENT,
                                    listOf(SpeechCommandGuideItem("incident", "インシデントポイント", listOf("インシデント数"))),
                                ),
                            ),
                    ),
                )
            }
        }

        listOf("FFB", "FFB出力", "エフエフビー", "エンジン", "エンジン警告", "エンジンの状態", "インシデント", "インシデント数").forEach {
            rule.onNodeWithText(it, useUnmergedTree = true).assertExists()
        }
    }

    @Test
    fun `項目のカードに語句の数を表示する`() {
        rule.setContent {
            KoDriverTheme {
                SpeechRecognitionListPaneContent(
                    SpeechRecognitionListUiState(groups = listOf(fuelGroup)),
                )
            }
        }

        rule.onNodeWithText("2通り", useUnmergedTree = true).assertExists()
    }

    @Test
    fun `scrollToTopRequestが増えると一覧を先頭へ戻す`() {
        val items = (1..30).map { SpeechCommandGuideItem("item-$it", "項目$it", listOf("語句$it")) }
        val groups = listOf(SpeechCommandGuideGroup(ManualReadoutItemCategory.FUEL, items))
        var scrollToTopRequest by mutableIntStateOf(0)
        rule.setContent {
            KoDriverTheme {
                SpeechRecognitionListPaneContent(
                    SpeechRecognitionListUiState(groups = groups),
                    scrollToTopRequest = scrollToTopRequest,
                )
            }
        }
        rule.onNodeWithTag(SPEECH_RECOGNITION_LIST_PANE_TEST_TAG).performScrollToIndex(30)
        rule.onNodeWithText("まずはこう呼びかけます").assertDoesNotExist()

        rule.runOnIdle { scrollToTopRequest++ }
        rule.waitForIdle()

        rule.onNodeWithText("まずはこう呼びかけます").assertIsDisplayed()
    }

    @Test
    fun `読み上げられた項目が画面外なら、その項目まで自動でスクロールする`() {
        val items = (1..30).map { SpeechCommandGuideItem("item-$it", "項目$it", listOf("語句$it")) }
        val groups = listOf(SpeechCommandGuideGroup(ManualReadoutItemCategory.FUEL, items))
        var uiState by mutableStateOf(SpeechRecognitionListUiState(groups = groups))
        rule.setContent { KoDriverTheme { SpeechRecognitionListPaneContent(uiState) } }
        rule.onNodeWithText("語句30", useUnmergedTree = true).assertDoesNotExist()

        uiState = uiState.copy(highlight = SpeechPhraseHighlight("item-30", "語句30", 1))
        rule.waitForIdle()

        rule.onNodeWithText("語句30", useUnmergedTree = true).assertIsDisplayed()
    }

    @Test
    fun `強調の指示では対象の項目が先頭に来るまでスクロールし、1つ手前の項目は画面の外に出る`() {
        val items = (1..30).map { SpeechCommandGuideItem("item-$it", "項目$it", listOf("語句$it")) }
        val groups = listOf(SpeechCommandGuideGroup(ManualReadoutItemCategory.FUEL, items))
        var uiState by mutableStateOf(SpeechRecognitionListUiState(groups = groups))
        rule.setContent {
            KoDriverTheme { SpeechRecognitionListPaneContent(uiState, recognitionCard = { Text("認識カード") }) }
        }

        uiState = uiState.copy(highlight = SpeechPhraseHighlight("item-15", "語句15", 1))
        rule.waitForIdle()

        rule.onNodeWithText("語句15", useUnmergedTree = true).assertIsDisplayed()
        rule.onNodeWithText("語句14", useUnmergedTree = true).assertIsNotDisplayed()
    }

    @Test
    fun `最上部に案内があるときも、強調の指示では対象の項目が先頭に来るまでスクロールし、1つ手前の項目は画面の外に出る`() {
        val items = (1..30).map { SpeechCommandGuideItem("item-$it", "項目$it", listOf("語句$it")) }
        val groups = listOf(SpeechCommandGuideGroup(ManualReadoutItemCategory.FUEL, items))
        var uiState by mutableStateOf(
            SpeechRecognitionListUiState(
                groups = groups,
                preReleaseSimulatorId = "ace_windows",
                showsGt7Ps5PcAudioHint = true,
            ),
        )
        rule.setContent {
            KoDriverTheme { SpeechRecognitionListPaneContent(uiState, recognitionCard = { Text("認識カード") }) }
        }

        uiState = uiState.copy(highlight = SpeechPhraseHighlight("item-15", "語句15", 1))
        rule.waitForIdle()

        rule.onNodeWithText("語句15", useUnmergedTree = true).assertIsDisplayed()
        rule.onNodeWithText("語句14", useUnmergedTree = true).assertIsNotDisplayed()
    }

    @Test
    fun `読み上げられた項目が既に見えているなら、スクロールせず強調だけ行う`() {
        var uiState by mutableStateOf(SpeechRecognitionListUiState(groups = listOf(fuelGroup)))
        rule.setContent { KoDriverTheme { SpeechRecognitionListPaneContent(uiState) } }

        uiState = uiState.copy(highlight = SpeechPhraseHighlight("fuel", "ガス", 1))
        rule.waitForIdle()

        rule.onNodeWithText("まずはこう呼びかけます").assertIsDisplayed()
        rule.onNodeWithText("ガス", useUnmergedTree = true).assertIsDisplayed()
    }

    @Test
    fun `案内にない項目の強調指示では何も起きない`() {
        var uiState by mutableStateOf(SpeechRecognitionListUiState(groups = listOf(fuelGroup)))
        rule.setContent { KoDriverTheme { SpeechRecognitionListPaneContent(uiState) } }

        uiState = uiState.copy(highlight = SpeechPhraseHighlight("unknown", "未登録", 1))
        rule.waitForIdle()

        rule.onNodeWithText("まずはこう呼びかけます").assertIsDisplayed()
    }

    @Test
    fun `強調の指示を外すと元の表示に戻る`() {
        var uiState by mutableStateOf(SpeechRecognitionListUiState(groups = listOf(fuelGroup)))
        rule.setContent { KoDriverTheme { SpeechRecognitionListPaneContent(uiState) } }

        uiState = uiState.copy(highlight = SpeechPhraseHighlight("fuel", "ガス", 1))
        rule.waitForIdle()
        uiState = uiState.copy(highlight = null)
        rule.waitForIdle()

        rule.onNodeWithText("ガス", useUnmergedTree = true).assertIsDisplayed()
    }

    @Test
    fun `先頭側が見切れている項目や上へ通り過ぎた項目も、強調の指示で見える位置へ戻す`() {
        val items = (1..30).map { SpeechCommandGuideItem("item-$it", "項目$it", listOf("語句$it")) }
        val groups = listOf(SpeechCommandGuideGroup(ManualReadoutItemCategory.FUEL, items))
        var uiState by mutableStateOf(SpeechRecognitionListUiState(groups = groups))
        rule.setContent { KoDriverTheme { SpeechRecognitionListPaneContent(uiState) } }

        // 一覧を下へ送り、先頭付近の項目を画面の上へ通り過ぎさせる
        rule.onNodeWithTag(SPEECH_RECOGNITION_LIST_PANE_TEST_TAG).performTouchInput { swipeUp() }
        rule.waitForIdle()
        uiState = uiState.copy(highlight = SpeechPhraseHighlight("item-1", "語句1", 1))
        rule.waitForIdle()

        rule.onNodeWithText("語句1", useUnmergedTree = true).assertIsDisplayed()
    }
}
