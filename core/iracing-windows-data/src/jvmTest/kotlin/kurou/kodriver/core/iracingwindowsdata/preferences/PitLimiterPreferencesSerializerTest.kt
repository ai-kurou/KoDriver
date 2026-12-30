package kurou.kodriver.core.iracingwindowsdata.preferences

import kotlinx.coroutines.test.runTest
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import kotlin.test.Test
import kotlin.test.assertEquals

class PitLimiterPreferencesSerializerTest {
    @Test
    fun `空白文言もそのまま復元される`() =
        runTest {
            val original =
                PitLimiterPreferences(readoutText = " ")
            val output = ByteArrayOutputStream()
            PitLimiterPreferencesSerializer.writeTo(original, output)
            assertEquals(
                original,
                PitLimiterPreferencesSerializer.readFrom(ByteArrayInputStream(output.toByteArray())),
            )
        }
}
