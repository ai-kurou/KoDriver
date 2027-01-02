import kotlin.test.Test
import kotlin.test.assertEquals

class GenerateAppVersionSourceTaskTest {
    @Test
    fun `objectNameの有無に応じてトップレベル定数またはobject内の定数を生成する`() {
        assertEquals(
            "package kurou.kodriver.feature.main\n\ninternal const val GENERATED_APP_VERSION = \"1.2.3\"\n",
            renderAppVersionSource(
                packageName = "kurou.kodriver.feature.main",
                constantName = "GENERATED_APP_VERSION",
                appVersion = "1.2.3",
                objectName = null,
            ),
        )
        assertEquals(
            "package kurou.kodriver\n\ninternal object BuildConfig {\n    const val APP_VERSION = \"1.2.3\"\n}\n",
            renderAppVersionSource(
                packageName = "kurou.kodriver",
                constantName = "APP_VERSION",
                appVersion = "1.2.3",
                objectName = "BuildConfig",
            ),
        )
    }
}
