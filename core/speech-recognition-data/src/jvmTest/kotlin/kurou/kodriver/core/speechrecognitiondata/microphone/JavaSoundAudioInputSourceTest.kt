package kurou.kodriver.core.speechrecognitiondata.microphone

import io.mockk.confirmVerified
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkStatic
import io.mockk.unmockkStatic
import io.mockk.verify
import kurou.kodriver.domain.microphone.model.MICROPHONE_CHANNEL_COUNT
import kurou.kodriver.domain.microphone.model.MICROPHONE_SAMPLE_RATE_HZ
import kurou.kodriver.domain.microphone.model.MICROPHONE_SAMPLE_SIZE_BITS
import javax.sound.sampled.AudioFormat
import javax.sound.sampled.AudioSystem
import javax.sound.sampled.DataLine
import javax.sound.sampled.Line
import javax.sound.sampled.LineUnavailableException
import javax.sound.sampled.Mixer
import javax.sound.sampled.TargetDataLine
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull

class JavaSoundAudioInputSourceTest {
    private val source = JavaSoundAudioInputSource()

    private class FakeMixerInfo(
        name: String,
    ) : Mixer.Info(name, "test", "test", "1")

    private fun isExpectedFormat(format: AudioFormat): Boolean =
        format.sampleRate == MICROPHONE_SAMPLE_RATE_HZ.toFloat() &&
            format.sampleSizeInBits == MICROPHONE_SAMPLE_SIZE_BITS &&
            format.channels == MICROPHONE_CHANNEL_COUNT &&
            format.encoding == AudioFormat.Encoding.PCM_SIGNED &&
            !format.isBigEndian

    @BeforeTest
    fun setUp() {
        mockkStatic(AudioSystem::class)
    }

    @AfterTest
    fun tearDown() {
        unmockkStatic(AudioSystem::class)
    }

    private fun supportedMixer(
        info: Mixer.Info,
        line: Line? = null,
    ): Mixer {
        val mixer = mockk<Mixer>()
        every { AudioSystem.getMixer(info) } returns mixer
        every { mixer.isLineSupported(match { it is DataLine.Info }) } returns true
        if (line != null) every { mixer.getLine(match { it is DataLine.Info }) } returns line
        return mixer
    }

    @Test
    fun `ミキサーがなければ一覧は空で開けない`() {
        every { AudioSystem.getMixerInfo() } returns emptyArray()

        assertEquals(emptyList(), source.deviceNames())
        assertNull(source.open("マイクA"))
    }

    @Test
    fun `録音に対応しないミキサーと取得を拒否するミキサーは一覧から除く`() {
        val unsupported = FakeMixerInfo("非対応")
        val rejected = FakeMixerInfo("切断済み")
        val ok = FakeMixerInfo("マイクA")
        every { AudioSystem.getMixerInfo() } returns arrayOf(unsupported, rejected, ok, FakeMixerInfo("マイクA"))
        val unsupportedMixer = mockk<Mixer>()
        every { AudioSystem.getMixer(unsupported) } returns unsupportedMixer
        every { unsupportedMixer.isLineSupported(match { it is DataLine.Info }) } returns false
        every { AudioSystem.getMixer(rejected) } throws IllegalArgumentException()
        supportedMixer(ok)
        every { AudioSystem.getMixer(match { it !== unsupported && it !== rejected && it !== ok }) } answers {
            mockk<Mixer>().also { every { it.isLineSupported(match { l -> l is DataLine.Info }) } returns true }
        }

        assertEquals(listOf("マイクA"), source.deviceNames())
    }

    @Test
    fun `名前なしは既定のラインを開いて読み取りと終了ができる`() {
        val line = mockk<TargetDataLine>(relaxed = true)
        every { AudioSystem.getLine(match { it is DataLine.Info }) } returns line
        every { line.isOpen } returnsMany listOf(true, false)
        val buffer = ByteArray(4)
        every { line.read(buffer, 0, 4) } returns 4

        val capture = assertNotNull(source.open(null))

        assertEquals(4, capture.read(buffer))
        assertEquals(-1, capture.read(buffer))
        capture.close()
        verify(exactly = 1) { line.open(match { isExpectedFormat(it) }) }
        verify(exactly = 1) { line.start() }
        verify(exactly = 2) { line.isOpen }
        verify(exactly = 1) { line.read(buffer, 0, 4) }
        verify(exactly = 1) { line.stop() }
        verify(exactly = 1) { line.close() }
        confirmVerified(line)
    }

