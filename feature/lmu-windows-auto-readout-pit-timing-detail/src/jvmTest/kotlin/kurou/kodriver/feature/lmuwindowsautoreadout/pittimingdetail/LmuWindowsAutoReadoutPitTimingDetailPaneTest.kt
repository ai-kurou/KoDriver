package kurou.kodriver.feature.lmuwindowsautoreadout.pittimingdetail

import androidx.compose.foundation.layout.requiredSize
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasProgressBarRangeInfo
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTextInputSelection
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.unit.dp
import kurou.kodriver.core.designsystem.KoDriverSpacing
import kurou.kodriver.core.designsystem.KoDriverTheme
import kurou.kodriver.core.designsystem.LAP_ESTIMATE_NOTE_TEST_TAG
import kurou.kodriver.domain.model.READOUT_CUSTOM_TEXT_MAX_LENGTH
import org.junit.Rule
import org.junit.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@Suppress("TooManyFunctions")
class LmuWindowsAutoReadoutPitTimingDetailPaneTest {
    @get:Rule
    val rule = createComposeRule()

    @Test
    fun `バーチャルエネルギー・タイヤ摩耗・燃料の各カードに起動後の走行が必要な旨の注記が表示される`() {
        rule.setContent {
            KoDriverTheme {
                LmuWindowsAutoReadoutPitTimingDetailPaneContent(modifier = Modifier.requiredSize(360.dp, 6000.dp))
            }
        }

        rule.onAllNodesWithTag(LAP_ESTIMATE_NOTE_TEST_TAG).assertCountEquals(3)
        rule
            .onAllNodesWithText(
                "起動後に1周以上走行すると読み上げできます。値は起動後の消費量からの推定です。補給・タイヤ交換をした周は計測に使いません。",
            ).assertCountEquals(3)
    }

    @Test
    fun `バーチャルエネルギーと燃料の両カードに対象クラスの見出しと全6クラスの対象区分が表示される`() {
        rule.setContent {
            KoDriverTheme {
                LmuWindowsAutoReadoutPitTimingDetailPaneContent(modifier = Modifier.requiredSize(360.dp, 6000.dp))
            }
        }

        assertEquals(2, rule.onAllNodesWithText("対象クラス").fetchSemanticsNodes().size)
        listOf(
            "Hypercar、対象" to "Hypercar、対象外",
            "LMP2、対象外" to "LMP2、対象",
            "ELMS LMP2、対象外" to "ELMS LMP2、対象",
            "LMP3、対象外" to "LMP3、対象",
            "LMGTE、対象外" to "LMGTE、対象",
            "LMGT3、対象" to "LMGT3、対象外",
        ).forEach { (virtualEnergy, fuel) ->
            rule.onNodeWithContentDescription(virtualEnergy).assertExists()
            rule.onNodeWithContentDescription(fuel).assertExists()
        }
    }

    @Test
    fun `文言の中間にlapsを挿入して保存通知しContextClickを一度通知する`() {
        val changed = mutableListOf<String>()
        val feedback = mutableListOf<HapticFeedbackType>()
        val haptic =
            object : HapticFeedback {
                override fun performHapticFeedback(hapticFeedbackType: HapticFeedbackType) {
                    feedback += hapticFeedbackType
                }
            }
        rule.setContent {
            CompositionLocalProvider(LocalHapticFeedback provides haptic) {
                KoDriverTheme {
                    LmuWindowsAutoReadoutPitTimingDetailPaneContent(
                        uiState = LmuWindowsAutoReadoutPitTimingDetailUiState(isTextToSpeechAvailable = true),
                        onVirtualEnergyTextChanged = { changed += it },
                    )
                }
            }
        }
        val text = "前半後半"
        rule.onAllNodes(hasSetTextAction())[0].performScrollTo().performTextReplacement(text)
        rule.onAllNodes(hasSetTextAction())[0].performScrollTo().performTextInputSelection(TextRange(2))
        rule.runOnIdle { assertEquals(emptyList(), feedback) }
        rule
            .onAllNodesWithText("{laps}を挿入")[0]
            .performScrollTo()
            .assertIsEnabled()
            .performClick()
        rule.waitForIdle()
        assertEquals(listOf(text, "前半{laps}後半"), changed)
        assertEquals(listOf(HapticFeedbackType.ContextClick), feedback)
    }

