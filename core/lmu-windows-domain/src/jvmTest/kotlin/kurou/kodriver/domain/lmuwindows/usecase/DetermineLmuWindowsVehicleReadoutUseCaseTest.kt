package kurou.kodriver.domain.lmuwindows.usecase

import kurou.kodriver.domain.engine.LmuWindowsCarLeft
import kurou.kodriver.domain.engine.LmuWindowsCarLeftSustained
import kurou.kodriver.domain.engine.LmuWindowsCarRight
import kurou.kodriver.domain.engine.LmuWindowsCarRightSustained
import kurou.kodriver.domain.engine.LmuWindowsOverheating
import kurou.kodriver.domain.engine.LmuWindowsPartDetached
import kurou.kodriver.domain.engine.LmuWindowsThreeWide
import kurou.kodriver.domain.engine.LmuWindowsTyreDetached
import kurou.kodriver.domain.engine.SpeechEvent
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsThreeWidePosition
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsTyreDetachedData
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsVehicleApproachData
import kurou.kodriver.domain.model.LateralDistanceMeters
import kurou.kodriver.domain.model.LmuWindowsReadoutItemKey
import kurou.kodriver.domain.model.WheelIndex
import kurou.kodriver.domain.model.registerLmuWindowsReadoutItemKeys
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull

@Suppress("TooManyFunctions")
class DetermineLmuWindowsVehicleReadoutUseCaseTest {
    @BeforeTest
    fun `ReadoutItemKeyを登録する`() {
        registerLmuWindowsReadoutItemKeys()
    }

    private val vehicleUseCase = DetermineLmuWindowsVehicleReadoutUseCase()

    @Test
    fun `左接近が50ms継続するとCarLeftを返す`() {
        val first =
            vehicleUseCase.determineVehicleApproach(
                state = LmuWindowsNarratorState(),
                vehicleApproach = leftVehicleApproach(vehicleId = 1),
                settings = settings(),
                observedAtMs = 0L,
            )

        val second =
            vehicleUseCase.determineVehicleApproach(
                state = first.state,
                vehicleApproach = leftVehicleApproach(vehicleId = 1),
                settings = settings(),
                observedAtMs = 50L,
            )

        assertEquals(emptyList<SpeechEvent>(), first.events)
        assertEquals(listOf(LmuWindowsCarLeft()), second.events)
    }

    @Test
    fun `右接近の開始時はCarRightを返す`() {
        val first =
            vehicleUseCase.determineVehicleApproach(
                state = LmuWindowsNarratorState(),
                vehicleApproach = rightVehicleApproach(vehicleId = 1),
                settings = settings(),
                observedAtMs = 0L,
            )

        val second =
            vehicleUseCase.determineVehicleApproach(
                state = first.state,
                vehicleApproach = rightVehicleApproach(vehicleId = 1),
                settings = settings(),
                observedAtMs = 50L,
            )

        assertEquals(listOf(LmuWindowsCarRight()), second.events)
    }

    @Test
    fun `50ms未満の接近では読み上げない`() {
        val first =
            vehicleUseCase.determineVehicleApproach(
                state = LmuWindowsNarratorState(),
                vehicleApproach = leftVehicleApproach(vehicleId = 1),
                settings = settings(),
                observedAtMs = 0L,
            )

        val second =
            vehicleUseCase.determineVehicleApproach(
                state = first.state,
                vehicleApproach = leftVehicleApproach(vehicleId = 1),
                settings = settings(),
                observedAtMs = 49L,
            )

        assertEquals(emptyList<SpeechEvent>(), second.events)
    }

    @Test
    fun `左右同時接近は読み上げない`() {
        val first =
            vehicleUseCase.determineVehicleApproach(
                state = LmuWindowsNarratorState(),
                vehicleApproach = leftAndRightVehicleApproach(),
                settings = settings(),
                observedAtMs = 0L,
            )

        val second =
            vehicleUseCase.determineVehicleApproach(
                state = first.state,
                vehicleApproach = leftAndRightVehicleApproach(),
                settings = settings(),
                observedAtMs = 50L,
            )

        assertEquals(emptyList<SpeechEvent>(), second.events)
    }

