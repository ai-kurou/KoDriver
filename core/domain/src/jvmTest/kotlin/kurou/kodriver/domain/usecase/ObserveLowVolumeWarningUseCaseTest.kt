package kurou.kodriver.domain.usecase

import io.mockk.clearMocks
import io.mockk.confirmVerified
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kurou.kodriver.domain.model.LowVolumeWarning
import kurou.kodriver.domain.model.SilentOutputCause
import kurou.kodriver.domain.repository.AudioOutputStatusRepository
import kurou.kodriver.domain.repository.DeviceVolumeRepository
import kurou.kodriver.domain.repository.LowVolumeWarningEnabledPreferencesRepository
import kurou.kodriver.domain.repository.SoundVolumePreferencesRepository
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalCoroutinesApi::class)
class ObserveLowVolumeWarningUseCaseTest {
    private val deviceRepository: DeviceVolumeRepository = mockk()
    private val soundRepository: SoundVolumePreferencesRepository = mockk()
    private val audioOutputRepository: AudioOutputStatusRepository = mockk()
    private val enabledRepository: LowVolumeWarningEnabledPreferencesRepository = mockk()

    @Test
    fun `音量・無音の原因・有効設定の組み合わせごとに警告を決める`() =
        runTest {
            listOf(
                WarningCase("端末音量が閾値未満の場合に警告する", 19, 70, LowVolumeWarning.LowVolume(19, null)),
                WarningCase("アプリ音量だけが低い場合に警告する", 20, 69, LowVolumeWarning.LowVolume(null, 69)),
                WarningCase("閾値ちょうどなら警告しない", 20, 70, null),
                WarningCase("両方低い場合に両方の値を警告する", 19, 69, LowVolumeWarning.LowVolume(19, 69)),
                WarningCase("どちらも閾値以上なら警告しない", 21, 71, null),
                WarningCase(
                    "出力先がない場合は音量が十分でも警告する",
                    100,
                    100,
                    LowVolumeWarning.Silent(SilentOutputCause.NoOutputDevice),
                    silentCause = SilentOutputCause.NoOutputDevice,
                ),
                WarningCase(
                    "ミュート中は音量値より無音の原因を優先する",
                    0,
                    10,
                    LowVolumeWarning.Silent(SilentOutputCause.Muted),
                    silentCause = SilentOutputCause.Muted,
                ),
                WarningCase(
                    "無音の原因があっても無効のときnull",
                    100,
                    100,
                    null,
                    enabled = false,
                    silentCause = SilentOutputCause.Muted,
                ),
                WarningCase("無効のときnull", 20, 20, null, enabled = false),
            ).forEach { case ->
                clearMocks(deviceRepository, soundRepository, audioOutputRepository, enabledRepository)
                assertWarning(case)
            }
        }

    @Test
    fun `無効から有効にすると警告が出る`() =
        runTest {
            val enabled = MutableStateFlow(false)
            every { deviceRepository.observeVolume() } returns MutableStateFlow(19)
            every { soundRepository.volume() } returns MutableStateFlow(70)
            every { audioOutputRepository.observeSilentCause() } returns MutableStateFlow(null)
            every { enabledRepository.observeLowVolumeWarningEnabled() } returns enabled
            val useCase =
                ObserveLowVolumeWarningUseCase(
                    ObserveDeviceVolumeUseCase(deviceRepository),
                    ObserveSoundVolumeUseCase(soundRepository),
                    ObserveSilentOutputCauseUseCase(audioOutputRepository),
                    ObserveLowVolumeWarningEnabledUseCase(enabledRepository),
                )
            val result = mutableListOf<LowVolumeWarning?>()
            val job = launch { useCase().collect { result.add(it) } }
            runCurrent()
            enabled.value = true
            runCurrent()
            assertEquals(listOf<LowVolumeWarning?>(null, LowVolumeWarning.LowVolume(19, null)), result)
            job.cancel()
            verify(exactly = 1) { deviceRepository.observeVolume() }
            verify(exactly = 1) { soundRepository.volume() }
            verify(exactly = 1) { audioOutputRepository.observeSilentCause() }
            verify(exactly = 1) { enabledRepository.observeLowVolumeWarningEnabled() }
            confirmVerified(deviceRepository, soundRepository, audioOutputRepository, enabledRepository)
        }

    private data class WarningCase(
        val name: String,
        val deviceVolume: Int,
        val soundVolume: Int,
        val expected: LowVolumeWarning?,
        val enabled: Boolean = true,
        val silentCause: SilentOutputCause? = null,
    )

    private suspend fun assertWarning(case: WarningCase) {
        every { deviceRepository.observeVolume() } returns MutableStateFlow(case.deviceVolume)
        every { soundRepository.volume() } returns MutableStateFlow(case.soundVolume)
        every { audioOutputRepository.observeSilentCause() } returns MutableStateFlow(case.silentCause)
        every { enabledRepository.observeLowVolumeWarningEnabled() } returns MutableStateFlow(case.enabled)
        val useCase =
            ObserveLowVolumeWarningUseCase(
                ObserveDeviceVolumeUseCase(deviceRepository),
                ObserveSoundVolumeUseCase(soundRepository),
                ObserveSilentOutputCauseUseCase(audioOutputRepository),
                ObserveLowVolumeWarningEnabledUseCase(enabledRepository),
            )

        assertEquals(case.expected, useCase().first(), case.name)
        verify(exactly = 1) { deviceRepository.observeVolume() }
        verify(exactly = 1) { soundRepository.volume() }
        verify(exactly = 1) { audioOutputRepository.observeSilentCause() }
        verify(exactly = 1) { enabledRepository.observeLowVolumeWarningEnabled() }
        confirmVerified(deviceRepository, soundRepository, audioOutputRepository, enabledRepository)
    }
}
