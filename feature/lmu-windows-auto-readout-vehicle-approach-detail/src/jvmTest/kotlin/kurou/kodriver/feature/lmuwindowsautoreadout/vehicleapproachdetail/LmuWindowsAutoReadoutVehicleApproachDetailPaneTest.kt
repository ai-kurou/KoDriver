package kurou.kodriver.feature.lmuwindowsautoreadout.vehicleapproachdetail

import androidx.compose.foundation.layout.requiredSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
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
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasProgressBarRangeInfo
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isNotEnabled
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.unit.dp
import io.mockk.confirmVerified
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kurou.kodriver.core.designsystem.KoDriverSpacing
import kurou.kodriver.domain.model.READOUT_CUSTOM_TEXT_MAX_LENGTH
import org.junit.Rule
import org.junit.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@Suppress("TooManyFunctions")
class LmuWindowsAutoReadoutVehicleApproachDetailPaneTest {
    private val leftChangedTexts = mutableListOf<String>()
    private val rightChangedTexts = mutableListOf<String>()
    private val leftPreviewTexts = mutableListOf<String>()
    private val rightPreviewTexts = mutableListOf<String>()
    private val leftChanged: (String) -> Unit = { leftChangedTexts += it }
    private val rightChanged: (String) -> Unit = { rightChangedTexts += it }
    private val leftPreview: (String) -> Unit = { leftPreviewTexts += it }
    private val rightPreview: (String) -> Unit = { rightPreviewTexts += it }

    @get:Rule
    val rule = createComposeRule()

    private val haptic: HapticFeedback = mockk()

    @Test
    fun `開始と継続の左右文言グループに余白を確保する`() {
        rule.setContent {
            MaterialTheme {
                LmuWindowsAutoReadoutVehicleApproachDetailPaneContent(
                    uiState = LmuWindowsAutoReadoutVehicleApproachDetailUiState(isTextToSpeechAvailable = true),
                    modifier = Modifier.requiredSize(360.dp, 4000.dp),
                )
            }
        }

        val groupSpacing = with(rule.density) { KoDriverSpacing.large.toPx() }
        val labelSpacing = with(rule.density) { KoDriverSpacing.extraSmall.toPx() }
        val fields = rule.onAllNodes(hasSetTextAction())
        val rightLabels = rule.onAllNodes(hasText("右側の読み上げ"))
        repeat(2) { index ->
            val leftBounds = fields[index * 3].fetchSemanticsNode().boundsInRoot
            val rightLabelBounds = rightLabels[index].fetchSemanticsNode().boundsInRoot
            val rightFieldBounds = fields[index * 3 + 1].fetchSemanticsNode().boundsInRoot
            assertTrue(rightLabelBounds.top - leftBounds.bottom >= groupSpacing)
            assertEquals(labelSpacing, rightFieldBounds.top - rightLabelBounds.bottom, absoluteTolerance = 1f)
        }
    }

    @Test
    fun `ヘルプボタンをタップするとヘルプシートが表示される`() {
        rule.setContent {
            MaterialTheme(colorScheme = lightColorScheme()) {
                LmuWindowsAutoReadoutVehicleApproachDetailPaneContent(
                    uiState = LmuWindowsAutoReadoutVehicleApproachDetailUiState(),
                )
            }
        }

        rule.onNode(hasContentDescription("閾値の説明を表示")).performClick()

        rule.onNode(hasText("閾値は自車中心から相手車両中心までの距離です", substring = true)).assertIsDisplayed()
    }

    @Test
    fun `接近開始時は設定された左右文言を表示する`() {
        rule.setContent {
            MaterialTheme(colorScheme = lightColorScheme()) {
                LmuWindowsAutoReadoutVehicleApproachDetailPaneContent(
                    uiState =
                        LmuWindowsAutoReadoutVehicleApproachDetailUiState(
                            startLeftText = "左注意",
                            startRightText = "右注意",
                            isTextToSpeechAvailable = true,
                        ),
                )
            }
        }

        rule.onNode(hasText("左注意") and hasSetTextAction()).assertExists()
        rule.onNode(hasText("右注意") and hasSetTextAction()).assertExists()
    }

