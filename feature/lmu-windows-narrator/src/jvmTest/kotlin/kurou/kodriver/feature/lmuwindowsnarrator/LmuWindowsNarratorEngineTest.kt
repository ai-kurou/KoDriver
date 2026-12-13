package kurou.kodriver.feature.lmuwindowsnarrator

import io.mockk.Runs
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.confirmVerified
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kurou.kodriver.core.narrator.NarratorEngine
import kurou.kodriver.core.narrator.SoundPlayer
import kurou.kodriver.core.narrator.WavResources
import kurou.kodriver.domain.engine.LmuWindowsBrakeOverheat
import kurou.kodriver.domain.engine.LmuWindowsCarLeft
import kurou.kodriver.domain.engine.LmuWindowsMyBestLap
import kurou.kodriver.domain.engine.LmuWindowsOverheating
import kurou.kodriver.domain.engine.LmuWindowsPartDetached
import kurou.kodriver.domain.engine.LmuWindowsPitTimingWarning
import kurou.kodriver.domain.engine.LmuWindowsRemainingVirtualEnergyWarning
import kurou.kodriver.domain.engine.LmuWindowsTyreCold
import kurou.kodriver.domain.engine.LmuWindowsTyreDetached
import kurou.kodriver.domain.engine.LmuWindowsTyreOverheat
import kurou.kodriver.domain.engine.LmuWindowsTyreWearWarning
import kurou.kodriver.domain.engine.SpeechEvent
import kurou.kodriver.domain.model.LmuWindowsReadoutItemKey
import kurou.kodriver.domain.model.ReadoutItemKey
import kurou.kodriver.domain.model.ReadoutStartSoundType
import kurou.kodriver.domain.model.WheelIndex
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalCoroutinesApi::class)
class LmuWindowsNarratorEngineTest {
    private val soundPlayer: SoundPlayer = mockk()
    private val wavNarratorEngine: NarratorEngine<SpeechEvent, ReadoutStartSoundType, ReadoutItemKey> = mockk()

    @Test
    fun `currentReadoutItemKeyはNarratorEngineのcurrentKeyを返す`() {
        every { wavNarratorEngine.currentKey } returns LmuWindowsReadoutItemKey.VehicleApproach.Root
        val engine = LmuWindowsNarratorEngine(wavNarratorEngine)

        assertEquals(LmuWindowsReadoutItemKey.VehicleApproach.Root, engine.currentReadoutItemKey)

        verify(exactly = 1) { wavNarratorEngine.currentKey }
        confirmVerified(wavNarratorEngine)
    }

    @Test
    fun `currentIsManualはNarratorEngineのcurrentIsManualを返す`() {
        every { wavNarratorEngine.currentIsManual } returns true
        val engine = LmuWindowsNarratorEngine(wavNarratorEngine)

        assertEquals(true, engine.currentIsManual)

        verify(exactly = 1) { wavNarratorEngine.currentIsManual }
        confirmVerified(wavNarratorEngine)
    }

    @Test
    fun `speakのisManualをNarratorEngineへ渡す`() {
        val event = LmuWindowsCarLeft()
        every { wavNarratorEngine.speak(event, queue = false, isManual = true) } just Runs
        val engine = LmuWindowsNarratorEngine(wavNarratorEngine)

        engine.speak(event, queue = false, isManual = true)

        verify(exactly = 1) { wavNarratorEngine.speak(event, queue = false, isManual = true) }
        confirmVerified(wavNarratorEngine)
    }

    @Test
    fun `speakはNarratorEngineのspeakへ委譲する`() {
        every { wavNarratorEngine.speak(LmuWindowsCarLeft(), queue = true) } just Runs
        val engine = LmuWindowsNarratorEngine(wavNarratorEngine)

        engine.speak(LmuWindowsCarLeft(), queue = true)

        verify(exactly = 1) { wavNarratorEngine.speak(LmuWindowsCarLeft(), queue = true) }
        confirmVerified(wavNarratorEngine)
    }

    @Test
    fun `stopはNarratorEngineのstopへ委譲する`() {
        every { wavNarratorEngine.stop() } just Runs
        val engine = LmuWindowsNarratorEngine(wavNarratorEngine)

        engine.stop()

        verify(exactly = 1) { wavNarratorEngine.stop() }
        confirmVerified(wavNarratorEngine)
    }

    @Test
    fun `previewStartSoundはNarratorEngineのpreviewStartSoundへ委譲する`() {
        every { wavNarratorEngine.previewStartSound(ReadoutStartSoundType.FORMULA_RADIO) } just Runs
        val engine = LmuWindowsNarratorEngine(wavNarratorEngine)

        engine.previewStartSound(ReadoutStartSoundType.FORMULA_RADIO)

        verify(exactly = 1) { wavNarratorEngine.previewStartSound(ReadoutStartSoundType.FORMULA_RADIO) }
        confirmVerified(wavNarratorEngine)
    }

