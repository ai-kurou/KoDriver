package kurou.kodriver.domain.acrwindows.model

/**
 * ACR の Physics 共有メモリで packetId が変化しなくなってから、ACR が終了・停止したとみなすまでの時間（ミリ秒）。
 */
public const val ACR_WINDOWS_PACKET_ID_STALE_THRESHOLD_MILLIS: Long = 3_000L
