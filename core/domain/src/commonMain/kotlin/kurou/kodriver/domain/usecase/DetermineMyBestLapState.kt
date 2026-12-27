package kurou.kodriver.domain.usecase

import kurou.kodriver.domain.model.MyBestLapDecision
import kurou.kodriver.domain.model.MyBestLapState

/**
 * 自己ベストラップが更新されたかを判定する。
 *
 * 観測した最速値を常に記録し、0からの復帰や読み上げ無効中の更新を後から更新と誤認しないようにする。
 * 初回の観測はこのアプリが更新を確認したものではないため更新とみなさない。
 * 周回数が減った場合は新しいセッションとみなして記録を作り直す。
 */
public fun determineMyBestLapState(
    state: MyBestLapState,
    currentBestLapTimeMs: Long,
    currentLapCount: Int,
): MyBestLapDecision {
    val previousLapCount = state.previousLapCount
    val session =
        if (previousLapCount != null && currentLapCount < previousLapCount) MyBestLapState() else state
    val measured = currentBestLapTimeMs.takeIf { it > 0L }
    val isFaster = measured != null && measured < (session.personalBestMs ?: Long.MAX_VALUE)
    return MyBestLapDecision(
        state =
            MyBestLapState(
                previousBestLapTimeMs = currentBestLapTimeMs,
                personalBestMs = if (isFaster) measured else session.personalBestMs,
                previousLapCount = currentLapCount,
            ),
        improved = session.previousBestLapTimeMs != null && isFaster,
    )
}
