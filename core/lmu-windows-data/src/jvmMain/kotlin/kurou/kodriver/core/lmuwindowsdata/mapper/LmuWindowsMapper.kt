package kurou.kodriver.core.lmuwindowsdata.mapper

import kurou.kodriver.domain.lmuwindows.model.LMU_WINDOWS_MAX_SCORING_VEHICLES
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsEngineData
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsFfbClippingData
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsFfbData
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsFuelData
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsFuelUnit
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsInputsData
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsPitState
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsPitStatusData
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsTelemetryData
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsVehicleData
import kurou.kodriver.domain.model.WheelIndex
import java.nio.ByteBuffer
import kotlin.time.Clock

/**
 * LMU 共有メモリ (LMU_WINDOWS_Data) の ByteBuffer を LmuWindowsTelemetryData に変換する。
 *
 * オフセットは LMU 共有メモリの Python ctypes 移植である
 * lmu_data.py の構造体レイアウト (_pack_=4) から算出。
 *
 * LMUObjectOut レイアウト:
 *   generic  (LMUGeneric)      : 332 bytes  → 先頭オフセット 0
 *   paths    (LMUPathData)     : 1300 bytes → 先頭オフセット 332
 *   scoring  (LMUScoringData)  : 126832 bytes → 先頭オフセット 1632
 *   telemetry (LMUTelemetryData): 196356 bytes → 先頭オフセット 128464
 *
 * LMUScoringInfo オフセット (1632 から, _pack_=4):
 *   mTrackName (c_char*64)     : +0
 *   mSession   (c_int)         : +64
 *   mCurrentET (c_double)      : +68
 *   mEndET     (c_double)      : +76
 *   mMaxLaps   (c_int)         : +84
 *   mNumVehicles (c_int)       : +104
 *
 * rF2VehicleScoring オフセット:
 *   mVehicles[104]             : 先頭オフセット 2192, stride=584
 *   mInPits                    : +198 (bool、ピットレーン走行中。リモート車両は不正確な場合あり)
 *   mBestLapTime               : +144
 *   mLastLapTime               : +168
 *   mIsPlayer                  : +196
 *   mVehicleClass (char[32])   : +200 （人間可読なクラス名。2026年12月時点の実測値: "GT3", "GTE", "LMP3", "LMP2", "LMP2_ELMS", "Hyper", "Innovative"）
 *   mLapStartET                : +256
 *   mPitState                  : +457 (uint8、0=なし,1=要求,2=入場中,3=停止中,4=出場中)
 *   mInGarageStall              : +507 (bool、正しいガレージストール内にいるか)
 *   mBestLapSector1            : +528
 *   mBestLapSector2            : +532
 *
 * LMUGeneric: FFBTorque (float) : +68 (events 64 bytes + gameVersion 4 bytes。単位・範囲は実機未確認)
 *
 * LMUTelemetryData オフセット (128464 から):
 *   [+0] activeVehicles (uint8)
 *   [+1] playerVehicleIdx (uint8)  ← プレイヤー車両インデックス
 *   [+2] playerHasVehicle (bool)
 *   [+4] telemInfo[104] (LMUVehicleTelemetry, stride=1888)
 *
 * LMUVehicleTelemetry 主要フィールドオフセット (車両先頭からの相対値):
 *   mLapNumber           : +20
 *   mElapsedTime         : +12
 *   mPos (Vec3)          : +160 (x), +168 (y), +176 (z)
 *   mLocalVel (Vec3)     : +184 (x), +192 (y), +200 (z)
 *   mGear                : +352
 *   mEngineRPM           : +356
 *   mUnfilteredThrottle  : +388
 *   mUnfilteredBrake     : +396
 *   mUnfilteredSteering  : +404
 *   mUnfilteredClutch    : +412
 *   mSteeringShaftTorque : +452 (double、rF2 の TelemInfoV01 レイアウトからの算出値。実機未確認)
 *   mFuel                : +524
 *   mEngineMaxRPM        : +532
 *   mFuelCapacity        : +608
 *   mWheels[4]           : +848 (LMUWheel, stride=260)
 *   mVirtualEnergy       : +776 (float, LMU固有。0.0-1.0の残量割合)
 *
 * LMUWheel 主要フィールドオフセット (ホイール先頭からの相対値):
 *   mBrakeTemp           : +24 (Kelvin)
 *   mPressure            : +120
 *   mTemperature[3]      : +128 (Kelvin, 中央値=+136)
 *   mWear                : +152
 *   mDetached            : +178 (bool、ホイールが外れているか)
 *   mTireCarcassTemperature : +204 (Kelvin)
 */
