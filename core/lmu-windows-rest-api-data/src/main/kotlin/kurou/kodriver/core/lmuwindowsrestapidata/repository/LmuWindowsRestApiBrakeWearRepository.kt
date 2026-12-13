package kurou.kodriver.core.lmuwindowsrestapidata.repository

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.launch
import kotlinx.serialization.SerializationException
import kurou.kodriver.core.lmuwindowsrestapidata.datasource.LmuWindowsRestApiRepairAndRefuelDataSource
import kurou.kodriver.core.lmuwindowsrestapidata.mapper.LmuWindowsRestApiBrakeWearMapper
import kurou.kodriver.domain.captureErrorTypeOnly
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsBrakeWearData
import kurou.kodriver.domain.lmuwindows.repository.LmuWindowsBrakeWearRepository

/**
 * `wearables.brakes`（ブレーキ残り厚さ）を一定間隔でポーリングして流す。
 *
 * 取得に失敗（LMU 未起動・HTTP エラー・JSON 不正など）した回、または 4 輪分が揃っていない回は null を流し、
 * 次の周期で再取得する。失敗周期を省略すると下流が直前の正常値を最新値として扱い続けるため、null も通知する。
 * 接続できない失敗（LMU 未起動・タイムアウト・HTTP エラー）は LMU を起動していないだけで毎周期起きるため記録しない。
 * 応答は届いたが想定外の形式（JSON のデコード失敗、`wearables.brakes` の欠落、4 輪分が揃わない）の場合は、
 * LMU の更新による形式変更に気づけるよう種類だけを記録する。同じ記録を毎周期送らないよう、
 * ストリームの購読中は正常値を挟んで再発したときだけ記録する。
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
            var unexpectedReported = false
            while (true) {
                coroutineScope {
                    val interval = launch { delay(pollIntervalMillis) }
                    val result = fetch()
                    when (result) {
                        is FetchResult.Success -> {
                            unexpectedReported = false
                        }

                        FetchResult.Unreachable -> {}

                        FetchResult.Unexpected -> {
                            if (!unexpectedReported) {
                                unexpectedReported = true
                                captureErrorTypeOnly(LmuWindowsRestApiUnexpectedResponseException())
                            }
                        }
                    }
                    emit((result as? FetchResult.Success)?.data)
                    interval.join()
                }
            }
        }

    @Suppress("TooGenericExceptionCaught")
    private suspend fun fetch(): FetchResult =
        try {
            val brakeWear = LmuWindowsRestApiBrakeWearMapper.toBrakeWear(dataSource.fetchRepairAndRefuel())
            if (brakeWear == null) FetchResult.Unexpected else FetchResult.Success(brakeWear)
        } catch (e: CancellationException) {
            throw e
        } catch (_: SerializationException) {
            FetchResult.Unexpected
        } catch (_: Exception) {
            FetchResult.Unreachable
        }

    private sealed interface FetchResult {
        data class Success(
            val data: LmuWindowsBrakeWearData,
        ) : FetchResult

        data object Unreachable : FetchResult

        data object Unexpected : FetchResult
    }

    /** 応答は届いたが想定外の形式だったことを、種類だけの記録（[captureErrorTypeOnly]）で区別するための例外。 */
    private class LmuWindowsRestApiUnexpectedResponseException : Exception()

    private companion object {
        const val POLL_INTERVAL_MILLIS = 3_000L
    }
}
