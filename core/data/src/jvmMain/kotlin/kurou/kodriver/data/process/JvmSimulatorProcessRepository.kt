package kurou.kodriver.data.process

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kurou.kodriver.domain.model.Simulator
import kurou.kodriver.domain.repository.SimulatorProcessRepository

/**
 * 実行中プロセスの実行ファイル名を一定間隔で調べ、シミュレーターの起動を検出する。
 * Gt7Ps5 は別端末（PS5）で動くため対象外。
 *
 * [runningProcessNames] は実行ファイル名（拡張子付き・小文字）の集合を返す。
 */
internal class JvmSimulatorProcessRepository(
    private val runningProcessNames: () -> Set<String> = ::listRunningProcessNames,
    private val processNames: Map<Simulator, Set<String>> = SIMULATOR_PROCESS_NAMES,
    private val pollIntervalMillis: Long = POLL_INTERVAL_MILLIS,
) : SimulatorProcessRepository {
    override fun observeLaunchedSimulators(): Flow<Simulator> =
        flow {
            var previous = runningSimulators()
            while (true) {
                delay(pollIntervalMillis)
                val current = runningSimulators()
                Simulator.entries.filter { it in current && it !in previous }.forEach { emit(it) }
                previous = current
            }
        }.flowOn(Dispatchers.IO)

    private fun runningSimulators(): Set<Simulator> {
        val names = runningProcessNames()
        return processNames.filterValues { expected -> expected.any { it in names } }.keys
    }

    internal companion object {
        const val POLL_INTERVAL_MILLIS: Long = 3_000L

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
