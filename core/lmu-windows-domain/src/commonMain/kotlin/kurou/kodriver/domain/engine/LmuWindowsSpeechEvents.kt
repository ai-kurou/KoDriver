package kurou.kodriver.domain.engine

import kurou.kodriver.domain.lmuwindows.model.LMU_WINDOWS_BLUE_FLAG_READOUT_TEXT_DEFAULT
import kurou.kodriver.domain.lmuwindows.model.LMU_WINDOWS_BRAKE_TEMPERATURE_READOUT_TEXT_DEFAULT
import kurou.kodriver.domain.lmuwindows.model.LMU_WINDOWS_BRAKE_WEAR_READOUT_TEXT_DEFAULT
import kurou.kodriver.domain.lmuwindows.model.LMU_WINDOWS_CHECKERED_FLAG_READOUT_TEXT_DEFAULT
import kurou.kodriver.domain.lmuwindows.model.LMU_WINDOWS_FFB_CLIPPING_READOUT_TEXT_DEFAULT
import kurou.kodriver.domain.lmuwindows.model.LMU_WINDOWS_FULL_COURSE_YELLOW_FLAG_READOUT_TEXT_DEFAULT
import kurou.kodriver.domain.lmuwindows.model.LMU_WINDOWS_MY_BEST_LAP_READOUT_TEXT_DEFAULT
import kurou.kodriver.domain.lmuwindows.model.LMU_WINDOWS_RED_FLAG_READOUT_TEXT_DEFAULT
import kurou.kodriver.domain.lmuwindows.model.LMU_WINDOWS_REMAINING_FUEL_READOUT_TEXT_DEFAULT
import kurou.kodriver.domain.lmuwindows.model.LMU_WINDOWS_REMAINING_VIRTUAL_ENERGY_READOUT_TEXT_DEFAULT
import kurou.kodriver.domain.lmuwindows.model.LMU_WINDOWS_SECTOR_YELLOW_FLAG_READOUT_TEXT_DEFAULT
import kurou.kodriver.domain.lmuwindows.model.LMU_WINDOWS_TYRE_TEMPERATURE_LOW_READOUT_TEXT_DEFAULT
import kurou.kodriver.domain.lmuwindows.model.LMU_WINDOWS_TYRE_TEMPERATURE_OVERHEAT_READOUT_TEXT_DEFAULT
import kurou.kodriver.domain.lmuwindows.model.LMU_WINDOWS_TYRE_WEAR_READOUT_TEXT_DEFAULT
import kurou.kodriver.domain.lmuwindows.model.LMU_WINDOWS_VEHICLE_APPROACH_START_LEFT_READOUT_TEXT_DEFAULT
import kurou.kodriver.domain.lmuwindows.model.LMU_WINDOWS_VEHICLE_APPROACH_START_RIGHT_READOUT_TEXT_DEFAULT
import kurou.kodriver.domain.lmuwindows.model.LMU_WINDOWS_VEHICLE_APPROACH_SUSTAINED_LEFT_READOUT_TEXT_DEFAULT
import kurou.kodriver.domain.lmuwindows.model.LMU_WINDOWS_VEHICLE_APPROACH_SUSTAINED_RIGHT_READOUT_TEXT_DEFAULT
import kurou.kodriver.domain.lmuwindows.model.LMU_WINDOWS_VEHICLE_APPROACH_THREE_WIDE_READOUT_TEXT_DEFAULT
import kurou.kodriver.domain.lmuwindows.model.LMU_WINDOWS_VEHICLE_DAMAGE_OVERHEAT_READOUT_TEXT_DEFAULT
import kurou.kodriver.domain.lmuwindows.model.LMU_WINDOWS_VEHICLE_DAMAGE_PART_DETACHED_READOUT_TEXT_DEFAULT
import kurou.kodriver.domain.lmuwindows.model.LMU_WINDOWS_VEHICLE_DAMAGE_TYRE_DETACHED_READOUT_TEXT_DEFAULT
import kurou.kodriver.domain.lmuwindows.model.PitTimingSource
import kurou.kodriver.domain.lmuwindows.model.defaultLmuWindowsPitTimingReadoutText
import kurou.kodriver.domain.lmuwindows.model.formatLmuWindowsBrakeOverheatReadoutText
import kurou.kodriver.domain.lmuwindows.model.formatLmuWindowsBrakeWearWarningReadoutText
import kurou.kodriver.domain.lmuwindows.model.formatLmuWindowsMyBestLapReadoutText
import kurou.kodriver.domain.lmuwindows.model.formatLmuWindowsRemainingFuelReadoutText
import kurou.kodriver.domain.lmuwindows.model.formatLmuWindowsRemainingVirtualEnergyReadoutText
import kurou.kodriver.domain.lmuwindows.model.formatLmuWindowsTyreLowReadoutText
import kurou.kodriver.domain.lmuwindows.model.formatLmuWindowsTyreOverheatReadoutText
import kurou.kodriver.domain.lmuwindows.model.formatLmuWindowsTyreWearWarningReadoutText
import kurou.kodriver.domain.model.LmuWindowsReadoutItemKey
import kurou.kodriver.domain.model.WheelIndex

