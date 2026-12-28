package kurou.kodriver.feature.acewindowsnarrator

import kotlinx.serialization.encodeToString
import kurou.kodriver.core.narrator.TelemetryLogJsonAllowingSpecialFloatingPoint
import kurou.kodriver.core.narrator.TelemetryLogJsonCurrentField
import kurou.kodriver.core.narrator.TelemetryLogJsonPreviousField
import kurou.kodriver.core.narrator.buildTelemetryLogJson
import kurou.kodriver.core.narrator.toRawTelemetryLogJson
import kurou.kodriver.domain.acewindows.model.AceWindowsBrakeTemperatureData
import kurou.kodriver.domain.acewindows.model.AceWindowsFfbClippingData
import kurou.kodriver.domain.acewindows.model.AceWindowsFlagData
import kurou.kodriver.domain.acewindows.model.AceWindowsFuelData
import kurou.kodriver.domain.acewindows.model.AceWindowsMyBestLapData
import kurou.kodriver.domain.acewindows.model.AceWindowsRemainingFuelLapsData
import kurou.kodriver.domain.acewindows.model.AceWindowsTyreCarcassTemperatureData
import kurou.kodriver.domain.acewindows.model.AceWindowsVehicleApproachData
import kurou.kodriver.domain.acewindows.usecase.AceWindowsNarratorReadoutSettings
import kurou.kodriver.domain.acewindows.usecase.AceWindowsNarratorState

/**
 * ACE の燃料残量判定入力（[AceWindowsFuelData]）は判定ロジック（
 * [kurou.kodriver.domain.acewindows.usecase.DetermineAceWindowsFuelReadoutUseCase.determineRemainingFuel]）と
 * 共有しているため、フィールドを手動で選ばず [TelemetryLogJsonAllowingSpecialFloatingPoint] でシリアライズしてそのまま記録する。
 * これにより判定に使う入力が増えても記録側の更新漏れが構造的に起こらない。
 */
internal fun buildTelemetryLogJson(
    state: AceWindowsNarratorState,
    previous: AceWindowsFuelData?,
    current: AceWindowsFuelData,
    settings: AceWindowsNarratorReadoutSettings,
    observedAtMs: Long,
    finalState: AceWindowsNarratorState,
): String =
    buildTelemetryLogJson(
        stateJson = state.toRawTelemetryLogJson(),
        previous =
            TelemetryLogJsonPreviousField(
                name = "previousFuel",
                json = previous?.let { TelemetryLogJsonAllowingSpecialFloatingPoint.encodeToString(it) },
            ),
        current =
            TelemetryLogJsonCurrentField(
                name = "fuel",
                json = TelemetryLogJsonAllowingSpecialFloatingPoint.encodeToString(current),
            ),
        settingsJson = settings.toRawTelemetryLogJson(),
        observedAtMs = observedAtMs,
        finalStateJson = finalState.toRawTelemetryLogJson(),
    )

internal fun buildRemainingFuelLapsTelemetryLogJson(
    state: AceWindowsNarratorState,
    previous: AceWindowsRemainingFuelLapsData?,
    current: AceWindowsRemainingFuelLapsData,
    settings: AceWindowsNarratorReadoutSettings,
    observedAtMs: Long,
    finalState: AceWindowsNarratorState,
): String =
    buildTelemetryLogJson(
        stateJson = state.toRawTelemetryLogJson(),
        previous =
            TelemetryLogJsonPreviousField(
                name = "previousRemainingFuelLaps",
                json = previous?.let { TelemetryLogJsonAllowingSpecialFloatingPoint.encodeToString(it) },
            ),
        current =
            TelemetryLogJsonCurrentField(
                name = "remainingFuelLaps",
                json = TelemetryLogJsonAllowingSpecialFloatingPoint.encodeToString(current),
            ),
        settingsJson = settings.toRawTelemetryLogJson(),
        observedAtMs = observedAtMs,
        finalStateJson = finalState.toRawTelemetryLogJson(),
    )

/**
 * ACE の自己ベストラップ判定入力（[AceWindowsMyBestLapData]）は判定ロジック（
 * [kurou.kodriver.domain.acewindows.usecase.DetermineAceWindowsMyBestLapReadoutUseCase.determineMyBestLap]）と
 * 共有しているため、フィールドを手動で選ばず [TelemetryLogJsonAllowingSpecialFloatingPoint] でシリアライズしてそのまま記録する。
 * これにより判定に使う入力が増えても記録側の更新漏れが構造的に起こらない。
 */