    @Test
    fun `スリーワイドは50ms継続で左右の接近開始より優先して1回だけ返し解消後は読み直す`() {
        val center = leftAndRightVehicleApproach().copy(threeWidePosition = LmuWindowsThreeWidePosition.CENTER)
        val leftmost =
            rightVehicleApproach(vehicleId = 2).copy(threeWidePosition = LmuWindowsThreeWidePosition.LEFTMOST)
        val clear = rightVehicleApproach(vehicleId = 2)

        assertThreeWideEvents(
            0L to center to emptyList(),
            50L to center to listOf(LmuWindowsThreeWide()),
            // 自車の位置が変わっても、50ms未満の解消を挟んでも読み直さない
            100L to leftmost to emptyList(),
            200L to leftmost to listOf(),
            210L to clear to emptyList(),
            250L to leftmost to emptyList(),
            350L to leftmost to emptyList(),
            // 50ms以上解消すれば読み直す
            400L to clear to emptyList(),
            450L to clear to emptyList(),
            500L to leftmost to emptyList(),
            550L to leftmost to listOf(LmuWindowsThreeWide()),
            // 変化のないデータが届かない経路では、解消のサンプルが1件だけでも50ms以上経てば解消とみなす
            600L to clear to emptyList(),
            5_000L to leftmost to emptyList(),
            5_050L to leftmost to listOf(LmuWindowsThreeWide()),
        )
    }

    @Test
    fun `接近開始の項目が無効か1周目スキップ中はスリーワイドを返さず状態だけ進める`() {
        val center = leftAndRightVehicleApproach().copy(threeWidePosition = LmuWindowsThreeWidePosition.CENTER)
        val disabled =
            listOf(
                settings(
                    enabledStates = allEnabledStates + (LmuWindowsReadoutItemKey.VehicleApproach.Root to false),
                ),
                settings(
                    enabledStates = allEnabledStates + (LmuWindowsReadoutItemKey.VehicleApproach.StartReadout to false),
                ),
                settings(skipFirstLap = true, currentLap = 0),
            )

        disabled.forEach { settings ->
            var state = LmuWindowsNarratorState()
            listOf(0L, 50L).forEach { observedAtMs ->
                val decision = vehicleUseCase.determineVehicleApproach(state, center, settings, observedAtMs)
                state = decision.state
                assertEquals(emptyList<SpeechEvent>(), decision.events)
            }
            assertEquals(true, state.vehicleApproachState.threeWide)
        }
    }

    private fun assertThreeWideEvents(
        vararg samples: Pair<Pair<Long, LmuWindowsVehicleApproachData>, List<SpeechEvent>>,
    ) {
        var state = LmuWindowsNarratorState()
        samples.forEach { (sample, expected) ->
            val (observedAtMs, data) = sample
            val decision = vehicleUseCase.determineVehicleApproach(state, data, settings(), observedAtMs)
            state = decision.state
            assertEquals(expected, decision.events, "observedAtMs=$observedAtMs")
        }
    }

    @Test
    fun `接近読み上げ無効時は状態だけ更新する`() {
        val decision =
            vehicleUseCase.determineVehicleApproach(
                state = LmuWindowsNarratorState(),
                vehicleApproach = leftVehicleApproach(vehicleId = 1),
                settings =
                    settings(
                        enabledStates =
                            allEnabledStates +
                                mapOf(
                                    LmuWindowsReadoutItemKey.VehicleApproach.StartReadout to false,
                                ),
                    ),
                observedAtMs = 0L,
            )

        assertEquals(emptyList<SpeechEvent>(), decision.events)
        assertNotNull(decision.state.vehicleApproachState.left[1])
    }

    @Test
    fun `1周目スキップ中の0周目は接近を読み上げない`() {
        val first =
            vehicleUseCase.determineVehicleApproach(
                state = LmuWindowsNarratorState(),
                vehicleApproach = leftVehicleApproach(vehicleId = 1),
                settings = settings(skipFirstLap = true, currentLap = 0),
                observedAtMs = 0L,
            )

        val second =
            vehicleUseCase.determineVehicleApproach(
                state = first.state,
                vehicleApproach = leftVehicleApproach(vehicleId = 1),
                settings = settings(skipFirstLap = true, currentLap = 0),
                observedAtMs = 50L,
            )

        assertEquals(emptyList<SpeechEvent>(), second.events)
    }

