package kurou.kodriver.core.telemetrylogdata

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.test.runTest
import kurou.kodriver.domain.model.AceWindowsReadoutItemKey
import kurou.kodriver.domain.model.Gt7Ps5ReadoutItemKey
import kurou.kodriver.domain.model.LmuWindowsReadoutItemKey
import kurou.kodriver.domain.model.ReadoutItemKey
import kurou.kodriver.domain.model.Simulator
import kurou.kodriver.domain.telemetrylog.model.NarrationOutcome
import kurou.kodriver.domain.telemetrylog.model.NarrationSource
import kurou.kodriver.domain.telemetrylog.model.NewTelemetryLog
import kurou.kodriver.domain.telemetrylog.model.TelemetryLog
import kurou.kodriver.domain.telemetrylog.model.TelemetryLogDetail
import kurou.kodriver.domain.telemetrylog.model.TelemetryLogSummary
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class TelemetryLogRepositoryImplTest {
    @BeforeTest
    fun `ReadoutItemKeyを登録する`() {
        registerReadoutItemKeys()
    }

    @Test
    fun `saveTelemetryLogはEntityへ変換して保存する`() =
        runTest {
            data class Case(
                val simulator: Simulator,
                val key: ReadoutItemKey,
                val text: String,
                val source: NarrationSource,
                val json: String,
            )
            listOf(
                Case(
                    Simulator.Gt7Ps5,
                    Gt7Ps5ReadoutItemKey.RemainingFuelLaps.Root,
                    "燃料は残り約1周",
                    NarrationSource.AUTO,
                    """{"lapCount":1}""",
                ),
                Case(
                    Simulator.AceWindows,
                    AceWindowsReadoutItemKey.RemainingFuel.Root,
                    "燃料残量警告",
                    NarrationSource.MANUAL,
                    """{"remainingFuelLiters":8.2}""",
                ),
            ).forEach { case ->
                val dao = FakeTelemetryLogDao()
                val repository = TelemetryLogRepositoryImpl(dao)

                repository.saveTelemetryLog(
                    NewTelemetryLog(
                        createdAt = 1000L,
                        simulator = case.simulator,
                        readoutItemKey = case.key,
                        narratedText = case.text,
                        narrationOutcome = NarrationOutcome.QUEUED,
                        narrationSource = case.source,
                        telemetryJson = case.json,
                    ),
                )

                assertEquals(
                    listOf(
                        TelemetryLogEntity(
                            createdAt = 1000L,
                            simulatorId = case.simulator.id,
                            readoutItemKey = case.key.value,
                            narratedText = case.text,
                            narrationOutcome = NarrationOutcome.QUEUED.id,
                            narrationSource = case.source.id,
                            telemetryJson = case.json,
                        ),
                    ),
                    dao.logs.first(),
                    "simulator=${case.simulator}",
                )
            }
        }

    @Test
    fun `deleteTelemetryLogsBySimulatorは指定シミュレーターのログのみ全て削除する`() =
        runTest {
            val otherLog = telemetryLogEntity(id = 2L, createdAt = 2000L)
            val dao =
                FakeTelemetryLogDao(
                    initialLogs =
                        listOf(
                            telemetryLogEntity(id = 1L, createdAt = 1000L, simulator = Simulator.AceWindows),
                            otherLog,
                            telemetryLogEntity(id = 3L, createdAt = 3000L, simulator = Simulator.AceWindows),
                        ),
                )
            val repository = TelemetryLogRepositoryImpl(dao)

            repository.deleteTelemetryLogsBySimulator(Simulator.AceWindows)

            assertEquals(listOf(otherLog), dao.logs.first())

            repository.deleteTelemetryLogsBySimulator(Simulator.AceWindows)

            assertEquals(listOf(otherLog), dao.logs.first())
        }

    @Test
    fun `deleteTelemetryLogは指定idのログのみ削除する`() =
        runTest {
            val dao =
                FakeTelemetryLogDao(
                    initialLogs =
                        listOf(
                            telemetryLogEntity(id = 1L, createdAt = 1000L),
                            telemetryLogEntity(id = 2L, createdAt = 2000L),
                        ),
                )
            val repository = TelemetryLogRepositoryImpl(dao)

            repository.deleteTelemetryLog(1L)

            assertEquals(listOf(telemetryLogEntity(id = 2L, createdAt = 2000L)), dao.logs.first())
        }

    @Test
    fun `observeTelemetryLogsはDomainへ変換して観測する`() =
        runTest {
            data class Case(
                val simulator: Simulator,
                val key: ReadoutItemKey,
                val text: String,
                val json: String,
            )
            listOf(
                Case(
                    Simulator.LmuWindows,
                    LmuWindowsReadoutItemKey.Flag.Root,
                    "イエローフラッグ",
                    """{"currentLap":2}""",
                ),
                Case(
                    Simulator.AceWindows,
                    AceWindowsReadoutItemKey.RemainingFuel.Root,
                    "燃料残量警告",
                    """{"remainingFuelLiters":8.2}""",
                ),
            ).forEach { case ->
                val dao =
                    FakeTelemetryLogDao(
                        initialLogs =
                            listOf(
                                TelemetryLogEntity(
                                    id = 1L,
                                    createdAt = 2000L,
                                    simulatorId = case.simulator.id,
                                    readoutItemKey = case.key.value,
                                    narratedText = case.text,
                                    narrationOutcome = NarrationOutcome.QUEUED.id,
                                    narrationSource = NarrationSource.AUTO.id,
                                    telemetryJson = case.json,
                                ),
                            ),
                    )
                val repository = TelemetryLogRepositoryImpl(dao)

                assertEquals(
                    listOf(
                        TelemetryLogSummary(
                            id = 1L,
                            createdAt = 2000L,
                            simulator = case.simulator,
                            readoutItemKey = case.key,
                            narratedText = case.text,
                            narrationOutcome = NarrationOutcome.QUEUED,
                            narrationSource = NarrationSource.AUTO,
                        ),
                    ),
                    repository.observeTelemetryLogs(case.simulator).first(),
                    "simulator=${case.simulator}",
                )
            }
        }

    @Test
    fun `observeTelemetryLogsは復元できない行を一覧に含めない`() =
        runTest {
            val valid = telemetryLogEntity(id = 1L, createdAt = 1000L)
            val dao =
                FakeTelemetryLogDao(
                    initialLogs =
                        listOf(
                            valid,
                            valid.copy(id = 2L, readoutItemKey = "unknown"),
                            valid.copy(id = 3L, narrationOutcome = "unknown"),
                            valid.copy(id = 4L, narrationSource = "unknown"),
                        ),
                )
            val repository = TelemetryLogRepositoryImpl(dao)

            assertEquals(
                listOf(1L),
                repository.observeTelemetryLogs(valid.toDomainLog().simulator).first().map { it.id },
            )
        }

    @Test
    fun `observeLatestNarratedTelemetryLogは最新のログをDomainへ変換して観測する`() =
        runTest {
            val latest = telemetryLogEntity(id = 2L, createdAt = 2000L)
            val dao =
                FakeTelemetryLogDao(
                    initialLogs = listOf(telemetryLogEntity(id = 1L, createdAt = 1000L), latest),
                )
            val repository = TelemetryLogRepositoryImpl(dao)

            assertEquals(latest.toDomainLog(), repository.observeLatestNarratedTelemetryLog().first())
        }

    @Test
    fun `observeLatestNarratedTelemetryLogは読み上げされなかったログを除外する`() =
        runTest {
            val narrated = telemetryLogEntity(id = 1L, createdAt = 1000L)
            val skipped =
                telemetryLogEntity(id = 2L, createdAt = 2000L)
                    .copy(narrationOutcome = NarrationOutcome.SKIPPED.id)
            val dao = FakeTelemetryLogDao(initialLogs = listOf(narrated, skipped))
            val repository = TelemetryLogRepositoryImpl(dao)

            assertEquals(narrated.toDomainLog(), repository.observeLatestNarratedTelemetryLog().first())
        }

    @Test
    fun `observeLatestNarratedTelemetryLogは読み上げされたログがなければnullを返す`() =
        runTest {
            val skipped =
                telemetryLogEntity(id = 1L, createdAt = 1000L)
                    .copy(narrationOutcome = NarrationOutcome.SKIPPED.id)
            val dao = FakeTelemetryLogDao(initialLogs = listOf(skipped))
            val repository = TelemetryLogRepositoryImpl(dao)

            assertNull(repository.observeLatestNarratedTelemetryLog().first())
        }

    @Test
    fun `observeLatestNarratedTelemetryLogはログが存在しない場合nullを返す`() =
        runTest {
            val dao = FakeTelemetryLogDao()
            val repository = TelemetryLogRepositoryImpl(dao)

            assertNull(repository.observeLatestNarratedTelemetryLog().first())
        }

    @Test
    fun `observeTelemetryLogDetailは指定idのログと同一シミュレーターの一つ前のログをDomainへ変換して観測する`() =
        runTest {
            // (ケース名, 保存済みのログ, 期待するcurrent, 期待するprevious)
            val currentNormal = telemetryLogEntity(id = 3L, createdAt = 2000L)
            val previousNormal = telemetryLogEntity(id = 2L, createdAt = 1000L)
            val currentSameTime = telemetryLogEntity(id = 3L, createdAt = 2000L)
            val previousSameTime = telemetryLogEntity(id = 2L, createdAt = 2000L)
            val currentAce = telemetryLogEntity(id = 3L, createdAt = 2000L, simulator = Simulator.AceWindows)
            val previousAce = telemetryLogEntity(id = 2L, createdAt = 1000L, simulator = Simulator.AceWindows)
            val currentWithOther = telemetryLogEntity(id = 3L, createdAt = 3000L)
            val previousWithOther = telemetryLogEntity(id = 1L, createdAt = 1000L)
            val other = telemetryLogEntity(id = 2L, createdAt = 2000L, simulator = Simulator.AceWindows)
            val cases =
                listOf(
                    Triple(
                        "指定idのログとその一つ前のログ",
                        listOf(previousNormal, currentNormal, telemetryLogEntity(id = 4L, createdAt = 3000L)),
                        currentNormal to previousNormal,
                    ),
                    Triple(
                        "同じcreatedAtの場合はidが小さい直近ログ",
                        listOf(previousSameTime, currentSameTime, telemetryLogEntity(id = 4L, createdAt = 2000L)),
                        currentSameTime to previousSameTime,
                    ),
                    Triple("ace_windowsのログ", listOf(previousAce, currentAce), currentAce to previousAce),
                    Triple(
                        "他シミュレーターの直前ログは除外する",
                        listOf(previousWithOther, other, currentWithOther),
                        currentWithOther to previousWithOther,
                    ),
                )

            cases.forEach { (name, logs, currentAndPrevious) ->
                val (current, previous) = currentAndPrevious
                val repository = TelemetryLogRepositoryImpl(FakeTelemetryLogDao(initialLogs = logs))

                assertEquals(
                    TelemetryLogDetail(current = current.toDomainLog(), previous = previous.toDomainLog()),
                    repository.observeTelemetryLogDetail(current.id).first(),
                    name,
                )
            }
        }

    @Test
    fun `observeTelemetryLogDetailは指定idのログが最も古いか他シミュレーターにのみ古いログがある場合previousにnullを返す`() =
        runTest {
            val oldest = telemetryLogEntity(id = 1L, createdAt = 1000L)
            val currentAfterOther = telemetryLogEntity(id = 2L, createdAt = 2000L)
            val cases =
                listOf(
                    Triple(
                        "指定idのログが最も古い",
                        listOf(oldest, telemetryLogEntity(id = 2L, createdAt = 2000L)),
                        oldest,
                    ),
                    Triple(
                        "他シミュレーターにのみ古いログがある",
                        listOf(
                            telemetryLogEntity(id = 1L, createdAt = 1000L, simulator = Simulator.AceWindows),
                            currentAfterOther,
                        ),
                        currentAfterOther,
                    ),
                )

            cases.forEach { (name, logs, current) ->
                val repository = TelemetryLogRepositoryImpl(FakeTelemetryLogDao(initialLogs = logs))

                assertEquals(
                    TelemetryLogDetail(current = current.toDomainLog(), previous = null),
                    repository.observeTelemetryLogDetail(current.id).first(),
                    name,
                )
            }
        }

    @Test
    fun `observeTelemetryLogDetailは指定idのログがない場合nullを返す`() =
        runTest {
            val dao =
                FakeTelemetryLogDao(
                    initialLogs = listOf(telemetryLogEntity(id = 1L, createdAt = 1000L)),
                )
            val repository = TelemetryLogRepositoryImpl(dao)

            assertNull(repository.observeTelemetryLogDetail(999L).first())
        }
}

