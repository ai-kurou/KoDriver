package kurou.kodriver.core.narrator

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonPrimitive

/**
 * テレメトリログ用の kotlinx.serialization 共通設定。
 *
 * ログフォーマットが kotlinx.serialization のデフォルト設定変更に暗黙的に追従しないよう、
 * `encodeDefaults` / `explicitNulls` を明示している。LMU / GT7 / ACE の各 narrator feature の
 * `XxxNarratorEventProcessor` が、テレメトリログ JSON をビルドする際の基底設定として利用する。
 *
 * UDP/共有メモリ由来のテレメトリに NaN/Infinity を取りうる Float/Double フィールドが含まれる場合は、
 * [TelemetryLogJsonAllowingSpecialFloatingPoint] を利用する。
 */
public val TelemetryLogJson: Json =
    Json {
        encodeDefaults = true
        explicitNulls = true
    }

/**
 * NaN/Infinity を取りうる Float/Double フィールドを含むテレメトリログ用の設定。
 *
 * [TelemetryLogJson] の共通設定を維持し、非有限値の encode を許可する。
 */
public val TelemetryLogJsonAllowingSpecialFloatingPoint: Json =
    Json(TelemetryLogJson) {
        allowSpecialFloatingPointValues = true
    }

/**
 * 状態や設定の `toString()` をエスケープし、`raw` フィールドを持つテレメトリログ JSON へ変換する。
 */
public fun Any.toRawTelemetryLogJson(): String = """{"raw":${JsonPrimitive(toString())}}"""

/**
 * [buildTelemetryLogJson] の `previous<X>` フィールド1つ分（JSON キー名と、既に JSON 文字列化された値）を
 * 表す。テレメトリの初回受信時は前回値が存在しないため、`json` は `null` を取りうる。
 */
public data class TelemetryLogJsonPreviousField(
    val name: String,
    val json: String?,
)

/**
 * [buildTelemetryLogJson] の `<x>` フィールド1つ分（JSON キー名と、既に JSON 文字列化された値）を表す。
 * 現在値は必ず存在するため、[TelemetryLogJsonPreviousField] と異なり `json` は非 null。
 */
public data class TelemetryLogJsonCurrentField(
    val name: String,
    val json: String,
)

/**
 * `XxxNarratorEventProcessor` がテレメトリログとして保存する JSON オブジェクトを組み立てる共通ヘルパー。
 *
 * LMU / GT7 / ACE の各 narrator feature は、判定対象のテレメトリ型やシリアライズ方法（[TelemetryLogJson] を
 * そのまま使うか [TelemetryLogJsonAllowingSpecialFloatingPoint] を使うか等）がそれぞれ異なるため、値の
 * シリアライズ自体は呼び出し側の責務のまま、既に JSON 文字列化された値をここへ渡してもらい、
 * `state` / `previous<X>` / `<x>` / `settings` / `observedAtMs` / `finalState` という共通のキー構成へ
 * 組み立てるだけを担う。
 */
public fun buildTelemetryLogJson(
    stateJson: String,
    previous: TelemetryLogJsonPreviousField,
    current: TelemetryLogJsonCurrentField,
    settingsJson: String,
    observedAtMs: Long,
    finalStateJson: String,
): String =
    "{" +
        """"state":$stateJson,""" +
        """"${previous.name}":${previous.json ?: "null"},""" +
        """"${current.name}":${current.json},""" +
        """"settings":$settingsJson,""" +
        """"observedAtMs":$observedAtMs,""" +
        """"finalState":$finalStateJson""" +
        "}"