    @Test
    fun `車両接近項目が無効なら接近を読み上げない`() {
        val first =
            vehicleUseCase.determineVehicleApproach(
                state = LmuWindowsNarratorState(),
                vehicleApproach = leftVehicleApproach(vehicleId = 1),
                settings =
                    settings(
                        enabledStates =
                            allEnabledStates + mapOf(LmuWindowsReadoutItemKey.VehicleApproach.Root to false),
                    ),
                observedAtMs = 0L,
            )

        val second =
            vehicleUseCase.determineVehicleApproach(
                state = first.state,
                vehicleApproach = leftVehicleApproach(vehicleId = 1),
                settings =
                    settings(
                        enabledStates =
                            allEnabledStates + mapOf(LmuWindowsReadoutItemKey.VehicleApproach.Root to false),
                    ),
                observedAtMs = 50L,
            )

        assertEquals(emptyList<SpeechEvent>(), second.events)
    }

    @Test
    fun `左接近が閾値秒数継続するとCarLeftSustainedを返す`() {
        val first =
            vehicleUseCase.determineVehicleApproach(
                state = LmuWindowsNarratorState(),
                vehicleApproach = leftVehicleApproach(vehicleId = 1),
                settings = settings(sustainedApproachDurationSeconds = 7),
                observedAtMs = 0L,
            )

        val second =
            vehicleUseCase.determineVehicleApproach(
                state = first.state,
                vehicleApproach = leftVehicleApproach(vehicleId = 1),
                settings = settings(sustainedApproachDurationSeconds = 7),
                observedAtMs = 7_000L,
            )

        assertEquals(listOf(LmuWindowsCarLeft(), LmuWindowsCarLeftSustained()), second.events)
    }

    @Test
    fun `右接近が閾値秒数継続するとCarRightSustainedを返す`() {
        val first =
            vehicleUseCase.determineVehicleApproach(
                state = LmuWindowsNarratorState(),
                vehicleApproach = rightVehicleApproach(vehicleId = 1),
                settings = settings(sustainedApproachDurationSeconds = 7),
                observedAtMs = 0L,
            )

        val second =
            vehicleUseCase.determineVehicleApproach(
                state = first.state,
                vehicleApproach = rightVehicleApproach(vehicleId = 1),
                settings = settings(sustainedApproachDurationSeconds = 7),
                observedAtMs = 7_000L,
            )

        assertEquals(listOf(LmuWindowsCarRight(), LmuWindowsCarRightSustained()), second.events)
    }

    @Test
    fun `左右同時に継続接近しても読み上げない`() {
        val first =
            vehicleUseCase.determineVehicleApproach(
                state = LmuWindowsNarratorState(),
                vehicleApproach = leftAndRightVehicleApproach(),
                settings = settings(sustainedApproachDurationSeconds = 7),
                observedAtMs = 0L,
            )

        val second =
            vehicleUseCase.determineVehicleApproach(
                state = first.state,
                vehicleApproach = leftAndRightVehicleApproach(),
                settings = settings(sustainedApproachDurationSeconds = 7),
                observedAtMs = 7_000L,
            )

        assertEquals(emptyList<SpeechEvent>(), second.events)
    }

    @Test
    fun `閾値秒数未満では継続接近を読み上げない`() {
        val first =
            vehicleUseCase.determineVehicleApproach(
                state = LmuWindowsNarratorState(),
                vehicleApproach = leftVehicleApproach(vehicleId = 1),
                settings = settings(sustainedApproachDurationSeconds = 7),
                observedAtMs = 0L,
            )

        val second =
            vehicleUseCase.determineVehicleApproach(
                state = first.state,
                vehicleApproach = leftVehicleApproach(vehicleId = 1),
                settings = settings(sustainedApproachDurationSeconds = 7),
                observedAtMs = 6_999L,
            )

        assertEquals(listOf(LmuWindowsCarLeft()), second.events)
    }

