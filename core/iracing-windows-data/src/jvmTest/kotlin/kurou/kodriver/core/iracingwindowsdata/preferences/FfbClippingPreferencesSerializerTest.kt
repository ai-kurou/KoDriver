package kurou.kodriver.core.iracingwindowsdata.preferences

import kotlinx.coroutines.test.runTest
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import kotlin.test.Test
import kotlin.test.assertEquals

class FfbClippingPreferencesSerializerTest {
    @Test
    fun `空白文言もそのまま復元される`() =
        runTest {
            val original =
                FfbClippingPreferences(readoutText = " ")
            val output = ByteArrayOutputStream()
            FfbClippingPreferencesSerializer.writeTo(original, output)
            assertEquals(
                original,
                FfbClippingPreferencesSerializer.readFrom(ByteArrayInputStream(output.toByteArray())),
            )
        }
}