    @Test
    fun `タイヤ摩耗の文言の中間のカーソル位置にlapsを挿入して保存通知する`() {
        val changed = mutableListOf<String>()
        rule.setContent {
            KoDriverTheme {
                LmuWindowsAutoReadoutPitTimingDetailPaneContent(
                    uiState = LmuWindowsAutoReadoutPitTimingDetailUiState(isTextToSpeechAvailable = true),
                    onTyreWearTextChanged = { changed += it },
                )
            }
        }
        val text = "前半後半"
        rule.onAllNodes(hasSetTextAction())[2].performScrollTo().performTextReplacement(text)
        rule.onAllNodes(hasSetTextAction())[2].performScrollTo().performTextInputSelection(TextRange(2))
        rule
            .onAllNodesWithText("{laps}を挿入")[1]
            .performScrollTo()
            .assertIsEnabled()
            .performClick()
        rule.waitForIdle()
        assertEquals(listOf(text, "前半{laps}後半"), changed)
    }

    @Test
    fun `タイトルと入力欄の間に4dpを確保する`() {
        rule.setContent {
            KoDriverTheme {
                LmuWindowsAutoReadoutPitTimingDetailPaneContent(
                    uiState = LmuWindowsAutoReadoutPitTimingDetailUiState(isTextToSpeechAvailable = true),
                    modifier = Modifier.requiredSize(360.dp, 6000.dp),
                )
            }
        }

        val expected = with(rule.density) { KoDriverSpacing.extraSmall.toPx() }
        val fields = rule.onAllNodes(hasSetTextAction()).fetchSemanticsNodes().map { it.boundsInRoot }
        listOf(
            "通常（残り1周以上）",
            "ピットイン必須（残り1周未満）",
        ).forEach { label ->
            rule.onAllNodesWithText(label).assertCountEquals(3)
            rule.onAllNodesWithText(label).fetchSemanticsNodes().forEach { node ->
                val labelBounds = node.boundsInRoot
                val fieldBounds = fields.first { it.top >= labelBounds.bottom }
                assertEquals(expected, fieldBounds.top - labelBounds.bottom, absoluteTolerance = 1f)
            }
        }
    }

    @Test
    fun `説明文とカードタイトルを表示する`() {
        rule.setContent {
            KoDriverTheme {
                LmuWindowsAutoReadoutPitTimingDetailPaneContent()
            }
        }

        rule
            .onNodeWithText(
                "ピットインの最適なタイミングが近づいたときに音声でお知らせします。\n" +
                    "毎周ベストラップの30秒前に、バーチャルエネルギー残量・タイヤ摩耗・燃料残量の予想残り周回数を判定し、" +
                    "いずれかが閾値以下であれば、より緊急性の高い（予想残り周回数が少ない）方を1回だけ読み上げます。\n" +
                    "車両クラスに応じてバーチャルエネルギーまたは燃料を判定します。\n" +
                    "読み上げる文言は、バーチャルエネルギー・タイヤ摩耗・燃料それぞれ下の欄で設定できます。\n" +
                    "予想残り周回数は、直近に完走した1周分の消費量をもとに算出します。" +
                    "バーチャルエネルギー補充・タイヤ交換・給油を検出した周は、消費量の計算に使いません。\n" +
                    "アプリの起動直後や、シミュレーターを切り替えた直後は、消費量の実績がないため、" +
                    "予想残り周回数が読み上げられない、または読み上げのタイミングがずれることがあります。1周ほど走ると安定します。",
            ).assertIsDisplayed()
        rule.onNodeWithText("バーチャルエネルギー").assertIsDisplayed()
        rule.onNodeWithText("タイヤ摩耗").performScrollTo().assertIsDisplayed()
        rule.onNodeWithText("バーチャルエネルギー予想残り周回数").performScrollTo().assertIsDisplayed()
        rule.onNodeWithText("タイヤ摩耗予想残り周回数").performScrollTo().assertIsDisplayed()
        rule.onAllNodesWithText("残り約: 3 周").assertCountEquals(3)
        rule.onAllNodesWithText("通常（残り1周以上）").assertCountEquals(3)
        rule.onAllNodesWithText("ピットイン必須（残り1周未満）").assertCountEquals(3)
    }

