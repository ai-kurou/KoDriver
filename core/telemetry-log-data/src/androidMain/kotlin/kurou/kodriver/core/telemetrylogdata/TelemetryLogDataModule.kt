package kurou.kodriver.core.telemetrylogdata

import android.content.Context
import kurou.kodriver.domain.telemetrylog.repository.TelemetryLogRepository
import org.koin.core.module.Module
import org.koin.dsl.module

/** テレメトリログ（Room データベース）の Repository を登録する Koin モジュール。 */
public fun telemetryLogDataModule(context: Context): Module =
    module {
        single<TelemetryLogRepository> {
            createTelemetryLogRepository(context = context)
        }
    }
