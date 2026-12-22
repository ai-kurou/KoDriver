package kurou.kodriver.feature.iracingwindowsnarrator

import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.confirmVerified
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.test.runTest
import kurou.kodriver.core.narrator.NarratorEngine
import kurou.kodriver.domain.engine.SpeechEvent
import kurou.kodriver.domain.model.ReadoutItemKey
import kurou.kodriver.domain.model.ReadoutStartSoundType
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertSame

class IracingWindowsNarratorEngineTest {
    private val narratorEngine: NarratorEngine<SpeechEvent, ReadoutStartSoundType, ReadoutItemKey> = mockk()
    private val engine = IracingWindowsNarratorEngine(narratorEngine)

    @Test
    fun `TextToSpeechEngineの操作をNarratorEngineへ委譲する`() =
        runTest {
            val event: SpeechEvent = mockk()
            val key: ReadoutItemKey.TopLevel = mockk()
            every { narratorEngine.currentKey } returns key
            every { narratorEngine.currentIsManual } returns true
            every { narratorEngine.speak(event, true, true, false) } returns Unit
            every { narratorEngine.stop() } returns Unit
            every { narratorEngine.previewStartSound(ReadoutStartSoundType.ELECTRONIC_NOISE) } returns Unit
            coEvery { narratorEngine.playStartSoundForKey(key) } returns Unit

            assertSame(key, engine.currentReadoutItemKey)
            assertEquals(true, engine.currentIsManual)
            engine.speak(event, queue = true, isManual = true, playStartSound = false)
            engine.stop()
            engine.previewStartSound(ReadoutStartSoundType.ELECTRONIC_NOISE)
            engine.playStartSound(key)

            verify(exactly = 1) { narratorEngine.currentKey }
            verify(exactly = 1) { narratorEngine.currentIsManual }
            verify(exactly = 1) { narratorEngine.speak(event, true, true, false) }
            verify(exactly = 1) { narratorEngine.stop() }
            verify(exactly = 1) { narratorEngine.previewStartSound(ReadoutStartSoundType.ELECTRONIC_NOISE) }
            coVerify(exactly = 1) { narratorEngine.playStartSoundForKey(key) }
            confirmVerified(narratorEngine)
        }
}
