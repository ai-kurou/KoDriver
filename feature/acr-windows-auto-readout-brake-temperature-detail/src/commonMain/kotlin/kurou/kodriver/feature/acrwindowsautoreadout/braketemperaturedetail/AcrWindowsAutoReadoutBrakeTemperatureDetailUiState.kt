package kurou.kodriver.feature.acrwindowsautoreadout.braketemperaturedetail

import kurou.kodriver.domain.acrwindows.model.ACR_WINDOWS_BRAKE_TEMPERATURE_HIGH_THRESHOLD_CELSIUS_DEFAULT
import kurou.kodriver.domain.acrwindows.model.ACR_WINDOWS_BRAKE_TEMPERATURE_OVERHEAT_READOUT_TEXT_DEFAULT

internal data class AcrWindowsAutoReadoutBrakeTemperatureDetailUiState(
    val overheatReadoutText: String = ACR_WINDOWS_BRAKE_TEMPERATURE_OVERHEAT_READOUT_TEXT_DEFAULT,
    val isTextToSpeechAvailable: Boolean = false,
    val overheatWarningEnabled: Boolean = true,
    val highThresholdCelsius: Int = ACR_WINDOWS_BRAKE_TEMPERATURE_HIGH_THRESHOLD_CELSIUS_DEFAULT.value,
)
