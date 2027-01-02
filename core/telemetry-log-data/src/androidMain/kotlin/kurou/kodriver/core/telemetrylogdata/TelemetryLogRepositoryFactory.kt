package kurou.kodriver.core.telemetrylogdata

import android.content.Context
import androidx.room.Room
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import kurou.kodriver.domain.telemetrylog.repository.TelemetryLogRepository

/**
 * TelemetryLog Repository の永続化実装を生成する。
 */
internal fun createTelemetryLogRepository(context: Context): TelemetryLogRepository {
    val database =
        Room
            .databaseBuilder<TelemetryLogDatabase>(
                context = context,
                name = "telemetry_logs.db",
            ).setDriver(BundledSQLiteDriver())
            .addMigrations(
                TELEMETRY_LOG_MIGRATION_1_2,
                TELEMETRY_LOG_MIGRATION_2_3,
                TELEMETRY_LOG_MIGRATION_3_4,
                TELEMETRY_LOG_MIGRATION_4_5,
                TELEMETRY_LOG_MIGRATION_5_6,
                TELEMETRY_LOG_MIGRATION_6_7,
            )
            // マイグレーション未対応のテーブルのみを破棄する。true にすると
            // 将来他のテーブルを追加した際、無関係なテーブルまで巻き添えで
            // 削除されてしまうため false（デフォルト）を維持する。
            .fallbackToDestructiveMigration(dropAllTables = false)
            .build()
    return TelemetryLogRepositoryImpl(database.telemetryLogDao())
}
