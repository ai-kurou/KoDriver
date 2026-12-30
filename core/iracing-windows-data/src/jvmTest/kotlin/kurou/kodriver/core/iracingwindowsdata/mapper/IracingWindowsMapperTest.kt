package kurou.kodriver.core.iracingwindowsdata.mapper

import kurou.kodriver.core.iracingwindowsdata.iracingTelemetryMemory
import kurou.kodriver.core.iracingwindowsdata.parser.IracingWindowsLayoutParser
import kurou.kodriver.core.iracingwindowsdata.parser.IracingWindowsVariableType
import kurou.kodriver.core.iracingwindowsdata.parser.TestVariable
import kurou.kodriver.core.iracingwindowsdata.parser.bufferStart
import kurou.kodriver.core.iracingwindowsdata.parser.iracingMemory
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsCarLeftRight
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsSessionState
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsStatusData
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsTelemetryData
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull

class IracingWindowsMapperTest {
    @Test
    fun `状態は接続ビットとtickCountと各変数を読み取る`() {
        val frame = assertNotNull(IracingWindowsLayoutParser().parse(iracingTelemetryMemory(status = 1)))

        assertEquals(
            IracingWindowsStatusData(
                isConnected = true,
                tickCount = 4,
                sessionState = IracingWindowsSessionState.RACING,
                isOnTrack = true,
                isInGarage = false,
                onPitRoad = true,
                sessionFlags = 0x0001_0004,
                carLeftRight = IracingWindowsCarLeftRight.CAR_LEFT_RIGHT,
                engineWarnings = 0x0011,
                myIncidentCount = 5,
                driverIncidentCount = 6,
                teamIncidentCount = 7,
                speedMetersPerSecond = 55.5f,
            ),
            IracingWindowsMapper.mapStatus(frame),
        )
    }

    @Test
    fun `テレメトリは各変数を読み取る`() {
        val frame = assertNotNull(IracingWindowsLayoutParser().parse(iracingTelemetryMemory()))

        assertEquals(
            IracingWindowsTelemetryData(
                speedMetersPerSecond = 55.5f,
                rpm = 7_250f,
                gear = 4,
                lap = 3,
                lapCompleted = 2,
                lastLapTimeSeconds = 91.25f,
                bestLapTimeSeconds = 90.5f,
                fuelLevelLiters = 42.5f,
                fuelLevelPercent = 0.55f,
                steeringWheelPctTorque = 0.75f,
            ),
            IracingWindowsMapper.mapTelemetry(frame),
        )
    }

    @Test
    fun `変数がない場合と型が違う場合は初期値にする`() {
        // 型が違う変数（Speed を INT として持つ）と、接続ビットが立っていない状態を含める。
        val frame =
            assertNotNull(
                IracingWindowsLayoutParser().parse(
                    iracingMemory(
                        listOf(TestVariable("Speed", IracingWindowsVariableType.INT, offset = 0)),
                        tickCounts = listOf(7),
                        status = 0,
                    ),
                ),
            )

        assertEquals(
            IracingWindowsStatusData(
                isConnected = false,
                tickCount = 7,
                sessionState = IracingWindowsSessionState.INVALID,
                isOnTrack = false,
                isInGarage = false,
                onPitRoad = false,
                sessionFlags = 0,
                carLeftRight = IracingWindowsCarLeftRight.OFF,
                engineWarnings = 0,
                myIncidentCount = 0,
                driverIncidentCount = 0,
                teamIncidentCount = 0,
                speedMetersPerSecond = 0f,
            ),
            IracingWindowsMapper.mapStatus(frame),
        )
        assertEquals(
            IracingWindowsTelemetryData(
                speedMetersPerSecond = 0f,
                rpm = 0f,
                gear = 0,
                lap = 0,
                lapCompleted = 0,
                lastLapTimeSeconds = 0f,
                bestLapTimeSeconds = 0f,
                fuelLevelLiters = 0f,
                fuelLevelPercent = 0f,
                steeringWheelPctTorque = 0f,
            ),
            IracingWindowsMapper.mapTelemetry(frame),
        )
    }

    @Test
    fun `未定義のSessionStateはUNKNOWNにする`() {
        val memory =
            iracingMemory(
                listOf(TestVariable("SessionState", IracingWindowsVariableType.INT, offset = 0)),
                tickCounts = listOf(7),
            )
        memory.putInt(memory.bufferStart(0), 99)
        val frame = assertNotNull(IracingWindowsLayoutParser().parse(memory))

        assertEquals(IracingWindowsSessionState.UNKNOWN, IracingWindowsMapper.mapStatus(frame).sessionState)
    }

    @Test
    fun `CarLeftRightは定義済みの値を対応する状態にし未定義の値はUNKNOWNにする`() {
        val expected = IracingWindowsCarLeftRight.entries.filter { it != IracingWindowsCarLeftRight.UNKNOWN }

        assertEquals(expected, (0..6).map(IracingWindowsCarLeftRight::fromRaw))
        assertEquals(IracingWindowsCarLeftRight.UNKNOWN, IracingWindowsCarLeftRight.fromRaw(7))
    }
}