    @Test
    fun `playStartSoundはNarratorEngineのplayStartSoundForKeyへ委譲する`() =
        runTest {
            coEvery {
                wavNarratorEngine.playStartSoundForKey(LmuWindowsReadoutItemKey.Flag.SectorYellowFlag)
            } just Runs
            val engine = LmuWindowsNarratorEngine(wavNarratorEngine)

            engine.playStartSound(LmuWindowsReadoutItemKey.Flag.SectorYellowFlag)

            coVerify(exactly = 1) {
                wavNarratorEngine.playStartSoundForKey(LmuWindowsReadoutItemKey.Flag.SectorYellowFlag)
            }
            confirmVerified(wavNarratorEngine)
        }

    @Test
    fun `カスタム読み上げ対象のイベントは値が異なってもWAVにフォールバックしない`() =
        runTest {
            listOf(
                CustomCase(
                    "残量警告",
                    { it is LmuWindowsRemainingVirtualEnergyWarning },
                    listOf(LmuWindowsRemainingVirtualEnergyWarning(30), LmuWindowsRemainingVirtualEnergyWarning(70)),
                ),
                CustomCase(
                    "摩耗警告",
                    { it is LmuWindowsTyreWearWarning },
                    listOf(
                        LmuWindowsTyreWearWarning(30, WheelIndex.FRONT_LEFT),
                        LmuWindowsTyreWearWarning(70, WheelIndex.FRONT_LEFT),
                    ),
                ),
                CustomCase(
                    "ブレーキ過熱警告",
                    { it is LmuWindowsBrakeOverheat },
                    listOf(
                        LmuWindowsBrakeOverheat(700, WheelIndex.FRONT_LEFT),
                        LmuWindowsBrakeOverheat(900, WheelIndex.REAR_RIGHT),
                    ),
                ),
                CustomCase(
                    "過熱警告",
                    { it is LmuWindowsTyreOverheat },
                    listOf(LmuWindowsTyreOverheat(100, WheelIndex.FRONT_LEFT)),
                ),
                CustomCase("低温警告", { it is LmuWindowsTyreCold }, listOf(LmuWindowsTyreCold(60, WheelIndex.FRONT_LEFT))),
                CustomCase(
                    "オーバーヒート",
                    { it is LmuWindowsOverheating },
                    listOf(LmuWindowsOverheating(), LmuWindowsOverheating("カスタム")),
                ),
                CustomCase(
                    "自己ベストラップ",
                    { it is LmuWindowsMyBestLap },
                    listOf(LmuWindowsMyBestLap(83_456L), LmuWindowsMyBestLap(23_005L, "カスタム")),
                ),
                CustomCase(
                    "部品脱落",
                    { it is LmuWindowsPartDetached },
                    listOf(LmuWindowsPartDetached(), LmuWindowsPartDetached("カスタム")),
                ),
                CustomCase(
                    "タイヤ脱落",
                    { it is LmuWindowsTyreDetached },
                    listOf(LmuWindowsTyreDetached(), LmuWindowsTyreDetached("カスタム")),
                ),
            ).forEach { case ->
                val customEvents = mutableListOf<SpeechEvent>()
                val engine =
                    NarratorEngine<SpeechEvent, ReadoutStartSoundType, ReadoutItemKey>(
                        soundPlayer = soundPlayer,
                        resources =
                            WavResources<ReadoutStartSoundType>(
                                startSoundTypeToFile = emptyMap(),
                                startSoundResourceLoader = { error("開始音は設定しない") },
                            ),
                        eventToKey = { it.readoutItemKey },
                        defaultStartSoundType = ReadoutStartSoundType.FORMULA_RADIO,
                        isCustomSpeakEvent = { it is LmuWindowsPitTimingWarning || case.isCustom(it) },
                        customSpeak = { event, _ -> customEvents += event },
                        scope = CoroutineScope(StandardTestDispatcher(testScheduler)),
                    )
                runCurrent()
                val narrator = LmuWindowsNarratorEngine(engine)
                case.events.forEach {
                    narrator.speak(it)
                    runCurrent()
                }
                assertEquals(case.events, customEvents, case.name)
            }
            coVerify(exactly = 0) { soundPlayer.play(byteArrayOf(1), 100) }
            confirmVerified(soundPlayer)
        }

    private data class CustomCase(
        val name: String,
        val isCustom: (SpeechEvent) -> Boolean,
        val events: List<SpeechEvent>,
    )
}
