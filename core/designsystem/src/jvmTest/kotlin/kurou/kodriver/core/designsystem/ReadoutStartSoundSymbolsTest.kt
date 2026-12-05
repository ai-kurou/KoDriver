package kurou.kodriver.core.designsystem

import dev.vicart.compose.material.symbols.MaterialSymbols
import kotlin.test.Test
import kotlin.test.assertEquals

class ReadoutStartSoundSymbolsTest {
    @Test
    fun `開始音の有無に応じたアイコンを返す`() {
        assertEquals(MaterialSymbols.MUSIC_NOTE, ReadoutStartSoundSymbols.On)
        assertEquals(MaterialSymbols.MUSIC_OFF, ReadoutStartSoundSymbols.Off)
    }
}