/** LMU 由来の読み上げイベントを識別する共通マーカー。自由文言経路で本文を扱うため [ReadoutTextEvent] の契約を持つ。 */
public sealed interface LmuWindowsSpeechEvent : ReadoutTextEvent

/** LMU の全5種類のフラッグ読み上げイベント。保存文言の解決を網羅的に扱う。 */
public sealed interface LmuWindowsFlagSpeechEvent : LmuWindowsSpeechEvent

/** LMU の車両接近開始・継続の読み上げイベント。 */
public sealed interface LmuWindowsVehicleApproachSpeechEvent : LmuWindowsSpeechEvent

/** LMU の車両故障の読み上げイベント。 */
public sealed interface LmuWindowsVehicleDamageSpeechEvent : LmuWindowsSpeechEvent

/** LMU の閾値や温度を文言に埋め込む警告イベント。 */
public sealed interface LmuWindowsThresholdWarningSpeechEvent : LmuWindowsSpeechEvent

public data class LmuWindowsCarLeft(
    override val resolvedText: String? = null,
) : LmuWindowsVehicleApproachSpeechEvent {
    override val readoutItemKey: LmuWindowsReadoutItemKey.VehicleApproach.Root =
        LmuWindowsReadoutItemKey.VehicleApproach.Root
    override val narratedText: String = LMU_WINDOWS_VEHICLE_APPROACH_START_LEFT_READOUT_TEXT_DEFAULT

    override fun withResolvedText(text: String): LmuWindowsCarLeft = copy(resolvedText = text)
}

public data class LmuWindowsCarRight(
    override val resolvedText: String? = null,
) : LmuWindowsVehicleApproachSpeechEvent {
    override val readoutItemKey: LmuWindowsReadoutItemKey.VehicleApproach.Root =
        LmuWindowsReadoutItemKey.VehicleApproach.Root
    override val narratedText: String = LMU_WINDOWS_VEHICLE_APPROACH_START_RIGHT_READOUT_TEXT_DEFAULT

    override fun withResolvedText(text: String): LmuWindowsCarRight = copy(resolvedText = text)
}

public data class LmuWindowsCarLeftSustained(
    override val resolvedText: String? = null,
) : LmuWindowsVehicleApproachSpeechEvent {
    override val readoutItemKey: LmuWindowsReadoutItemKey.VehicleApproach.Root =
        LmuWindowsReadoutItemKey.VehicleApproach.Root
    override val narratedText: String = LMU_WINDOWS_VEHICLE_APPROACH_SUSTAINED_LEFT_READOUT_TEXT_DEFAULT

    override fun withResolvedText(text: String): LmuWindowsCarLeftSustained = copy(resolvedText = text)
}

public data class LmuWindowsCarRightSustained(
    override val resolvedText: String? = null,
) : LmuWindowsVehicleApproachSpeechEvent {
    override val readoutItemKey: LmuWindowsReadoutItemKey.VehicleApproach.Root =
        LmuWindowsReadoutItemKey.VehicleApproach.Root
    override val narratedText: String = LMU_WINDOWS_VEHICLE_APPROACH_SUSTAINED_RIGHT_READOUT_TEXT_DEFAULT

    override fun withResolvedText(text: String): LmuWindowsCarRightSustained = copy(resolvedText = text)
}

public data class LmuWindowsThreeWide(
    override val resolvedText: String? = null,
) : LmuWindowsVehicleApproachSpeechEvent {
    override val readoutItemKey: LmuWindowsReadoutItemKey.VehicleApproach.Root =
        LmuWindowsReadoutItemKey.VehicleApproach.Root
    override val narratedText: String = LMU_WINDOWS_VEHICLE_APPROACH_THREE_WIDE_READOUT_TEXT_DEFAULT

    override fun withResolvedText(text: String): LmuWindowsThreeWide = copy(resolvedText = text)
}