internal fun buildMyBestLapTelemetryLogJson(
    state: AceWindowsNarratorState,
    previous: AceWindowsMyBestLapData?,
    current: AceWindowsMyBestLapData,
    settings: AceWindowsNarratorReadoutSettings,
    observedAtMs: Long,
    finalState: AceWindowsNarratorState,
): String =
    buildTelemetryLogJson(
        stateJson = state.toRawTelemetryLogJson(),
        previous =
            TelemetryLogJsonPreviousField(
                name = "previousBestLapTime",
                json = previous?.let { TelemetryLogJsonAllowingSpecialFloatingPoint.encodeToString(it) },
            ),
        current =
            TelemetryLogJsonCurrentField(
                name = "bestLapTime",
                json = TelemetryLogJsonAllowingSpecialFloatingPoint.encodeToString(current),
            ),
        settingsJson = settings.toRawTelemetryLogJson(),
        observedAtMs = observedAtMs,
        finalStateJson = finalState.toRawTelemetryLogJson(),
    )

/**
 * ACE のフラッグ判定入力（[AceWindowsFlagData]）は判定ロジック（
 * [kurou.kodriver.domain.acewindows.usecase.DetermineAceWindowsFlagReadoutUseCase.determineFlag]）と
 * 共有しているため、フィールドを手動で選ばず [TelemetryLogJsonAllowingSpecialFloatingPoint] でシリアライズしてそのまま記録する。
 * これにより判定に使う入力が増えても記録側の更新漏れが構造的に起こらない。
 */
internal fun buildFlagTelemetryLogJson(
    state: AceWindowsNarratorState,
    previous: AceWindowsFlagData?,
    current: AceWindowsFlagData,
    settings: AceWindowsNarratorReadoutSettings,
    observedAtMs: Long,
    finalState: AceWindowsNarratorState,
): String =
    buildTelemetryLogJson(
        stateJson = state.toRawTelemetryLogJson(),
        previous =
            TelemetryLogJsonPreviousField(
                name = "previousFlag",
                json = previous?.let { TelemetryLogJsonAllowingSpecialFloatingPoint.encodeToString(it) },
            ),
        current =
            TelemetryLogJsonCurrentField(
                name = "flag",
                json = TelemetryLogJsonAllowingSpecialFloatingPoint.encodeToString(current),
            ),
        settingsJson = settings.toRawTelemetryLogJson(),
        observedAtMs = observedAtMs,
        finalStateJson = finalState.toRawTelemetryLogJson(),
    )

/**
 * ACE のタイヤカーカス温度判定入力（[AceWindowsTyreCarcassTemperatureData]）は判定ロジック（
 * [kurou.kodriver.domain.acewindows.usecase.DetermineAceWindowsTyreTemperatureReadoutUseCase.determineTyreTemperatureOverheat]）と
 * 共有しているため、フィールドを手動で選ばず [TelemetryLogJsonAllowingSpecialFloatingPoint] でシリアライズしてそのまま記録する。
 * これにより判定に使う入力が増えても記録側の更新漏れが構造的に起こらない。
 */
internal fun buildTyreTemperatureTelemetryLogJson(
    state: AceWindowsNarratorState,
    previous: AceWindowsTyreCarcassTemperatureData?,
    current: AceWindowsTyreCarcassTemperatureData,
    settings: AceWindowsNarratorReadoutSettings,
    observedAtMs: Long,
    finalState: AceWindowsNarratorState,
): String =
    buildTelemetryLogJson(
        stateJson = state.toRawTelemetryLogJson(),
        previous =
            TelemetryLogJsonPreviousField(
                name = "previousTyreCarcassTemperature",
                json =
                    previous?.let {
                        TelemetryLogJsonAllowingSpecialFloatingPoint.encodeToString(it)
                    },
            ),
        current =
            TelemetryLogJsonCurrentField(
                name = "tyreCarcassTemperature",
                json = TelemetryLogJsonAllowingSpecialFloatingPoint.encodeToString(current),
            ),
        settingsJson = settings.toRawTelemetryLogJson(),
        observedAtMs = observedAtMs,
        finalStateJson = finalState.toRawTelemetryLogJson(),
    )

