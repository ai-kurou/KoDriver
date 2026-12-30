package kurou.kodriver.presentation

import kurou.kodriver.feature.acewindowsautoreadout.braketemperaturedetail.aceWindowsAutoReadoutBrakeTemperatureDetailModule
import kurou.kodriver.feature.acewindowsautoreadout.ffbclippingdetail.aceWindowsAutoReadoutFfbClippingDetailModule
import kurou.kodriver.feature.acewindowsautoreadout.flagdetail.aceWindowsAutoReadoutFlagDetailModule
import kurou.kodriver.feature.acewindowsautoreadout.mybestlapdetail.aceWindowsAutoReadoutMyBestLapDetailModule
import kurou.kodriver.feature.acewindowsautoreadout.remainingfueldetail.aceWindowsAutoReadoutRemainingFuelDetailModule
import kurou.kodriver.feature.acewindowsautoreadout.remainingfuellapsdetail.aceWindowsAutoReadoutRemainingFuelLapsDetailModule
import kurou.kodriver.feature.acewindowsautoreadout.tyretemperaturedetail.aceWindowsAutoReadoutTyreTemperatureDetailModule
import kurou.kodriver.feature.acewindowsautoreadout.vehicleapproachdetail.aceWindowsAutoReadoutVehicleApproachDetailModule
import kurou.kodriver.feature.acewindowsdebugstatedetail.aceWindowsDebugStateDetailModule
import kurou.kodriver.feature.acewindowsnarrator.aceWindowsNarratorModule
import kurou.kodriver.feature.acrwindowsautoreadout.braketemperaturedetail.acrWindowsAutoReadoutBrakeTemperatureDetailModule
import kurou.kodriver.feature.acrwindowsautoreadout.remainingdistancedetail.acrWindowsAutoReadoutRemainingDistanceDetailModule
import kurou.kodriver.feature.acrwindowsautoreadout.tyrepressuredetail.acrWindowsAutoReadoutTyrePressureDetailModule
import kurou.kodriver.feature.acrwindowsdebugstatedetail.acrWindowsDebugStateDetailModule
import kurou.kodriver.feature.acrwindowsnarrator.acrWindowsNarratorModule
import kurou.kodriver.feature.autoreadoutlist.autoReadoutListModule
import kurou.kodriver.feature.gt7ps5autoreadout.mybestlapdetail.gt7Ps5AutoReadoutMyBestLapDetailModule
import kurou.kodriver.feature.gt7ps5autoreadout.remainingfueldetail.gt7Ps5AutoReadoutRemainingFuelDetailModule
import kurou.kodriver.feature.gt7ps5autoreadout.remainingfuellapsdetail.gt7Ps5AutoReadoutRemainingFuelLapsDetailModule
import kurou.kodriver.feature.gt7ps5autoreadout.tyretemperaturedetail.gt7Ps5AutoReadoutTyreTemperatureDetailModule
import kurou.kodriver.feature.gt7ps5debugstatedetail.gt7Ps5DebugStateDetailModule
import kurou.kodriver.feature.gt7ps5narrator.gt7Ps5NarratorModule
import kurou.kodriver.feature.iracingwindowsautoreadout.enginewarningdetail.iracingWindowsAutoReadoutEngineWarningDetailModule
import kurou.kodriver.feature.iracingwindowsautoreadout.ffbclippingdetail.iracingWindowsAutoReadoutFfbClippingDetailModule
import kurou.kodriver.feature.iracingwindowsautoreadout.flagdetail.iracingWindowsAutoReadoutFlagDetailModule
import kurou.kodriver.feature.iracingwindowsautoreadout.incidentpointdetail.iracingWindowsAutoReadoutIncidentPointDetailModule
import kurou.kodriver.feature.iracingwindowsautoreadout.mybestlapdetail.iracingWindowsAutoReadoutMyBestLapDetailModule
import kurou.kodriver.feature.iracingwindowsautoreadout.pitlimiterdetail.iracingWindowsAutoReadoutPitLimiterDetailModule
import kurou.kodriver.feature.iracingwindowsautoreadout.remainingfueldetail.iracingWindowsAutoReadoutRemainingFuelDetailModule
import kurou.kodriver.feature.iracingwindowsautoreadout.remainingfuellapsdetail.iracingWindowsAutoReadoutRemainingFuelLapsDetailModule
import kurou.kodriver.feature.iracingwindowsautoreadout.vehicleapproachdetail.iracingWindowsAutoReadoutVehicleApproachDetailModule
import kurou.kodriver.feature.iracingwindowsdebugstatedetail.iracingWindowsDebugStateDetailModule
import kurou.kodriver.feature.iracingwindowsnarrator.iracingWindowsNarratorModule
import kurou.kodriver.feature.lmuwindowsautoreadout.braketemperaturedetail.lmuWindowsAutoReadoutBrakeTemperatureDetailModule
import kurou.kodriver.feature.lmuwindowsautoreadout.brakeweardetail.lmuWindowsAutoReadoutBrakeWearDetailModule
import kurou.kodriver.feature.lmuwindowsautoreadout.ffbclippingdetail.lmuWindowsAutoReadoutFfbClippingDetailModule
import kurou.kodriver.feature.lmuwindowsautoreadout.flagdetail.lmuWindowsAutoReadoutFlagDetailModule
import kurou.kodriver.feature.lmuwindowsautoreadout.mybestlapdetail.lmuWindowsAutoReadoutMyBestLapDetailModule
import kurou.kodriver.feature.lmuwindowsautoreadout.pittimingdetail.lmuWindowsAutoReadoutPitTimingDetailModule
import kurou.kodriver.feature.lmuwindowsautoreadout.remainingfueldetail.lmuWindowsAutoReadoutRemainingFuelDetailModule
import kurou.kodriver.feature.lmuwindowsautoreadout.remainingvirtualenergydetail.lmuWindowsAutoReadoutRemainingVirtualEnergyDetailModule
import kurou.kodriver.feature.lmuwindowsautoreadout.tyretemperaturedetail.lmuWindowsAutoReadoutTyreTemperatureDetailModule
import kurou.kodriver.feature.lmuwindowsautoreadout.tyreweardetail.lmuWindowsAutoReadoutTyreWearDetailModule
import kurou.kodriver.feature.lmuwindowsautoreadout.vehicleapproachdetail.lmuWindowsAutoReadoutVehicleApproachDetailModule
import kurou.kodriver.feature.lmuwindowsautoreadout.vehicledamagedetail.lmuWindowsAutoReadoutVehicleDamageDetailModule
import kurou.kodriver.feature.lmuwindowsdebugstatedetail.lmuWindowsDebugStateDetailModule
import kurou.kodriver.feature.lmuwindowsnarrator.lmuWindowsNarratorModule
import kurou.kodriver.feature.main.mainModule
import kurou.kodriver.feature.main.mainPlatformModule
import kurou.kodriver.feature.manualreadoutdetail.manualReadoutSetDetailModule
import kurou.kodriver.feature.manualreadoutlist.manualReadoutListModule
import kurou.kodriver.feature.narratoroverlay.narratorOverlayModule
import kurou.kodriver.feature.otherandroidaudiousagedetail.otherAndroidAudioUsageDetailModule
import kurou.kodriver.feature.otherconsoleipdetail.otherConsoleIpDetailModule
import kurou.kodriver.feature.otherfeedbackdetail.otherFeedbackDetailModule
import kurou.kodriver.feature.otherlist.otherListModule
import kurou.kodriver.feature.otherlogdetail.otherLogDetailModule
import kurou.kodriver.feature.otherloglist.otherLogListModule
import kurou.kodriver.feature.othermicrophonecutquietsounddetail.otherMicrophoneCutQuietSoundDetailModule
import kurou.kodriver.feature.otheroverlaybackgroundopacitydetail.otherOverlayBackgroundOpacityDetailModule
import kurou.kodriver.feature.otheroverlaytextcolordetail.otherOverlayTextColorDetailModule
import kurou.kodriver.feature.otheroverlaytextsizedetail.otherOverlayTextSizeDetailModule
import kurou.kodriver.feature.otherreadoutstartsounddetail.otherReadoutStartSoundDetailModule
import kurou.kodriver.feature.otherserveripdetail.otherServerIpDetailModule
import kurou.kodriver.feature.othersharedmemorypollingintervaldetail.otherSharedMemoryPollingIntervalDetailModule
import kurou.kodriver.feature.otherthemedetail.otherThemeDetailModule
import kurou.kodriver.feature.othervoicedetail.otherVoiceDetailModule
import kurou.kodriver.feature.othervoicepitchdetail.otherVoicePitchDetailModule
import kurou.kodriver.feature.othervoicespeeddetail.otherVoiceSpeedDetailModule
import kurou.kodriver.feature.othervolumedetail.otherVolumeDetailModule
import kurou.kodriver.feature.otherwakewordhotkeydetail.otherWakeWordHotkeyDetailModule
import kurou.kodriver.feature.serverconnection.serverConnectionModule
import kurou.kodriver.feature.speechrecognition.speechRecognitionModule
import kurou.kodriver.feature.speechrecognitionlist.speechRecognitionListModule
import org.koin.core.module.Module

