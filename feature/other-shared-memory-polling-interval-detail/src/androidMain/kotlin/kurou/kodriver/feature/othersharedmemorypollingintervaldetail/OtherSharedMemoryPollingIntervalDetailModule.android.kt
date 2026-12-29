package kurou.kodriver.feature.othersharedmemorypollingintervaldetail

import org.koin.core.module.Module
import org.koin.dsl.module

/**
 * 共有メモリの読み出し間隔詳細（other-shared-memory-polling-interval-detail feature）の Koin モジュール。
 *
 * Android 版には項目も Repository もないため、何も登録しない。
 */
public actual val otherSharedMemoryPollingIntervalDetailModule: Module = module {}
