package kurou.kodriver.feature.autoreadoutlist

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.material3.adaptive.HingeInfo
import androidx.compose.material3.adaptive.Posture
import androidx.compose.material3.adaptive.WindowAdaptiveInfo
import androidx.compose.material3.adaptive.layout.calculatePaneScaffoldDirective
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.window.core.layout.WindowSizeClass
import androidx.window.core.layout.computeWindowSizeClass
import kurou.kodriver.core.designsystem.KoDriverTheme
import kurou.kodriver.domain.model.LmuWindowsReadoutItemKey
import kurou.kodriver.domain.model.Simulator
import org.junit.Rule
import org.junit.Test
import kotlin.test.assertTrue

@OptIn(ExperimentalMaterial3AdaptiveApi::class)
class AutoReadoutContentHingeTest {
    init {
        registerAllReadoutItemKeys()
    }

    @get:Rule
    val rule = createComposeRule()

    @Test
    fun `縦ヒンジがある場合は一覧と詳細をヒンジの左右に分けて配置する`() {
        val hingedDirective =
            calculatePaneScaffoldDirective(
                WindowAdaptiveInfo(
                    WindowSizeClass.BREAKPOINTS_V1.computeWindowSizeClass(840f, 640f),
                    Posture(
                        hingeList =
                            listOf(
                                HingeInfo(
                                    bounds = Rect(left = 500f, top = 0f, right = 520f, bottom = 640f),
                                    isFlat = true,
                                    isVertical = true,
                                    isSeparating = true,
                                    isOccluding = false,
                                ),
                            ),
                    ),
                ),
            )
        rule.setContent {
            KoDriverTheme {
                CompositionLocalProvider(LocalDensity provides Density(1f)) {
                    Box(modifier = Modifier.requiredSize(840.dp, 640.dp)) {
                        AutoReadoutContent(
                            uiState =
                                AutoReadoutListUiState(
                                    selectedSimulator = Simulator.LmuWindows,
                                    items = listOf(LmuWindowsReadoutItemKey.TyreWear.Root),
                                    autoReadoutEnabledStates = mapOf(LmuWindowsReadoutItemKey.TyreWear.Root to true),
                                    selectedItem = LmuWindowsAutoReadoutListItemType.TyreWear,
                                ),
                            onMove = { _, _ -> },
                            onReadoutEnabledChanged = { _, _ -> },
                            onQueueEnabledChanged = { _, _ -> },
                            onStartSoundEnabledChanged = { _, _ -> },
                            onItemSelected = {},
                            onClearSelectedItem = {},
                            windowSizeClass = WindowSizeClass.BREAKPOINTS_V1.computeWindowSizeClass(840f, 640f),
                            scaffoldDirective = hingedDirective,
                            windowPosture = Posture(),
                            detailContent = {
                                Box(
                                    modifier =
                                        Modifier
                                            .fillMaxSize()
                                            .testTag("detail"),
                                )
                            },
                        )
                    }
                }
            }
        }

        // ヒンジ（x=500〜520）より右に詳細ペインが始まること。
        val detailLeft =
            rule
                .onNodeWithTag("detail")
                .fetchSemanticsNode()
                .boundsInRoot.left
        assertTrue(detailLeft >= 520f, "詳細ペインの左端: $detailLeft")
    }
}
