package kurou.kodriver.data.process

import kotlinx.coroutines.flow.take
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.runTest
import kurou.kodriver.domain.model.Simulator
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class JvmSimulatorProcessRepositoryTest {
    private fun repository(snapshots: List<Set<String>>): JvmSimulatorProcessRepository {
        // flowOn(IO) 上のポーリングは take 完了のキャンセルより先に進むことがあるため、使い切ったら最後の値を返し続ける
        var index = 0
        return JvmSimulatorProcessRepository(
            runningProcessNames = { snapshots[minOf(index++, snapshots.lastIndex)] },
            pollIntervalMillis = 1,
        )
    }

    @Test
    fun `購読開始時に起動済みのものは流さず起動と再起動だけ流す`() =
        runTest {
            val lmu = "le mans ultimate.exe"
            val repository =
                repository(
                    listOf(
                        setOf(lmu),
                        setOf(lmu, "assettocorsaevo.exe", "assettocorsarally.exe"),
                        setOf("assettocorsaevo.exe"),
                        setOf("assettocorsaevo.exe", lmu),
                    ),
                )

            val launched = repository.observeLaunchedSimulators().take(3).toList()

            assertEquals(listOf(Simulator.AceWindows, Simulator.AcrWindows, Simulator.LmuWindows), launched)
        }

    @Test
    fun `実機の実行中プロセス名を小文字のファイル名で取得でき_暫定のプロセス名は3つのシミュレーターに設定されている`() {
        assertTrue(listRunningProcessNames().isNotEmpty())
        assertEquals(3, JvmSimulatorProcessRepository.SIMULATOR_PROCESS_NAMES.size)
    }
}
