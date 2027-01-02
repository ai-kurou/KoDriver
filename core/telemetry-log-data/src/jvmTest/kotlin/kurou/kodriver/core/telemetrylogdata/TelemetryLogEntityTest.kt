package kurou.kodriver.core.telemetrylogdata

import kurou.kodriver.domain.model.Gt7Ps5ReadoutItemKey
import kurou.kodriver.domain.model.Simulator
import kurou.kodriver.domain.telemetrylog.model.NarrationOutcome
import kurou.kodriver.domain.telemetrylog.model.NarrationSource
import kurou.kodriver.domain.telemetrylog.model.TelemetryLog
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class TelemetryLogEntityTest {
    @BeforeTest
    fun `ReadoutItemKeyを登録する`() {
        registerReadoutItemKeys()
    }

    @Test
    fun `toDomainはEntityをDomainに変換する`() {
        val entity =
            TelemetryLogEntity(
                id = 1L,
                createdAt = 1000L,
                simulatorId = Simulator.Gt7Ps5.id,
                readoutItemKey = Gt7Ps5ReadoutItemKey.RemainingFuelLaps.Root.value,
                narratedText = "燃料は残り約1周",
                narrationOutcome = NarrationOutcome.QUEUED.id,
                narrationSource = NarrationSource.AUTO.id,
                telemetryJson = """{"lapCount":1}""",
            )

        assertEquals(NarrationSource.MANUAL, entity.copy(narrationSource = "manual").toDomain()?.narrationSource)
        assertEquals(
            TelemetryLog(
                id = 1L,
                createdAt = 1000L,
                simulator = Simulator.Gt7Ps5,
                readoutItemKey = Gt7Ps5ReadoutItemKey.RemainingFuelLaps.Root,
                narratedText = "燃料は残り約1周",
                narrationOutcome = NarrationOutcome.QUEUED,
                narrationSource = NarrationSource.AUTO,
                telemetryJson = """{"lapCount":1}""",
            ),
            entity.toDomain(),
        )
    }

    @Test
    fun `toDomainは未知のsimulatorIdにnullを返す`() {
        val entity =
            TelemetryLogEntity(
                id = 1L,
                createdAt = 1000L,
                simulatorId = "unknown",
                readoutItemKey = Gt7Ps5ReadoutItemKey.RemainingFuelLaps.Root.value,
                narratedText = "燃料は残り約1周",
                narrationOutcome = NarrationOutcome.QUEUED.id,
                narrationSource = NarrationSource.AUTO.id,
                telemetryJson = """{"lapCount":1}""",
            )

        assertNull(entity.toDomain())
    }

    @Test
    fun `一覧の行のtoDomainは未知のsimulatorIdにnullを返す`() {
        val row =
            TelemetryLogSummaryRow(
                id = 1L,
                createdAt = 1000L,
                simulatorId = "unknown",
                readoutItemKey = Gt7Ps5ReadoutItemKey.RemainingFuelLaps.Root.value,
                narratedText = "燃料は残り約1周",
                narrationOutcome = NarrationOutcome.QUEUED.id,
                narrationSource = NarrationSource.AUTO.id,
            )

        assertNull(row.toDomain())
    }

    @Test
    fun `toDomainは未知のreadoutItemKeyにnullを返す`() {
        val entity =
            TelemetryLogEntity(
                id = 1L,
                createdAt = 1000L,
                simulatorId = Simulator.Gt7Ps5.id,
                readoutItemKey = "unknown",
                narratedText = "燃料は残り約1周",
                narrationOutcome = NarrationOutcome.QUEUED.id,
                narrationSource = NarrationSource.AUTO.id,
                telemetryJson = """{"lapCount":1}""",
            )

        assertNull(entity.toDomain())
    }

    @Test
    fun `toDomainは未知のnarrationOutcomeにnullを返す`() {
        val entity =
            TelemetryLogEntity(
                id = 1L,
                createdAt = 1000L,
                simulatorId = Simulator.Gt7Ps5.id,
                readoutItemKey = Gt7Ps5ReadoutItemKey.RemainingFuelLaps.Root.value,
                narratedText = "燃料は残り約1周",
                narrationOutcome = "unknown",
                narrationSource = NarrationSource.AUTO.id,
                telemetryJson = """{"lapCount":1}""",
            )

        assertNull(entity.toDomain())
    }

    @Test
    fun `toDomainは未知のnarrationSourceにnullを返す`() {
        val entity =
            TelemetryLogEntity(
                id = 1L,
                createdAt = 1000L,
                simulatorId = Simulator.Gt7Ps5.id,
                readoutItemKey = Gt7Ps5ReadoutItemKey.RemainingFuelLaps.Root.value,
                narratedText = "燃料は残り約1周",
                narrationOutcome = NarrationOutcome.QUEUED.id,
                narrationSource = "unknown",
                telemetryJson = """{"lapCount":1}""",
            )

        assertNull(entity.toDomain())
    }
}