public data class LmuWindowsBlueFlag(
    override val resolvedText: String? = null,
) : LmuWindowsFlagSpeechEvent {
    override val readoutItemKey: LmuWindowsReadoutItemKey.Flag.Root = LmuWindowsReadoutItemKey.Flag.Root
    override val narratedText: String = LMU_WINDOWS_BLUE_FLAG_READOUT_TEXT_DEFAULT

    override fun withResolvedText(text: String): LmuWindowsBlueFlag = copy(resolvedText = text)
}

public data class LmuWindowsYellowFlag(
    override val resolvedText: String? = null,
) : LmuWindowsFlagSpeechEvent {
    override val readoutItemKey: LmuWindowsReadoutItemKey.Flag.Root = LmuWindowsReadoutItemKey.Flag.Root
    override val narratedText: String = LMU_WINDOWS_SECTOR_YELLOW_FLAG_READOUT_TEXT_DEFAULT

    override fun withResolvedText(text: String): LmuWindowsYellowFlag = copy(resolvedText = text)
}

public data class LmuWindowsFullCourseYellow(
    override val resolvedText: String? = null,
) : LmuWindowsFlagSpeechEvent {
    override val readoutItemKey: LmuWindowsReadoutItemKey.Flag.Root = LmuWindowsReadoutItemKey.Flag.Root
    override val narratedText: String = LMU_WINDOWS_FULL_COURSE_YELLOW_FLAG_READOUT_TEXT_DEFAULT

    override fun withResolvedText(text: String): LmuWindowsFullCourseYellow = copy(resolvedText = text)
}

public data class LmuWindowsRedFlag(
    override val resolvedText: String? = null,
) : LmuWindowsFlagSpeechEvent {
    override val readoutItemKey: LmuWindowsReadoutItemKey.Flag.Root = LmuWindowsReadoutItemKey.Flag.Root
    override val narratedText: String = LMU_WINDOWS_RED_FLAG_READOUT_TEXT_DEFAULT

    override fun withResolvedText(text: String): LmuWindowsRedFlag = copy(resolvedText = text)
}

public data class LmuWindowsCheckeredFlag(
    override val resolvedText: String? = null,
) : LmuWindowsFlagSpeechEvent {
    override val readoutItemKey: LmuWindowsReadoutItemKey.Flag.Root = LmuWindowsReadoutItemKey.Flag.Root
    override val narratedText: String = LMU_WINDOWS_CHECKERED_FLAG_READOUT_TEXT_DEFAULT

    override fun withResolvedText(text: String): LmuWindowsCheckeredFlag = copy(resolvedText = text)
}

public data class LmuWindowsOverheating(
    override val resolvedText: String? = null,
) : LmuWindowsVehicleDamageSpeechEvent {
    override val readoutItemKey: LmuWindowsReadoutItemKey.VehicleDamage.Root =
        LmuWindowsReadoutItemKey.VehicleDamage.Root
    override val narratedText: String = LMU_WINDOWS_VEHICLE_DAMAGE_OVERHEAT_READOUT_TEXT_DEFAULT

    override fun withResolvedText(text: String): LmuWindowsOverheating = copy(resolvedText = text)
}

public data class LmuWindowsPartDetached(
    override val resolvedText: String? = null,
) : LmuWindowsVehicleDamageSpeechEvent {
    override val readoutItemKey: LmuWindowsReadoutItemKey.VehicleDamage.Root =
        LmuWindowsReadoutItemKey.VehicleDamage.Root
    override val narratedText: String = LMU_WINDOWS_VEHICLE_DAMAGE_PART_DETACHED_READOUT_TEXT_DEFAULT

    override fun withResolvedText(text: String): LmuWindowsPartDetached = copy(resolvedText = text)
}

public data class LmuWindowsTyreDetached(
    override val resolvedText: String? = null,
) : LmuWindowsVehicleDamageSpeechEvent {
    override val readoutItemKey: LmuWindowsReadoutItemKey.VehicleDamage.Root =
        LmuWindowsReadoutItemKey.VehicleDamage.Root
    override val narratedText: String = LMU_WINDOWS_VEHICLE_DAMAGE_TYRE_DETACHED_READOUT_TEXT_DEFAULT

    override fun withResolvedText(text: String): LmuWindowsTyreDetached = copy(resolvedText = text)
}

/**
 * タイヤ過熱警告。[celsius] は判定時の全輪の最高カーカス温度を整数に丸めた摂氏温度。
 * [resolvedText] は判定時に解決済みの読み上げ文言。キュー待機中に設定が変わってもログと発話内容を一致させる。
 */
