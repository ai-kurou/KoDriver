package kurou.kodriver.feature.otherlist

import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.confirmVerified
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.test.runTest
import kurou.kodriver.domain.microphone.repository.MicrophoneCutQuietSoundPreferencesRepository
import kurou.kodriver.domain.microphone.usecase.ObserveMicrophoneCutQuietSoundLevelUseCase
import kurou.kodriver.domain.model.THEME_MODE_DEFAULT
import kurou.kodriver.domain.model.ThemeMode
import kurou.kodriver.domain.repository.AutoSwitchSimulatorEnabledPreferencesRepository
import kurou.kodriver.domain.repository.DynamicColorEnabledRepository
import kurou.kodriver.domain.repository.HapticFeedbackEnabledRepository
import kurou.kodriver.domain.repository.KeepScreenOnEnabledRepository
import kurou.kodriver.domain.repository.ThemePreferencesRepository
import kurou.kodriver.domain.usecase.ObserveAutoSwitchSimulatorEnabledUseCase
import kurou.kodriver.domain.usecase.ObserveDynamicColorEnabledUseCase
import kurou.kodriver.domain.usecase.ObserveHapticFeedbackEnabledUseCase
import kurou.kodriver.domain.usecase.ObserveKeepScreenOnEnabledUseCase
import kurou.kodriver.domain.usecase.ObserveThemeModeUseCase
import kurou.kodriver.domain.usecase.SaveAutoSwitchSimulatorEnabledUseCase
import kurou.kodriver.domain.usecase.SaveDynamicColorEnabledUseCase
import kurou.kodriver.domain.usecase.SaveHapticFeedbackEnabledUseCase
import kurou.kodriver.domain.usecase.SaveKeepScreenOnEnabledUseCase
import kotlin.test.Test

class OtherListDeviceSettingsFlowTest {
    private val keepScreenOnRepository: KeepScreenOnEnabledRepository = mockk()
    private val dynamicColorRepository: DynamicColorEnabledRepository = mockk()
    private val hapticFeedbackRepository: HapticFeedbackEnabledRepository = mockk()
    private val themeRepository: ThemePreferencesRepository = mockk()
    private val microphoneRepository: MicrophoneCutQuietSoundPreferencesRepository = mockk()
    private val autoSwitchRepository: AutoSwitchSimulatorEnabledPreferencesRepository = mockk()

    @Test
    fun `初期状態と全設定の更新を状態に反映する`() =
        runTest {
            val keepScreenOn = MutableStateFlow(false)
            val dynamicColor = MutableStateFlow(false)
            val hapticFeedback = MutableStateFlow(false)
            val themeMode = MutableStateFlow(THEME_MODE_DEFAULT)
            every { keepScreenOnRepository.keepScreenOn() } returns keepScreenOn
            every { dynamicColorRepository.dynamicColorEnabled() } returns dynamicColor
            every { hapticFeedbackRepository.hapticFeedbackEnabled() } returns hapticFeedback
            every { themeRepository.observeThemeMode() } returns themeMode
            val microphoneLevel = MutableStateFlow(6)
            every { microphoneRepository.observeMicrophoneCutQuietSoundLevel() } returns microphoneLevel
            val autoSwitch = MutableStateFlow(true)
            every { autoSwitchRepository.observeAutoSwitchSimulatorEnabled() } returns autoSwitch
            val flow = createFlow()

            assertSettingsStateUpdates(
                uiState = flow.uiState,
                initialState = OtherListDeviceSettingsUiState(false, false, false, THEME_MODE_DEFAULT, 6, true),
                updatedState = OtherListDeviceSettingsUiState(true, true, true, ThemeMode.DARK, 0, false),
            ) {
                keepScreenOn.update { true }
                dynamicColor.update { true }
                hapticFeedback.update { true }
                themeMode.update { ThemeMode.DARK }
                microphoneLevel.update { 0 }
                autoSwitch.update { false }
            }
            verify(exactly = 1) { keepScreenOnRepository.keepScreenOn() }
            verify(exactly = 1) { dynamicColorRepository.dynamicColorEnabled() }
            verify(exactly = 1) { hapticFeedbackRepository.hapticFeedbackEnabled() }
            verify(exactly = 1) { themeRepository.observeThemeMode() }
            verify(exactly = 1) { microphoneRepository.observeMicrophoneCutQuietSoundLevel() }
            verify(exactly = 1) { autoSwitchRepository.observeAutoSwitchSimulatorEnabled() }
            confirmVerified(
                keepScreenOnRepository,
                dynamicColorRepository,
                hapticFeedbackRepository,
                themeRepository,
                microphoneRepository,
                autoSwitchRepository,
            )
        }

