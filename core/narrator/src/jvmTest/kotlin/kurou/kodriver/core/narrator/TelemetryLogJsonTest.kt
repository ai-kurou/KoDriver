package kurou.kodriver.core.narrator

import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

@Serializable
private data class Sample(
    val value: Int = 0,
    val nullable: String? = null,
)

@Serializable
private data class DoubleHolder(
    val value: Double,
)

class TelemetryLogJsonTest {
    @Test
    fun `どちらの設定でもencodeDefaultsとexplicitNullsが有効になっている`() {
        listOf(TelemetryLogJson, TelemetryLogJsonAllowingSpecialFloatingPoint).forEach { json ->
            assertEquals("""{"value":0,"nullable":null}""", json.encodeToString(Sample()))
        }
    }

    @Test
    fun `NaNなどの特殊な浮動小数点値はデフォルトでは許可しない`() {
        assertFailsWith<IllegalArgumentException> {
            TelemetryLogJson.encodeToString(DoubleHolder(Double.NaN))
        }
    }

    @Test
    fun `特殊な浮動小数点値を許可する設定でNaNをencodeできる`() {
        val json = TelemetryLogJsonAllowingSpecialFloatingPoint.encodeToString(DoubleHolder(Double.NaN))

        assertEquals("""{"value":NaN}""", json)
    }

    @Test
    fun `オブジェクトのtoStringをrawフィールドに格納する`() {
        val json = Sample(value = 42).toRawTelemetryLogJson()

        assertEquals("""{"raw":"Sample(value=42, nullable=null)"}""", json)
    }

    @Test
    fun `rawフィールドは特殊文字と制御文字と日本語を含んでもパースすると元の文字列に戻る`() {
        val original = "a\\b\"c\nd\re\tf\bg\u000ch\u0000i\u001fj日本語"

        val raw = Json.parseToJsonElement(original.toRawTelemetryLogJson()).jsonObject.getValue("raw")

        assertEquals(original, raw.jsonPrimitive.content)
    }

    @Test
    fun `state_previous_current_settings_observedAtMs_finalStateの順でJSONオブジェクトを組み立てる`() {
        val json =
            buildTelemetryLogJson(
                stateJson = """{"phase":"GREEN"}""",
                previous = TelemetryLogJsonPreviousField(name = "previousFlag", json = """{"value":1}"""),
                current = TelemetryLogJsonCurrentField(name = "flag", json = """{"value":2}"""),
                settingsJson = """{"enabled":true}""",
                observedAtMs = 12345L,
                finalStateJson = """{"phase":"YELLOW"}""",
            )

        assertEquals(
            """{"state":{"phase":"GREEN"},"previousFlag":{"value":1},"flag":{"value":2},""" +
                """"settings":{"enabled":true},"observedAtMs":12345,"finalState":{"phase":"YELLOW"}}""",
            json,
        )
    }

    @Test
    fun `previousのjsonがnullの場合はnullリテラルを埋め込む`() {
        val json =
            buildTelemetryLogJson(
                stateJson = """{"phase":"GREEN"}""",
                previous = TelemetryLogJsonPreviousField(name = "previousFlag", json = null),
                current = TelemetryLogJsonCurrentField(name = "flag", json = """{"value":2}"""),
                settingsJson = """{"enabled":true}""",
                observedAtMs = 12345L,
                finalStateJson = """{"phase":"YELLOW"}""",
            )

        assertEquals(
            """{"state":{"phase":"GREEN"},"previousFlag":null,"flag":{"value":2},""" +
                """"settings":{"enabled":true},"observedAtMs":12345,"finalState":{"phase":"YELLOW"}}""",
            json,
        )
    }
}