    @Test
    fun `狭い幅でも挿入チップの右側にヒントを表示する`() {
        rule.setContent {
            KoDriverTheme {
                LmuWindowsAutoReadoutPitTimingDetailPaneContent(modifier = Modifier.requiredSize(360.dp, 6000.dp))
            }
        }

        val chip = rule.onAllNodesWithText("{laps}を挿入")[0]
        val hint = rule.onAllNodesWithText("{laps} は予想残り周回数に置き換わります")[0]
        val chipBounds = chip.fetchSemanticsNode().boundsInRoot
        val hintBounds = hint.fetchSemanticsNode().boundsInRoot
        assertTrue(hintBounds.left > chipBounds.right)
        assertEquals(chipBounds.center.y, hintBounds.center.y, absoluteTolerance = 1f)
    }

    @Test
    fun `両カードでチップ行と必須文言の間にグループ余白を確保する`() {
        rule.setContent {
            KoDriverTheme {
                LmuWindowsAutoReadoutPitTimingDetailPaneContent(
                    uiState =
                        LmuWindowsAutoReadoutPitTimingDetailUiState(
                            virtualEnergyText = "通常エネルギー",
                            virtualEnergyImminentText = "必須エネルギー",
                            tyreWearText = "通常タイヤ",
                            tyreWearImminentText = "必須タイヤ",
                            isTextToSpeechAvailable = true,
                        ),
                    modifier = Modifier.requiredSize(360.dp, 6000.dp),
                )
            }
        }

        val groupSpacing = with(rule.density) { (KoDriverSpacing.large + KoDriverSpacing.small).toPx() }
        val labelSpacing = with(rule.density) { KoDriverSpacing.extraSmall.toPx() }
        val fields = rule.onAllNodes(hasSetTextAction())
        repeat(3) { index ->
            val imminentLabel = rule.onAllNodesWithText("ピットイン必須（残り1周未満）")[index]
            val imminentBounds = imminentLabel.fetchSemanticsNode().boundsInRoot
            val chipBounds = rule.onAllNodesWithText("{laps}を挿入")[index].fetchSemanticsNode().boundsInRoot
            val hintBounds =
                rule
                    .onAllNodesWithText("{laps} は予想残り周回数に置き換わります")[index]
                    .fetchSemanticsNode()
                    .boundsInRoot
            assertTrue(imminentBounds.top - maxOf(chipBounds.bottom, hintBounds.bottom) >= groupSpacing)
            val normalBounds = fields[index * 2].fetchSemanticsNode().boundsInRoot
            val imminentFieldBounds = fields[index * 2 + 1].fetchSemanticsNode().boundsInRoot
            assertTrue(imminentFieldBounds.top - normalBounds.bottom >= groupSpacing)
            assertEquals(labelSpacing, imminentFieldBounds.top - imminentBounds.bottom, absoluteTolerance = 1f)
        }
    }

