package kurou.kodriver.feature.acrwindowsautoreadout.tyrepressuredetail

import kurou.kodriver.domain.acrwindows.model.ACR_WINDOWS_TYRE_PRESSURE_HIGH_READOUT_TEXT_DEFAULT
import kurou.kodriver.domain.acrwindows.model.ACR_WINDOWS_TYRE_PRESSURE_HIGH_THRESHOLD_KPA_DEFAULT
import kurou.kodriver.domain.acrwindows.model.ACR_WINDOWS_TYRE_PRESSURE_LOW_READOUT_TEXT_DEFAULT
import kurou.kodriver.domain.acrwindows.model.ACR_WINDOWS_TYRE_PRESSURE_LOW_THRESHOLD_KPA_DEFAULT
import kurou.kodriver.domain.model.psi

/** 低下警告・上昇警告の片方の設定。 */
internal data class TyrePressureWarningUiState(
    val enabled: Boolean = true,
    val thresholdPsi: Float,
    val readoutText: String,
)

internal data class AcrWindowsAutoReadoutTyrePressureDetailUiState(
    val low: TyrePressureWarningUiState =
        TyrePressureWarningUiState(
            thresholdPsi = ACR_WINDOWS_TYRE_PRESSURE_LOW_THRESHOLD_KPA_DEFAULT.psi.toFloat(),
            readoutText = ACR_WINDOWS_TYRE_PRESSURE_LOW_READOUT_TEXT_DEFAULT,
        ),
    val high: TyrePressureWarningUiState =
        TyrePressureWarningUiState(
            thresholdPsi = ACR_WINDOWS_TYRE_PRESSURE_HIGH_THRESHOLD_KPA_DEFAULT.psi.toFloat(),
            readoutText = ACR_WINDOWS_TYRE_PRESSURE_HIGH_READOUT_TEXT_DEFAULT,
        ),
    val isTextToSpeechAvailable: Boolean = false,
)
