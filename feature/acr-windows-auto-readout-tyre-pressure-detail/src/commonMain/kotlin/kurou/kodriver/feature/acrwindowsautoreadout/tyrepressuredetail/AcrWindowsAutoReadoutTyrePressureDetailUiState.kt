package kurou.kodriver.feature.acrwindowsautoreadout.tyrepressuredetail

import kurou.kodriver.domain.acrwindows.model.ACR_WINDOWS_TYRE_PRESSURE_HIGH_READOUT_TEXT_DEFAULT
import kurou.kodriver.domain.acrwindows.model.ACR_WINDOWS_TYRE_PRESSURE_HIGH_THRESHOLD_KPA_DEFAULT
import kurou.kodriver.domain.acrwindows.model.ACR_WINDOWS_TYRE_PRESSURE_LOW_READOUT_TEXT_DEFAULT
import kurou.kodriver.domain.acrwindows.model.ACR_WINDOWS_TYRE_PRESSURE_LOW_THRESHOLD_KPA_DEFAULT
import kotlin.math.roundToInt

/** 低下警告・上昇警告の片方の設定。 */
internal data class TyrePressureWarningUiState(
    val enabled: Boolean = true,
    val thresholdKpa: Int,
    val readoutText: String,
)

internal data class AcrWindowsAutoReadoutTyrePressureDetailUiState(
    val low: TyrePressureWarningUiState =
        TyrePressureWarningUiState(
            thresholdKpa = ACR_WINDOWS_TYRE_PRESSURE_LOW_THRESHOLD_KPA_DEFAULT.value.roundToInt(),
            readoutText = ACR_WINDOWS_TYRE_PRESSURE_LOW_READOUT_TEXT_DEFAULT,
        ),
    val high: TyrePressureWarningUiState =
        TyrePressureWarningUiState(
            thresholdKpa = ACR_WINDOWS_TYRE_PRESSURE_HIGH_THRESHOLD_KPA_DEFAULT.value.roundToInt(),
            readoutText = ACR_WINDOWS_TYRE_PRESSURE_HIGH_READOUT_TEXT_DEFAULT,
        ),
    val isTextToSpeechAvailable: Boolean = false,
)