/**
 * `:feature:*` 各モジュールの Koin モジュールを束ねたリスト。
 *
 * ここに含まれるのは feature 層のモジュールのみ。データ層（`:core:*data`）とアプリバージョン定数は
 * app エントリーポイント（main.kt / KoDriverApplication.kt）の composition root で別途束ねられる。
 * `:app:shared` は `:core:*` へ依存できない（moduleGraphAssert の `:app:shared -X> :core:.*`）ため、
 * このリストは feature only になる。
 */
public val featureModules: List<Module> =
    listOf(
        mainModule,
        mainPlatformModule,
        speechRecognitionModule,
        gt7Ps5AutoReadoutMyBestLapDetailModule,
        gt7Ps5AutoReadoutRemainingFuelDetailModule,
        gt7Ps5AutoReadoutRemainingFuelLapsDetailModule,
        gt7Ps5AutoReadoutTyreTemperatureDetailModule,
        serverConnectionModule,
        lmuWindowsNarratorModule,
        gt7Ps5NarratorModule,
        aceWindowsNarratorModule,
        acrWindowsNarratorModule,
        iracingWindowsNarratorModule,
        lmuWindowsDebugStateDetailModule,
        gt7Ps5DebugStateDetailModule,
        aceWindowsDebugStateDetailModule,
        acrWindowsDebugStateDetailModule,
        iracingWindowsDebugStateDetailModule,
        otherListModule,
        otherFeedbackDetailModule,
        otherReadoutStartSoundDetailModule,
        otherThemeDetailModule,
        otherOverlayTextColorDetailModule,
        otherOverlayTextSizeDetailModule,
        otherOverlayBackgroundOpacityDetailModule,
        otherMicrophoneCutQuietSoundDetailModule,
        otherSharedMemoryPollingIntervalDetailModule,
        otherServerIpDetailModule,
        otherConsoleIpDetailModule,
        otherVolumeDetailModule,
        otherVoicePitchDetailModule,
        otherAndroidAudioUsageDetailModule,
        otherVoiceSpeedDetailModule,
        otherVoiceDetailModule,
        autoReadoutListModule,
        manualReadoutListModule,
        speechRecognitionListModule,
        manualReadoutSetDetailModule,
        otherWakeWordHotkeyDetailModule,
        otherLogListModule,
        otherLogDetailModule,
        lmuWindowsAutoReadoutVehicleApproachDetailModule,
        lmuWindowsAutoReadoutFlagDetailModule,
        lmuWindowsAutoReadoutFfbClippingDetailModule,
        lmuWindowsAutoReadoutMyBestLapDetailModule,
        lmuWindowsAutoReadoutVehicleDamageDetailModule,
        lmuWindowsAutoReadoutTyreTemperatureDetailModule,
        lmuWindowsAutoReadoutRemainingVirtualEnergyDetailModule,
        lmuWindowsAutoReadoutRemainingFuelDetailModule,
        lmuWindowsAutoReadoutTyreWearDetailModule,
        lmuWindowsAutoReadoutBrakeTemperatureDetailModule,
        lmuWindowsAutoReadoutBrakeWearDetailModule,
        lmuWindowsAutoReadoutPitTimingDetailModule,
        aceWindowsAutoReadoutRemainingFuelDetailModule,
        aceWindowsAutoReadoutFlagDetailModule,
        iracingWindowsAutoReadoutEngineWarningDetailModule,
        iracingWindowsAutoReadoutFlagDetailModule,
        iracingWindowsAutoReadoutMyBestLapDetailModule,
        iracingWindowsAutoReadoutFfbClippingDetailModule,
        iracingWindowsAutoReadoutPitLimiterDetailModule,
        iracingWindowsAutoReadoutIncidentPointDetailModule,
        iracingWindowsAutoReadoutRemainingFuelDetailModule,
        iracingWindowsAutoReadoutRemainingFuelLapsDetailModule,
        iracingWindowsAutoReadoutVehicleApproachDetailModule,
        aceWindowsAutoReadoutTyreTemperatureDetailModule,
        aceWindowsAutoReadoutBrakeTemperatureDetailModule,
        acrWindowsAutoReadoutBrakeTemperatureDetailModule,
        acrWindowsAutoReadoutTyrePressureDetailModule,
        acrWindowsAutoReadoutRemainingDistanceDetailModule,
        aceWindowsAutoReadoutVehicleApproachDetailModule,
        aceWindowsAutoReadoutMyBestLapDetailModule,
        aceWindowsAutoReadoutFfbClippingDetailModule,
        aceWindowsAutoReadoutRemainingFuelLapsDetailModule,
        narratorOverlayModule,
    )