internal object LmuWindowsMapper {
    internal const val SCORING_BASE = 1632
    internal const val VEHICLE_SCORING_BASE = 2192
    internal const val VEHICLE_SCORING_STRIDE = 584

    private const val OFF_SCORING_SESSION = 64
    internal const val OFF_SCORING_NUM_VEHICLES = 104

    private const val OFF_SCORING_IN_PITS = 198
    internal const val OFF_SCORING_IS_PLAYER = 196
    internal const val OFF_SCORING_PLACE = 199
    private const val OFF_SCORING_VEHICLE_CLASS = 200
    private const val VEHICLE_CLASS_LENGTH = 32
    private const val OFF_SCORING_PIT_STATE = 457
    internal const val OFF_SCORING_IN_GARAGE_STALL = 507

    private const val TELEMETRY_BASE = 128464

    private const val OFF_ACTIVE_VEHICLES = 0
    private const val OFF_PLAYER_VEHICLE_IDX = 1
    private const val OFF_PLAYER_HAS_VEHICLE = 2
    private const val OFF_TELEM_INFO = 4
    private const val VEHICLE_STRIDE = 1888

    private const val OFF_ELAPSED_TIME = 12
    private const val OFF_POS_X = 160
    private const val OFF_POS_Y = 168
    private const val OFF_POS_Z = 176
    private const val OFF_LOCAL_VEL_X = 184
    private const val OFF_LOCAL_VEL_Y = 192
    private const val OFF_LOCAL_VEL_Z = 200
    private const val OFF_GEAR = 352
    private const val OFF_STEERING_SHAFT_TORQUE = 452
    private const val OFF_GENERIC_FFB_TORQUE = 68
    private const val OFF_ENGINE_RPM = 356
    private const val OFF_ENGINE_MAX_RPM = 532
    private const val OFF_UNFILTERED_THROTTLE = 388
    private const val OFF_UNFILTERED_BRAKE = 396
    private const val OFF_UNFILTERED_STEERING = 404
    private const val OFF_UNFILTERED_CLUTCH = 412
    private const val OFF_FUEL = 524
    private const val OFF_FUEL_CAPACITY = 608
    internal const val OFF_WHEELS = 848
    private const val OFF_VIRTUAL_ENERGY = 776

    internal const val WHEEL_STRIDE = 260

    fun map(buffer: ByteBuffer): LmuWindowsTelemetryData? {
        val vehicleBase = findPlayerVehicleBase(buffer) ?: return null
        // Telemetry と Scoring の車両順は別々に探索する。Scoring に自車がなければ走行データは返し、時刻系だけ0にする。
        val vehicleScoringBase = findPlayerVehicleScoringBase(buffer)

        return LmuWindowsTelemetryData(
            timestampMs = Clock.System.now().toEpochMilliseconds(),
            engine =
                LmuWindowsEngineData(
                    rpm = buffer.getDouble(vehicleBase + OFF_ENGINE_RPM),
                    maxRpm = buffer.getDouble(vehicleBase + OFF_ENGINE_MAX_RPM),
                    gear = buffer.getInt(vehicleBase + OFF_GEAR),
                ),
            inputs =
                LmuWindowsInputsData(
                    throttle = buffer.getDouble(vehicleBase + OFF_UNFILTERED_THROTTLE),
                    brake = buffer.getDouble(vehicleBase + OFF_UNFILTERED_BRAKE),
                    clutch = buffer.getDouble(vehicleBase + OFF_UNFILTERED_CLUTCH),
                    steering = buffer.getDouble(vehicleBase + OFF_UNFILTERED_STEERING),
                ),
            tyres = LmuWindowsTyreMapper.map(buffer, vehicleBase),
            fuel =
                LmuWindowsFuelData(
                    currentLiters = LmuWindowsFuelUnit(buffer.getDouble(vehicleBase + OFF_FUEL)),
                    capacityLiters = LmuWindowsFuelUnit(buffer.getDouble(vehicleBase + OFF_FUEL_CAPACITY)),
                ),
            timing = LmuWindowsTimingMapper.map(buffer, vehicleBase, vehicleScoringBase),
            vehicle =
                LmuWindowsVehicleData(
                    localVelocityX = buffer.getDouble(vehicleBase + OFF_LOCAL_VEL_X),
                    localVelocityY = buffer.getDouble(vehicleBase + OFF_LOCAL_VEL_Y),
                    localVelocityZ = buffer.getDouble(vehicleBase + OFF_LOCAL_VEL_Z),
                    positionX = buffer.getDouble(vehicleBase + OFF_POS_X),
                    positionY = buffer.getDouble(vehicleBase + OFF_POS_Y),
                    positionZ = buffer.getDouble(vehicleBase + OFF_POS_Z),
                ),
            ffb =
                LmuWindowsFfbData(
                    ffbTorque = buffer.getFloat(OFF_GENERIC_FFB_TORQUE),
                    steeringShaftTorque = buffer.getDouble(vehicleBase + OFF_STEERING_SHAFT_TORQUE),
                ),
        )
    }