    @Test
    fun `縦方向スライダーの値を確定するとonLongitudinalThresholdChangedが呼ばれる`() {
        var changedValue: Double? = null
        rule.setContent {
            MaterialTheme(colorScheme = lightColorScheme()) {
                LmuWindowsAutoReadoutVehicleApproachDetailPaneContent(
                    uiState = LmuWindowsAutoReadoutVehicleApproachDetailUiState(longitudinalThresholdMeters = 1.0),
                    onLongitudinalThresholdChanged = { changedValue = it },
                )
            }
        }

        rule
            .onNode(
                hasProgressBarRangeInfo(ProgressBarRangeInfo(current = 1.0f, range = 0.1f..10f, steps = 98)),
            ).performSemanticsAction(SemanticsActions.SetProgress) { it(5f) }

        assertEquals(5.0, changedValue)
    }

    @Test
    fun `横方向スライダーの値を確定するとonLateralThresholdChangedが呼ばれる`() {
        var changedValue: Double? = null
        rule.setContent {
            MaterialTheme(colorScheme = lightColorScheme()) {
                LmuWindowsAutoReadoutVehicleApproachDetailPaneContent(
                    uiState = LmuWindowsAutoReadoutVehicleApproachDetailUiState(lateralThresholdMeters = 5.0),
                    onLateralThresholdChanged = { changedValue = it },
                )
            }
        }

        rule
            .onNode(
                hasProgressBarRangeInfo(ProgressBarRangeInfo(current = 5.0f, range = 2f..8f, steps = 59)),
            ).performSemanticsAction(SemanticsActions.SetProgress) { it(4f) }

        assertEquals(4.0, changedValue)
    }

    @Test
    fun `継続接近時間スライダーの値を確定するとonSustainedApproachDurationSecondsChangedが呼ばれる`() {
        var changedValue: Int? = null
        rule.setContent {
            MaterialTheme(colorScheme = lightColorScheme()) {
                LmuWindowsAutoReadoutVehicleApproachDetailPaneContent(
                    uiState = LmuWindowsAutoReadoutVehicleApproachDetailUiState(sustainedApproachDurationSeconds = 4),
                    onSustainedApproachDurationSecondsChanged = { changedValue = it },
                )
            }
        }

        rule
            .onNode(
                hasProgressBarRangeInfo(ProgressBarRangeInfo(current = 4.0f, range = 4f..10f, steps = 5)),
            ).performSemanticsAction(SemanticsActions.SetProgress) { it(8f) }

        assertEquals(8, changedValue)
    }

    @Test
    fun `1周目の読み上げスキップスイッチをタップするとonSkipFirstLapChangedが呼ばれる`() {
        every { haptic.performHapticFeedback(HapticFeedbackType.ContextClick) } returns Unit
        var changedEnabled: Boolean? = null
        rule.setContent {
            CompositionLocalProvider(LocalHapticFeedback provides haptic) {
                MaterialTheme(colorScheme = lightColorScheme()) {
                    LmuWindowsAutoReadoutVehicleApproachDetailPaneContent(
                        uiState = LmuWindowsAutoReadoutVehicleApproachDetailUiState(skipFirstLap = true),
                        onSkipFirstLapChanged = { changedEnabled = it },
                    )
                }
            }
        }

        rule.onNode(hasContentDescription("フォーメーションラップ・1周目スキップ")).performClick()

        assertEquals(false, changedEnabled)
        verify(exactly = 1) { haptic.performHapticFeedback(HapticFeedbackType.ContextClick) }
        confirmVerified(haptic)
    }

