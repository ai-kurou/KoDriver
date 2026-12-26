package kurou.kodriver.core.iracingwindowsdata.preferences

import kotlinx.coroutines.test.runTest
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import kotlin.test.Test
import kotlin.test.assertEquals

class IracingWindowsRemainingFuelPreferencesSerializerTest {
    @Test
    fun `空欄文言は読み出しても既定値に戻らない`() =
        runTest {
            val original = IracingWindowsRemainingFuelPreferences(readoutText = "")
            val output = ByteArrayOutputStream()
            IracingWindowsRemainingFuelPreferencesSerializer.writeTo(original, output)

            assertEquals(
                original,
                IracingWindowsRemainingFuelPreferencesSerializer.readFrom(ByteArrayInputStream(output.toByteArray())),
            )
        }
}
