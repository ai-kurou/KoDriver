package kurou.kodriver.feature.main

import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class LowVolumeWarningUiStateTest {
    @Test
    fun `非表示以外は表示`() {
        assertTrue(LowVolumeWarningUiState.Silent(SilentOutputReason.Muted).isVisible)
        assertTrue(LowVolumeWarningUiState.LowVolume(20, null).isVisible)
        assertTrue(LowVolumeWarningUiState.LowVolume(null, 20).isVisible)
        assertFalse(LowVolumeWarningUiState.Hidden.isVisible)
    }
}
