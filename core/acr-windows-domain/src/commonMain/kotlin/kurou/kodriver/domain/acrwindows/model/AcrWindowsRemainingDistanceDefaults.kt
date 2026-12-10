package kurou.kodriver.domain.acrwindows.model

private const val METERS_PER_KILOMETER = 1000

/** ステージの残り距離がこの値以下になったときに1回読み上げる既定の距離（メートル）。 */
public const val ACR_WINDOWS_REMAINING_DISTANCE_METERS_DEFAULT: Int = 1000

/** 残り距離の読み上げ距離として設定できる最小値（メートル）。 */
public const val ACR_WINDOWS_REMAINING_DISTANCE_METERS_MIN: Int = 500

/** 残り距離の読み上げ距離として設定できる最大値（メートル）。 */
public const val ACR_WINDOWS_REMAINING_DISTANCE_METERS_MAX: Int = 5000

/** 残り距離の読み上げ距離を調整するときの刻み幅（メートル）。 */
public const val ACR_WINDOWS_REMAINING_DISTANCE_METERS_STEP: Int = 100

/** 残り距離の読み上げ文言。キロメートルで割り切れるときはキロ単位、それ以外はメートル単位で読む。 */
public fun formatAcrWindowsRemainingDistanceReadoutText(meters: Int): String =
    if (meters % METERS_PER_KILOMETER == 0) {
        "残り${meters / METERS_PER_KILOMETER}キロです"
    } else {
        "残り${meters}メートルです"
    }
