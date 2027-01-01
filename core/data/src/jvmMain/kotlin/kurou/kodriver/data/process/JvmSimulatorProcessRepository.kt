package kurou.kodriver.data.process

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.buffer
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.shareIn
import kurou.kodriver.domain.captureError
import kurou.kodriver.domain.model.Simulator
import kurou.kodriver.domain.repository.SimulatorProcessRepository

/**
 * 実行中プロセスの実行ファイル名を一定間隔で調べ、シミュレーターの起動を検出する。
 * Gt7Ps5 は別端末（PS5）で動くため対象外。
 *
 * ポーリングは全購読で1つを共有し、購読がない間は止める。すでにポーリングしている間に購読した場合は、
 * 直前の取得から購読までに起動したシミュレーターも次の取得で流れる。
 * 取得に失敗した回は読み飛ばす。記録するのは、連続した失敗の最初の1回だけ。
 *
 * [runningProcessNames] は実行ファイル名（拡張子付き・小文字）の集合を返す。
 */
internal class JvmSimulatorProcessRepository(
    private val runningProcessNames: () -> Set<String> = ::listRunningProcessNames,
    private val processNames: Map<Simulator, Set<String>> = SIMULATOR_PROCESS_NAMES,
    private val pollIntervalMillis: Long = POLL_INTERVAL_MS,
    scope: CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.IO),
) : SimulatorProcessRepository {
    private val launchedSimulators =
        flow {
            var isFailing = false

            // 同じ失敗が3秒ごとに記録され続けないよう、記録するのは連続した失敗の最初の1回だけ。
            fun poll(): Set<Simulator>? =
                try {
                    runningSimulators().also { isFailing = false }
                } catch (e: Exception) {
                    if (!isFailing) captureError(e)
                    isFailing = true
                    null
                }

            // null は、まだ一度も取得できておらず比較の基準がない状態。
            var previous = poll()
            while (true) {
                delay(pollIntervalMillis)
                val current = poll() ?: continue
                previous?.let { before ->
                    Simulator.entries.filter { it in current && it !in before }.forEach { emit(it) }
                }
                previous = current
            }
        }.shareIn(scope, SharingStarted.WhileSubscribed())

    // 受信が詰まった購読側があっても、他の購読側への配信を待たせない。
    // Channel.BUFFERED は破棄方針と組み合わせると容量1になるため、1回の取得で流れる最大件数を指定する。
    override fun observeLaunchedSimulators(): Flow<Simulator> =
        launchedSimulators.buffer(Simulator.entries.size, BufferOverflow.DROP_OLDEST)

    private fun runningSimulators(): Set<Simulator> {
        val names = runningProcessNames()
        return processNames.filterValues { expected -> expected.any { it in names } }.keys
    }

    internal companion object {
        const val POLL_INTERVAL_MS: Long = 3_000L

        /** 実行ファイル名（小文字）。実機での確認が必要な暫定値を含む。 */
        val SIMULATOR_PROCESS_NAMES: Map<Simulator, Set<String>> =
            mapOf(
                Simulator.LmuWindows to setOf("le mans ultimate.exe"),
                Simulator.AceWindows to setOf("assettocorsaevo.exe"),
                Simulator.AcrWindows to setOf("assettocorsarally.exe"),
                Simulator.IracingWindows to setOf("iracingsim64dx11.exe"),
            )
    }
}

internal fun listRunningProcessNames(): Set<String> =
    ProcessHandle
        .allProcesses()
        .use { processes ->
            processes
                .map { it.info().command().orElse(null) }
                .filter { it != null }
                .map { it.substringAfterLast('\\').substringAfterLast('/').lowercase() }
                .toList()
        }.toSet()
