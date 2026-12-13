package kurou.kodriver.feature.otherloglist

import kurou.kodriver.domain.telemetrylog.usecase.DeleteTelemetryLogUseCase
import kurou.kodriver.domain.telemetrylog.usecase.ObserveTelemetryLogsUseCase
import kurou.kodriver.domain.usecase.ObserveSelectedSimulatorUseCase
import org.koin.core.module.Module
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

/**
 * テレメトリログ一覧（other-log-list feature）の Koin モジュール。
 *
 * 提供: TelemetryLogListViewModel と、それが使うドメイン UseCase。
 * 消費（get で解決）: TelemetryLogRepository（:core:telemetry-log-data で登録）・SimulatorPreferencesRepository（:core:data で登録）。
 */
public val telemetryLogListModule: Module =
    module {
        // ViewModel
        viewModelOf(::TelemetryLogListViewModel)

        // ドメイン UseCase（:core:domain。get() は :core:telemetry-log-data / :core:data の Repository を解決）
        factory { ObserveTelemetryLogsUseCase(get()) }
        factory { ObserveSelectedSimulatorUseCase(get()) }
        factory { DeleteTelemetryLogUseCase(get()) }

        // 一覧表示用 UseCase
        factory { ObserveSortedTelemetryLogsUseCase(get(), get()) }
    }
