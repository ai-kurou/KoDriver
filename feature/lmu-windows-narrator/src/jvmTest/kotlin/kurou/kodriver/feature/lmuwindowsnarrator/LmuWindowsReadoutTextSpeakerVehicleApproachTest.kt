package kurou.kodriver.feature.lmuwindowsnarrator

import io.mockk.Runs
import io.mockk.clearMocks
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.confirmVerified
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import kurou.kodriver.domain.engine.LmuWindowsCarLeft
import kurou.kodriver.domain.engine.LmuWindowsCarLeftSustained
import kurou.kodriver.domain.engine.LmuWindowsCarRight
import kurou.kodriver.domain.engine.LmuWindowsCarRightSustained
import kurou.kodriver.domain.engine.LmuWindowsThreeWide
import kurou.kodriver.domain.engine.SpeechEvent
import kurou.kodriver.domain.lmuwindows.usecase.ObserveLmuWindowsBlueFlagReadoutTextUseCase
import kurou.kodriver.domain.lmuwindows.usecase.ObserveLmuWindowsBrakeTemperatureReadoutTextUseCase
import kurou.kodriver.domain.lmuwindows.usecase.ObserveLmuWindowsBrakeWearReadoutTextUseCase
import kurou.kodriver.domain.lmuwindows.usecase.ObserveLmuWindowsCheckeredFlagReadoutTextUseCase
import kurou.kodriver.domain.lmuwindows.usecase.ObserveLmuWindowsFfbClippingReadoutTextUseCase
import kurou.kodriver.domain.lmuwindows.usecase.ObserveLmuWindowsFullCourseYellowFlagReadoutTextUseCase
import kurou.kodriver.domain.lmuwindows.usecase.ObserveLmuWindowsMyBestLapReadoutTextUseCase
import kurou.kodriver.domain.lmuwindows.usecase.ObserveLmuWindowsPitTimingFuelImminentReadoutTextUseCase
import kurou.kodriver.domain.lmuwindows.usecase.ObserveLmuWindowsPitTimingFuelReadoutTextUseCase
import kurou.kodriver.domain.lmuwindows.usecase.ObserveLmuWindowsPitTimingTyreWearImminentReadoutTextUseCase
import kurou.kodriver.domain.lmuwindows.usecase.ObserveLmuWindowsPitTimingTyreWearReadoutTextUseCase
import kurou.kodriver.domain.lmuwindows.usecase.ObserveLmuWindowsPitTimingVirtualEnergyImminentReadoutTextUseCase
import kurou.kodriver.domain.lmuwindows.usecase.ObserveLmuWindowsPitTimingVirtualEnergyReadoutTextUseCase
import kurou.kodriver.domain.lmuwindows.usecase.ObserveLmuWindowsRedFlagReadoutTextUseCase
import kurou.kodriver.domain.lmuwindows.usecase.ObserveLmuWindowsRemainingVirtualEnergyReadoutTextUseCase
import kurou.kodriver.domain.lmuwindows.usecase.ObserveLmuWindowsSectorYellowFlagReadoutTextUseCase
import kurou.kodriver.domain.lmuwindows.usecase.ObserveLmuWindowsTyreTemperatureLowReadoutTextUseCase
import kurou.kodriver.domain.lmuwindows.usecase.ObserveLmuWindowsTyreTemperatureOverheatReadoutTextUseCase
import kurou.kodriver.domain.lmuwindows.usecase.ObserveLmuWindowsTyreWearReadoutTextUseCase
import kurou.kodriver.domain.lmuwindows.usecase.ObserveLmuWindowsVehicleApproachStartLeftReadoutTextUseCase
import kurou.kodriver.domain.lmuwindows.usecase.ObserveLmuWindowsVehicleApproachStartRightReadoutTextUseCase
import kurou.kodriver.domain.lmuwindows.usecase.ObserveLmuWindowsVehicleApproachSustainedLeftReadoutTextUseCase
import kurou.kodriver.domain.lmuwindows.usecase.ObserveLmuWindowsVehicleApproachSustainedRightReadoutTextUseCase
import kurou.kodriver.domain.lmuwindows.usecase.ObserveLmuWindowsVehicleApproachThreeWideReadoutTextUseCase
import kurou.kodriver.domain.lmuwindows.usecase.ObserveLmuWindowsVehicleDamageOverheatReadoutTextUseCase
import kurou.kodriver.domain.lmuwindows.usecase.ObserveLmuWindowsVehicleDamagePartDetachedReadoutTextUseCase
import kurou.kodriver.domain.lmuwindows.usecase.ObserveLmuWindowsVehicleDamageTyreDetachedReadoutTextUseCase
import kurou.kodriver.domain.usecase.CheckTextToSpeechAvailableUseCase
import kurou.kodriver.domain.usecase.SpeakTextUseCase
import kotlin.test.Test