/**
 * ACE のブレーキ温度判定入力（[AceWindowsBrakeTemperatureData]）は判定ロジック（
 * [kurou.kodriver.domain.acewindows.usecase.DetermineAceWindowsBrakeTemperatureReadoutUseCase.determineBrakeTemperatureOverheat]）と
 * 共有しているため、フィールドを手動で選ばず [TelemetryLogJsonAllowingSpecialFloatingPoint] でシリアライズしてそのまま記録する。
 * これにより判定に使う入力が増えても記録側の更新漏れが構造的に起こらない。
 */
internal fun buildBrakeTemperatureTelemetryLogJson(
    state: AceWindowsNarratorState,
    previous: AceWindowsBrakeTemperatureData?,
    current: AceWindowsBrakeTemperatureData,
    settings: AceWindowsNarratorReadoutSettings,
    observedAtMs: Long,
    finalState: AceWindowsNarratorState,
): String =
    buildTelemetryLogJson(
        stateJson = state.toRawTelemetryLogJson(),
        previous =
            TelemetryLogJsonPreviousField(
                name = "previousBrakeTemperature",
                json =
                    previous?.let {
                        TelemetryLogJsonAllowingSpecialFloatingPoint.encodeToString(it)
                    },
            ),
        current =
            TelemetryLogJsonCurrentField(
                name = "brakeTemperature",
                json = TelemetryLogJsonAllowingSpecialFloatingPoint.encodeToString(current),
            ),
        settingsJson = settings.toRawTelemetryLogJson(),
        observedAtMs = observedAtMs,
        finalStateJson = finalState.toRawTelemetryLogJson(),
    )

/**
 * ACE の車両接近判定入力（[AceWindowsVehicleApproachData]）は判定ロジック（
 * [kurou.kodriver.domain.acewindows.usecase.DetermineAceWindowsVehicleApproachReadoutUseCase.determineVehicleApproach]）と
 * 共有しているため、フィールドを手動で選ばず [TelemetryLogJsonAllowingSpecialFloatingPoint] でシリアライズしてそのまま記録する。
 * これにより判定に使う入力が増えても記録側の更新漏れが構造的に起こらない。
 */
internal fun buildVehicleApproachTelemetryLogJson(
    state: AceWindowsNarratorState,
    previous: AceWindowsVehicleApproachData?,
    current: AceWindowsVehicleApproachData,
    settings: AceWindowsNarratorReadoutSettings,
    observedAtMs: Long,
    finalState: AceWindowsNarratorState,
): String =
    buildTelemetryLogJson(
        stateJson = state.toRawTelemetryLogJson(),
        previous =
            TelemetryLogJsonPreviousField(
                name = "previousVehicleApproach",
                json = previous?.let { TelemetryLogJsonAllowingSpecialFloatingPoint.encodeToString(it) },
            ),
        current =
            TelemetryLogJsonCurrentField(
                name = "vehicleApproach",
                json = TelemetryLogJsonAllowingSpecialFloatingPoint.encodeToString(current),
            ),
        settingsJson = settings.toRawTelemetryLogJson(),
        observedAtMs = observedAtMs,
        finalStateJson = finalState.toRawTelemetryLogJson(),
    )

/**
 * ACE の FFB クリッピング判定入力（[AceWindowsFfbClippingData]）は判定ロジック（
 * [kurou.kodriver.domain.acewindows.usecase.DetermineAceWindowsFfbClippingReadoutUseCase.determineFfbClipping]）と
 * 共有しているため、フィールドを手動で選ばず [TelemetryLogJsonAllowingSpecialFloatingPoint] でシリアライズしてそのまま記録する。
 */
internal fun buildFfbClippingTelemetryLogJson(
    state: AceWindowsNarratorState,
    previous: AceWindowsFfbClippingData?,
    current: AceWindowsFfbClippingData,
    settings: AceWindowsNarratorReadoutSettings,
    observedAtMs: Long,
    finalState: AceWindowsNarratorState,
): String =
    buildTelemetryLogJson(
        stateJson = state.toRawTelemetryLogJson(),
        previous =
            TelemetryLogJsonPreviousField(
                name = "previousFfbClipping",
                json = previous?.let { TelemetryLogJsonAllowingSpecialFloatingPoint.encodeToString(it) },
            ),
        current =
            TelemetryLogJsonCurrentField(
                name = "ffbClipping",
                json = TelemetryLogJsonAllowingSpecialFloatingPoint.encodeToString(current),
            ),
        settingsJson = settings.toRawTelemetryLogJson(),
        observedAtMs = observedAtMs,
        finalStateJson = finalState.toRawTelemetryLogJson(),
    )