    @Test
    fun `バーチャルエネルギーのスイッチをタップするとコールバックが呼ばれる`() {
        var virtualEnergyEnabled = true
        rule.setContent {
            KoDriverTheme {
                LmuWindowsAutoReadoutPitTimingDetailPaneContent(
                    uiState = LmuWindowsAutoReadoutPitTimingDetailUiState(virtualEnergyEnabled = virtualEnergyEnabled),
                    onVirtualEnergyEnabledChanged = { virtualEnergyEnabled = it },
                )
            }
        }

        rule.onNodeWithText("バーチャルエネルギー").performClick()

        assert(!virtualEnergyEnabled)
    }

    @Test
    fun `タイヤ摩耗のスイッチをタップするとコールバックが呼ばれる`() {
        var tyreWearEnabled = true
        rule.setContent {
            KoDriverTheme {
                LmuWindowsAutoReadoutPitTimingDetailPaneContent(
                    uiState = LmuWindowsAutoReadoutPitTimingDetailUiState(tyreWearEnabled = tyreWearEnabled),
                    onTyreWearEnabledChanged = { tyreWearEnabled = it },
                )
            }
        }

        rule.onNodeWithText("タイヤ摩耗").performScrollTo().performClick()

        assert(!tyreWearEnabled)
    }

    @Test
    fun `バーチャルエネルギーのスライダーを動かすとコールバックが呼ばれる`() {
        var virtualEnergyLaps = 3
        rule.setContent {
            KoDriverTheme {
                LmuWindowsAutoReadoutPitTimingDetailPaneContent(
                    uiState = LmuWindowsAutoReadoutPitTimingDetailUiState(virtualEnergyLaps = virtualEnergyLaps),
                    onVirtualEnergyLapsChanged = { virtualEnergyLaps = it },
                )
            }
        }

        rule
            .onAllNodes(
                hasProgressBarRangeInfo(ProgressBarRangeInfo(current = 3f, range = 1f..5f, steps = 3)),
            )[0]
            .performScrollTo()
            .performSemanticsAction(SemanticsActions.SetProgress) {
                it(5f)
            }

        assert(virtualEnergyLaps == 5)
    }

    @Test
    fun `タイヤ摩耗のスライダーを動かすとコールバックが呼ばれる`() {
        var tyreWearLaps = 3
        rule.setContent {
            KoDriverTheme {
                LmuWindowsAutoReadoutPitTimingDetailPaneContent(
                    uiState = LmuWindowsAutoReadoutPitTimingDetailUiState(tyreWearLaps = tyreWearLaps),
                    onTyreWearLapsChanged = { tyreWearLaps = it },
                )
            }
        }

        rule
            .onAllNodes(
                hasProgressBarRangeInfo(ProgressBarRangeInfo(current = 3f, range = 1f..5f, steps = 3)),
            )[1]
            .performScrollTo()
            .performSemanticsAction(SemanticsActions.SetProgress) {
                it(1f)
            }

        assert(tyreWearLaps == 1)
    }

    @Test
    fun `スイッチOFFでも通常と切迫時の文言を編集し入力中の文言を試聴できる`() {
        val changed = mutableListOf<String>()
        val imminentChanged = mutableListOf<String>()
        val previews = mutableListOf<Pair<String, Int>>()
        val imminentPreviews = mutableListOf<String>()
        rule.setContent {
            KoDriverTheme {
                LmuWindowsAutoReadoutPitTimingDetailPaneContent(
                    uiState =
                        LmuWindowsAutoReadoutPitTimingDetailUiState(
                            virtualEnergyEnabled = false,
                            virtualEnergyLaps = 1,
                            isTextToSpeechAvailable = true,
                        ),
                    onVirtualEnergyTextChanged = { changed += it },
                    onVirtualEnergyImminentTextChanged = { imminentChanged += it },
                    onVirtualEnergyTextPreviewClicked = { text, laps -> previews += text to laps },
                    onVirtualEnergyImminentTextPreviewClicked = { imminentPreviews += it },
                )
            }
        }
        rule
            .onAllNodes(hasSetTextAction())[0]
            .performScrollTo()
            .assertIsEnabled()
            .performTextReplacement("あ".repeat(READOUT_CUSTOM_TEXT_MAX_LENGTH + 1))
        rule.onAllNodesWithContentDescription("入力した文言を再生")[0].performScrollTo().performClick()
        rule.onAllNodes(hasSetTextAction())[1].performScrollTo().performTextReplacement("必ず{laps}")
        rule.onAllNodesWithContentDescription("入力した文言を再生")[1].performScrollTo().performClick()
        assertEquals(listOf("あ".repeat(READOUT_CUSTOM_TEXT_MAX_LENGTH)), changed)
        assertEquals(listOf("あ".repeat(READOUT_CUSTOM_TEXT_MAX_LENGTH) to 1), previews)
        assertEquals(listOf("必ず{laps}"), imminentChanged)
        assertEquals(imminentChanged, imminentPreviews)
    }

