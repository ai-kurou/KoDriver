package kurou.kodriver.core.acewindowsdata.preferences

import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.Serializable
import java.io.IOException
import java.nio.file.Files
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** :core:datastore への委譲（captureError の受け渡し）が動くことだけを確認する。共通実装の詳細は :core:datastore のテストで検証する。 */
class DataStoreHelpersTest {
    @Serializable
    private data class FakePreferences(
        val name: String = "",
    )

    private val tempDir = Files.createTempDirectory("kodriver_data_store_helpers_test").toFile()

    @AfterTest
    fun tearDown() {
        tempDir.deleteRecursively()
    }

    @Test
    fun `preferencesDataStoreとprotoBufPreferencesSerializerで保存した値を読み直せる`() =
        runTest {
            val dataStore =
                preferencesDataStore(
                    directory = tempDir.absolutePath,
                    fileName = "fake_preferences.pb",
                    serializer =
                        protoBufPreferencesSerializer(
                            defaultValue = FakePreferences(),
                            kSerializer = FakePreferences.serializer(),
                        ),
                )

            dataStore.updateData { it.copy(name = "saved") }

            assertTrue(tempDir.resolve("fake_preferences.pb").exists())
            assertEquals(FakePreferences(name = "saved"), dataStore.data.first())
        }

    @Test
    fun `fallbackOnReadErrorは読み取り失敗時に既定値を流す`() =
        runTest {
            val flow = flow<FakePreferences> { throw IOException("read failed") }

            assertEquals(
                FakePreferences(name = "default"),
                flow.fallbackOnReadError(FakePreferences(name = "default")).first(),
            )
        }
}