class LmuWindowsReadoutTextSpeakerVehicleApproachTest {
    private val observeSectorYellow: ObserveLmuWindowsSectorYellowFlagReadoutTextUseCase = mockk()
    private val observeBlue: ObserveLmuWindowsBlueFlagReadoutTextUseCase = mockk()
    private val observeFullCourseYellow: ObserveLmuWindowsFullCourseYellowFlagReadoutTextUseCase = mockk()
    private val observeRed: ObserveLmuWindowsRedFlagReadoutTextUseCase = mockk()
    private val observeCheckered: ObserveLmuWindowsCheckeredFlagReadoutTextUseCase = mockk()
    private val observeLeft: ObserveLmuWindowsVehicleApproachStartLeftReadoutTextUseCase = mockk()
    private val observeRight: ObserveLmuWindowsVehicleApproachStartRightReadoutTextUseCase = mockk()
    private val observeSustainedLeft: ObserveLmuWindowsVehicleApproachSustainedLeftReadoutTextUseCase = mockk()
    private val observeSustainedRight: ObserveLmuWindowsVehicleApproachSustainedRightReadoutTextUseCase = mockk()
    private val observeThreeWide: ObserveLmuWindowsVehicleApproachThreeWideReadoutTextUseCase = mockk()
    private val observePitTimingVirtualEnergyReadoutText: ObserveLmuWindowsPitTimingVirtualEnergyReadoutTextUseCase =
        mockk()
    private val observePitTimingVirtualEnergyImminentReadoutText:
        ObserveLmuWindowsPitTimingVirtualEnergyImminentReadoutTextUseCase = mockk()
    private val observePitTimingTyreWearReadoutText: ObserveLmuWindowsPitTimingTyreWearReadoutTextUseCase = mockk()
    private val observePitTimingFuelReadoutText: ObserveLmuWindowsPitTimingFuelReadoutTextUseCase = mockk()
    private val observePitTimingTyreWearImminentReadoutText:
        ObserveLmuWindowsPitTimingTyreWearImminentReadoutTextUseCase = mockk()

    private val observePitTimingFuelImminentReadoutText:
        ObserveLmuWindowsPitTimingFuelImminentReadoutTextUseCase = mockk()
    private val observeRemainingText: ObserveLmuWindowsRemainingVirtualEnergyReadoutTextUseCase = mockk()
    private val observeBrakeText: ObserveLmuWindowsBrakeTemperatureReadoutTextUseCase = mockk()
    private val observeBrakeWearText: ObserveLmuWindowsBrakeWearReadoutTextUseCase = mockk()
    private val observeTyreWearText: ObserveLmuWindowsTyreWearReadoutTextUseCase = mockk()
    private val observeTyreOverheatReadoutText: ObserveLmuWindowsTyreTemperatureOverheatReadoutTextUseCase = mockk()
    private val observeTyreLowReadoutText: ObserveLmuWindowsTyreTemperatureLowReadoutTextUseCase = mockk()
    private val observeOverheatReadoutText: ObserveLmuWindowsVehicleDamageOverheatReadoutTextUseCase = mockk()
    private val observePartDetachedReadoutText: ObserveLmuWindowsVehicleDamagePartDetachedReadoutTextUseCase = mockk()
    private val observeTyreDetachedReadoutText: ObserveLmuWindowsVehicleDamageTyreDetachedReadoutTextUseCase = mockk()
    private val observeMyBestLapReadoutText: ObserveLmuWindowsMyBestLapReadoutTextUseCase = mockk()
    private val observeFfbClippingReadoutText: ObserveLmuWindowsFfbClippingReadoutTextUseCase = mockk()
    private val checkTextToSpeechAvailable: CheckTextToSpeechAvailableUseCase = mockk()
    private val speakText: SpeakTextUseCase = mockk()
    private val speaker =
        LmuWindowsReadoutTextSpeaker(
            readoutTexts =
                LmuWindowsReadoutTextUseCases(
                    flag =
                        LmuWindowsFlagReadoutTextUseCases(
                            sectorYellow = observeSectorYellow,
                            blue = observeBlue,
                            fullCourseYellow = observeFullCourseYellow,
                            red = observeRed,
                            checkered = observeCheckered,
                        ),
                    vehicleApproach =
                        LmuWindowsVehicleApproachReadoutTextUseCases(
                            startLeft = observeLeft,
                            startRight = observeRight,
                            sustainedLeft = observeSustainedLeft,
                            sustainedRight = observeSustainedRight,
                            threeWide = observeThreeWide,
                        ),
                    pitTiming =
                        LmuWindowsPitTimingReadoutTextUseCases(
                            virtualEnergy = observePitTimingVirtualEnergyReadoutText,
                            virtualEnergyImminent = observePitTimingVirtualEnergyImminentReadoutText,
                            tyreWear = observePitTimingTyreWearReadoutText,
                            fuel = observePitTimingFuelReadoutText,
                            tyreWearImminent = observePitTimingTyreWearImminentReadoutText,
                            fuelImminent = observePitTimingFuelImminentReadoutText,
                        ),
                    tyre =
                        LmuWindowsTyreReadoutTextUseCases(
                            wear = observeTyreWearText,
                            overheat = observeTyreOverheatReadoutText,
                            cold = observeTyreLowReadoutText,
                        ),
                    vehicleDamage =
                        LmuWindowsVehicleDamageReadoutTextUseCases(
                            overheat = observeOverheatReadoutText,
                            partDetached = observePartDetachedReadoutText,
                            tyreDetached = observeTyreDetachedReadoutText,
                        ),
                    brake =
                        LmuWindowsBrakeReadoutTextUseCases(
                            temperature = observeBrakeText,
                            wear = observeBrakeWearText,
                        ),
                    remainingVirtualEnergy = observeRemainingText,
                    remainingFuel = mockk(),
                    myBestLap = observeMyBestLapReadoutText,
                    ffbClipping = observeFfbClippingReadoutText,
                ),
            checkTextToSpeechAvailable = checkTextToSpeechAvailable,
            speakText = speakText,
        )

