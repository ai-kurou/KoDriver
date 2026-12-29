package kurou.kodriver.domain.model

/** 共有メモリを読み出す間隔（ミリ秒）の既定値と、設定できる範囲。 */
public const val SHARED_MEMORY_POLLING_INTERVAL_MS_DEFAULT: Long = 100L
public const val SHARED_MEMORY_POLLING_INTERVAL_MS_MIN: Long = 10L
public const val SHARED_MEMORY_POLLING_INTERVAL_MS_MAX: Long = 1_000L
