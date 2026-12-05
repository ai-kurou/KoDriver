package kurou.kodriver.core.narrator

import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class StartSoundResourcesTest {
    @Test
    fun `開始音リソースは読み取り可能なWAVである`() {
        runTest {
            listOf(
                "フォーミュララジオ" to FORMULA_RADIO_START_SOUND_PATH,
                "電子ノイズ" to ELECTRONIC_NOISE_START_SOUND_PATH,
            ).forEach { (name, path) ->
                val bytes = readStartSoundBytes(path)
                assertTrue(bytes.isNotEmpty(), name)
                val durationMs = assertNotNull(wavDurationMs(bytes), name)
                assertTrue(durationMs > 0L, name)
            }
        }
    }
}
