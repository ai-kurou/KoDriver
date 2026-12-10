package kurou.kodriver.data.preferences

import kotlinx.coroutines.test.runTest
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import kotlin.test.Test
import kotlin.test.assertEquals

class ManualReadoutStartSoundPreferencesSerializerTest {
    @Test
    fun `writeToしたバイト列をreadFromで復元できる`() =
        runTest {
            val original = ManualReadoutStartSoundPreferences(enabled = false)
            val output = ByteArrayOutputStream()
            ManualReadoutStartSoundPreferencesSerializer.writeTo(original, output)

            val input = ByteArrayInputStream(output.toByteArray())
            val result = ManualReadoutStartSoundPreferencesSerializer.readFrom(input)

            assertEquals(original, result)
        }
}
