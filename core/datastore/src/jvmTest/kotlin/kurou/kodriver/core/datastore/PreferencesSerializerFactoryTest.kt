package kurou.kodriver.core.datastore

import androidx.datastore.core.CorruptionException
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.Serializable
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class PreferencesSerializerFactoryTest {
    @Serializable
    private data class FakePreferences(
        val value: Int = 0,
    )

    private val errors = mutableListOf<Throwable>()
    private val serializer =
        protoBufPreferencesSerializer(
            defaultValue = FakePreferences(),
            kSerializer = FakePreferences.serializer(),
            onError = { errors += it },
        )

    @Test
    fun `defaultValueは指定した値を返す`() {
        assertEquals(FakePreferences(value = 0), serializer.defaultValue)
    }

    @Test
    fun `書き込んだ値を読み出せる`() =
        runTest {
            val original = FakePreferences(value = 42)
            val output = ByteArrayOutputStream()
            serializer.writeTo(original, output)

            val restored = serializer.readFrom(ByteArrayInputStream(output.toByteArray()))

            assertEquals(original, restored)
            assertEquals(emptyList(), errors)
        }

    @Test
    fun `不正なバイト列でonErrorに原因が渡され CorruptionException が発生する`() =
        runTest {
            val corrupt = ByteArrayInputStream(byteArrayOf(0x00, 0xFF.toByte(), 0x42))

            val exception =
                assertFailsWith<CorruptionException> {
                    serializer.readFrom(corrupt)
                }

            assertEquals(listOf(exception.cause), errors)
        }

    @Test
    fun `CorruptionExceptionのメッセージにkSerializerのserialNameが含まれる`() =
        runTest {
            val corrupt = ByteArrayInputStream(byteArrayOf(0x00, 0xFF.toByte(), 0x42))

            val exception =
                assertFailsWith<CorruptionException> {
                    serializer.readFrom(corrupt)
                }

            assertEquals(
                "Cannot read ${FakePreferences.serializer().descriptor.serialName}.",
                exception.message,
            )
        }
}
