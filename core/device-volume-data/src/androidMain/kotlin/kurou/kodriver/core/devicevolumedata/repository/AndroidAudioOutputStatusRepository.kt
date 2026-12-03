package kurou.kodriver.core.devicevolumedata.repository

import android.media.AudioManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kurou.kodriver.core.devicevolumedata.DEVICE_VOLUME_POLLING_INTERVAL_MILLIS
import kurou.kodriver.domain.model.SilentOutputCause
import kurou.kodriver.domain.repository.AudioOutputStatusRepository

/**
 * [AudioManager]から、出力先の有無と`STREAM_MUSIC`のミュートを1秒間隔で確認する。
 * 出力先が無い状態をミュートより優先する。ringerMode（マナーモード）はメディア音声に影響しない端末があるため見ない。
 */
internal class AndroidAudioOutputStatusRepository(
    private val audioManager: AudioManager,
) : AudioOutputStatusRepository {
    override fun observeSilentCause(): Flow<SilentOutputCause?> =
        flow {
            while (true) {
                emit(currentCause())
                delay(DEVICE_VOLUME_POLLING_INTERVAL_MILLIS)
            }
        }.distinctUntilChanged().flowOn(Dispatchers.IO)

    private fun currentCause(): SilentOutputCause? =
        when {
            audioManager.getDevices(AudioManager.GET_DEVICES_OUTPUTS).isEmpty() -> SilentOutputCause.NoOutputDevice
            audioManager.isStreamMute(AudioManager.STREAM_MUSIC) -> SilentOutputCause.Muted
            else -> null
        }
}