    @Test
    fun `接近開始時の読み上げスイッチをタップするとonStartReadoutEnabledChangedが呼ばれる`() {
        var changedEnabled: Boolean? = null
        rule.setContent {
            MaterialTheme(colorScheme = lightColorScheme()) {
                LmuWindowsAutoReadoutVehicleApproachDetailPaneContent(
                    uiState = LmuWindowsAutoReadoutVehicleApproachDetailUiState(startReadoutEnabled = false),
                    onStartReadoutEnabledChanged = { changedEnabled = it },
                )
            }
        }

        rule.onNode(hasText("接近開始時の読み上げ")).performClick()

        assertEquals(true, changedEnabled)
    }

    @Test
    fun `接近継続時の読み上げスイッチをタップするとonSustainedReadoutEnabledChangedが呼ばれる`() {
        var changedEnabled: Boolean? = null
        rule.setContent {
            MaterialTheme(colorScheme = lightColorScheme()) {
                LmuWindowsAutoReadoutVehicleApproachDetailPaneContent(
                    uiState = LmuWindowsAutoReadoutVehicleApproachDetailUiState(sustainedReadoutEnabled = false),
                    onSustainedReadoutEnabledChanged = { changedEnabled = it },
                )
            }
        }

        rule.onNode(hasText("接近継続時の読み上げ")).performScrollTo().performClick()

        assertEquals(true, changedEnabled)
    }

    @Test
    fun `接近継続時は設定された左右文言を表示する`() {
        rule.setContent {
            MaterialTheme(colorScheme = lightColorScheme()) {
                LmuWindowsAutoReadoutVehicleApproachDetailPaneContent(
                    uiState =
                        LmuWindowsAutoReadoutVehicleApproachDetailUiState(
                            sustainedLeftText = "左継続",
                            sustainedRightText = "右継続",
                        ),
                )
            }
        }
        rule.onNode(hasText("左継続")).performScrollTo().assertIsDisplayed()
        rule.onNode(hasText("右継続")).performScrollTo().assertIsDisplayed()
    }

    @Test
    fun `縦方向閾値のリセットボタンをタップするとonResetLongitudinalThresholdが呼ばれる`() {
        var resetCalled = false
        rule.setContent {
            MaterialTheme(colorScheme = lightColorScheme()) {
                LmuWindowsAutoReadoutVehicleApproachDetailPaneContent(
                    uiState = LmuWindowsAutoReadoutVehicleApproachDetailUiState(longitudinalThresholdMeters = 8.0),
                    onResetLongitudinalThreshold = { resetCalled = true },
                )
            }
        }

        rule.onAllNodes(hasContentDescription("デフォルトに戻す"))[0].performClick()

        assertEquals(true, resetCalled)
    }

    @Test
    fun `横方向閾値のリセットボタンをタップするとonResetLateralThresholdが呼ばれる`() {
        var resetCalled = false
        rule.setContent {
            MaterialTheme(colorScheme = lightColorScheme()) {
                LmuWindowsAutoReadoutVehicleApproachDetailPaneContent(
                    uiState = LmuWindowsAutoReadoutVehicleApproachDetailUiState(lateralThresholdMeters = 7.0),
                    onResetLateralThreshold = { resetCalled = true },
                )
            }
        }

        rule.onAllNodes(hasContentDescription("デフォルトに戻す"))[1].performClick()

        assertEquals(true, resetCalled)
    }

    @Test
    fun `継続接近時間のリセットボタンをタップするとonResetSustainedApproachDurationSecondsが呼ばれる`() {
        var resetCalled = false
        rule.setContent {
            MaterialTheme(colorScheme = lightColorScheme()) {
                LmuWindowsAutoReadoutVehicleApproachDetailPaneContent(
                    uiState = LmuWindowsAutoReadoutVehicleApproachDetailUiState(sustainedApproachDurationSeconds = 8),
                    onResetSustainedApproachDurationSeconds = { resetCalled = true },
                )
            }
        }

        rule.onAllNodes(hasContentDescription("デフォルトに戻す"))[7].performScrollTo().performClick()

        assertEquals(true, resetCalled)
    }