    @Test
    fun `入力直後の文言にlapsを挿入し上限ちょうどで無効になる`() {
        val changed = mutableListOf<String>()
        rule.setContent {
            KoDriverTheme {
                LmuWindowsAutoReadoutPitTimingDetailPaneContent(
                    uiState = LmuWindowsAutoReadoutPitTimingDetailUiState(isTextToSpeechAvailable = true),
                    onVirtualEnergyTextChanged = { changed += it },
                )
            }
        }
        val text = "あ".repeat(READOUT_CUSTOM_TEXT_MAX_LENGTH - 6)
        rule.onAllNodes(hasSetTextAction())[0].performScrollTo().performTextReplacement(text)
        rule
            .onAllNodesWithText("{laps}を挿入")[0]
            .performScrollTo()
            .assertIsEnabled()
            .performClick()
        rule.waitForIdle()
        assertEquals(listOf(text, text + "{laps}"), changed)
        rule.onAllNodesWithText("{laps}を挿入")[0].assertIsNotEnabled()
    }

    @Test
    fun `挿入で上限を超える場合は無効にする`() {
        rule.setContent {
            KoDriverTheme {
                LmuWindowsAutoReadoutPitTimingDetailPaneContent(
                    uiState =
                        LmuWindowsAutoReadoutPitTimingDetailUiState(
                            virtualEnergyText = "あ".repeat(READOUT_CUSTOM_TEXT_MAX_LENGTH - 5),
                            isTextToSpeechAvailable = true,
                        ),
                )
            }
        }
        rule.onAllNodesWithText("{laps}を挿入")[0].assertIsNotEnabled()
    }

    @Test
    fun `未知トークン警告は通常文言だけに表示し空欄なら読み上げない案内を表示する`() {
        rule.setContent {
            KoDriverTheme {
                LmuWindowsAutoReadoutPitTimingDetailPaneContent(
                    uiState =
                        LmuWindowsAutoReadoutPitTimingDetailUiState(
                            virtualEnergyText = "{lap}{x}{lap}",
                            virtualEnergyImminentText = "",
                            isTextToSpeechAvailable = true,
                        ),
                )
            }
        }
        rule.onNodeWithText("{lap}、{x} は置き換えられません。{laps} を使用してください").assertExists()
        rule.onNodeWithText("空欄のままなら読み上げません").assertExists()
    }

