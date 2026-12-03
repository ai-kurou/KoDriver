package kurou.kodriver.core.devicevolumedata

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kurou.kodriver.core.devicevolumedata.repository.WindowsDeviceVolumeRepository
import kurou.kodriver.domain.model.SilentOutputCause
import kurou.kodriver.domain.repository.AudioOutputStatusRepository
import kurou.kodriver.domain.repository.DeviceVolumeRepository
import org.koin.core.module.Module
import org.koin.dsl.module

private val isWindows = System.getProperty("os.name").lowercase().startsWith("windows")

/**
 * 端末のマスター音量のRepositoryバインドを行うKoinモジュール（:core:device-volume-data / jvmMain）。
 *
 * Windows Core Audio（WASAPI）へのアクセスはWindows専用のため、非Windowsでは何もしない
 * No-Op実装（下部のprivate class）にフォールバックする。Android版はandroidMainの同名モジュールを参照。
 */
public val deviceVolumeDataModule: Module =
    module {
        single<DeviceVolumeRepository> {
            if (isWindows) WindowsDeviceVolumeRepository() else NoOpDeviceVolumeRepository()
        }
        single<AudioOutputStatusRepository> { NoOpAudioOutputStatusRepository() }
    }

private class NoOpDeviceVolumeRepository : DeviceVolumeRepository {
    override fun observeVolume(): Flow<Int> = flowOf(0)

    override suspend fun getVolume(): Int = 0

    override suspend fun setVolume(volume: Int) = Unit
}

/** デスクトップは出力先やミュートを検出しない（常に無音ではないとみなす）。 */
private class NoOpAudioOutputStatusRepository : AudioOutputStatusRepository {
    override fun observeSilentCause(): Flow<SilentOutputCause?> = flowOf(null)
}