    @Test
    fun `左右入力は開始スイッチOFFでも編集と個別試聴ができる`() {
        rule.setContent {
            MaterialTheme {
                LmuWindowsAutoReadoutVehicleApproachDetailPaneContent(
                    uiState =
                        LmuWindowsAutoReadoutVehicleApproachDetailUiState(
                            startReadoutEnabled = false,
                            isTextToSpeechAvailable = true,
                        ),
                    onStartLeftTextChanged = leftChanged,
                    onStartRightTextChanged = rightChanged,
                    onStartLeftTextPreviewClicked = leftPreview,
                    onStartRightTextPreviewClicked = rightPreview,
                )
            }
        }
        rule.onAllNodes(hasSetTextAction()).assertCountEquals(5)
        rule
            .onAllNodes(hasSetTextAction())[0]
            .performScrollTo()
            .assertIsEnabled()
            .performTextReplacement("左注意")
        rule.onAllNodes(hasContentDescription("入力した文言を再生"))[0].performScrollTo().performClick()
        rule
            .onAllNodes(hasSetTextAction())[1]
            .performScrollTo()
            .assertIsEnabled()
            .performTextReplacement("右注意")
        rule.onAllNodes(hasContentDescription("入力した文言を再生"))[1].performScrollTo().performClick()
        assertEquals(listOf("左注意"), leftChangedTexts)
        assertEquals(listOf("右注意"), rightChangedTexts)
        assertEquals(listOf("左注意"), leftPreviewTexts)
        assertEquals(listOf("右注意"), rightPreviewTexts)
    }

    @Test
    fun `空欄案内を表示し上限文字数に制限して入力中の文言を試聴する`() {
        val longText = "あ".repeat(READOUT_CUSTOM_TEXT_MAX_LENGTH + 1)
        val savedText = "あ".repeat(READOUT_CUSTOM_TEXT_MAX_LENGTH)
        rule.setContent {
            MaterialTheme {
                LmuWindowsAutoReadoutVehicleApproachDetailPaneContent(
                    uiState =
                        LmuWindowsAutoReadoutVehicleApproachDetailUiState(
                            startLeftText = "",
                            isTextToSpeechAvailable = true,
                        ),
                    onStartLeftTextChanged = leftChanged,
                    onStartRightTextChanged = rightChanged,
                    onStartLeftTextPreviewClicked = leftPreview,
                    onStartRightTextPreviewClicked = rightPreview,
                )
            }
        }
        rule.onNode(hasText("空欄のままなら読み上げません")).assertExists()
        rule.onAllNodes(hasSetTextAction())[0].performScrollTo().performTextReplacement(longText)
        rule.onAllNodes(hasContentDescription("入力した文言を再生"))[0].performScrollTo().performClick()
        rule.onNode(hasText("$READOUT_CUSTOM_TEXT_MAX_LENGTH/$READOUT_CUSTOM_TEXT_MAX_LENGTH")).assertExists()
        rule.onAllNodes(hasSetTextAction())[1].performScrollTo().performTextReplacement("")
        rule.onAllNodes(hasContentDescription("入力した文言を再生"))[1].performScrollTo().performClick()
        assertEquals(listOf(savedText), leftChangedTexts)
        assertEquals(listOf(savedText), leftPreviewTexts)
        assertEquals(listOf(""), rightChangedTexts)
        assertEquals(listOf(""), rightPreviewTexts)
    }