    @Test
    fun `接近継続時の読み上げが無効なら継続接近を読み上げない`() {
        val disabledStates =
            allEnabledStates +
                mapOf(
                    LmuWindowsReadoutItemKey.VehicleApproach.Sustained to false,
                )
        val first =
            vehicleUseCase.determineVehicleApproach(
                state = LmuWindowsNarratorState(),
                vehicleApproach = leftVehicleApproach(vehicleId = 1),
                settings = settings(enabledStates = disabledStates, sustainedApproachDurationSeconds = 7),
                observedAtMs = 0L,
            )

        val second =
            vehicleUseCase.determineVehicleApproach(
                state = first.state,
                vehicleApproach = leftVehicleApproach(vehicleId = 1),
                settings = settings(enabledStates = disabledStates, sustainedApproachDurationSeconds = 7),
                observedAtMs = 7_000L,
            )

        assertEquals(listOf(LmuWindowsCarLeft()), second.events)
    }

    @Test
    fun `車両接近項目が無効なら継続接近も読み上げない`() {
        val disabledStates =
            allEnabledStates +
                mapOf(
                    LmuWindowsReadoutItemKey.VehicleApproach.Root to false,
                )
        val first =
            vehicleUseCase.determineVehicleApproach(
                state = LmuWindowsNarratorState(),
                vehicleApproach = leftVehicleApproach(vehicleId = 1),
                settings = settings(enabledStates = disabledStates, sustainedApproachDurationSeconds = 7),
                observedAtMs = 0L,
            )

        val second =
            vehicleUseCase.determineVehicleApproach(
                state = first.state,
                vehicleApproach = leftVehicleApproach(vehicleId = 1),
                settings = settings(enabledStates = disabledStates, sustainedApproachDurationSeconds = 7),
                observedAtMs = 7_000L,
            )

        assertEquals(emptyList<SpeechEvent>(), second.events)
    }

    @Test
    fun `一度読み上げた継続接近は同じ側の接近が続いても再度読み上げない`() {
        val first =
            vehicleUseCase.determineVehicleApproach(
                state = LmuWindowsNarratorState(),
                vehicleApproach = leftVehicleApproach(vehicleId = 1),
                settings = settings(sustainedApproachDurationSeconds = 7),
                observedAtMs = 0L,
            )
        val second =
            vehicleUseCase.determineVehicleApproach(
                state = first.state,
                vehicleApproach = leftVehicleApproach(vehicleId = 1),
                settings = settings(sustainedApproachDurationSeconds = 7),
                observedAtMs = 7_000L,
            )

        val third =
            vehicleUseCase.determineVehicleApproach(
                state = second.state,
                vehicleApproach = leftVehicleApproach(vehicleId = 1),
                settings = settings(sustainedApproachDurationSeconds = 7),
                observedAtMs = 14_000L,
            )

        assertEquals(emptyList<SpeechEvent>(), third.events)
    }

    @Test
    fun `初回の車両故障情報は状態だけ更新する`() {
        val decision =
            vehicleUseCase.determineVehicleDamage(
                state = LmuWindowsNarratorState(),
                vehicleDamage = damage(overheating = true),
                settings = settings(),
            )

        assertEquals(emptyList<SpeechEvent>(), decision.events)
        assertEquals(true, decision.state.previousVehicleDamage?.overheating)
    }

    @Test
    fun `オーバーヒートがfalseからtrueに変化するとOverheatingを返す`() {
        val first =
            vehicleUseCase.determineVehicleDamage(
                state = LmuWindowsNarratorState(),
                vehicleDamage = damage(overheating = false),
                settings = settings(),
            )

        val second =
            vehicleUseCase.determineVehicleDamage(
                state = first.state,
                vehicleDamage = damage(overheating = true),
                settings = settings(),
            )

        assertEquals(listOf(LmuWindowsOverheating()), second.events)
    }

