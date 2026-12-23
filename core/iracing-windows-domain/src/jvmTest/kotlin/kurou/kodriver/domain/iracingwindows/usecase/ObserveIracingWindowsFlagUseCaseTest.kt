package kurou.kodriver.domain.iracingwindows.usecase

import io.mockk.confirmVerified
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.runTest
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsFlagData
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsFlagType
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsSessionState
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsStatusData
import kurou.kodriver.domain.iracingwindows.repository.IracingWindowsStatusRepository
import kotlin.test.Test
import kotlin.test.assertEquals

class ObserveIracingWindowsFlagUseCaseTest {
    private val repository: IracingWindowsStatusRepository = mockk()

    private fun status(sessionFlags: Int) =
        IracingWindowsStatusData(
            isConnected = true,
            tickCount = 1,
            sessionState = IracingWindowsSessionState.RACING,
            isOnTrack = true,
            isInGarage = false,
            onPitRoad = false,
            sessionFlags = sessionFlags,
        )

    @Test
    fun `SessionFlags からフラッグを作り、同じ状態の連続は流さない`() =
        runTest {
            every { repository.statusStream() } returns
                flowOf(status(0x0004), status(0x0004 or 0x0200_0000), status(0x0008 or 0x0020), status(0))

            val result = ObserveIracingWindowsFlagUseCase(repository)().toList()

            assertEquals(
                listOf(
                    setOf(IracingWindowsFlagType.GREEN),
                    setOf(IracingWindowsFlagType.YELLOW, IracingWindowsFlagType.BLUE),
                    emptySet(),
                ),
                result.map { it.activeFlags },
            )
            verify(exactly = 1) { repository.statusStream() }
            confirmVerified(repository)
        }

    @Test
    fun `各フラッグは irsdk_Flags のビット値に対応する`() {
        val expected =
            mapOf(
                0x0001 to IracingWindowsFlagType.CHECKERED,
                0x0002 to IracingWindowsFlagType.WHITE,
                0x0004 to IracingWindowsFlagType.GREEN,
                0x0008 to IracingWindowsFlagType.YELLOW,
                0x0010 to IracingWindowsFlagType.RED,
                0x0020 to IracingWindowsFlagType.BLUE,
                0x0040 to IracingWindowsFlagType.DEBRIS,
                0x0100 to IracingWindowsFlagType.YELLOW_WAVING,
                0x4000 to IracingWindowsFlagType.CAUTION,
                0x8000 to IracingWindowsFlagType.CAUTION_WAVING,
                0x010000 to IracingWindowsFlagType.BLACK,
                0x020000 to IracingWindowsFlagType.DISQUALIFY,
                0x100000 to IracingWindowsFlagType.REPAIR,
            )

        assertEquals(IracingWindowsFlagType.entries.toSet(), expected.values.toSet())
        expected.forEach { (bit, flag) ->
            assertEquals(setOf(flag), IracingWindowsFlagData.fromSessionFlags(bit).activeFlags)
        }
    }

    @Test
    fun `全フラッグのビットを取り出し、未定義のビットは無視する`() {
        val all = IracingWindowsFlagType.entries.fold(0) { acc, f -> acc or f.bit }

        val actual = IracingWindowsFlagData.fromSessionFlags(all or 0x0080).activeFlags

        assertEquals(IracingWindowsFlagType.entries.toSet(), actual)
    }
}
