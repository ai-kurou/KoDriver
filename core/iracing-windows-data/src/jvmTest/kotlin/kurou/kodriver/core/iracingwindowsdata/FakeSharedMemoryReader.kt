package kurou.kodriver.core.iracingwindowsdata

import kurou.kodriver.core.iracingwindowsdata.parser.IracingWindowsVariableType
import kurou.kodriver.core.iracingwindowsdata.parser.TestVariable
import kurou.kodriver.core.iracingwindowsdata.parser.bufferStart
import kurou.kodriver.core.iracingwindowsdata.parser.iracingMemory
import kurou.kodriver.core.windowssharedmemory.datasource.SharedMemoryReader
import java.nio.ByteBuffer

internal class FakeSharedMemoryReader(
    private val openResult: Boolean = true,
    private val buffer: ByteBuffer? = iracingTelemetryMemory(),
) : SharedMemoryReader {
    private var opened = false
    var closeCount = 0

    override fun open(): Boolean {
        opened = openResult
        return openResult
    }

    override fun readBuffer(): ByteBuffer? = if (opened) buffer else null

    override fun isOpen(): Boolean = opened

    override fun close() {
        closeCount++
        opened = false
    }
}

/** Mapper が読む変数をすべて持つ共有メモリ。最新バッファ（`tickCount` が最大の4番目）に値を入れる。 */
internal fun iracingTelemetryMemory(
    status: Int = 1,
    tickCounts: List<Int> = listOf(1, 2, 3, 4),
): ByteBuffer {
    val variables =
        listOf(
            TestVariable("SessionState", IracingWindowsVariableType.INT, offset = 0),
            TestVariable("IsOnTrack", IracingWindowsVariableType.BOOL, offset = 4),
            TestVariable("IsInGarage", IracingWindowsVariableType.BOOL, offset = 5),
            TestVariable("OnPitRoad", IracingWindowsVariableType.BOOL, offset = 6),
            TestVariable("SessionFlags", IracingWindowsVariableType.BIT_FIELD, offset = 8),
            TestVariable("Speed", IracingWindowsVariableType.FLOAT, offset = 12),
            TestVariable("RPM", IracingWindowsVariableType.FLOAT, offset = 16),
            TestVariable("Gear", IracingWindowsVariableType.INT, offset = 20),
            TestVariable("Lap", IracingWindowsVariableType.INT, offset = 24),
            TestVariable("LapCompleted", IracingWindowsVariableType.INT, offset = 28),
            TestVariable("LapLastLapTime", IracingWindowsVariableType.FLOAT, offset = 32),
            TestVariable("LapBestLapTime", IracingWindowsVariableType.FLOAT, offset = 36),
            TestVariable("FuelLevel", IracingWindowsVariableType.FLOAT, offset = 40),
            TestVariable("FuelLevelPct", IracingWindowsVariableType.FLOAT, offset = 44),
            TestVariable("CarLeftRight", IracingWindowsVariableType.INT, offset = 48),
            TestVariable("EngineWarnings", IracingWindowsVariableType.BIT_FIELD, offset = 52),
            TestVariable("PlayerCarMyIncidentCount", IracingWindowsVariableType.INT, offset = 56),
            TestVariable("PlayerCarDriverIncidentCount", IracingWindowsVariableType.INT, offset = 60),
            TestVariable("PlayerCarTeamIncidentCount", IracingWindowsVariableType.INT, offset = 64),
            TestVariable("SteeringWheelPctTorque", IracingWindowsVariableType.FLOAT, offset = 68),
        )
    val memory = iracingMemory(variables, tickCounts = tickCounts, status = status)
    val latest = memory.bufferStart(tickCounts.indices.maxBy { tickCounts[it] })
    memory.putInt(latest, 4)
    memory.put(latest + 4, 1)
    memory.put(latest + 5, 0)
    memory.put(latest + 6, 1)
    memory.putInt(latest + 8, 0x0001_0004)
    memory.putFloat(latest + 12, 55.5f)
    memory.putFloat(latest + 16, 7_250f)
    memory.putInt(latest + 20, 4)
    memory.putInt(latest + 24, 3)
    memory.putInt(latest + 28, 2)
    memory.putFloat(latest + 32, 91.25f)
    memory.putFloat(latest + 36, 90.5f)
    memory.putFloat(latest + 40, 42.5f)
    memory.putFloat(latest + 44, 0.55f)
    memory.putInt(latest + 52, 0x0011)
    memory.putInt(latest + 48, 4)
    memory.putInt(latest + 56, 5)
    memory.putInt(latest + 60, 6)
    memory.putInt(latest + 64, 7)
    memory.putFloat(latest + 68, 0.75f)
    return memory
}