    @Test
    fun `オーバーヒート・部品脱落・タイヤ脱落が継続しても再度読み上げない`() {
        val overheating = damage(overheating = true)
        val partDetached = damage(partDetached = true)
        val tyreDetached = tyreDetached(WheelIndex.FRONT_LEFT)
        listOf(
            "オーバーヒート" to
                vehicleUseCase.determineVehicleDamage(
                    state = LmuWindowsNarratorState(previousVehicleDamage = overheating),
                    vehicleDamage = overheating,
                    settings = settings(),
                ),
            "部品脱落" to
                vehicleUseCase.determineVehicleDamage(
                    state = LmuWindowsNarratorState(previousVehicleDamage = partDetached),
                    vehicleDamage = partDetached,
                    settings = settings(),
                ),
            "タイヤ脱落" to
                vehicleUseCase.determineTyreDetached(
                    state = LmuWindowsNarratorState(previousTyreDetached = tyreDetached),
                    tyreDetached = tyreDetached,
                    settings = settings(),
                ),
        ).forEach { (name, decision) ->
            assertEquals(emptyList<SpeechEvent>(), decision.events, name)
        }
    }

    @Test
    fun `オーバーヒートしていない状態が継続しても読み上げない`() {
        val first =
            vehicleUseCase.determineVehicleDamage(
                state = LmuWindowsNarratorState(),
                vehicleDamage = damage(overheating = false),
                settings = settings(),
            )

        val second =
            vehicleUseCase.determineVehicleDamage(
                state = first.state,
                vehicleDamage = damage(overheating = false),
                settings = settings(),
            )

        assertEquals(emptyList<SpeechEvent>(), second.events)
    }

    @Test
    fun `オーバーヒート項目が無効なら読み上げない`() {
        val decision =
            vehicleUseCase.determineVehicleDamage(
                state = LmuWindowsNarratorState(previousVehicleDamage = damage(overheating = false)),
                vehicleDamage = damage(overheating = true),
                settings =
                    settings(
                        enabledStates =
                            allEnabledStates + mapOf(LmuWindowsReadoutItemKey.VehicleDamage.Overheat to false),
                    ),
            )

        assertEquals(emptyList<SpeechEvent>(), decision.events)
    }

    @Test
    fun `車両故障項目が無効なら読み上げない`() {
        val decision =
            vehicleUseCase.determineVehicleDamage(
                state = LmuWindowsNarratorState(previousVehicleDamage = damage(overheating = false)),
                vehicleDamage = damage(overheating = true),
                settings =
                    settings(
                        enabledStates = allEnabledStates + mapOf(LmuWindowsReadoutItemKey.VehicleDamage.Root to false),
                    ),
            )

        assertEquals(emptyList<SpeechEvent>(), decision.events)
    }

    @Test
    fun `部品脱落がfalseからtrueに変化するとPartDetachedを返す`() {
        val first =
            vehicleUseCase.determineVehicleDamage(
                state = LmuWindowsNarratorState(),
                vehicleDamage = damage(partDetached = false),
                settings = settings(),
            )

        val second =
            vehicleUseCase.determineVehicleDamage(
                state = first.state,
                vehicleDamage = damage(partDetached = true),
                settings = settings(),
            )

        assertEquals(listOf(LmuWindowsPartDetached()), second.events)
    }

    @Test
    fun `部品脱落項目が無効なら読み上げない`() {
        val decision =
            vehicleUseCase.determineVehicleDamage(
                state = LmuWindowsNarratorState(previousVehicleDamage = damage(partDetached = false)),
                vehicleDamage = damage(partDetached = true),
                settings =
                    settings(
                        enabledStates =
                            allEnabledStates + mapOf(LmuWindowsReadoutItemKey.VehicleDamage.PartDetached to false),
                    ),
            )

        assertEquals(emptyList<SpeechEvent>(), decision.events)
    }

    @Test
    fun `オーバーヒートと部品脱落が同時にtrueへ変化すると両方読み上げる`() {
        val first =
            vehicleUseCase.determineVehicleDamage(
                state = LmuWindowsNarratorState(),
                vehicleDamage = damage(overheating = false, partDetached = false),
                settings = settings(),
            )

        val second =
            vehicleUseCase.determineVehicleDamage(
                state = first.state,
                vehicleDamage = damage(overheating = true, partDetached = true),
                settings = settings(),
            )

        assertEquals(listOf(LmuWindowsOverheating(), LmuWindowsPartDetached()), second.events)
    }