    private val allMocks: Array<Any> =
        arrayOf(
            observeSectorYellow,
            observeBlue,
            observeFullCourseYellow,
            observeRed,
            observeCheckered,
            observeLeft,
            observeRight,
            observeSustainedLeft,
            observeSustainedRight,
            observeThreeWide,
            observePitTimingVirtualEnergyReadoutText,
            observePitTimingVirtualEnergyImminentReadoutText,
            observePitTimingTyreWearReadoutText,
            observePitTimingFuelReadoutText,
            observePitTimingTyreWearImminentReadoutText,
            observePitTimingFuelImminentReadoutText,
            observeRemainingText,
            observeBrakeText,
            observeBrakeWearText,
            observeTyreWearText,
            observeTyreOverheatReadoutText,
            observeTyreLowReadoutText,
            observeOverheatReadoutText,
            observePartDetachedReadoutText,
            observeTyreDetachedReadoutText,
            observeMyBestLapReadoutText,
            observeFfbClippingReadoutText,
            checkTextToSpeechAvailable,
            speakText,
        )

    private fun confirmAllMocksVerified() {
        allMocks.forEach { confirmVerified(it) }
    }

    private data class DirectionCase(
        val name: String,
        val event: SpeechEvent,
        val text: String,
        val stubObserve: (String) -> Unit,
        val verifyObserved: () -> Unit,
    )

    private fun directionCases() =
        listOf(
            DirectionCase("Left", LmuWindowsCarLeft(), "左注意", { every { observeLeft() } returns flowOf(it) }, {
                verify(exactly = 1) { observeLeft() }
            }),
            DirectionCase("Right", LmuWindowsCarRight(), "右注意", { every { observeRight() } returns flowOf(it) }, {
                verify(exactly = 1) { observeRight() }
            }),
            DirectionCase(
                "継続Left",
                LmuWindowsCarLeftSustained(),
                "左注意",
                { every { observeSustainedLeft() } returns flowOf(it) },
                { verify(exactly = 1) { observeSustainedLeft() } },
            ),
            DirectionCase(
                "継続Right",
                LmuWindowsCarRightSustained(),
                "右注意",
                { every { observeSustainedRight() } returns flowOf(it) },
                { verify(exactly = 1) { observeSustainedRight() } },
            ),
            DirectionCase(
                "ThreeWide",
                LmuWindowsThreeWide(),
                "3台並び",
                { every { observeThreeWide() } returns flowOf(it) },
                { verify(exactly = 1) { observeThreeWide() } },
            ),
        )

    private fun forEachDirection(block: suspend (DirectionCase) -> Unit) =
        runTest {
            directionCases().forEach { case ->
                allMocks.forEach { clearMocks(it) }
                // MockK の verify は失敗メッセージを指定できないため、ここでケース名を付けて投げ直す。
                try {
                    block(case)
                } catch (e: AssertionError) {
                    throw AssertionError("case=${case.name}: ${e.message}", e)
                }
            }
        }

    @Test
    fun `接近の文言はTTSで読み上げる`() =
        forEachDirection { case ->
            case.stubObserve(case.text)
            coEvery { checkTextToSpeechAvailable() } returns true
            coEvery { speakText(case.text, volume = VOLUME) } just Runs

            speaker(case.event, VOLUME)

            case.verifyObserved()
            coVerify(exactly = 1) { checkTextToSpeechAvailable() }
            coVerify(exactly = 1) { speakText(case.text, volume = VOLUME) }
            confirmAllMocksVerified()
        }

    @Test
    fun `接近の文言は空白なら読み上げない`() =
        forEachDirection { case ->
            case.stubObserve("  ")

            speaker(case.event, VOLUME)

            case.verifyObserved()
            confirmAllMocksVerified()
        }

    @Test
    fun `接近の文言はTTS不可なら読み上げない`() =
        forEachDirection { case ->
            case.stubObserve(case.text)
            coEvery { checkTextToSpeechAvailable() } returns false

            speaker(case.event, VOLUME)

            case.verifyObserved()
            coVerify(exactly = 1) { checkTextToSpeechAvailable() }
            confirmAllMocksVerified()
        }

    private companion object {
        const val VOLUME = 40
    }
}
