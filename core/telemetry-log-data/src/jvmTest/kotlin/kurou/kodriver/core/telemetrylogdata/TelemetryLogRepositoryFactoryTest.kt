package kurou.kodriver.core.telemetrylogdata

import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import androidx.sqlite.execSQL
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kurou.kodriver.domain.model.Gt7Ps5ReadoutItemKey
import kurou.kodriver.domain.model.LmuWindowsReadoutItemKey
import kurou.kodriver.domain.model.Simulator
import kurou.kodriver.domain.telemetrylog.model.NarrationOutcome
import kurou.kodriver.domain.telemetrylog.model.NarrationSource
import kurou.kodriver.domain.telemetrylog.model.NewTelemetryLog
import kurou.kodriver.domain.telemetrylog.model.TelemetryLogSummary
import java.nio.file.Files
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class TelemetryLogRepositoryFactoryTest {
    @BeforeTest
    fun `ReadoutItemKeyを登録する`() {
        registerReadoutItemKeys()
    }

    @Test
    fun `observeLatestNarratedTelemetryLogは読み上げされなかったログを除外して最新を返す`() =
        runTest {
            val directory = Files.createTempDirectory("kodriver_telemetry_log_test").toFile()
            val repository = createTelemetryLogRepository(directory.absolutePath)

            repository.saveTelemetryLog(
                NewTelemetryLog(
                    createdAt = 100L,
                    simulator = Simulator.Gt7Ps5,
                    readoutItemKey = Gt7Ps5ReadoutItemKey.MyBestLap.Root,
                    narratedText = "自己ベストラップ更新",
                    narrationOutcome = NarrationOutcome.INTERRUPTED,
                    narrationSource = NarrationSource.AUTO,
                    telemetryJson = "{}",
                ),
            )
            repository.saveTelemetryLog(
                NewTelemetryLog(
                    createdAt = 200L,
                    simulator = Simulator.Gt7Ps5,
                    readoutItemKey = Gt7Ps5ReadoutItemKey.RemainingFuelLaps.Root,
                    narratedText = "燃料は残り約1周",
                    narrationOutcome = NarrationOutcome.SKIPPED,
                    narrationSource = NarrationSource.AUTO,
                    telemetryJson = "{}",
                ),
            )

            val latest = repository.observeLatestNarratedTelemetryLog().first()

            assertEquals("自己ベストラップ更新", latest?.narratedText)
            assertEquals(NarrationOutcome.INTERRUPTED, latest?.narrationOutcome)
        }

    @Test
    fun `Roomに保存したテレメトリログを観測できる`() =
        runTest {
            val directory = Files.createTempDirectory("kodriver_telemetry_log_test").toFile()
            val repository = createTelemetryLogRepository(directory.absolutePath)

            repository.saveTelemetryLog(
                NewTelemetryLog(
                    createdAt = 123L,
                    simulator = Simulator.Gt7Ps5,
                    readoutItemKey = Gt7Ps5ReadoutItemKey.MyBestLap.Root,
                    narratedText = "自己ベストラップ更新",
                    narrationOutcome = NarrationOutcome.QUEUED,
                    narrationSource = NarrationSource.AUTO,
                    telemetryJson = """{"current":{}}""",
                ),
            )

            assertEquals(
                listOf(
                    TelemetryLogSummary(
                        id = 1L,
                        createdAt = 123L,
                        simulator = Simulator.Gt7Ps5,
                        readoutItemKey = Gt7Ps5ReadoutItemKey.MyBestLap.Root,
                        narratedText = "自己ベストラップ更新",
                        narrationOutcome = NarrationOutcome.QUEUED,
                        narrationSource = NarrationSource.AUTO,
                    ),
                ),
                repository.observeTelemetryLogs(Simulator.Gt7Ps5).first(),
            )
            assertTrue(directory.resolve("telemetry_logs.db").exists())
        }

    @Test
    fun `一覧は指定シミュレーターのログを作成時刻とidの降順で返し追加と削除を反映する`() =
        runTest {
            val directory = Files.createTempDirectory("kodriver_telemetry_log_test").toFile()
            val repository = createTelemetryLogRepository(directory.absolutePath)
            val log =
                NewTelemetryLog(
                    createdAt = 100L,
                    simulator = Simulator.Gt7Ps5,
                    readoutItemKey = Gt7Ps5ReadoutItemKey.MyBestLap.Root,
                    narratedText = "自己ベストラップ更新",
                    narrationOutcome = NarrationOutcome.QUEUED,
                    narrationSource = NarrationSource.AUTO,
                    telemetryJson = "{}",
                )
            listOf(
                log.copy(createdAt = 200L),
                log,
                log.copy(createdAt = 200L),
                log.copy(simulator = Simulator.LmuWindows, readoutItemKey = LmuWindowsReadoutItemKey.Flag.Root),
            ).forEach { repository.saveTelemetryLog(it) }

            assertEquals(listOf(3L, 1L, 2L), repository.observeTelemetryLogs(Simulator.Gt7Ps5).first().map { it.id })

            repository.deleteTelemetryLog(3L)

            assertEquals(listOf(1L, 2L), repository.observeTelemetryLogs(Simulator.Gt7Ps5).first().map { it.id })
        }

    @Test
    fun `バージョン1のDBファイルを最新へ移行すると旧キーのログを新キーで読み取れる`() =
        runTest {
            val directory = Files.createTempDirectory("kodriver_telemetry_log_migration_test").toFile()
            val dbFile = directory.resolve("telemetry_logs.db")
            val connection = BundledSQLiteDriver().open(dbFile.absolutePath)
            try {
                connection.execSQL(
                    "CREATE TABLE telemetry_logs (" +
                        "id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                        "createdAt INTEGER NOT NULL, " +
                        "simulatorId TEXT NOT NULL, " +
                        "readoutItemKey TEXT NOT NULL, " +
                        "telemetryJson TEXT NOT NULL)",
                )
                connection.execSQL(
                    "INSERT INTO telemetry_logs (createdAt, simulatorId, readoutItemKey, telemetryJson) " +
                        "VALUES (2000, 'lmu_windows', 'lmu_windows_flag', '{}')",
                )
                connection.execSQL("PRAGMA user_version = 1")
            } finally {
                connection.close()
            }

            val repository = createTelemetryLogRepository(directory.absolutePath)

            assertEquals(
                listOf(
                    TelemetryLogSummary(
                        id = 1L,
                        createdAt = 2000L,
                        simulator = Simulator.LmuWindows,
                        readoutItemKey = LmuWindowsReadoutItemKey.Flag.Root,
                        narratedText = "",
                        narrationOutcome = NarrationOutcome.SPOKEN,
                        narrationSource = NarrationSource.AUTO,
                    ),
                ),
                repository.observeTelemetryLogs(Simulator.LmuWindows).first(),
            )
        }
}