    @Test
    fun `タイヤ摩耗のスイッチOFFでも通常と切迫時の文言を編集し入力中の文言を試聴できる`() {
        val changed = mutableListOf<String>()
        val imminentChanged = mutableListOf<String>()
        val previews = mutableListOf<Pair<String, Int>>()
        val imminentPreviews = mutableListOf<String>()
        rule.setContent {
            KoDriverTheme {
                LmuWindowsAutoReadoutPitTimingDetailPaneContent(
                    uiState =
                        LmuWindowsAutoReadoutPitTimingDetailUiState(
                            tyreWearEnabled = false,
                            tyreWearLaps = 3,
                            isTextToSpeechAvailable = true,
                        ),
                    onTyreWearTextChanged = { changed += it },
                    onTyreWearImminentTextChanged = { imminentChanged += it },
                    onTyreWearTextPreviewClicked = { text, laps -> previews += text to laps },
                    onTyreWearImminentTextPreviewClicked = { imminentPreviews += it },
                )
            }
        }
        rule
            .onAllNodes(hasSetTextAction())[2]
            .performScrollTo()
            .assertIsEnabled()
            .performTextReplacement("あ".repeat(READOUT_CUSTOM_TEXT_MAX_LENGTH + 1))
        rule.onAllNodesWithContentDescription("入力した文言を再生")[2].performScrollTo().performClick()
        rule.onAllNodes(hasSetTextAction())[3].performScrollTo().performTextReplacement("必ず{laps}")
        rule.onAllNodesWithContentDescription("入力した文言を再生")[3].performScrollTo().performClick()
        assertEquals(listOf("あ".repeat(READOUT_CUSTOM_TEXT_MAX_LENGTH)), changed)
        assertEquals(listOf("あ".repeat(READOUT_CUSTOM_TEXT_MAX_LENGTH) to 3), previews)
        assertEquals(listOf("必ず{laps}"), imminentChanged)
        assertEquals(imminentChanged, imminentPreviews)
    }

    @Test
    fun `タイヤ摩耗の入力直後の文言にlapsを挿入し上限ちょうどで無効になる`() {
        val changed = mutableListOf<String>()
        rule.setContent {
            KoDriverTheme {
                LmuWindowsAutoReadoutPitTimingDetailPaneContent(
                    uiState = LmuWindowsAutoReadoutPitTimingDetailUiState(isTextToSpeechAvailable = true),
                    onTyreWearTextChanged = { changed += it },
                )
            }
        }
        val text = "あ".repeat(READOUT_CUSTOM_TEXT_MAX_LENGTH - 6)
        rule.onAllNodes(hasSetTextAction())[2].performScrollTo().performTextReplacement(text)
        rule
            .onAllNodesWithText("{laps}を挿入")[1]
            .performScrollTo()
            .assertIsEnabled()
            .performClick()
        rule.waitForIdle()
        assertEquals(listOf(text, text + "{laps}"), changed)
        rule.onAllNodesWithText("{laps}を挿入")[1].assertIsNotEnabled()
    }

    @Test
    fun `タイヤ摩耗の挿入で上限を超える場合は無効にする`() {
        rule.setContent {
            KoDriverTheme {
                LmuWindowsAutoReadoutPitTimingDetailPaneContent(
                    uiState =
                        LmuWindowsAutoReadoutPitTimingDetailUiState(
                            tyreWearText = "あ".repeat(READOUT_CUSTOM_TEXT_MAX_LENGTH - 5),
                            isTextToSpeechAvailable = true,
                        ),
                )
            }
        }
        rule.onAllNodesWithText("{laps}を挿入")[1].assertIsNotEnabled()
    }

    @Test
    fun `タイヤ摩耗の未知トークン警告は通常文言だけに表示し空欄なら読み上げない案内を表示する`() {
        rule.setContent {
            KoDriverTheme {
                LmuWindowsAutoReadoutPitTimingDetailPaneContent(
                    uiState =
                        LmuWindowsAutoReadoutPitTimingDetailUiState(
                            tyreWearText = "{lap}{x}{lap}",
                            tyreWearImminentText = "",
                            isTextToSpeechAvailable = true,
                        ),
                )
            }
        }
        rule.onNodeWithText("{lap}、{x} は置き換えられません。{laps} を使用してください").assertExists()
        rule.onNodeWithText("空欄のままなら読み上げません").assertExists()
    }

