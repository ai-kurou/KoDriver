package kurou.kodriver.domain.acrwindows.model

import kurou.kodriver.domain.model.PressureKpa
import kurou.kodriver.domain.model.pressureKpaFromPsi

/** ACR (Assetto Corsa Rally) のタイヤ空気圧低下警告の閾値のデフォルト値（画面・読み上げは psi、保持は kPa）。 */
public val ACR_WINDOWS_TYRE_PRESSURE_LOW_THRESHOLD_KPA_DEFAULT: PressureKpa = pressureKpaFromPsi(26.0)

/** ACR (Assetto Corsa Rally) のタイヤ空気圧低下警告の閾値スライダーの下限。 */
public val ACR_WINDOWS_TYRE_PRESSURE_LOW_THRESHOLD_KPA_MIN: PressureKpa = pressureKpaFromPsi(15.0)

/** ACR (Assetto Corsa Rally) のタイヤ空気圧低下警告の閾値スライダーの上限。 */
public val ACR_WINDOWS_TYRE_PRESSURE_LOW_THRESHOLD_KPA_MAX: PressureKpa = pressureKpaFromPsi(29.0)

/** ACR (Assetto Corsa Rally) のタイヤ空気圧上昇警告の閾値のデフォルト値（画面・読み上げは psi、保持は kPa）。 */
public val ACR_WINDOWS_TYRE_PRESSURE_HIGH_THRESHOLD_KPA_DEFAULT: PressureKpa = pressureKpaFromPsi(35.0)

/** ACR (Assetto Corsa Rally) のタイヤ空気圧上昇警告の閾値スライダーの下限。低下警告の上限より大きくする。 */
public val ACR_WINDOWS_TYRE_PRESSURE_HIGH_THRESHOLD_KPA_MIN: PressureKpa = pressureKpaFromPsi(30.0)

/** ACR (Assetto Corsa Rally) のタイヤ空気圧上昇警告の閾値スライダーの上限。 */
public val ACR_WINDOWS_TYRE_PRESSURE_HIGH_THRESHOLD_KPA_MAX: PressureKpa = pressureKpaFromPsi(44.0)

/** ACR (Assetto Corsa Rally) のタイヤ空気圧警告文言の psi 値プレースホルダー。 */
public const val ACR_WINDOWS_TYRE_PRESSURE_PSI_PLACEHOLDER: String = "{psi}"

/** 単位を kPa にしていたときに保存した文言の値プレースホルダー。[ACR_WINDOWS_TYRE_PRESSURE_PSI_PLACEHOLDER] と同じく psi の値に置き換える。 */
internal const val ACR_WINDOWS_TYRE_PRESSURE_LEGACY_KPA_PLACEHOLDER: String = "{kpa}"

/** ACR (Assetto Corsa Rally) のタイヤ空気圧警告文言の輪名プレースホルダー。 */
public const val ACR_WINDOWS_TYRE_PRESSURE_WHEEL_PLACEHOLDER: String = "{wheel}"

/** ACR (Assetto Corsa Rally) のタイヤ空気圧低下警告の読み上げ文言のデフォルト値。 */
public const val ACR_WINDOWS_TYRE_PRESSURE_LOW_READOUT_TEXT_DEFAULT: String = "タイヤ空気圧低下 {wheel} {psi}PSI"

/** ACR (Assetto Corsa Rally) のタイヤ空気圧上昇警告の読み上げ文言のデフォルト値。 */
public const val ACR_WINDOWS_TYRE_PRESSURE_HIGH_READOUT_TEXT_DEFAULT: String = "タイヤ空気圧上昇 {wheel} {psi}PSI"

/** ACR (Assetto Corsa Rally) の手動読み上げ「タイヤ空気圧」の読み上げ文言のデフォルト値。{wheel} は最も空気圧が低い輪、{psi} はその空気圧に置き換わる。 */
internal const val ACR_WINDOWS_MANUAL_READOUT_TYRE_PRESSURE_TEXT_DEFAULT: String = "{wheel}のタイヤ空気圧は{psi}PSI"
