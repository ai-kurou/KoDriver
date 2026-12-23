package kurou.kodriver.domain.iracingwindows.model

/**
 * iRacing の共有メモリで最新バッファの `tickCount` が変化しなくなってから、iRacing が終了・停止したとみなすまでの時間（ミリ秒）。
 * 実機での確認は未実施。
 */
public const val IRACING_WINDOWS_TICK_COUNT_STALE_THRESHOLD_MILLIS: Long = 3_000L