    @Test
    fun `TTS不可では警告より利用不可案内を優先し入力と試聴と挿入を無効にする`() {
        rule.setContent {
            KoDriverTheme {
                LmuWindowsAutoReadoutPitTimingDetailPaneContent(
                    uiState = LmuWindowsAutoReadoutPitTimingDetailUiState(virtualEnergyText = "{lap}"),
                )
            }
        }
        rule.onAllNodesWithText("{laps}を挿入")[0].assertIsNotEnabled()
        rule.onAllNodesWithContentDescription("入力した文言を再生")[0].assertIsNotEnabled()
        rule.onAllNodesWithContentDescription("入力した文言を再生")[1].assertIsNotEnabled()
        rule.onAllNodesWithContentDescription("入力した文言を再生")[2].assertIsNotEnabled()
        rule.onAllNodesWithContentDescription("入力した文言を再生")[3].assertIsNotEnabled()
        rule.onAllNodesWithText("{laps}を挿入")[1].assertIsNotEnabled()
        rule.onNodeWithText("{lap}").assertIsNotEnabled()
        rule
            .onAllNodesWithText("この端末では音声合成を利用できないため、読み上げません")
            .assertCountEquals(6)
    }

    @Test
    fun `燃料の文言の中間のカーソル位置にlapsを挿入して保存通知する`() {
        val changed = mutableListOf<String>()
        rule.setContent {
            KoDriverTheme {
                LmuWindowsAutoReadoutPitTimingDetailPaneContent(
                    uiState = LmuWindowsAutoReadoutPitTimingDetailUiState(isTextToSpeechAvailable = true),
                    onFuelTextChanged = { changed += it },
                )
            }
        }
        val text = "前半後半"
        rule.onAllNodes(hasSetTextAction())[4].performScrollTo().performTextReplacement(text)
        rule.onAllNodes(hasSetTextAction())[4].performScrollTo().performTextInputSelection(TextRange(2))
        rule
            .onAllNodesWithText("{laps}を挿入")[2]
            .performScrollTo()
            .assertIsEnabled()
            .performClick()
        rule.waitForIdle()
        assertEquals(listOf(text, "前半{laps}後半"), changed)
    }

    @Test
    fun `燃料のスイッチをタップするとコールバックが呼ばれる`() {
        var fuelEnabled = true
        rule.setContent {
            KoDriverTheme {
                LmuWindowsAutoReadoutPitTimingDetailPaneContent(
                    uiState = LmuWindowsAutoReadoutPitTimingDetailUiState(fuelEnabled = fuelEnabled),
                    onFuelEnabledChanged = { fuelEnabled = it },
                )
            }
        }

        rule.onNodeWithText("燃料").performScrollTo().performClick()

        assert(!fuelEnabled)
    }

    @Test
    fun `燃料のスライダーを動かすとコールバックが呼ばれる`() {
        var fuelLaps = 3
        rule.setContent {
            KoDriverTheme {
                LmuWindowsAutoReadoutPitTimingDetailPaneContent(
                    uiState = LmuWindowsAutoReadoutPitTimingDetailUiState(fuelLaps = fuelLaps),
                    onFuelLapsChanged = { fuelLaps = it },
                )
            }
        }

        rule
            .onAllNodes(
                hasProgressBarRangeInfo(ProgressBarRangeInfo(current = 3f, range = 1f..5f, steps = 3)),
            )[2]
            .performScrollTo()
            .performSemanticsAction(SemanticsActions.SetProgress) {
                it(1f)
            }

        assert(fuelLaps == 1)
    }

