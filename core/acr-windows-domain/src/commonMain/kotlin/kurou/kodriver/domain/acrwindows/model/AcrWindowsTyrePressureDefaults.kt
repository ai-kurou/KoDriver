package kurou.kodriver.domain.acrwindows.model

import kurou.kodriver.domain.model.PressureKpa

/** ACR (Assetto Corsa Rally) のタイヤ空気圧低下警告の閾値（kPa）のデフォルト値。 */
public val ACR_WINDOWS_TYRE_PRESSURE_LOW_THRESHOLD_KPA_DEFAULT: PressureKpa = PressureKpa(180.0)

/** ACR (Assetto Corsa Rally) のタイヤ空気圧低下警告の閾値スライダーの下限（kPa）。 */
public val ACR_WINDOWS_TYRE_PRESSURE_LOW_THRESHOLD_KPA_MIN: PressureKpa = PressureKpa(100.0)

/** ACR (Assetto Corsa Rally) のタイヤ空気圧低下警告の閾値スライダーの上限（kPa）。 */
public val ACR_WINDOWS_TYRE_PRESSURE_LOW_THRESHOLD_KPA_MAX: PressureKpa = PressureKpa(200.0)

/** ACR (Assetto Corsa Rally) のタイヤ空気圧上昇警告の閾値（kPa）のデフォルト値。 */
public val ACR_WINDOWS_TYRE_PRESSURE_HIGH_THRESHOLD_KPA_DEFAULT: PressureKpa = PressureKpa(240.0)

/** ACR (Assetto Corsa Rally) のタイヤ空気圧上昇警告の閾値スライダーの下限（kPa）。低下警告の上限より大きくする。 */
public val ACR_WINDOWS_TYRE_PRESSURE_HIGH_THRESHOLD_KPA_MIN: PressureKpa = PressureKpa(210.0)

/** ACR (Assetto Corsa Rally) のタイヤ空気圧上昇警告の閾値スライダーの上限（kPa）。 */
public val ACR_WINDOWS_TYRE_PRESSURE_HIGH_THRESHOLD_KPA_MAX: PressureKpa = PressureKpa(300.0)

/** ACR (Assetto Corsa Rally) のタイヤ空気圧警告文言の kPa 値プレースホルダー。 */
public const val ACR_WINDOWS_TYRE_PRESSURE_KPA_PLACEHOLDER: String = "{kpa}"

/** ACR (Assetto Corsa Rally) のタイヤ空気圧警告文言の輪名プレースホルダー。 */
public const val ACR_WINDOWS_TYRE_PRESSURE_WHEEL_PLACEHOLDER: String = "{wheel}"

/** ACR (Assetto Corsa Rally) のタイヤ空気圧低下警告の読み上げ文言のデフォルト値。 */
public const val ACR_WINDOWS_TYRE_PRESSURE_LOW_READOUT_TEXT_DEFAULT: String = "タイヤ空気圧低下 {wheel} {kpa}キロパスカル"

/** ACR (Assetto Corsa Rally) のタイヤ空気圧上昇警告の読み上げ文言のデフォルト値。 */
public const val ACR_WINDOWS_TYRE_PRESSURE_HIGH_READOUT_TEXT_DEFAULT: String = "タイヤ空気圧上昇 {wheel} {kpa}キロパスカル"

/** ACR (Assetto Corsa Rally) の手動読み上げ「タイヤ空気圧」の読み上げ文言のデフォルト値。{wheel} は最も空気圧が低い輪、{kpa} はその空気圧に置き換わる。 */
internal const val ACR_WINDOWS_MANUAL_READOUT_TYRE_PRESSURE_TEXT_DEFAULT: String = "{wheel}のタイヤ空気圧は{kpa}キロパスカル"