    @Test
    fun `TTS利用不可では開始時と継続時の左右の入力と試聴を無効にし案内を表示する`() {
        rule.setContent {
            MaterialTheme {
                LmuWindowsAutoReadoutVehicleApproachDetailPaneContent(
                    uiState = LmuWindowsAutoReadoutVehicleApproachDetailUiState(isTextToSpeechAvailable = false),
                )
            }
        }
        rule.onNode(hasText("カーレフト") and isNotEnabled()).assertExists()
        rule.onNode(hasText("カーライト") and isNotEnabled()).assertExists()
        rule.onAllNodes(hasContentDescription("入力した文言を再生"))[0].assertIsNotEnabled()
        rule.onAllNodes(hasContentDescription("入力した文言を再生"))[1].assertIsNotEnabled()
        rule.onNode(hasText("スリーワイド") and isNotEnabled()).assertExists()
        rule.onAllNodes(hasContentDescription("入力した文言を再生"))[2].assertIsNotEnabled()
        rule
            .onAllNodes(hasText("この端末では音声合成を利用できないため、接近開始時は読み上げません"))
            .assertCountEquals(3)
        rule.onNode(hasText("キープライト") and isNotEnabled()).assertExists()
        rule.onNode(hasText("キープレフト") and isNotEnabled()).assertExists()
        rule.onAllNodes(hasContentDescription("入力した文言を再生"))[3].assertIsNotEnabled()
        rule.onAllNodes(hasContentDescription("入力した文言を再生"))[4].assertIsNotEnabled()
        rule
            .onAllNodes(hasText("この端末では音声合成を利用できないため、接近継続時は読み上げません"))
            .assertCountEquals(2)
    }

    @Test
    fun `スリーワイドの文言は編集と試聴ができる`() {
        val changed = mutableListOf<String>()
        val previewed = mutableListOf<String>()
        rule.setContent {
            MaterialTheme {
                LmuWindowsAutoReadoutVehicleApproachDetailPaneContent(
                    uiState = LmuWindowsAutoReadoutVehicleApproachDetailUiState(isTextToSpeechAvailable = true),
                    onThreeWideTextChanged = { changed += it },
                    onThreeWideTextPreviewClicked = { previewed += it },
                )
            }
        }
        rule.onAllNodes(hasSetTextAction())[2].performScrollTo().performTextReplacement("三台並び")
        rule.onAllNodes(hasContentDescription("入力した文言を再生"))[2].performScrollTo().performClick()
        assertEquals(listOf("三台並び"), changed)
        assertEquals(listOf("三台並び"), previewed)
    }

    @Test
    fun `継続時の左右入力は編集と個別試聴ができる`() {
        val sustainedLeftChanged = mutableListOf<String>()
        val sustainedRightChanged = mutableListOf<String>()
        val sustainedLeftPreview = mutableListOf<String>()
        val sustainedRightPreview = mutableListOf<String>()
        rule.setContent {
            MaterialTheme {
                LmuWindowsAutoReadoutVehicleApproachDetailPaneContent(
                    uiState = LmuWindowsAutoReadoutVehicleApproachDetailUiState(isTextToSpeechAvailable = true),
                    onSustainedLeftTextChanged = { sustainedLeftChanged += it },
                    onSustainedRightTextChanged = { sustainedRightChanged += it },
                    onSustainedLeftTextPreviewClicked = { sustainedLeftPreview += it },
                    onSustainedRightTextPreviewClicked = { sustainedRightPreview += it },
                )
            }
        }
        rule
            .onAllNodes(hasSetTextAction())[3]
            .performScrollTo()
            .assertIsEnabled()
            .performTextReplacement("継続左")
        rule.onAllNodes(hasContentDescription("入力した文言を再生"))[3].performScrollTo().performClick()
        rule
            .onAllNodes(hasSetTextAction())[4]
            .performScrollTo()
            .assertIsEnabled()
            .performTextReplacement("継続右")
        rule.onAllNodes(hasContentDescription("入力した文言を再生"))[4].performScrollTo().performClick()
        assertEquals(listOf("継続左"), sustainedLeftChanged)
        assertEquals(listOf("継続右"), sustainedRightChanged)
        assertEquals(listOf("継続左"), sustainedLeftPreview)
        assertEquals(listOf("継続右"), sustainedRightPreview)
        assertEquals(emptyList(), leftChangedTexts)
        assertEquals(emptyList(), rightChangedTexts)
    }

