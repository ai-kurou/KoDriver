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
    fun `バーチャルエネルギーと燃料の両カードに対象クラスの見出しと全7クラスの対象区分が表示される`() {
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
            "Innovative、対象外" to "Innovative、対象",
        ).forEach { (virtualEnergy, fuel) ->
            rule.onNodeWithContentDescription(virtualEnergy).assertExists()
            rule.onNodeWithContentDescription(fuel).assertExists()
        }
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
    fun `3系統のスイッチをタップするとそれぞれのコールバックが呼ばれる`() {
        var virtualEnergyEnabled = true
        var tyreWearEnabled = true
        var fuelEnabled = true
        rule.setContent {
            KoDriverTheme {
                LmuWindowsAutoReadoutPitTimingDetailPaneContent(
                    onVirtualEnergyEnabledChanged = { virtualEnergyEnabled = it },
                    onTyreWearEnabledChanged = { tyreWearEnabled = it },
                    onFuelEnabledChanged = { fuelEnabled = it },
                )
            }
        }

        rule.onNodeWithText("バーチャルエネルギー").performClick()
        rule.onNodeWithText("タイヤ摩耗").performScrollTo().performClick()
        rule.onNodeWithText("燃料").performScrollTo().performClick()

        assertEquals(listOf(false, false, false), listOf(virtualEnergyEnabled, tyreWearEnabled, fuelEnabled))
    }

    @Test
    fun `3系統のスライダーを動かすとそれぞれのコールバックが呼ばれる`() {
        var virtualEnergyLaps = 3
        var tyreWearLaps = 3
        var fuelLaps = 3
        rule.setContent {
            KoDriverTheme {
                LmuWindowsAutoReadoutPitTimingDetailPaneContent(
                    uiState =
                        LmuWindowsAutoReadoutPitTimingDetailUiState(
                            virtualEnergyLaps = virtualEnergyLaps,
                            tyreWearLaps = tyreWearLaps,
                            fuelLaps = fuelLaps,
                        ),
                    onVirtualEnergyLapsChanged = { virtualEnergyLaps = it },
                    onTyreWearLapsChanged = { tyreWearLaps = it },
                    onFuelLapsChanged = { fuelLaps = it },
                )
            }
        }

        // 動かしたスライダーは現在値が3でなくなるため、残りのうち先頭を上から順に動かす。
        listOf(5f, 1f, 1f).forEach { target ->
            rule
                .onAllNodes(
                    hasProgressBarRangeInfo(ProgressBarRangeInfo(current = 3f, range = 1f..5f, steps = 3)),
                )[0]
                .performScrollTo()
                .performSemanticsAction(SemanticsActions.SetProgress) {
                    it(target)
                }
        }

        assertEquals(listOf(5, 1, 1), listOf(virtualEnergyLaps, tyreWearLaps, fuelLaps))
    }

    @Test
    fun `3系統とも文言の中間のカーソル位置にlapsを挿入して保存通知する`() {
        val recorders = List(SYSTEM_COUNT) { PitRecorder() }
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
                        onVirtualEnergyTextChanged = { recorders[0].changed += it },
                        onTyreWearTextChanged = { recorders[1].changed += it },
                        onFuelTextChanged = { recorders[2].changed += it },
                    )
                }
            }
        }
        val text = "前半後半"
        recorders.forEachIndexed { system, recorder ->
            val textIndex = system * 2
            rule.onAllNodes(hasSetTextAction())[textIndex].performScrollTo().performTextReplacement(text)
            rule.onAllNodes(hasSetTextAction())[textIndex].performScrollTo().performTextInputSelection(TextRange(2))
            rule.runOnIdle { assertEquals(List(system) { HapticFeedbackType.ContextClick }, feedback) }
            rule
                .onAllNodesWithText("{laps}を挿入")[system]
                .performScrollTo()
                .assertIsEnabled()
                .performClick()
            rule.waitForIdle()
            assertEquals(listOf(text, "前半{laps}後半"), recorder.changed, "system=$system")
            assertEquals(List(system + 1) { HapticFeedbackType.ContextClick }, feedback, "system=$system")
        }
    }

    @Test
    fun `3系統ともスイッチOFFでも通常と切迫時の文言を編集し入力中の文言を試聴できる`() {
        val recorders = List(SYSTEM_COUNT) { PitRecorder() }
        rule.setContent {
            KoDriverTheme {
                LmuWindowsAutoReadoutPitTimingDetailPaneContent(
                    uiState =
                        LmuWindowsAutoReadoutPitTimingDetailUiState(
                            virtualEnergyEnabled = false,
                            virtualEnergyLaps = 1,
                            tyreWearEnabled = false,
                            tyreWearLaps = 3,
                            fuelEnabled = false,
                            fuelLaps = 3,
                            isTextToSpeechAvailable = true,
                        ),
                    onVirtualEnergyTextChanged = { recorders[0].changed += it },
                    onVirtualEnergyImminentTextChanged = { recorders[0].imminentChanged += it },
                    onVirtualEnergyTextPreviewClicked = { text, laps -> recorders[0].previews += text to laps },
                    onVirtualEnergyImminentTextPreviewClicked = { recorders[0].imminentPreviews += it },
                    onTyreWearTextChanged = { recorders[1].changed += it },
                    onTyreWearImminentTextChanged = { recorders[1].imminentChanged += it },
                    onTyreWearTextPreviewClicked = { text, laps -> recorders[1].previews += text to laps },
                    onTyreWearImminentTextPreviewClicked = { recorders[1].imminentPreviews += it },
                    onFuelTextChanged = { recorders[2].changed += it },
                    onFuelImminentTextChanged = { recorders[2].imminentChanged += it },
                    onFuelTextPreviewClicked = { text, laps -> recorders[2].previews += text to laps },
                    onFuelImminentTextPreviewClicked = { recorders[2].imminentPreviews += it },
                )
            }
        }
        val laps = listOf(1, 3, 3)
        recorders.forEachIndexed { system, recorder ->
            val textIndex = system * 2
            rule
                .onAllNodes(hasSetTextAction())[textIndex]
                .performScrollTo()
                .assertIsEnabled()
                .performTextReplacement("あ".repeat(READOUT_CUSTOM_TEXT_MAX_LENGTH + 1))
            rule.onAllNodesWithContentDescription("入力した文言を再生")[textIndex].performScrollTo().performClick()
            rule.onAllNodes(hasSetTextAction())[textIndex + 1].performScrollTo().performTextReplacement("必ず{laps}")
            rule.onAllNodesWithContentDescription("入力した文言を再生")[textIndex + 1].performScrollTo().performClick()
            assertEquals(listOf("あ".repeat(READOUT_CUSTOM_TEXT_MAX_LENGTH)), recorder.changed, "system=$system")
            assertEquals(
                listOf("あ".repeat(READOUT_CUSTOM_TEXT_MAX_LENGTH) to laps[system]),
                recorder.previews,
                "system=$system",
            )
            assertEquals(listOf("必ず{laps}"), recorder.imminentChanged, "system=$system")
            assertEquals(recorder.imminentChanged, recorder.imminentPreviews, "system=$system")
        }
    }

    @Test
    fun `3系統とも入力直後の文言にlapsを挿入し上限ちょうどで無効になる`() {
        val recorders = List(SYSTEM_COUNT) { PitRecorder() }
        rule.setContent {
            KoDriverTheme {
                LmuWindowsAutoReadoutPitTimingDetailPaneContent(
                    uiState = LmuWindowsAutoReadoutPitTimingDetailUiState(isTextToSpeechAvailable = true),
                    onVirtualEnergyTextChanged = { recorders[0].changed += it },
                    onTyreWearTextChanged = { recorders[1].changed += it },
                    onFuelTextChanged = { recorders[2].changed += it },
                )
            }
        }
        val text = "あ".repeat(READOUT_CUSTOM_TEXT_MAX_LENGTH - 6)
        recorders.forEachIndexed { system, recorder ->
            rule.onAllNodes(hasSetTextAction())[system * 2].performScrollTo().performTextReplacement(text)
            rule
                .onAllNodesWithText("{laps}を挿入")[system]
                .performScrollTo()
                .assertIsEnabled()
                .performClick()
            rule.waitForIdle()
            assertEquals(listOf(text, text + "{laps}"), recorder.changed, "system=$system")
            rule.onAllNodesWithText("{laps}を挿入")[system].assertIsNotEnabled()
        }
    }

    @Test
    fun `3系統とも挿入で上限を超える場合は無効にする`() {
        val overLimit = "あ".repeat(READOUT_CUSTOM_TEXT_MAX_LENGTH - 5)
        rule.setContent {
            KoDriverTheme {
                LmuWindowsAutoReadoutPitTimingDetailPaneContent(
                    uiState =
                        LmuWindowsAutoReadoutPitTimingDetailUiState(
                            virtualEnergyText = overLimit,
                            tyreWearText = overLimit,
                            fuelText = overLimit,
                            isTextToSpeechAvailable = true,
                        ),
                )
            }
        }
        repeat(SYSTEM_COUNT) { system ->
            rule.onAllNodesWithText("{laps}を挿入")[system].assertIsNotEnabled()
        }
    }

    @Test
    fun `3系統とも未知トークン警告は通常文言だけに表示し空欄なら読み上げない案内を表示する`() {
        rule.setContent {
            KoDriverTheme {
                LmuWindowsAutoReadoutPitTimingDetailPaneContent(
                    uiState =
                        LmuWindowsAutoReadoutPitTimingDetailUiState(
                            virtualEnergyText = "{lap}{x}{lap}",
                            virtualEnergyImminentText = "",
                            tyreWearText = "{lap}{x}{lap}",
                            tyreWearImminentText = "",
                            fuelText = "{lap}{x}{lap}",
                            fuelImminentText = "",
                            isTextToSpeechAvailable = true,
                        ),
                )
            }
        }
        rule
            .onAllNodesWithText("{lap}、{x} は置き換えられません。{laps} を使用してください")
            .assertCountEquals(SYSTEM_COUNT)
        rule.onAllNodesWithText("空欄のままなら読み上げません").assertCountEquals(SYSTEM_COUNT)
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

    private class PitRecorder {
        val changed = mutableListOf<String>()
        val imminentChanged = mutableListOf<String>()
        val previews = mutableListOf<Pair<String, Int>>()
        val imminentPreviews = mutableListOf<String>()
    }

    private companion object {
        const val SYSTEM_COUNT = 3
    }
}