    @Test
    fun `燃料のスイッチOFFでも通常と切迫時の文言を編集し入力中の文言を試聴できる`() {
        val changed = mutableListOf<String>()
        val imminentChanged = mutableListOf<String>()
        val previews = mutableListOf<Pair<String, Int>>()
        val imminentPreviews = mutableListOf<String>()
        rule.setContent {
            KoDriverTheme {
                LmuWindowsAutoReadoutPitTimingDetailPaneContent(
                    uiState =
                        LmuWindowsAutoReadoutPitTimingDetailUiState(
                            fuelEnabled = false,
                            fuelLaps = 3,
                            isTextToSpeechAvailable = true,
                        ),
                    onFuelTextChanged = { changed += it },
                    onFuelImminentTextChanged = { imminentChanged += it },
                    onFuelTextPreviewClicked = { text, laps -> previews += text to laps },
                    onFuelImminentTextPreviewClicked = { imminentPreviews += it },
                )
            }
        }
        rule
            .onAllNodes(hasSetTextAction())[4]
            .performScrollTo()
            .assertIsEnabled()
            .performTextReplacement("あ".repeat(READOUT_CUSTOM_TEXT_MAX_LENGTH + 1))
        rule.onAllNodesWithContentDescription("入力した文言を再生")[4].performScrollTo().performClick()
        rule.onAllNodes(hasSetTextAction())[5].performScrollTo().performTextReplacement("必ず{laps}")
        rule.onAllNodesWithContentDescription("入力した文言を再生")[5].performScrollTo().performClick()
        assertEquals(listOf("あ".repeat(READOUT_CUSTOM_TEXT_MAX_LENGTH)), changed)
        assertEquals(listOf("あ".repeat(READOUT_CUSTOM_TEXT_MAX_LENGTH) to 3), previews)
        assertEquals(listOf("必ず{laps}"), imminentChanged)
        assertEquals(imminentChanged, imminentPreviews)
    }

    @Test
    fun `燃料の入力直後の文言にlapsを挿入し上限ちょうどで無効になる`() {
        val changed = mutableListOf<String>()
        rule.setContent {
            KoDriverTheme {
                LmuWindowsAutoReadoutPitTimingDetailPaneContent(
                    uiState = LmuWindowsAutoReadoutPitTimingDetailUiState(isTextToSpeechAvailable = true),
                    onFuelTextChanged = { changed += it },
                )
            }
        }
        val text = "あ".repeat(READOUT_CUSTOM_TEXT_MAX_LENGTH - 6)
        rule.onAllNodes(hasSetTextAction())[4].performScrollTo().performTextReplacement(text)
        rule
            .onAllNodesWithText("{laps}を挿入")[2]
            .performScrollTo()
            .assertIsEnabled()
            .performClick()
        rule.waitForIdle()
        assertEquals(listOf(text, text + "{laps}"), changed)
        rule.onAllNodesWithText("{laps}を挿入")[2].assertIsNotEnabled()
    }

    @Test
    fun `燃料の挿入で上限を超える場合は無効にする`() {
        rule.setContent {
            KoDriverTheme {
                LmuWindowsAutoReadoutPitTimingDetailPaneContent(
                    uiState =
                        LmuWindowsAutoReadoutPitTimingDetailUiState(
                            fuelText = "あ".repeat(READOUT_CUSTOM_TEXT_MAX_LENGTH - 5),
                            isTextToSpeechAvailable = true,
                        ),
                )
            }
        }
        rule.onAllNodesWithText("{laps}を挿入")[2].assertIsNotEnabled()
    }

    @Test
    fun `燃料の未知トークン警告は通常文言だけに表示し空欄なら読み上げない案内を表示する`() {
        rule.setContent {
            KoDriverTheme {
                LmuWindowsAutoReadoutPitTimingDetailPaneContent(
                    uiState =
                        LmuWindowsAutoReadoutPitTimingDetailUiState(
                            fuelText = "{lap}{x}{lap}",
                            fuelImminentText = "",
                            isTextToSpeechAvailable = true,
                        ),
                )
            }
        }
        rule.onNodeWithText("{lap}、{x} は置き換えられません。{laps} を使用してください").assertExists()
        rule.onNodeWithText("空欄のままなら読み上げません").assertExists()
    }
}
