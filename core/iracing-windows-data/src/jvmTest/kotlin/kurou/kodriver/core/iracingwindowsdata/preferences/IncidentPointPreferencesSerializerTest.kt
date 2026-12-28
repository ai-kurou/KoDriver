package kurou.kodriver.core.iracingwindowsdata.preferences

import kotlinx.coroutines.test.runTest
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import kotlin.test.Test
import kotlin.test.assertEquals

class IncidentPointPreferencesSerializerTest {
    @Test
    fun `空白文言もそのまま復元される`() =
        runTest {
            val original =
                IncidentPointPreferences(readoutText = " ")
            val output = ByteArrayOutputStream()
            IncidentPointPreferencesSerializer.writeTo(original, output)
            assertEquals(
                original,
                IncidentPointPreferencesSerializer.readFrom(ByteArrayInputStream(output.toByteArray())),
            )
        }
}
