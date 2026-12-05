package kurou.kodriver.core.designsystem

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.MusicOff
import androidx.compose.material.icons.outlined.MusicNote
import kotlin.test.Test
import kotlin.test.assertEquals

class ReadoutStartSoundIconsTest {
    @Test
    fun `様式と開始音の有無に応じたアイコンを返す`() {
        assertEquals(Icons.Outlined.MusicNote, ReadoutStartSoundIcons.OutlinedOn)
        assertEquals(Icons.Filled.MusicNote, ReadoutStartSoundIcons.FilledOn)
        assertEquals(Icons.Filled.MusicOff, ReadoutStartSoundIcons.FilledOff)
    }
}
