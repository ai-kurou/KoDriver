package kurou.kodriver.core.lmuwindowsrestapidata.repository

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.launch
import kurou.kodriver.core.lmuwindowsrestapidata.datasource.LmuWindowsRestApiRepairAndRefuelDataSource
import kurou.kodriver.core.lmuwindowsrestapidata.mapper.LmuWindowsRestApiBrakeWearMapper
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsBrakeWearData
import kurou.kodriver.domain.lmuwindows.repository.LmuWindowsBrakeWearRepository

/**
 * `wearables.brakes`（ブレーキ残り厚さ）を一定間隔でポーリングして流す。
 *
 * 取得に失敗（LMU 未起動・HTTP エラー・JSON 不正など）した回、または 4 輪分が揃っていない回は null を流し、
 * 次の周期で再取得する。失敗周期を省略すると下流が直前の正常値を最新値として扱い続けるため、null も通知する。
 * ポーリング間隔は取得の開始から次の取得の開始までの時間で、応答時間は上乗せしない。値の受信間隔は
 * 「ポーリング間隔 + 前回と今回の応答時間の差」になるため、リクエストのタイムアウトと合わせて
 * 手動読み上げの鮮度期限（NARRATOR_CURRENT_VALUE_MAX_AGE_MS: 5秒）を超えないように保つ必要がある。
 */
internal class LmuWindowsRestApiBrakeWearRepository(
    private val dataSource: LmuWindowsRestApiRepairAndRefuelDataSource,
    private val pollIntervalMillis: Long = POLL_INTERVAL_MILLIS,
) : LmuWindowsBrakeWearRepository {
    override fun brakeWearStream(): Flow<LmuWindowsBrakeWearData?> =
        flow {
            while (true) {
                coroutineScope {
                    val interval = launch { delay(pollIntervalMillis) }
                    emit(fetchOrNull())
                    interval.join()
                }
            }
        }

    @Suppress("TooGenericExceptionCaught")
    private suspend fun fetchOrNull(): LmuWindowsBrakeWearData? =
        try {
            LmuWindowsRestApiBrakeWearMapper.toBrakeWear(dataSource.fetchRepairAndRefuel())
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            null
        }

    private companion object {
        const val POLL_INTERVAL_MILLIS = 3_000L
    }
}
