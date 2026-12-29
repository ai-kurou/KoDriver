package kurou.kodriver.feature.othersharedmemorypollingintervaldetail

import kurou.kodriver.domain.model.SHARED_MEMORY_POLLING_INTERVAL_MS_DEFAULT

/**
 * OtherSharedMemoryPollingIntervalDetail 画面の表示状態。
 */
internal data class OtherSharedMemoryPollingIntervalDetailUiState(
    val intervalMs: Long = SHARED_MEMORY_POLLING_INTERVAL_MS_DEFAULT,
)
