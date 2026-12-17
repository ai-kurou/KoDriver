package kurou.kodriver.core.datastore

import androidx.datastore.core.DataStore
import androidx.datastore.core.DataStoreFactory
import androidx.datastore.core.Serializer
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.take
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.currentTime
import kotlinx.coroutines.test.runTest
import java.io.IOException
import java.io.InputStream
import java.io.OutputStream
import java.nio.file.Files
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

@OptIn(ExperimentalCoroutinesApi::class)
class DataStoreReadErrorFallbackTest {
    private data class FakePreferences(
        val value: Int = 0,
    )

    private class FakeDataStore<T>(
        override val data: Flow<T>,
    ) : DataStore<T> {
        var updatedValue: T? = null

        override suspend fun updateData(transform: suspend (t: T) -> T): T =
            transform(data.toList().last()).also { updatedValue = it }
    }

    @Test
    fun `IOExceptionのときデフォルト値を1回だけemitし間隔を延ばしながら読み直して回復後の値を流す`() =
        runTest {
            val readTimes = mutableListOf<Long>()
            val errors = mutableListOf<Throwable>()
            val flow =
                flow {
                    readTimes += currentTime
                    if (readTimes.size <= 7) throw IOException("read failed")
                    emit(FakePreferences(value = 1))
                }

            val emitted = flow.fallbackOnReadError(FakePreferences(), errors::add).toList()

            assertEquals(listOf(FakePreferences(), FakePreferences(value = 1)), emitted)
            assertEquals(listOf(0L, 1_000L, 3_000L, 7_000L, 15_000L, 31_000L, 61_000L, 91_000L), readTimes)
            // 失敗が7回続いても記録は購読ごとに最初の1回だけ
            assertEquals(1, errors.size)
        }

    @Test
    fun `IOException以外の例外はそのまま伝播する`() =
        runTest {
            val flow = flow<FakePreferences> { throw IllegalStateException("boom") }

            assertFailsWith<IllegalStateException> {
                flow.fallbackOnReadError(FakePreferences(), onError = {}).toList()
            }
        }

    @Test
    fun `正常時は元の値がそのまま流れる`() =
        runTest {
            val flow = flow { emit(FakePreferences(value = 2)) }

            assertEquals(
                listOf(FakePreferences(value = 2)),
                flow.fallbackOnReadError(FakePreferences(), onError = {}).toList(),
            )
        }

    @Test
    fun `デコレータのdataは読み取り失敗時にデフォルト値を返す`() =
        runTest {
            val delegate = FakeDataStore<FakePreferences>(flow { throw IOException("read failed") })

            val dataStore = FallbackOnReadErrorDataStore(delegate, FakePreferences(value = 3), onError = {})

            assertEquals(FakePreferences(value = 3), dataStore.data.first())
        }

    @Test
    fun `実際のDataStoreでも再購読で読み直して保存値を返す`() =
        runTest {
            val file = Files.createTempFile("kodriver_read_retry_test", null).toFile().apply { writeText("7") }
            var failures = 1
            val serializer =
                object : Serializer<Int> {
                    override val defaultValue = 0

                    override suspend fun readFrom(input: InputStream): Int {
                        if (failures-- > 0) throw IOException("read failed")
                        return input.readBytes().decodeToString().toInt()
                    }

                    override suspend fun writeTo(
                        t: Int,
                        output: OutputStream,
                    ) = output.write(t.toString().encodeToByteArray())
                }
            val dataStore = DataStoreFactory.create(serializer = serializer, scope = backgroundScope) { file }

            val emitted =
                dataStore.data
                    .fallbackOnReadError(-1, onError = {})
                    .take(2)
                    .toList()

            assertEquals(listOf(-1, 7), emitted)
            file.delete()
        }

    @Test
    fun `デコレータのupdateDataは委譲先をそのまま呼ぶ`() =
        runTest {
            val delegate = FakeDataStore(flow { emit(FakePreferences(value = 1)) })

            val dataStore = FallbackOnReadErrorDataStore(delegate, FakePreferences(), onError = {})
            val updated = dataStore.updateData { it.copy(value = it.value + 1) }

            assertEquals(FakePreferences(value = 2), updated)
            assertEquals(FakePreferences(value = 2), delegate.updatedValue)
        }
}