    /** generic セグメントの FFBTorque を読む。プレイヤー車両の有無に依存しない。 */
    fun mapFfbClipping(buffer: ByteBuffer): LmuWindowsFfbClippingData =
        LmuWindowsFfbClippingData(ffbTorque = buffer.getFloat(OFF_GENERIC_FFB_TORQUE))

    /**
     * playerHasVehicle / activeVehicles / playerVehicleIdx を検証したうえで、プレイヤー車両の telemInfo 先頭オフセットを返す。
     * 自車がない場合（playerHasVehicle が false。このとき playerVehicleIdx が自車を指すとは限らない）や車両が存在しない場合は null を返す。
     */
    internal fun findPlayerVehicleBase(buffer: ByteBuffer): Int? {
        if (!readPlayerHasVehicle(buffer)) return null
        val activeVehicles = readActiveVehicleCount(buffer)
        val playerIdx = readPlayerVehicleIdx(buffer)
        if (activeVehicles == 0 || playerIdx >= activeVehicles) return null
        val vehicleBase = vehicleTelemetryBase(playerIdx)
        if (vehicleBase + VEHICLE_STRIDE > buffer.limit()) return null
        return vehicleBase
    }

    /** telemetry セグメントの activeVehicles (uint8) を返す。 */
    internal fun readActiveVehicleCount(buffer: ByteBuffer): Int =
        buffer.readUint8(TELEMETRY_BASE + OFF_ACTIVE_VEHICLES)

    /** telemetry セグメントの playerVehicleIdx (uint8) を返す。 */
    internal fun readPlayerVehicleIdx(buffer: ByteBuffer): Int =
        buffer.readUint8(TELEMETRY_BASE + OFF_PLAYER_VEHICLE_IDX)

    /** telemetry セグメントの playerHasVehicle (bool) を返す。 */
    internal fun readPlayerHasVehicle(buffer: ByteBuffer): Boolean =
        buffer.readUint8(TELEMETRY_BASE + OFF_PLAYER_HAS_VEHICLE) != 0

    /** プレイヤー車両の mElapsedTime を返す。不正なインデックスや未接続時は null を返す。 */
    internal fun readTelemetryElapsedTime(buffer: ByteBuffer): Double? {
        val vehicleBase = findPlayerVehicleBase(buffer) ?: return null
        return buffer.getDouble(vehicleBase + OFF_ELAPSED_TIME)
    }

    /** 指定した車両インデックスの telemInfo 先頭オフセットを返す（範囲チェックなし）。 */
    internal fun vehicleTelemetryBase(index: Int): Int = TELEMETRY_BASE + OFF_TELEM_INFO + index * VEHICLE_STRIDE

    /**
     * 共有メモリのバッファサイズから、telemInfo[] に格納されている車両数の上限を返す。
     * ヘッダーサイズは呼び出し元が要求する車両あたりのフィールド範囲（[headerSizePerVehicle]）から算出する。
     */
    internal fun maxVehicleCount(
        buffer: ByteBuffer,
        headerSizePerVehicle: Int,
    ): Int {
        val headerSize = vehicleTelemetryBase(0) + headerSizePerVehicle
        // headerSize は0台目の読み取り末尾なので、割り算の結果に0台目の分を足す。
        // 整数除算は0方向に切り捨てるため、不足している場合は先に除外する。
        return if (buffer.limit() < headerSize) 0 else (buffer.limit() - headerSize) / VEHICLE_STRIDE + 1
    }

