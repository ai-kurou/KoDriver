@file:Suppress("FunctionNaming")

package kurou.kodriver.core.devicevolumedata.repository

import android.media.AudioDeviceInfo
import android.media.AudioManager
import io.mockk.confirmVerified
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kurou.kodriver.domain.model.SilentOutputCause
import kotlin.test.Test
import kotlin.test.assertEquals

class AndroidAudioOutputStatusRepositoryTest {
    private val audioManager: AudioManager = mockk()
    private val outputDevice: AudioDeviceInfo = mockk()

    private suspend fun firstCause() = AndroidAudioOutputStatusRepository(audioManager).observeSilentCause().first()

    @Test
    fun `出力先がない場合はNoOutputDeviceを流しミュートは確認しない`() =
        runTest {
            every { audioManager.getDevices(AudioManager.GET_DEVICES_OUTPUTS) } returns emptyArray()

            assertEquals(SilentOutputCause.NoOutputDevice, firstCause())

            verify(exactly = 1) { audioManager.getDevices(AudioManager.GET_DEVICES_OUTPUTS) }
            confirmVerified(audioManager)
        }

    @Test
    fun `出力先があってメディア音量がミュートならMutedを流す`() =
        runTest {
            every { audioManager.getDevices(AudioManager.GET_DEVICES_OUTPUTS) } returns arrayOf(outputDevice)
            every { audioManager.isStreamMute(AudioManager.STREAM_MUSIC) } returns true

            assertEquals(SilentOutputCause.Muted, firstCause())

            verify(exactly = 1) { audioManager.getDevices(AudioManager.GET_DEVICES_OUTPUTS) }
            verify(exactly = 1) { audioManager.isStreamMute(AudioManager.STREAM_MUSIC) }
            confirmVerified(audioManager)
        }

    @Test
    fun `出力先があってミュートでもなければnullを流す`() =
        runTest {
            every { audioManager.getDevices(AudioManager.GET_DEVICES_OUTPUTS) } returns arrayOf(outputDevice)
            every { audioManager.isStreamMute(AudioManager.STREAM_MUSIC) } returns false

            assertEquals(null, firstCause())

            verify(exactly = 1) { audioManager.getDevices(AudioManager.GET_DEVICES_OUTPUTS) }
            verify(exactly = 1) { audioManager.isStreamMute(AudioManager.STREAM_MUSIC) }
            confirmVerified(audioManager)
        }
}
