package kurou.kodriver.feature.othersharedmemorypollingintervaldetail

import kurou.kodriver.domain.usecase.ObserveSharedMemoryPollingIntervalUseCase
import kurou.kodriver.domain.usecase.SaveSharedMemoryPollingIntervalUseCase
import org.koin.core.module.Module
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

/**
 * 共有メモリの読み出し間隔詳細（other-shared-memory-polling-interval-detail feature）の Koin モジュール。
 *
 * 提供: OtherSharedMemoryPollingIntervalDetailViewModel と、それが使うドメイン UseCase。
 * 消費（get で解決）: SharedMemoryPollingIntervalPreferencesRepository（:core:data で登録）。
 */
public actual val otherSharedMemoryPollingIntervalDetailModule: Module =
    module {
        viewModelOf(::OtherSharedMemoryPollingIntervalDetailViewModel)

        factory { ObserveSharedMemoryPollingIntervalUseCase(get()) }
        factory { SaveSharedMemoryPollingIntervalUseCase(get()) }
    }