public data class LmuWindowsTyreOverheat(
    val celsius: Int,
    val wheel: WheelIndex,
    override val resolvedText: String? = null,
) : LmuWindowsThresholdWarningSpeechEvent {
    override val readoutItemKey: LmuWindowsReadoutItemKey.TyreTemperature.Root =
        LmuWindowsReadoutItemKey.TyreTemperature.Root
    override val narratedText: String =
        formatLmuWindowsTyreOverheatReadoutText(
            LMU_WINDOWS_TYRE_TEMPERATURE_OVERHEAT_READOUT_TEXT_DEFAULT,
            wheel,
            celsius,
        )

    override fun withResolvedText(text: String): LmuWindowsTyreOverheat = copy(resolvedText = text)
}

/**
 * タイヤ低温警告。[celsius] は判定時に最も低温だった輪のカーカス温度を整数に丸めた摂氏温度、[wheel] はその輪。
 * [resolvedText] は判定時に解決済みの読み上げ文言。キュー待機中に設定が変わってもログと発話内容を一致させる。
 */
public data class LmuWindowsTyreLow(
    val celsius: Int,
    val wheel: WheelIndex,
    override val resolvedText: String? = null,
) : LmuWindowsThresholdWarningSpeechEvent {
    override val readoutItemKey: LmuWindowsReadoutItemKey.TyreTemperature.Root =
        LmuWindowsReadoutItemKey.TyreTemperature.Root
    override val narratedText: String =
        formatLmuWindowsTyreLowReadoutText(
            LMU_WINDOWS_TYRE_TEMPERATURE_LOW_READOUT_TEXT_DEFAULT,
            wheel,
            celsius,
        )

    override fun withResolvedText(text: String): LmuWindowsTyreLow = copy(resolvedText = text)
}

/**
 * タイヤ摩耗警告。[percent] は判定時に最も摩耗していた輪の実測残存率（%、四捨五入）、[wheel] はその輪。
 * [resolvedText] は判定時に解決済みの読み上げ文言。キュー待機中に設定が変わっても、ログと発話内容を一致させるために使う。
 */
public data class LmuWindowsTyreWearWarning(
    val percent: Int,
    val wheel: WheelIndex,
    override val resolvedText: String? = null,
) : LmuWindowsThresholdWarningSpeechEvent {
    override val readoutItemKey: LmuWindowsReadoutItemKey.TyreWear.Root = LmuWindowsReadoutItemKey.TyreWear.Root
    override val narratedText: String =
        formatLmuWindowsTyreWearWarningReadoutText(
            LMU_WINDOWS_TYRE_WEAR_READOUT_TEXT_DEFAULT,
            wheel,
            percent,
        )

    override fun withResolvedText(text: String): LmuWindowsTyreWearWarning = copy(resolvedText = text)
}

/**
 * ブレーキ過熱警告。[celsius] は判定時点の全輪の最高ブレーキ温度（整数℃）、[wheel] はその輪。
 * [resolvedText] は判定時に解決済みの文言。キュー待機中もログと発話を一致させる。
 */
public data class LmuWindowsBrakeOverheat(
    val celsius: Int,
    val wheel: WheelIndex,
    override val resolvedText: String? = null,
) : LmuWindowsThresholdWarningSpeechEvent {
    override val readoutItemKey: LmuWindowsReadoutItemKey.BrakeTemperature.Root =
        LmuWindowsReadoutItemKey.BrakeTemperature.Root
    override val narratedText: String =
        formatLmuWindowsBrakeOverheatReadoutText(
            LMU_WINDOWS_BRAKE_TEMPERATURE_READOUT_TEXT_DEFAULT,
            wheel,
            celsius,
        )

    override fun withResolvedText(text: String): LmuWindowsBrakeOverheat = copy(resolvedText = text)
}

/**
 * ブレーキ残量警告。[percent] は判定時に最も摩耗していた輪の実測残量（%、四捨五入）、[wheel] はその輪。
 * [resolvedText] は判定時に解決済みの文言。キュー待機中もログと発話を一致させる。
 */
public data class LmuWindowsBrakeWearLow(
    val percent: Int,
    val wheel: WheelIndex,
    override val resolvedText: String? = null,
) : LmuWindowsThresholdWarningSpeechEvent {
    override val readoutItemKey: LmuWindowsReadoutItemKey.BrakeWear.Root = LmuWindowsReadoutItemKey.BrakeWear.Root
    override val narratedText: String =
        formatLmuWindowsBrakeWearWarningReadoutText(
            LMU_WINDOWS_BRAKE_WEAR_READOUT_TEXT_DEFAULT,
            wheel,
            percent,
        )

    override fun withResolvedText(text: String): LmuWindowsBrakeWearLow = copy(resolvedText = text)
}