    @Test
    fun `名前なしでライン取得が失敗するとnullになる`() {
        every { AudioSystem.getLine(match { it is DataLine.Info }) } throws LineUnavailableException()
        assertNull(source.open(null))

        every { AudioSystem.getLine(match { it is DataLine.Info }) } throws IllegalArgumentException()
        assertNull(source.open(null))
    }

    @Test
    fun `名前なしでTargetDataLine以外が返るとnullになる`() {
        every { AudioSystem.getLine(match { it is DataLine.Info }) } returns mockk<Line>()
        assertNull(source.open(null))
    }

    @Test
    fun `開始に失敗したラインは閉じて次の同名ミキサーを試す`() {
        val first = FakeMixerInfo("マイクA")
        val second = FakeMixerInfo("マイクA")
        val failing = mockk<TargetDataLine>(relaxed = true)
        val working = mockk<TargetDataLine>(relaxed = true)
        every { failing.open(match { isExpectedFormat(it) }) } throws LineUnavailableException()
        every { AudioSystem.getMixerInfo() } returns arrayOf(first, second)
        supportedMixer(first, failing)
        supportedMixer(second, working)

        assertNotNull(source.open("マイクA"))
        verify(exactly = 1) { failing.open(match { isExpectedFormat(it) }) }
        verify(exactly = 1) { failing.close() }
        verify(exactly = 1) { working.open(match { isExpectedFormat(it) }) }
        verify(exactly = 1) { working.start() }
        confirmVerified(failing, working)
    }

    @Test
    fun `開始後に失敗したラインも閉じて次の同名ミキサーを試す`() {
        val first = FakeMixerInfo("マイクA")
        val second = FakeMixerInfo("マイクA")
        val failing = mockk<TargetDataLine>(relaxed = true)
        val working = mockk<TargetDataLine>(relaxed = true)
        every { failing.start() } throws IllegalArgumentException()
        every { AudioSystem.getMixerInfo() } returns arrayOf(first, second)
        supportedMixer(first, failing)
        supportedMixer(second, working)

        assertNotNull(source.open("マイクA"))
        verify(exactly = 1) { failing.open(match { isExpectedFormat(it) }) }
        verify(exactly = 1) { failing.start() }
        verify(exactly = 1) { failing.close() }
        verify(exactly = 1) { working.open(match { isExpectedFormat(it) }) }
        verify(exactly = 1) { working.start() }
        confirmVerified(failing, working)
    }

    @Test
    fun `開始時の引数エラーでもラインを閉じてnullになる`() {
        val info = FakeMixerInfo("マイクA")
        val line = mockk<TargetDataLine>(relaxed = true)
        every { line.open(match { isExpectedFormat(it) }) } throws IllegalArgumentException()
        every { AudioSystem.getMixerInfo() } returns arrayOf(info)
        supportedMixer(info, line)

        assertNull(source.open("マイクA"))
        verify(exactly = 1) { line.open(match { isExpectedFormat(it) }) }
        verify(exactly = 1) { line.close() }
        confirmVerified(line)
    }

    @Test
    fun `ミキサーからのライン取得が失敗しても次の同名ミキサーのラインで開ける`() {
        val first = FakeMixerInfo("マイクA")
        val second = FakeMixerInfo("マイクA")
        val working = mockk<TargetDataLine>(relaxed = true)
        every { AudioSystem.getMixerInfo() } returns arrayOf(first, second)
        val firstMixer = supportedMixer(first)
        every { firstMixer.getLine(match { it is DataLine.Info }) } throws LineUnavailableException()
        supportedMixer(second, working)

        assertNotNull(source.open("マイクA"))
        verify(exactly = 1) { firstMixer.isLineSupported(match { it is DataLine.Info }) }
        verify(exactly = 1) { firstMixer.getLine(match { it is DataLine.Info }) }
        verify(exactly = 1) { working.open(match { isExpectedFormat(it) }) }
        verify(exactly = 1) { working.start() }
        confirmVerified(firstMixer, working)
    }

    @Test
    fun `ミキサーからのライン取得がすべて失敗するとnullになる`() {
        val info = FakeMixerInfo("マイクA")
        every { AudioSystem.getMixerInfo() } returns arrayOf(info)
        val mixer = supportedMixer(info)
        every { mixer.getLine(match { it is DataLine.Info }) } throws LineUnavailableException()

        assertNull(source.open("マイクA"))
    }
}
