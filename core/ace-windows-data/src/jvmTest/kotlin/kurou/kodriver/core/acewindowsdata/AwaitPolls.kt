package kurou.kodriver.core.acewindowsdata

import kotlinx.coroutines.delay
import kotlinx.coroutines.withTimeout
import java.util.concurrent.atomic.AtomicInteger

/** Reader の呼び出しが [times] 回増えるまで待つ。固定時間の待機と違い、ポーリングが実際に進んだことを保証する。 */
internal suspend fun awaitPolls(
    count: AtomicInteger,
    times: Int = 100,
) {
    val target = count.get() + times
    withTimeout(5_000) { while (count.get() < target) delay(1) }
}
