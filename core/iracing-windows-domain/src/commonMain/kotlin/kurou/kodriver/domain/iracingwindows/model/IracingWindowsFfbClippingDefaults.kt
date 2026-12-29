package kurou.kodriver.domain.iracingwindows.model

/** iRacing の FFB クリッピング発生時に読み上げる既定文言。 */
public const val IRACING_WINDOWS_FFB_CLIPPING_READOUT_TEXT_DEFAULT: String = "FFBクリッピング"

/** 手動読み上げの FFB 出力の文言で、現在の FFB 出力（%）に置き換えるトークン。 */
public const val IRACING_WINDOWS_FFB_OUTPUT_PERCENT_PLACEHOLDER: String = "{percent}"

/** 手動読み上げの FFB 出力の既定文言。 */
internal const val IRACING_WINDOWS_MANUAL_READOUT_FFB_CLIPPING_TEXT_DEFAULT = "FFB出力は{percent}%"