/**
 * バーチャルエネルギー残量警告。[percent] は実際の残量ではなく設定した閾値（%）。
 * [resolvedText] は判定時に解決済みの読み上げ文言。キュー待機中に設定が変わっても、ログと発話内容を一致させるために使う。
 */
public data class LmuWindowsRemainingVirtualEnergyWarning(
    val percent: Int,
    override val resolvedText: String? = null,
) : LmuWindowsThresholdWarningSpeechEvent {
    override val readoutItemKey: LmuWindowsReadoutItemKey.RemainingVirtualEnergy.Root =
        LmuWindowsReadoutItemKey.RemainingVirtualEnergy.Root
    override val narratedText: String =
        formatLmuWindowsRemainingVirtualEnergyReadoutText(
            LMU_WINDOWS_REMAINING_VIRTUAL_ENERGY_READOUT_TEXT_DEFAULT,
            percent,
        )

    override fun withResolvedText(text: String): LmuWindowsRemainingVirtualEnergyWarning = copy(resolvedText = text)
}

public data class LmuWindowsRemainingFuelWarning(
    val percent: Int,
    override val resolvedText: String? = null,
) : LmuWindowsThresholdWarningSpeechEvent {
    override val readoutItemKey: LmuWindowsReadoutItemKey.RemainingFuel.Root =
        LmuWindowsReadoutItemKey.RemainingFuel.Root
    override val narratedText: String =
        formatLmuWindowsRemainingFuelReadoutText(LMU_WINDOWS_REMAINING_FUEL_READOUT_TEXT_DEFAULT, percent)

    override fun withResolvedText(text: String): LmuWindowsRemainingFuelWarning = copy(resolvedText = text)
}

/** LMU の FFB クリッピング発生を知らせるイベント。文言は利用者が編集でき、未解決時の既定は [LMU_WINDOWS_FFB_CLIPPING_READOUT_TEXT_DEFAULT]。 */
public data class LmuWindowsFfbClipping(
    override val resolvedText: String? = null,
) : LmuWindowsSpeechEvent {
    override val readoutItemKey: LmuWindowsReadoutItemKey.FfbClipping.Root = LmuWindowsReadoutItemKey.FfbClipping.Root
    override val narratedText: String = LMU_WINDOWS_FFB_CLIPPING_READOUT_TEXT_DEFAULT

    override fun withResolvedText(text: String): LmuWindowsFfbClipping = copy(resolvedText = text)
}

public data class LmuWindowsMyBestLap(
    val lapTimeMs: Long,
    override val resolvedText: String? = null,
) : LmuWindowsSpeechEvent {
    override val readoutItemKey: LmuWindowsReadoutItemKey.MyBestLap.Root = LmuWindowsReadoutItemKey.MyBestLap.Root
    override val narratedText: String =
        formatLmuWindowsMyBestLapReadoutText(LMU_WINDOWS_MY_BEST_LAP_READOUT_TEXT_DEFAULT, lapTimeMs)

    override fun withResolvedText(text: String): LmuWindowsMyBestLap = copy(resolvedText = text)
}

/**
 * LMU のバーチャルエネルギーまたはタイヤ摩耗から推定したピット目安周回数を読み上げるイベント。
 * [narratedText] はログ用の既定文言。実際の読み上げ文言はソースごとの設定値から取得する。
 */
public data class LmuWindowsPitTimingWarning(
    val laps: Int,
    val source: PitTimingSource,
    override val resolvedText: String? = null,
) : LmuWindowsSpeechEvent {
    override val readoutItemKey: LmuWindowsReadoutItemKey.PitTiming.Root = LmuWindowsReadoutItemKey.PitTiming.Root
    override val narratedText: String = defaultLmuWindowsPitTimingReadoutText(source, laps)

    override fun withResolvedText(text: String): LmuWindowsPitTimingWarning = copy(resolvedText = text)
}

/** セット内の項目を保存順に連結した手動読み上げイベント。 */
public data class LmuWindowsManualReadoutText(
    override val readoutItemKey: LmuWindowsReadoutItemKey,
    val text: String,
    override val resolvedText: String? = null,
) : LmuWindowsSpeechEvent {
    override val narratedText: String = resolvedText ?: text

    override fun withResolvedText(text: String): LmuWindowsManualReadoutText = copy(resolvedText = text)
}
