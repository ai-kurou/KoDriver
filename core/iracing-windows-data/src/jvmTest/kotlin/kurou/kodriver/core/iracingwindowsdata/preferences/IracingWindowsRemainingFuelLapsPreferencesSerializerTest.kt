package kurou.kodriver.core.iracingwindowsdata.preferences

import kotlinx.coroutines.test.runTest
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import kotlin.test.Test
import kotlin.test.assertEquals

class IracingWindowsRemainingFuelLapsPreferencesSerializerTest {
    @Test
    fun `空欄文言は読み出しても既定値に戻らない`() =
        runTest {
            val original = IracingWindowsRemainingFuelLapsPreferences(readoutText = "")
            val output = ByteArrayOutputStream()
            IracingWindowsRemainingFuelLapsPreferencesSerializer.writeTo(original, output)

            assertEquals(
                original,
                IracingWindowsRemainingFuelLapsPreferencesSerializer
                    .readFrom(ByteArrayInputStream(output.toByteArray())),
            )
        }
}
