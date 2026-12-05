package kurou.kodriver.core.designsystem

import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.material3.adaptive.layout.PaneScaffoldDirective
import androidx.compose.ui.unit.dp
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse

@OptIn(ExperimentalMaterial3AdaptiveApi::class)
class KoDriverPaneTransitionTest {
    @Test
    fun `withoutAutoFocusOnCurrentDestinationは自動フォーカスだけを止めて他の設定を引き継ぐ`() {
        val source =
            PaneScaffoldDirective(
                maxHorizontalPartitions = 2,
                horizontalPartitionSpacerSize = 8.dp,
                maxVerticalPartitions = 3,
                verticalPartitionSpacerSize = 4.dp,
                defaultPanePreferredWidth = 360.dp,
                defaultPanePreferredHeight = 240.dp,
                excludedBounds = emptyList(),
            )

        val actual = source.withoutAutoFocusOnCurrentDestination()

        assertFalse(actual.shouldAutoFocusCurrentDestination)
        assertEquals(source.maxHorizontalPartitions, actual.maxHorizontalPartitions)
        assertEquals(source.horizontalPartitionSpacerSize, actual.horizontalPartitionSpacerSize)
        assertEquals(source.maxVerticalPartitions, actual.maxVerticalPartitions)
        assertEquals(source.verticalPartitionSpacerSize, actual.verticalPartitionSpacerSize)
        assertEquals(source.defaultPanePreferredWidth, actual.defaultPanePreferredWidth)
        assertEquals(source.defaultPanePreferredHeight, actual.defaultPanePreferredHeight)
        assertEquals(source.excludedBounds, actual.excludedBounds)
    }
}