    @Test
    fun `編集済みの開始と継続の左右文言をリセットすると対応する項目だけが通知される`() {
        val resets = mutableListOf<String>()
        rule.setContent {
            MaterialTheme {
                LmuWindowsAutoReadoutVehicleApproachDetailPaneContent(
                    uiState =
                        LmuWindowsAutoReadoutVehicleApproachDetailUiState(
                            isTextToSpeechAvailable = true,
                            startReadoutEnabled = false,
                            sustainedReadoutEnabled = false,
                            startLeftText = "編集済みStartLeft",
                            startRightText = "編集済みStartRight",
                            threeWideText = "編集済みThreeWide",
                            sustainedLeftText = "編集済みSustainedLeft",
                            sustainedRightText = "編集済みSustainedRight",
                        ),
                    onStartLeftTextReset = { resets += "StartLeft" },
                    onStartRightTextReset = { resets += "StartRight" },
                    onThreeWideTextReset = { resets += "ThreeWide" },
                    onSustainedLeftTextReset = { resets += "SustainedLeft" },
                    onSustainedRightTextReset = { resets += "SustainedRight" },
                )
            }
        }

        listOf("StartLeft", "StartRight", "ThreeWide", "SustainedLeft", "SustainedRight").forEachIndexed { index, _ ->
            rule
                .onAllNodes(hasContentDescription("デフォルトに戻す"))[index + 2]
                .performScrollTo()
                .assertIsEnabled()
                .performClick()
            assertEquals(
                listOf("StartLeft", "StartRight", "ThreeWide", "SustainedLeft", "SustainedRight").take(index + 1),
                resets,
            )
        }
    }

    @Test
    fun `既定文言の開始と継続の左右文言はリセットできない`() {
        val resets = mutableListOf<String>()
        rule.setContent {
            MaterialTheme {
                LmuWindowsAutoReadoutVehicleApproachDetailPaneContent(
                    uiState =
                        LmuWindowsAutoReadoutVehicleApproachDetailUiState(
                            isTextToSpeechAvailable = true,
                        ),
                    onStartLeftTextReset = { resets += "StartLeft" },
                    onStartRightTextReset = { resets += "StartRight" },
                    onThreeWideTextReset = { resets += "ThreeWide" },
                    onSustainedLeftTextReset = { resets += "SustainedLeft" },
                    onSustainedRightTextReset = { resets += "SustainedRight" },
                )
            }
        }

        listOf("StartLeft", "StartRight", "ThreeWide", "SustainedLeft", "SustainedRight").forEachIndexed { index, _ ->
            rule
                .onAllNodes(hasContentDescription("デフォルトに戻す"))[index + 2]
                .performScrollTo()
                .assertIsNotEnabled()
                .performClick()
            assertEquals(emptyList(), resets)
        }
    }

    @Test
    fun `TTS利用不可では編集済みの開始と継続の左右文言をリセットできない`() {
        val resets = mutableListOf<String>()
        rule.setContent {
            MaterialTheme {
                LmuWindowsAutoReadoutVehicleApproachDetailPaneContent(
                    uiState =
                        LmuWindowsAutoReadoutVehicleApproachDetailUiState(
                            isTextToSpeechAvailable = false,
                            startReadoutEnabled = false,
                            sustainedReadoutEnabled = false,
                            startLeftText = "編集済みStartLeft",
                            startRightText = "編集済みStartRight",
                            threeWideText = "編集済みThreeWide",
                            sustainedLeftText = "編集済みSustainedLeft",
                            sustainedRightText = "編集済みSustainedRight",
                        ),
                    onStartLeftTextReset = { resets += "StartLeft" },
                    onStartRightTextReset = { resets += "StartRight" },
                    onThreeWideTextReset = { resets += "ThreeWide" },
                    onSustainedLeftTextReset = { resets += "SustainedLeft" },
                    onSustainedRightTextReset = { resets += "SustainedRight" },
                )
            }
        }

        listOf("StartLeft", "StartRight", "ThreeWide", "SustainedLeft", "SustainedRight").forEachIndexed { index, _ ->
            rule
                .onAllNodes(hasContentDescription("デフォルトに戻す"))[index + 2]
                .performScrollTo()
                .assertIsNotEnabled()
                .performClick()
            assertEquals(emptyList(), resets)
        }
    }
}