    @Test
    fun `保存操作を各UseCaseに委譲する`() =
        runTest {
            every { keepScreenOnRepository.keepScreenOn() } returns MutableStateFlow(true)
            every { dynamicColorRepository.dynamicColorEnabled() } returns MutableStateFlow(false)
            every { hapticFeedbackRepository.hapticFeedbackEnabled() } returns MutableStateFlow(true)
            every { themeRepository.observeThemeMode() } returns MutableStateFlow(THEME_MODE_DEFAULT)
            every { microphoneRepository.observeMicrophoneCutQuietSoundLevel() } returns MutableStateFlow(6)
            every { autoSwitchRepository.observeAutoSwitchSimulatorEnabled() } returns MutableStateFlow(true)
            coEvery { autoSwitchRepository.saveAutoSwitchSimulatorEnabled(false) } returns Unit
            coEvery { keepScreenOnRepository.saveKeepScreenOn(true) } returns Unit
            coEvery { dynamicColorRepository.saveDynamicColorEnabled(false) } returns Unit
            coEvery { hapticFeedbackRepository.saveHapticFeedbackEnabled(true) } returns Unit
            val flow = createFlow()

            flow.onKeepScreenOnChange(true)
            flow.onDynamicColorEnabledChange(false)
            flow.onHapticFeedbackEnabledChange(true)
            flow.onAutoSwitchSimulatorEnabledChange(false)

            coVerify(exactly = 1) { keepScreenOnRepository.saveKeepScreenOn(true) }
            coVerify(exactly = 1) { dynamicColorRepository.saveDynamicColorEnabled(false) }
            coVerify(exactly = 1) { hapticFeedbackRepository.saveHapticFeedbackEnabled(true) }
            coVerify(exactly = 1) { autoSwitchRepository.saveAutoSwitchSimulatorEnabled(false) }
            verify(exactly = 1) { keepScreenOnRepository.keepScreenOn() }
            verify(exactly = 1) { dynamicColorRepository.dynamicColorEnabled() }
            verify(exactly = 1) { hapticFeedbackRepository.hapticFeedbackEnabled() }
            verify(exactly = 1) { themeRepository.observeThemeMode() }
            verify(exactly = 1) { microphoneRepository.observeMicrophoneCutQuietSoundLevel() }
            verify(exactly = 1) { autoSwitchRepository.observeAutoSwitchSimulatorEnabled() }
            confirmVerified(
                keepScreenOnRepository,
                dynamicColorRepository,
                hapticFeedbackRepository,
                themeRepository,
                microphoneRepository,
                autoSwitchRepository,
            )
        }

    private fun createFlow() =
        OtherListDeviceSettingsFlow(
            ObserveKeepScreenOnEnabledUseCase(keepScreenOnRepository),
            SaveKeepScreenOnEnabledUseCase(keepScreenOnRepository),
            ObserveDynamicColorEnabledUseCase(dynamicColorRepository),
            SaveDynamicColorEnabledUseCase(dynamicColorRepository),
            ObserveHapticFeedbackEnabledUseCase(hapticFeedbackRepository),
            SaveHapticFeedbackEnabledUseCase(hapticFeedbackRepository),
            ObserveThemeModeUseCase(themeRepository),
            ObserveMicrophoneCutQuietSoundLevelUseCase(microphoneRepository),
            ObserveAutoSwitchSimulatorEnabledUseCase(autoSwitchRepository),
            SaveAutoSwitchSimulatorEnabledUseCase(autoSwitchRepository),
        )
}