    /** 指定オフセットの符号なし8bit整数 (uint8) を返す。 */
    private fun ByteBuffer.readUint8(offset: Int): Int = get(offset).toInt() and 0xFF

    /** プレイヤー車両のバーチャルエネルギー残量割合 (0.0-1.0) を返す。 */
    internal fun readVirtualEnergyRatio(
        buffer: ByteBuffer,
        vehicleBase: Int,
    ): Double = buffer.getFloat(vehicleBase + OFF_VIRTUAL_ENERGY).toDouble()

    /** Scoring の mSession (プラクティス・予選・レースなどのセッション種別) を返す。 */
    internal fun readSession(buffer: ByteBuffer): Int = buffer.getInt(SCORING_BASE + OFF_SCORING_SESSION)

    /**
     * プレイヤー車両の4輪ぶんについて、LMUWheel 構造体内の [field] を double として読み取る。
     *
     * 値の単位・意味はフィールドごとに異なるため、Celsius 変換や比率型へのラップは呼び出し側で行う
     * （[LmuWheelDoubleField] の各定数のコメントを参照）。
     */
    internal fun readWheelDoubles(
        buffer: ByteBuffer,
        vehicleBase: Int,
        field: LmuWheelDoubleField,
    ): Map<WheelIndex, Double> =
        WheelIndex.entries.associateWith { wheel ->
            val offset = vehicleBase + OFF_WHEELS + (wheel.ordinal * WHEEL_STRIDE)
            buffer.getDouble(offset + field.offset)
        }

    /** Scoring セグメントの mVehicleClass (char[32]) をトリムした文字列として返す。 */
    internal fun readVehicleClassName(
        buffer: ByteBuffer,
        vehicleScoringBase: Int,
    ): String {
        val bytes = ByteArray(VEHICLE_CLASS_LENGTH)
        for (i in 0 until VEHICLE_CLASS_LENGTH) {
            bytes[i] = buffer[vehicleScoringBase + OFF_SCORING_VEHICLE_CLASS + i]
        }
        val nullIndex = bytes.indexOf(0).let { if (it < 0) bytes.size else it }
        return String(bytes, 0, nullIndex, Charsets.US_ASCII)
    }

    /** Scoring セグメントのプレイヤー車両のピット状態 (mInPits / mPitState / mInGarageStall) を返す。 */
    internal fun readPitStatus(
        buffer: ByteBuffer,
        vehicleScoringBase: Int,
    ): LmuWindowsPitStatusData =
        LmuWindowsPitStatusData(
            inPits = buffer[vehicleScoringBase + OFF_SCORING_IN_PITS].toInt() != 0,
            pitState =
                LmuWindowsPitState.fromRaw(buffer[vehicleScoringBase + OFF_SCORING_PIT_STATE].toInt() and 0xFF),
            inGarageStall = buffer[vehicleScoringBase + OFF_SCORING_IN_GARAGE_STALL].toInt() != 0,
        )

    internal fun findPlayerVehicleScoringBase(buffer: ByteBuffer): Int? {
        val vehicleCount =
            buffer
                .getInt(SCORING_BASE + OFF_SCORING_NUM_VEHICLES)
                .coerceIn(0, LMU_WINDOWS_MAX_SCORING_VEHICLES)
        for (index in 0 until vehicleCount) {
            val vehicleBase = VEHICLE_SCORING_BASE + index * VEHICLE_SCORING_STRIDE
            if (buffer[vehicleBase + OFF_SCORING_IS_PLAYER].toInt() != 0) {
                return vehicleBase
            }
        }
        return null
    }
}

/**
 * [LmuWindowsMapper.readWheelDoubles] で読み取る LMUWheel 構造体内の double フィールド。
 *
 * [offset] は LMUWheel 先頭からの相対オフセット（[LmuWindowsMapper] のクラスコメント参照）。
 */
internal enum class LmuWheelDoubleField(
    val offset: Int,
) {
    /** mBrakeTemp。単位は Kelvin。 */
    BRAKE_TEMPERATURE(24),

    /** mWear。残タイヤ溝割合（0.0-1.0）。 */
    WEAR(152),

    /** mTireCarcassTemperature。単位は Kelvin。 */
    CARCASS_TEMPERATURE(204),
}