private class FakeTelemetryLogDao(
    initialLogs: List<TelemetryLogEntity> = emptyList(),
) : TelemetryLogDao {
    val logs = MutableStateFlow(initialLogs)

    override fun observeTelemetryLogs(simulatorId: String): Flow<List<TelemetryLogSummaryRow>> =
        logs.map { logs ->
            logs.filter { it.simulatorId == simulatorId }.map {
                TelemetryLogSummaryRow(
                    id = it.id,
                    createdAt = it.createdAt,
                    simulatorId = it.simulatorId,
                    readoutItemKey = it.readoutItemKey,
                    narratedText = it.narratedText,
                    narrationOutcome = it.narrationOutcome,
                    narrationSource = it.narrationSource,
                )
            }
        }

    override fun observeTelemetryLog(id: Long): Flow<TelemetryLogEntity?> =
        logs.map { logs ->
            logs.firstOrNull {
                it.id ==
                    id
            }
        }

    override fun observeLatestNarratedTelemetryLog(excludedNarrationOutcome: String): Flow<TelemetryLogEntity?> =
        logs.map { logs ->
            logs
                .filterNot { it.narrationOutcome == excludedNarrationOutcome }
                .maxWithOrNull(compareBy<TelemetryLogEntity> { it.createdAt }.thenBy { it.id })
        }

    override fun observePreviousTelemetryLog(
        simulatorId: String,
        createdAt: Long,
        id: Long,
    ): Flow<TelemetryLogEntity?> =
        logs.map { logs ->
            val candidates =
                logs.filter {
                    it.simulatorId == simulatorId &&
                        (it.createdAt < createdAt || (it.createdAt == createdAt && it.id < id))
                }
            candidates.maxWithOrNull(compareBy<TelemetryLogEntity> { it.createdAt }.thenBy { it.id })
        }

    override suspend fun insert(log: TelemetryLogEntity) {
        logs.update { it + log }
    }

    override suspend fun deleteBySimulator(simulatorId: String) {
        logs.update { logs -> logs.filterNot { it.simulatorId == simulatorId } }
    }

    override suspend fun delete(id: Long) {
        logs.update { logs -> logs.filterNot { log -> log.id == id } }
    }
}

private fun telemetryLogEntity(
    id: Long,
    createdAt: Long,
    simulator: Simulator = Simulator.LmuWindows,
) = TelemetryLogEntity(
    id = id,
    createdAt = createdAt,
    simulatorId = simulator.id,
    readoutItemKey =
        if (simulator == Simulator.AceWindows) {
            AceWindowsReadoutItemKey.Flag.Root.value
        } else {
            LmuWindowsReadoutItemKey.Flag.Root.value
        },
    narratedText = "イエローフラッグ",
    narrationOutcome = NarrationOutcome.QUEUED.id,
    narrationSource = NarrationSource.AUTO.id,
    telemetryJson = """{"id":$id}""",
)

private fun TelemetryLogEntity.toDomainLog() =
    TelemetryLog(
        id = id,
        createdAt = createdAt,
        simulator = Simulator.fromId(simulatorId) ?: error("Unknown simulatorId: $simulatorId"),
        readoutItemKey = ReadoutItemKey.fromValue(readoutItemKey) ?: error("Unknown readoutItemKey: $readoutItemKey"),
        narratedText = narratedText,
        narrationOutcome = NarrationOutcome.QUEUED,
        narrationSource = NarrationSource.AUTO,
        telemetryJson = telemetryJson,
    )