    @Test
    fun `初回のデータでは読み上げず previousTyreDetached を保存する`() {
        val decision =
            vehicleUseCase.determineTyreDetached(
                state = LmuWindowsNarratorState(),
                tyreDetached = tyreDetached(WheelIndex.FRONT_LEFT),
                settings = settings(),
            )

        assertEquals(emptyList<SpeechEvent>(), decision.events)
        assertEquals(tyreDetached(WheelIndex.FRONT_LEFT), decision.state.previousTyreDetached)
    }

    @Test
    fun `タイヤ脱落がfalseからtrueに変化するとTyreDetachedを返す`() {
        val first =
            vehicleUseCase.determineTyreDetached(
                state = LmuWindowsNarratorState(),
                tyreDetached = tyreDetached(),
                settings = settings(),
            )

        val second =
            vehicleUseCase.determineTyreDetached(
                state = first.state,
                tyreDetached = tyreDetached(WheelIndex.FRONT_LEFT),
                settings = settings(),
            )

        assertEquals(listOf(LmuWindowsTyreDetached()), second.events)
    }

    @Test
    fun `タイヤ脱落項目が無効なら読み上げない`() {
        val decision =
            vehicleUseCase.determineTyreDetached(
                state = LmuWindowsNarratorState(previousTyreDetached = tyreDetached()),
                tyreDetached = tyreDetached(WheelIndex.FRONT_LEFT),
                settings =
                    settings(
                        enabledStates =
                            allEnabledStates + mapOf(LmuWindowsReadoutItemKey.VehicleDamage.TyreDetached to false),
                    ),
            )

        assertEquals(emptyList<SpeechEvent>(), decision.events)
    }

    @Test
    fun `VehicleDamage項目全体が無効なら読み上げない`() {
        val decision =
            vehicleUseCase.determineTyreDetached(
                state = LmuWindowsNarratorState(previousTyreDetached = tyreDetached()),
                tyreDetached = tyreDetached(WheelIndex.FRONT_LEFT),
                settings =
                    settings(
                        enabledStates = allEnabledStates + mapOf(LmuWindowsReadoutItemKey.VehicleDamage.Root to false),
                    ),
            )

        assertEquals(emptyList<SpeechEvent>(), decision.events)
    }

    @Test
    fun `別のタイヤが新たに脱落しても再度読み上げる`() {
        val first =
            vehicleUseCase.determineTyreDetached(
                state = LmuWindowsNarratorState(),
                tyreDetached = tyreDetached(WheelIndex.FRONT_LEFT),
                settings = settings(),
            )

        val second =
            vehicleUseCase.determineTyreDetached(
                state = first.state,
                tyreDetached = tyreDetached(WheelIndex.FRONT_LEFT, WheelIndex.REAR_RIGHT),
                settings = settings(),
            )

        assertEquals(listOf(LmuWindowsTyreDetached()), second.events)
    }
}

private fun rightVehicleApproach(vehicleId: Int) =
    LmuWindowsVehicleApproachData(
        sideBySideLeftVehicleIds = emptySet(),
        sideBySideRightVehicleIds = setOf(vehicleId),
        lateralDistanceLeftMeters = LateralDistanceMeters(Double.MAX_VALUE),
        lateralDistanceRightMeters = LateralDistanceMeters(3.0),
    )

private fun leftAndRightVehicleApproach() =
    LmuWindowsVehicleApproachData(
        sideBySideLeftVehicleIds = setOf(1),
        sideBySideRightVehicleIds = setOf(2),
        lateralDistanceLeftMeters = LateralDistanceMeters(3.0),
        lateralDistanceRightMeters = LateralDistanceMeters(3.0),
    )

private fun tyreDetached(vararg detachedWheels: WheelIndex) =
    LmuWindowsTyreDetachedData(
        wheels = WheelIndex.entries.associateWith { it in detachedWheels },
    )
