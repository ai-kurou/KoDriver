package kurou.kodriver.domain.lmuwindows.model

/** LMU の FFB クリッピング発生時に読み上げる既定文言。 */
public const val LMU_WINDOWS_FFB_CLIPPING_READOUT_TEXT_DEFAULT: String = "FFBクリッピング"

/** 手動読み上げの FFB 出力の文言に入る、出力値の絶対値（％）のプレースホルダー。 */
internal const val LMU_WINDOWS_FFB_OUTPUT_PERCENT_PLACEHOLDER = "{percent}"

/** LMU の手動読み上げで使う FFB 出力の既定文言。100％以上はクリッピングを表す。 */
internal const val LMU_WINDOWS_MANUAL_READOUT_FFB_CLIPPING_TEXT_DEFAULT = "FFB出力は{percent}%"
