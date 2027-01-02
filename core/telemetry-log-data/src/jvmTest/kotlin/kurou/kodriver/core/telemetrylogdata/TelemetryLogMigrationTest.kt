package kurou.kodriver.core.telemetrylogdata

import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import androidx.sqlite.execSQL
import kurou.kodriver.domain.model.AcrWindowsReadoutItemKey
import kurou.kodriver.domain.model.ReadoutItemKey
import kurou.kodriver.domain.telemetrylog.model.NarrationOutcome
import java.nio.file.Files
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class TelemetryLogMigrationTest {
    @BeforeTest
    fun `ReadoutItemKeyを登録する`() {
        registerReadoutItemKeys()
    }

    @Test
    fun `バージョン1から2への移行で既存行にnarratedTextが空文字で追加される`() {
        val path = Files.createTempFile("telemetry_log_migration_test", ".db").toString()
        val connection = BundledSQLiteDriver().open(path)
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
                    "VALUES (1000, 'lmu_windows', 'flag', '{}')",
            )

            TELEMETRY_LOG_MIGRATION_1_2.migrate(connection)

            val statement = connection.prepare("SELECT createdAt, telemetryJson, narratedText FROM telemetry_logs")
            try {
                assertTrue(statement.step())
                assertEquals(1000L, statement.getLong(0))
                assertEquals("{}", statement.getText(1))
                assertEquals("", statement.getText(2))
            } finally {
                statement.close()
            }
        } finally {
            connection.close()
        }
    }

    @Test
    fun `バージョン2から3への移行で既存行にwasQueuedがfalseで追加される`() {
        val path = Files.createTempFile("telemetry_log_migration_test", ".db").toString()
        val connection = BundledSQLiteDriver().open(path)
        try {
            connection.execSQL(
                "CREATE TABLE telemetry_logs (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                    "createdAt INTEGER NOT NULL, " +
                    "simulatorId TEXT NOT NULL, " +
                    "readoutItemKey TEXT NOT NULL, " +
                    "narratedText TEXT NOT NULL, " +
                    "telemetryJson TEXT NOT NULL)",
            )
            connection.execSQL(
                "INSERT INTO telemetry_logs (createdAt, simulatorId, readoutItemKey, narratedText, telemetryJson) " +
                    "VALUES (1000, 'lmu_windows', 'flag', 'イエローフラッグ', '{}')",
            )

            TELEMETRY_LOG_MIGRATION_2_3.migrate(connection)

            val statement = connection.prepare("SELECT createdAt, telemetryJson, wasQueued FROM telemetry_logs")
            try {
                assertTrue(statement.step())
                assertEquals(1000L, statement.getLong(0))
                assertEquals("{}", statement.getText(1))
                assertEquals(0L, statement.getLong(2))
            } finally {
                statement.close()
            }
        } finally {
            connection.close()
        }
    }

    @Test
    fun `バージョン3から4への移行でwasQueuedがnarrationOutcomeへ変換される`() {
        val path = Files.createTempFile("telemetry_log_migration_test", ".db").toString()
        val connection = BundledSQLiteDriver().open(path)
        try {
            connection.execSQL(
                "CREATE TABLE telemetry_logs (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                    "createdAt INTEGER NOT NULL, " +
                    "simulatorId TEXT NOT NULL, " +
                    "readoutItemKey TEXT NOT NULL, " +
                    "narratedText TEXT NOT NULL, " +
                    "wasQueued INTEGER NOT NULL, " +
                    "telemetryJson TEXT NOT NULL)",
            )
            connection.execSQL(
                "INSERT INTO telemetry_logs " +
                    "(createdAt, simulatorId, readoutItemKey, narratedText, wasQueued, telemetryJson) " +
                    "VALUES (1000, 'lmu_windows', 'flag', 'イエローフラッグ', 1, '{\"a\":1}')",
            )
            connection.execSQL(
                "INSERT INTO telemetry_logs " +
                    "(createdAt, simulatorId, readoutItemKey, narratedText, wasQueued, telemetryJson) " +
                    "VALUES (2000, 'gt7_ps5', 'my_best_lap', '自己ベストラップ更新', 0, '{\"b\":2}')",
            )

            TELEMETRY_LOG_MIGRATION_3_4.migrate(connection)

            val statement =
                connection.prepare(
                    "SELECT id, createdAt, simulatorId, readoutItemKey, narratedText, narrationOutcome, " +
                        "telemetryJson FROM telemetry_logs ORDER BY id",
                )
            try {
                assertTrue(statement.step())
                assertEquals(1L, statement.getLong(0))
                assertEquals(1000L, statement.getLong(1))
                assertEquals("lmu_windows", statement.getText(2))
                assertEquals("flag", statement.getText(3))
                assertEquals("イエローフラッグ", statement.getText(4))
                assertEquals(NarrationOutcome.QUEUED.id, statement.getText(5))
                assertEquals("{\"a\":1}", statement.getText(6))

                assertTrue(statement.step())
                assertEquals(2L, statement.getLong(0))
                assertEquals(2000L, statement.getLong(1))
                assertEquals(NarrationOutcome.SPOKEN.id, statement.getText(5))
                assertEquals("{\"b\":2}", statement.getText(6))

                assertFalse(statement.step())
            } finally {
                statement.close()
            }
        } finally {
            connection.close()
        }
    }

    @Test
    fun `バージョン4から5への移行で全読み上げキーを変換し変更済みと対象外のキーを保持する`() {
        val path = Files.createTempFile("telemetry_log_migration_test", ".db").toString()
        val connection = BundledSQLiteDriver().open(path)
        try {
            connection.execSQL(
                "CREATE TABLE telemetry_logs (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                    "createdAt INTEGER NOT NULL, " +
                    "simulatorId TEXT NOT NULL, " +
                    "readoutItemKey TEXT NOT NULL, " +
                    "narratedText TEXT NOT NULL, " +
                    "narrationOutcome TEXT NOT NULL, " +
                    "telemetryJson TEXT NOT NULL)",
            )
            val unchangedKeys =
                listOf("unknown_flag", "lmuXwindows_flag", "aceXwindows_flag", "gt7Xps5_flag")
            // ACR のキーは移行より後に追加したため、変換前の旧キーが存在しない。
            val migratedKeys = ReadoutItemKey.entries.filterNot { it is AcrWindowsReadoutItemKey }.map { it.value }
            val originalKeys = migratedKeys.map { it.replaceFirst("auto_", "") } + migratedKeys + unchangedKeys
            originalKeys.forEach { key ->
                connection.execSQL(
                    "INSERT INTO telemetry_logs " +
                        "(createdAt, simulatorId, readoutItemKey, narratedText, narrationOutcome, telemetryJson) " +
                        "VALUES (1000, 'lmu_windows', '$key', '読み上げ', 'queued', '{}')",
                )
            }

            TELEMETRY_LOG_MIGRATION_4_5.migrate(connection)

            val expectedKeys = migratedKeys + migratedKeys + unchangedKeys
            val statement =
                connection.prepare(
                    "SELECT id, createdAt, simulatorId, readoutItemKey, narratedText, narrationOutcome, " +
                        "telemetryJson FROM telemetry_logs ORDER BY id",
                )
            try {
                expectedKeys.forEachIndexed { index, key ->
                    assertTrue(statement.step())
                    assertEquals(index + 1L, statement.getLong(0))
                    assertEquals(1000L, statement.getLong(1))
                    assertEquals("lmu_windows", statement.getText(2))
                    assertEquals(key, statement.getText(3))
                    assertEquals("読み上げ", statement.getText(4))
                    assertEquals(NarrationOutcome.QUEUED.id, statement.getText(5))
                    assertEquals("{}", statement.getText(6))
                }
                assertFalse(statement.step())
            } finally {
                statement.close()
            }
        } finally {
            connection.close()
        }
    }

    @Test
    fun `バージョン5から6への移行で既存行にnarrationSourceがautoで追加される`() {
        val path = Files.createTempFile("telemetry_log_migration_test", ".db").toString()
        val connection = BundledSQLiteDriver().open(path)
        try {
            connection.execSQL(
                "CREATE TABLE telemetry_logs (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                    "createdAt INTEGER NOT NULL, " +
                    "simulatorId TEXT NOT NULL, " +
                    "readoutItemKey TEXT NOT NULL, " +
                    "narratedText TEXT NOT NULL, " +
                    "narrationOutcome TEXT NOT NULL, " +
                    "telemetryJson TEXT NOT NULL)",
            )
            connection.execSQL(
                "INSERT INTO telemetry_logs " +
                    "(createdAt, simulatorId, readoutItemKey, narratedText, narrationOutcome, telemetryJson) " +
                    "VALUES (1000, 'lmu_windows', 'lmu_windows_auto_flag', '読み上げ', 'queued', '{}')",
            )

            TELEMETRY_LOG_MIGRATION_5_6.migrate(connection)

            val statement =
                connection.prepare(
                    "SELECT id, createdAt, simulatorId, readoutItemKey, narratedText, narrationOutcome, " +
                        "telemetryJson, narrationSource FROM telemetry_logs",
                )
            try {
                assertTrue(statement.step())
                assertEquals(1L, statement.getLong(0))
                assertEquals(1000L, statement.getLong(1))
                assertEquals("lmu_windows", statement.getText(2))
                assertEquals("lmu_windows_auto_flag", statement.getText(3))
                assertEquals("読み上げ", statement.getText(4))
                assertEquals(NarrationOutcome.QUEUED.id, statement.getText(5))
                assertEquals("{}", statement.getText(6))
                assertEquals("auto", statement.getText(7))
                assertFalse(statement.step())
            } finally {
                statement.close()
            }
        } finally {
            connection.close()
        }
    }

    @Test
    fun `バージョン6から7への移行で既存行を残して索引を追加する`() {
        val path = Files.createTempFile("telemetry_log_migration_test", ".db").toString()
        val connection = BundledSQLiteDriver().open(path)
        try {
            connection.execSQL(
                "CREATE TABLE telemetry_logs (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                    "createdAt INTEGER NOT NULL, simulatorId TEXT NOT NULL)",
            )
            connection.execSQL("INSERT INTO telemetry_logs (createdAt, simulatorId) VALUES (1000, 'lmu_windows')")

            TELEMETRY_LOG_MIGRATION_6_7.migrate(connection)

            val statement =
                connection.prepare(
                    "SELECT (SELECT COUNT(*) FROM telemetry_logs), name FROM sqlite_master " +
                        "WHERE type = 'index' AND tbl_name = 'telemetry_logs' ORDER BY name",
                )
            try {
                val indices = mutableListOf<String>()
                while (statement.step()) {
                    assertEquals(1L, statement.getLong(0))
                    indices += statement.getText(1)
                }
                assertEquals(
                    listOf(
                        "index_telemetry_logs_createdAt",
                        "index_telemetry_logs_simulatorId_createdAt",
                    ),
                    indices,
                )
            } finally {
                statement.close()
            }

            val row = connection.prepare("SELECT id, createdAt, simulatorId FROM telemetry_logs")
            try {
                assertTrue(row.step())
                assertEquals(1L, row.getLong(0))
                assertEquals(1000L, row.getLong(1))
                assertEquals("lmu_windows", row.getText(2))
            } finally {
                row.close()
            }
        } finally {
            connection.close()
        }
    }
}
