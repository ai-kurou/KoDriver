package kurou.kodriver.feature.othersharedmemorypollingintervaldetail

import org.koin.core.module.Module

/**
 * 共有メモリの読み出し間隔詳細（other-shared-memory-polling-interval-detail feature）の Koin モジュール。
 *
 * 共有メモリを読み出すのはデスクトップ版だけなので、プラットフォームごとに定義する。
 */
public expect val otherSharedMemoryPollingIntervalDetailModule: Module
