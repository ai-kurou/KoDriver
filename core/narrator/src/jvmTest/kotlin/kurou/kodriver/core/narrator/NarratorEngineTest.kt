package kurou.kodriver.core.narrator

import io.mockk.confirmVerified
import io.mockk.every
import io.mockk.mockkStatic
import io.mockk.unmockkStatic
import io.mockk.verify
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.withContext
import org.junit.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals

private typealias TestEngine = NarratorEngine<String, String, String>

@OptIn(ExperimentalCoroutinesApi::class)
@Suppress("TooManyFunctions")
class NarratorEngineTest {
    @Test
    fun `playStartSoundをfalseにしたspeakは開始音を鳴らさず本文だけを読み上げる`() =
        runTest {
            val player = FakeSoundPlayer()
            val engine = createEngine(player)
            runCurrent()

            engine.speak(CAR_LEFT, playStartSound = false)
            runCurrent()

            assertEquals(1, player.playedSounds.size)
            assertContentEquals(CAR_LEFT_SOUND, player.playedSounds.single())
        }

    @Test
    fun `playStartSoundをfalseにしたキュー追加のspeakも開始音を鳴らさない`() =
        runTest {
            val player = FakeSoundPlayer()
            val engine = createEngine(player)
            runCurrent()

            engine.speak(CAR_LEFT, queue = true, playStartSound = false)
            runCurrent()

            assertEquals(1, player.playedSounds.size)
            assertContentEquals(CAR_LEFT_SOUND, player.playedSounds.single())
        }

    @Test
    fun `playStartSoundの指定は呼び出しごとに適用され後続や待機中のspeakへ持ち越さない`() =
        runTest {
            val player = FakeSoundPlayer()
            val engine = createEngine(player)
            runCurrent()

            engine.speak(CAR_LEFT, playStartSound = false)
            runCurrent()
            engine.speak(RED_FLAG)
            runCurrent()
            engine.speak(LEFT_APPROACH, queue = true, playStartSound = false)
            engine.speak(CAR_LEFT, queue = true)
            runCurrent()

            assertEquals(6, player.playedSounds.size)
            assertContentEquals(CAR_LEFT_SOUND, player.playedSounds[0])
            assertContentEquals(FORMULA_RADIO_SOUND, player.playedSounds[1])
            assertContentEquals(RED_FLAG_SOUND, player.playedSounds[2])
            assertContentEquals(LEFT_APPROACH_SOUND, player.playedSounds[3])
            assertContentEquals(FORMULA_RADIO_SOUND, player.playedSounds[4])
            assertContentEquals(CAR_LEFT_SOUND, player.playedSounds[5])
        }

    @Test
    fun `stop直後のspeakは前の再生の停止処理が完了するまで次の音声を再生しない`() =
        runTest {
            val cancellationSignal = CompletableDeferred<Unit>()
            val player = FakeSoundPlayer(blockingSound = CAR_LEFT_SOUND, cancellationSignal = cancellationSignal)
            val engine = createEngine(player)
            runCurrent()

            engine.speak(CAR_LEFT)
            runCurrent()

            engine.stop()
            engine.speak(RED_FLAG)
            runCurrent()

            // 前の再生の停止処理（cancellationSignal の完了）を待っている間は次の音声を再生しない
            assertEquals(2, player.playedSounds.size)

            cancellationSignal.complete(Unit)
            advanceUntilIdle()

            assertEquals(4, player.playedSounds.size)
            assertContentEquals(FORMULA_RADIO_SOUND, player.playedSounds[0])
            assertContentEquals(CAR_LEFT_SOUND, player.playedSounds[1])
            assertContentEquals(FORMULA_RADIO_SOUND, player.playedSounds[2])
            assertContentEquals(RED_FLAG_SOUND, player.playedSounds[3])
        }

    @Test
    fun `speakがspeakに連続で割り込む場合も前の再生の停止処理が完了するまで次の音声を再生しない`() =
        runTest {
            val cancellationSignal = CompletableDeferred<Unit>()
            val player = FakeSoundPlayer(blockingSound = CAR_LEFT_SOUND, cancellationSignal = cancellationSignal)
            val engine = createEngine(player)
            runCurrent()

            engine.speak(CAR_LEFT)
            runCurrent()

            // stop() を挟まず speak() が speak() に直接割り込むケース
            engine.speak(RED_FLAG)
            runCurrent()

            // 前の再生（CAR_LEFT）の停止処理（cancellationSignal の完了）を待っている間は次の音声を再生しない
            assertEquals(2, player.playedSounds.size)

            cancellationSignal.complete(Unit)
            advanceUntilIdle()

            assertEquals(4, player.playedSounds.size)
            assertContentEquals(FORMULA_RADIO_SOUND, player.playedSounds[0])
            assertContentEquals(CAR_LEFT_SOUND, player.playedSounds[1])
            assertContentEquals(FORMULA_RADIO_SOUND, player.playedSounds[2])
            assertContentEquals(RED_FLAG_SOUND, player.playedSounds[3])
        }

    @Test
    fun `停止待ちのspeakにさらに割り込んでも最初の停止完了後に最後の音声だけを再生する`() =
        runTest {
            val cancellationSignal = CompletableDeferred<Unit>()
            val player = FakeSoundPlayer(blockingSound = CAR_LEFT_SOUND, cancellationSignal = cancellationSignal)
            val engine = createEngine(player)
            runCurrent()

            engine.speak(CAR_LEFT)
            runCurrent()
            engine.speak(LEFT_APPROACH)
            runCurrent()
            engine.speak(RED_FLAG)
            runCurrent()

            assertEquals(2, player.playedSounds.size)

            cancellationSignal.complete(Unit)
            advanceUntilIdle()

            assertEquals(4, player.playedSounds.size)
            assertContentEquals(FORMULA_RADIO_SOUND, player.playedSounds[0])
            assertContentEquals(CAR_LEFT_SOUND, player.playedSounds[1])
            assertContentEquals(FORMULA_RADIO_SOUND, player.playedSounds[2])
            assertContentEquals(RED_FLAG_SOUND, player.playedSounds[3])
        }

    @Test
    fun `stop直後のqueue speakは停止処理が完了するまで再生しない`() =
        runTest {
            val cancellationSignal = CompletableDeferred<Unit>()
            val player = FakeSoundPlayer(blockingSound = CAR_LEFT_SOUND, cancellationSignal = cancellationSignal)
            val engine = createEngine(player)
            runCurrent()

            engine.speak(CAR_LEFT)
            runCurrent()
            engine.stop()
            engine.speak(RED_FLAG, queue = true)
            runCurrent()

            assertEquals(2, player.playedSounds.size)

            cancellationSignal.complete(Unit)
            advanceUntilIdle()

            assertEquals(4, player.playedSounds.size)
            assertContentEquals(FORMULA_RADIO_SOUND, player.playedSounds[0])
            assertContentEquals(CAR_LEFT_SOUND, player.playedSounds[1])
            assertContentEquals(FORMULA_RADIO_SOUND, player.playedSounds[2])
            assertContentEquals(RED_FLAG_SOUND, player.playedSounds[3])
        }

    @Test
    fun `previewStartSoundは連続割り込みでも最初の停止完了後に最後の開始音だけを再生する`() =
        runTest {
            val cancellationSignal = CompletableDeferred<Unit>()
            val player = FakeSoundPlayer(blockingSound = CAR_LEFT_SOUND, cancellationSignal = cancellationSignal)
            val engine = createEngine(player)
            runCurrent()

            engine.speak(CAR_LEFT)
            runCurrent()
            engine.previewStartSound(FORMULA_RADIO)
            runCurrent()
            engine.previewStartSound(ELECTRONIC_NOISE)
            runCurrent()

            assertEquals(2, player.playedSounds.size)

            cancellationSignal.complete(Unit)
            advanceUntilIdle()

            assertEquals(3, player.playedSounds.size)
            assertContentEquals(FORMULA_RADIO_SOUND, player.playedSounds[0])
            assertContentEquals(CAR_LEFT_SOUND, player.playedSounds[1])
            assertContentEquals(ELECTRONIC_NOISE_SOUND, player.playedSounds[2])
        }

    @Test
    fun `playStartSoundForKeyは停止待ちのspeakに割り込んでも最初の停止完了まで待つ`() =
        runTest {
            val cancellationSignal = CompletableDeferred<Unit>()
            val player = FakeSoundPlayer(blockingSound = CAR_LEFT_SOUND, cancellationSignal = cancellationSignal)
            val engine = createEngine(player)
            runCurrent()

            engine.speak(CAR_LEFT)
            runCurrent()
            engine.speak(LEFT_APPROACH)
            runCurrent()
            val startSoundJob = launch { engine.playStartSoundForKey(CAR_LEFT_KEY) }
            runCurrent()

            assertEquals(2, player.playedSounds.size)
            assertEquals(false, startSoundJob.isCompleted)

            cancellationSignal.complete(Unit)
            advanceUntilIdle()

            assertEquals(true, startSoundJob.isCompleted)
            assertEquals(3, player.playedSounds.size)
            assertContentEquals(FORMULA_RADIO_SOUND, player.playedSounds[0])
            assertContentEquals(CAR_LEFT_SOUND, player.playedSounds[1])
            assertContentEquals(FORMULA_RADIO_SOUND, player.playedSounds[2])
        }

    @Test
    fun `isCustomSpeakEventがfalseのイベントは開始音も再生しない`() =
        runTest {
            val player = FakeSoundPlayer()
            val engine = createEngine(player, isCustomSpeakEvent = { it != UNKNOWN_EVENT })
            runCurrent()

            engine.speak(UNKNOWN_EVENT)
            runCurrent()

            assertEquals(emptyList(), player.playedSounds)
        }

    @Test
    fun `開始音とイベント音声を順番に再生する`() =
        runTest {
            val player = FakeSoundPlayer()
            val engine = createEngine(player)
            runCurrent()

            engine.speak(CAR_LEFT)
            runCurrent()

            assertEquals(2, player.playedSounds.size)
            assertContentEquals(FORMULA_RADIO_SOUND, player.playedSounds[0])
            assertContentEquals(CAR_LEFT_SOUND, player.playedSounds[1])
        }

    @Test
    fun `電子ノイズを選択したとき電子ノイズ音声を再生する`() =
        runTest {
            val player = FakeSoundPlayer()
            val engine =
                createEngine(
                    player = player,
                    startSoundTypeFlow = flowOf(ELECTRONIC_NOISE),
                )
            runCurrent()

            engine.speak(CAR_LEFT)
            runCurrent()

            assertEquals(2, player.playedSounds.size)
            assertContentEquals(ELECTRONIC_NOISE_SOUND, player.playedSounds[0])
            assertContentEquals(CAR_LEFT_SOUND, player.playedSounds[1])
        }

    @Test
    fun `開始音が無効な項目はイベント音声のみを再生する`() =
        runTest {
            val player = FakeSoundPlayer()
            val engine =
                createEngine(
                    player = player,
                    startSoundEnabledStatesFlow = flowOf(mapOf(CAR_LEFT_KEY to false)),
                )
            runCurrent()

            engine.speak(CAR_LEFT)
            runCurrent()

            assertEquals(1, player.playedSounds.size)
            assertContentEquals(CAR_LEFT_SOUND, player.playedSounds.single())
        }

    @Test
    fun `手動読み上げの開始音は項目別の設定を無視し手動用の設定だけで決まる`() =
        runTest {
            val player = FakeSoundPlayer()
            val manualEnabled = MutableStateFlow(false)
            val engine =
                createEngine(
                    player = player,
                    startSoundEnabledStatesFlow = flowOf(mapOf(CAR_LEFT_KEY to true)),
                    manualStartSoundEnabledFlow = manualEnabled,
                )
            runCurrent()

            // 手動OFF: 項目別がONでも開始音を鳴らさない
            engine.speak(CAR_LEFT, isManual = true)
            runCurrent()
            // 自動は項目別の設定に従う
            engine.speak(CAR_LEFT)
            runCurrent()

            manualEnabled.value = true
            runCurrent()
            // 手動ON: 項目別がOFFでも鳴らす
            val offEngine =
                createEngine(
                    player = player,
                    startSoundEnabledStatesFlow = flowOf(mapOf(CAR_LEFT_KEY to false)),
                    manualStartSoundEnabledFlow = manualEnabled,
                )
            runCurrent()
            offEngine.speak(CAR_LEFT, isManual = true)
            runCurrent()

            // 手動OFF=本文のみ / 自動=開始音+本文 / 手動ON(項目別OFF)=開始音+本文
            assertEquals(5, player.playedSounds.size)
            assertContentEquals(CAR_LEFT_SOUND, player.playedSounds[0])
            assertContentEquals(FORMULA_RADIO_SOUND, player.playedSounds[1])
            assertContentEquals(CAR_LEFT_SOUND, player.playedSounds[2])
            assertContentEquals(FORMULA_RADIO_SOUND, player.playedSounds[3])
            assertContentEquals(CAR_LEFT_SOUND, player.playedSounds[4])
        }

    @Test
    fun `開始音の有効無効状態変化後のspeakは新しい状態を反映する`() =
        runTest {
            val player = FakeSoundPlayer()
            val startSoundEnabledStatesFlow = MutableStateFlow(mapOf(CAR_LEFT_KEY to true))
            val engine = createEngine(player, startSoundEnabledStatesFlow = startSoundEnabledStatesFlow)
            runCurrent()

            engine.speak(CAR_LEFT)
            runCurrent()

            startSoundEnabledStatesFlow.update { mapOf(CAR_LEFT_KEY to false) }
            runCurrent()

            engine.speak(CAR_LEFT)
            runCurrent()

            assertEquals(3, player.playedSounds.size)
            assertContentEquals(FORMULA_RADIO_SOUND, player.playedSounds[0])
            assertContentEquals(CAR_LEFT_SOUND, player.playedSounds[1])
            assertContentEquals(CAR_LEFT_SOUND, player.playedSounds[2])
        }

    @Test
    fun `queue true の speak は前の音声が終わってから再生する`() =
        runTest {
            val player = FakeSoundPlayer()
            val engine = createEngine(player)
            runCurrent()

            engine.speak(CAR_LEFT)
            engine.speak(RED_FLAG, queue = true)
            advanceUntilIdle()

            assertEquals(4, player.playedSounds.size)
            assertContentEquals(FORMULA_RADIO_SOUND, player.playedSounds[0])
            assertContentEquals(CAR_LEFT_SOUND, player.playedSounds[1])
            assertContentEquals(FORMULA_RADIO_SOUND, player.playedSounds[2])
            assertContentEquals(RED_FLAG_SOUND, player.playedSounds[3])
        }

    @Test
    fun `開始音が未ロードでもイベント音声を再生する`() =
        runTest {
            val player = FakeSoundPlayer()
            val engine =
                createEngine(
                    player = player,
                    startSoundResourceLoader = { error("load failed") },
                )
            runCurrent()

            engine.speak(CAR_LEFT)
            runCurrent()

            assertEquals(1, player.playedSounds.size)
            assertContentEquals(CAR_LEFT_SOUND, player.playedSounds.single())
        }

    @Test
    fun `volumeFlowで指定した音量で開始音とイベント音声を再生する`() =
        runTest {
            val player = FakeSoundPlayer()
            val engine = createEngine(player, volumeFlow = flowOf(50))
            runCurrent()

            engine.speak(CAR_LEFT)
            runCurrent()

            assertEquals(listOf(50, 50), player.playedVolumes)
        }

    @Test
    fun `音量変化後のspeakは新しい音量で再生する`() =
        runTest {
            val player = FakeSoundPlayer()
            val volumeFlow = MutableStateFlow(80)
            val engine = createEngine(player, volumeFlow = volumeFlow)
            runCurrent()

            engine.speak(CAR_LEFT)
            runCurrent()

            volumeFlow.update { 30 }
            runCurrent()

            engine.speak(CAR_LEFT)
            runCurrent()

            assertEquals(listOf(80, 80, 30, 30), player.playedVolumes)
        }

    @Test
    fun `開始音タイプ変化後のspeakは新しい開始音で再生する`() =
        runTest {
            val player = FakeSoundPlayer()
            val startSoundTypeFlow = MutableStateFlow(FORMULA_RADIO)
            val engine = createEngine(player, startSoundTypeFlow = startSoundTypeFlow)
            runCurrent()

            engine.speak(CAR_LEFT)
            runCurrent()

            startSoundTypeFlow.update { ELECTRONIC_NOISE }
            runCurrent()

            engine.speak(CAR_LEFT)
            runCurrent()

            assertEquals(4, player.playedSounds.size)
            assertContentEquals(FORMULA_RADIO_SOUND, player.playedSounds[0])
            assertContentEquals(CAR_LEFT_SOUND, player.playedSounds[1])
            assertContentEquals(ELECTRONIC_NOISE_SOUND, player.playedSounds[2])
            assertContentEquals(CAR_LEFT_SOUND, player.playedSounds[3])
        }

    @Test
    fun `stopを呼ぶと再生中のジョブがキャンセルされる`() =
        runTest {
            val player = FakeSoundPlayer()
            val engine = createEngine(player)
            runCurrent()

            engine.speak(CAR_LEFT)
            engine.stop()
            advanceUntilIdle()

            assertEquals(emptyList(), player.playedSounds)
        }

    @Test
    fun `stop後にspeakすると正常に再生できる`() =
        runTest {
            val player = FakeSoundPlayer()
            val engine = createEngine(player)
            runCurrent()

            engine.stop()
            engine.speak(CAR_LEFT)
            runCurrent()

            assertEquals(2, player.playedSounds.size)
            assertContentEquals(FORMULA_RADIO_SOUND, player.playedSounds[0])
            assertContentEquals(CAR_LEFT_SOUND, player.playedSounds[1])
        }

    @Test
    fun `stopはキュー待機中のジョブも含めて全てキャンセルする`() =
        runTest {
            val player = FakeSoundPlayer()
            val engine = createEngine(player)
            runCurrent()

            engine.speak(CAR_LEFT)
            engine.speak(RED_FLAG, queue = true)
            engine.stop()
            advanceUntilIdle()

            assertEquals(emptyList(), player.playedSounds)
        }

    @Test
    fun `queue false の speak は再生中の音声を中断し、待機中のキューを残して後に再生する`() =
        runTest {
            val spoken = mutableListOf<String>()
            val gate = CompletableDeferred<Unit>()
            val engine =
                createEngine(
                    FakeSoundPlayer(),
                    customSpeak = { event, _ ->
                        spoken += event
                        if (event == LEFT_APPROACH) gate.await()
                    },
                )
            runCurrent()

            engine.speak(LEFT_APPROACH)
            runCurrent()
            engine.speak(RED_FLAG, queue = true)
            engine.speak(CAR_LEFT)
            advanceUntilIdle()

            assertEquals(listOf(LEFT_APPROACH, CAR_LEFT, RED_FLAG), spoken)
            assertEquals(null, engine.currentKey)
        }

    @Test
    fun `連続して割り込んでも待機中のキューは元の順で一度だけ再生する`() =
        runTest {
            val spoken = mutableListOf<String>()
            val engine = createEngine(FakeSoundPlayer(), customSpeak = { event, _ -> spoken += event })
            runCurrent()

            engine.speak(LEFT_APPROACH)
            engine.speak(RED_FLAG, queue = true)
            engine.speak(CAR_LEFT, queue = true)
            engine.speak("first")
            engine.speak("second")
            advanceUntilIdle()

            assertEquals(listOf("second", RED_FLAG, CAR_LEFT), spoken)
        }

    @Test
    fun `停止待ちでまだ再生していない先頭のキューは割り込み後に再生する`() =
        runTest {
            val spoken = mutableListOf<String>()
            val engine = createEngine(FakeSoundPlayer(), customSpeak = { event, _ -> spoken += event })
            runCurrent()

            engine.speak(RED_FLAG, queue = true)
            engine.speak(CAR_LEFT)
            advanceUntilIdle()

            assertEquals(listOf(CAR_LEFT, RED_FLAG), spoken)
        }

    @Test
    fun `割り込み後も残したキューは開始音なしの指定を引き継ぐ`() =
        runTest {
            val player = FakeSoundPlayer()
            val engine = createEngine(player)
            runCurrent()

            engine.speak(RED_FLAG, queue = true, playStartSound = false)
            engine.speak(CAR_LEFT, playStartSound = false)
            advanceUntilIdle()

            assertEquals(2, player.playedSounds.size)
            assertContentEquals(CAR_LEFT_SOUND, player.playedSounds[0])
            assertContentEquals(RED_FLAG_SOUND, player.playedSounds[1])
        }

    @Test
    fun `stop後は割り込みで残したキューも再生しない`() =
        runTest {
            val spoken = mutableListOf<String>()
            val engine = createEngine(FakeSoundPlayer(), customSpeak = { event, _ -> spoken += event })
            runCurrent()

            engine.speak(RED_FLAG, queue = true)
            engine.speak(CAR_LEFT)
            engine.stop()
            advanceUntilIdle()

            assertEquals(emptyList(), spoken)
        }

    @Test
    fun `stop後のqueue speakは正常に再生できる`() =
        runTest {
            val player = FakeSoundPlayer()
            val engine = createEngine(player)
            runCurrent()

            engine.stop()
            engine.speak(CAR_LEFT, queue = true)
            advanceUntilIdle()

            assertEquals(2, player.playedSounds.size)
            assertContentEquals(FORMULA_RADIO_SOUND, player.playedSounds[0])
            assertContentEquals(CAR_LEFT_SOUND, player.playedSounds[1])
        }

    @Test
    fun `previewStartSoundは開始音のみを再生する`() =
        runTest {
            val player = FakeSoundPlayer()
            val engine = createEngine(player)
            runCurrent()

            engine.previewStartSound(FORMULA_RADIO)
            runCurrent()

            assertEquals(1, player.playedSounds.size)
            assertContentEquals(FORMULA_RADIO_SOUND, player.playedSounds.single())
        }

    @Test
    fun `previewStartSoundは未ロードの開始音タイプなら何も再生しない`() =
        runTest {
            val player = FakeSoundPlayer()
            val engine =
                createEngine(
                    player = player,
                    startSoundResourceLoader = { error("load failed") },
                )
            runCurrent()

            engine.previewStartSound(FORMULA_RADIO)
            runCurrent()

            assertEquals(emptyList(), player.playedSounds)
        }

    @Test
    fun `playStartSoundForKeyは開始音のみを再生し完了まで待つ`() =
        runTest {
            val player = FakeSoundPlayer()
            val engine = createEngine(player)
            runCurrent()

            engine.playStartSoundForKey(CAR_LEFT_KEY)

            assertEquals(1, player.playedSounds.size)
            assertContentEquals(FORMULA_RADIO_SOUND, player.playedSounds.single())
        }

    @Test
    fun `playStartSoundForKeyの呼び出し元をキャンセルすると再生中の開始音も止まる`() =
        runTest {
            val player = FakeSoundPlayer(blockingSound = FORMULA_RADIO_SOUND)
            val engine = createEngine(player)
            runCurrent()

            val startSoundJob = launch { engine.playStartSoundForKey(CAR_LEFT_KEY) }
            runCurrent()
            assertEquals(0, player.cancelledCount)

            startSoundJob.cancel()
            runCurrent()

            assertEquals(1, player.cancelledCount)
        }

    @Test
    fun `playStartSoundForKeyは開始音が無効なキーなら何も再生しない`() =
        runTest {
            val player = FakeSoundPlayer()
            val engine =
                createEngine(
                    player = player,
                    startSoundEnabledStatesFlow = flowOf(mapOf(CAR_LEFT_KEY to false)),
                )
            runCurrent()

            engine.playStartSoundForKey(CAR_LEFT_KEY)

            assertEquals(emptyList(), player.playedSounds)
        }

    @Test
    fun `playStartSoundForKeyは未ロードの開始音タイプなら何も再生しない`() =
        runTest {
            val player = FakeSoundPlayer()
            val engine =
                createEngine(
                    player = player,
                    startSoundResourceLoader = { error("load failed") },
                )
            runCurrent()

            engine.playStartSoundForKey(CAR_LEFT_KEY)

            assertEquals(emptyList(), player.playedSounds)
        }

    @Test
    fun `currentKeyは再生中のイベントに対応するキーを返す`() =
        runTest {
            val cancellationSignal = CompletableDeferred<Unit>()
            val player = FakeSoundPlayer(blockingSound = CAR_LEFT_SOUND, cancellationSignal = cancellationSignal)
            val engine = createEngine(player)
            runCurrent()

            engine.speak(CAR_LEFT)
            runCurrent()

            assertEquals(CAR_LEFT_KEY, engine.currentKey)

            cancellationSignal.complete(Unit)
            advanceUntilIdle()
        }

    @Test
    fun `再生していない場合currentKeyはnullを返す`() =
        runTest {
            val player = FakeSoundPlayer()
            val engine = createEngine(player)
            runCurrent()

            assertEquals(null, engine.currentKey)
        }

    @Test
    fun `stopで中断した後currentKeyはnullを返す`() =
        runTest {
            val cancellationSignal = CompletableDeferred<Unit>()
            val player = FakeSoundPlayer(blockingSound = CAR_LEFT_SOUND, cancellationSignal = cancellationSignal)
            val engine = createEngine(player)
            runCurrent()

            engine.speak(CAR_LEFT)
            runCurrent()
            assertEquals(CAR_LEFT_KEY, engine.currentKey)

            engine.stop()
            runCurrent()

            assertEquals(null, engine.currentKey)

            cancellationSignal.complete(Unit)
            advanceUntilIdle()
        }

    @Test
    fun `stop直後のqueue speakが停止待ちの間currentKeyは停止前のキーを返さない`() =
        runTest {
            val cancellationSignal = CompletableDeferred<Unit>()
            val player = FakeSoundPlayer(blockingSound = CAR_LEFT_SOUND, cancellationSignal = cancellationSignal)
            val engine = createEngine(player)
            runCurrent()

            engine.speak(CAR_LEFT)
            runCurrent()
            assertEquals(CAR_LEFT_KEY, engine.currentKey)

            engine.stop()
            engine.speak(RED_FLAG, queue = true)
            runCurrent()

            // 停止前のキーではなく、停止待ちの間に再生される新しいイベントのキーを返す
            assertEquals(RED_FLAG_KEY, engine.currentKey)

            cancellationSignal.complete(Unit)
            advanceUntilIdle()
        }

    @Test
    fun `開始音を再生してからcustomSpeakで読み上げる`() =
        runTest {
            val player = FakeSoundPlayer()
            var spoken = 0
            val engine =
                createEngine(
                    player,
                    customSpeak = { _, _ -> spoken++ },
                )
            runCurrent()

            engine.speak(TTS_ONLY)
            runCurrent()

            assertEquals(1, spoken)
            assertEquals(1, player.playedSounds.size)
            assertContentEquals(FORMULA_RADIO_SOUND, player.playedSounds.single())
        }

    @Test
    fun `customSpeakにはeventToKeyに渡した元のEVENTが渡される`() =
        runTest {
            val player = FakeSoundPlayer()
            val receivedEvents = mutableListOf<String>()
            val engine =
                createEngine(
                    player,
                    customSpeak = { event, _ -> receivedEvents += event },
                )
            runCurrent()

            engine.speak(TTS_ONLY)
            runCurrent()

            assertEquals(listOf(TTS_ONLY), receivedEvents)
        }

    @Test
    fun `customSpeakには現在の読み上げ音量が渡される`() =
        runTest {
            val player = FakeSoundPlayer()
            val receivedVolumes = mutableListOf<Int>()
            val engine =
                createEngine(
                    player,
                    volumeFlow = flowOf(35),
                    customSpeak = { _, volume -> receivedVolumes += volume },
                )
            runCurrent()

            engine.speak(TTS_ONLY)
            runCurrent()

            assertEquals(listOf(35), receivedVolumes)
        }

    @Test
    fun `customSpeakが発話完了まで実際にsuspendする場合stopで中断するまでcurrentKeyを保持し中断をcustomSpeakへ伝える`() =
        runTest {
            val player = FakeSoundPlayer()
            var wasCancelled = false
            val engine =
                createEngine(
                    player,
                    customSpeak = { _, _ ->
                        try {
                            awaitCancellation()
                        } catch (e: CancellationException) {
                            wasCancelled = true
                            throw e
                        }
                    },
                )
            runCurrent()

            engine.speak(TTS_ONLY)
            runCurrent()

            // customSpeakがまだ発話中（suspendしたまま）のため、再生済みは開始音のみ。
            assertEquals(1, player.playedSounds.size)
            assertEquals(TTS_ONLY_KEY, engine.currentKey)

            engine.stop()
            runCurrent()

            assertEquals(null, engine.currentKey)
            assertEquals(true, wasCancelled)
        }

    @Test
    fun `TTS専用イベントも音量と開始音を伴ってキュー再生する`() =
        runTest {
            val player = FakeSoundPlayer()
            val calls = mutableListOf<Pair<String, Int>>()
            val engine =
                createEngine(
                    player,
                    volumeFlow = flowOf(42),
                    customSpeak = { event, volume -> calls.add(event to volume) },
                )
            runCurrent()
            engine.speak(TTS_ONLY)
            engine.speak(TTS_ONLY, queue = true)
            advanceUntilIdle()
            assertEquals(listOf(TTS_ONLY to 42, TTS_ONLY to 42), calls)
            assertEquals(2, player.playedSounds.size)
            player.playedSounds.forEach { assertContentEquals(FORMULA_RADIO_SOUND, it) }
        }

    @Test
    fun `開始音が無効ならcustomSpeakが何もしなくても音声を再生しない`() =
        runTest {
            val player = FakeSoundPlayer()
            val engine =
                createEngine(
                    player,
                    customSpeak = { _, _ -> },
                    startSoundEnabledStatesFlow = flowOf(mapOf(TTS_ONLY_KEY to false)),
                )
            runCurrent()
            engine.speak(TTS_ONLY)
            advanceUntilIdle()
            assertEquals(0, player.playedSounds.size)
        }

    @Test
    fun `TTS発話中にqueue trueのWAVイベントが来ると発話完了まで待ってから再生する`() =
        runTest {
            val player = FakeSoundPlayer()
            val speechFinished = CompletableDeferred<Unit>()
            val engine =
                createEngine(
                    player,
                    customSpeak = { event, volume ->
                        if (event == TTS_ONLY) speechFinished.await() else player.play(bodySound(event), volume)
                    },
                )
            runCurrent()

            engine.speak(TTS_ONLY)
            engine.speak(CAR_LEFT, queue = true)
            runCurrent()

            // TTSが発話中のため、再生済みはTTS側の開始音のみでWAV本文はまだ再生されない。
            assertEquals(1, player.playedSounds.size)
            assertContentEquals(FORMULA_RADIO_SOUND, player.playedSounds[0])

            speechFinished.complete(Unit)
            advanceUntilIdle()

            assertEquals(3, player.playedSounds.size)
            assertContentEquals(FORMULA_RADIO_SOUND, player.playedSounds[1])
            assertContentEquals(CAR_LEFT_SOUND, player.playedSounds[2])
        }

    @Test
    fun `TTS発話中にqueue falseのWAVイベントが来ると発話を中断してWAVを再生する`() =
        runTest {
            val player = FakeSoundPlayer()
            var wasCancelled = false
            val engine =
                createEngine(
                    player,
                    customSpeak = { event, volume ->
                        try {
                            if (event != TTS_ONLY) {
                                player.play(bodySound(event), volume)
                            } else {
                                awaitCancellation()
                            }
                        } catch (e: CancellationException) {
                            wasCancelled = true
                            throw e
                        }
                    },
                )
            runCurrent()

            engine.speak(TTS_ONLY)
            runCurrent()
            engine.speak(CAR_LEFT)
            advanceUntilIdle()

            assertEquals(true, wasCancelled)
            assertEquals(3, player.playedSounds.size)
            assertContentEquals(FORMULA_RADIO_SOUND, player.playedSounds[0])
            assertContentEquals(FORMULA_RADIO_SOUND, player.playedSounds[1])
            assertContentEquals(CAR_LEFT_SOUND, player.playedSounds[2])
            assertEquals(null, engine.currentKey)
        }

    @Test
    fun `currentIsManualは手動イベントの再生中だけtrueを返す`() =
        runTest {
            val cancellationSignal = CompletableDeferred<Unit>()
            val player = FakeSoundPlayer(blockingSound = CAR_LEFT_SOUND, cancellationSignal = cancellationSignal)
            val engine = createEngine(player, isManualEvent = { it == CAR_LEFT })
            runCurrent()
            assertEquals(false, engine.currentIsManual)

            engine.speak(CAR_LEFT)
            runCurrent()
            assertEquals(true, engine.currentIsManual)

            cancellationSignal.complete(Unit)
            advanceUntilIdle()
        }

    @Test
    fun `speakにisManualを渡すとisManualEventがfalseでも手動として再生する`() =
        runTest {
            val cancellationSignal = CompletableDeferred<Unit>()
            val player = FakeSoundPlayer(blockingSound = RED_FLAG_SOUND, cancellationSignal = cancellationSignal)
            val engine = createEngine(player)
            runCurrent()

            engine.speak(RED_FLAG, isManual = true)
            runCurrent()

            assertEquals(true, engine.currentIsManual)
            engine.stop()
            cancellationSignal.complete(Unit)
            advanceUntilIdle()
        }

    @Test
    fun `自動イベントの再生中はcurrentIsManualがfalseを返す`() =
        runTest {
            val cancellationSignal = CompletableDeferred<Unit>()
            val player = FakeSoundPlayer(blockingSound = RED_FLAG_SOUND, cancellationSignal = cancellationSignal)
            val engine = createEngine(player, isManualEvent = { it == CAR_LEFT })
            runCurrent()

            engine.speak(RED_FLAG)
            runCurrent()

            assertEquals(false, engine.currentIsManual)

            cancellationSignal.complete(Unit)
            advanceUntilIdle()
        }

    @Test
    fun `stopで中断した後currentIsManualはfalseを返す`() =
        runTest {
            val cancellationSignal = CompletableDeferred<Unit>()
            val player = FakeSoundPlayer(blockingSound = CAR_LEFT_SOUND, cancellationSignal = cancellationSignal)
            val engine = createEngine(player, isManualEvent = { it == CAR_LEFT })
            runCurrent()

            engine.speak(CAR_LEFT)
            runCurrent()
            assertEquals(true, engine.currentIsManual)

            engine.stop()
            runCurrent()

            assertEquals(false, engine.currentIsManual)

            cancellationSignal.complete(Unit)
            advanceUntilIdle()
        }

    @Test
    fun `手動の再生が自然に終わるとcurrentIsManualはfalseを返す`() =
        runTest {
            val player = FakeSoundPlayer()
            val engine = createEngine(player, isManualEvent = { it == CAR_LEFT })
            runCurrent()

            engine.speak(CAR_LEFT)
            advanceUntilIdle()

            assertEquals(false, engine.currentIsManual)
            assertEquals(null, engine.currentKey)
        }

    @Test
    fun `手動が自動を中断した停止待ちの間も手動イベントを再生中として返す`() =
        runTest {
            val cancellationSignal = CompletableDeferred<Unit>()
            val player = FakeSoundPlayer(blockingSound = RED_FLAG_SOUND, cancellationSignal = cancellationSignal)
            val engine = createEngine(player, isManualEvent = { it == CAR_LEFT })
            runCurrent()

            engine.speak(RED_FLAG)
            runCurrent()
            assertEquals(false, engine.currentIsManual)

            engine.speak(CAR_LEFT)
            runCurrent()

            // 前の再生の停止待ち中で、手動イベントはまだ play() に入っていない
            assertEquals(CAR_LEFT_KEY, engine.currentKey)
            assertEquals(true, engine.currentIsManual)
            assertEquals(2, player.playedSounds.size)

            cancellationSignal.complete(Unit)
            advanceUntilIdle()

            assertContentEquals(CAR_LEFT_SOUND, player.playedSounds.last())
        }

    @Test
    fun `再生が始まると再生中、終わると再生中ではないと通知する`() =
        runTest {
            val changes = mutableListOf<Boolean>()
            val engine = createEngine(FakeSoundPlayer(), onPlaybackActiveChanged = { changes += it })
            runCurrent()

            engine.speak(CAR_LEFT)
            advanceUntilIdle()

            assertEquals(listOf(true, false), changes)
        }

    @Test
    fun `previewStartSoundの開始音も再生中として通知し、終わると再生中ではないと通知する`() =
        runTest {
            val changes = mutableListOf<Boolean>()
            val engine = createEngine(FakeSoundPlayer(), onPlaybackActiveChanged = { changes += it })
            runCurrent()

            engine.previewStartSound(FORMULA_RADIO)
            advanceUntilIdle()

            assertEquals(listOf(true, false), changes)
        }

    @Test
    fun `previewStartSoundの再生中にstopすると再生中ではないと通知する`() =
        runTest {
            val changes = mutableListOf<Boolean>()
            val player = FakeSoundPlayer(blockingSound = FORMULA_RADIO_SOUND)
            val engine = createEngine(player, onPlaybackActiveChanged = { changes += it })
            runCurrent()

            engine.previewStartSound(FORMULA_RADIO)
            runCurrent()
            assertEquals(listOf(true), changes)
            engine.stop()
            advanceUntilIdle()

            assertEquals(listOf(true, false), changes)
        }

    @Test
    fun `previewStartSoundを続けて呼ぶと前の試聴の終了を通知してから次の試聴の開始を通知する`() =
        runTest {
            val changes = mutableListOf<Boolean>()
            val player = FakeSoundPlayer(blockingSound = FORMULA_RADIO_SOUND)
            val engine = createEngine(player, onPlaybackActiveChanged = { changes += it })
            runCurrent()

            engine.previewStartSound(FORMULA_RADIO)
            runCurrent()
            engine.previewStartSound(ELECTRONIC_NOISE)
            advanceUntilIdle()

            // 最初の試聴が中断されて一度途切れ、次の試聴が始まる
            assertEquals(listOf(true, false, true, false), changes)
        }

    @Test
    fun `playStartSoundForKeyの開始音も再生中として通知し、終わると再生中ではないと通知する`() =
        runTest {
            val changes = mutableListOf<Boolean>()
            val engine = createEngine(FakeSoundPlayer(), onPlaybackActiveChanged = { changes += it })
            runCurrent()

            engine.playStartSoundForKey(CAR_LEFT_KEY)

            assertEquals(listOf(true, false), changes)
        }

    @Test
    fun `playStartSoundForKeyの呼び出し元をキャンセルすると再生中ではないと通知する`() =
        runTest {
            val changes = mutableListOf<Boolean>()
            val player = FakeSoundPlayer(blockingSound = FORMULA_RADIO_SOUND)
            val engine = createEngine(player, onPlaybackActiveChanged = { changes += it })
            runCurrent()

            val job = launch { engine.playStartSoundForKey(CAR_LEFT_KEY) }
            runCurrent()
            job.cancel()
            advanceUntilIdle()

            assertEquals(listOf(true, false), changes)
        }

    @Test
    fun `開始の通知が例外で失敗しても開始音だけの再生中フラグを戻し、次の再生は通常どおり通知する`() =
        runTest {
            val changes = mutableListOf<Boolean>()
            var failNext = true
            val engine =
                createEngine(
                    FakeSoundPlayer(),
                    onPlaybackActiveChanged = {
                        changes += it
                        if (it && failNext) {
                            failNext = false
                            error("notify failed")
                        }
                    },
                )
            runCurrent()

            engine.previewStartSound(FORMULA_RADIO)
            advanceUntilIdle()
            // 失敗した開始通知の後も、フラグが残らず再生中ではないと通知される
            assertEquals(listOf(true, false), changes)

            engine.previewStartSound(FORMULA_RADIO)
            advanceUntilIdle()

            assertEquals(listOf(true, false, true, false), changes)
        }

    @Test
    fun `開始音が未ロードで何も再生しないpreviewStartSoundは通知しない`() =
        runTest {
            val changes = mutableListOf<Boolean>()
            val engine =
                createEngine(
                    FakeSoundPlayer(),
                    onPlaybackActiveChanged = { changes += it },
                    startSoundResourceLoader = { error("load failed") },
                )
            runCurrent()

            engine.previewStartSound(FORMULA_RADIO)
            advanceUntilIdle()

            assertEquals(emptyList(), changes)
        }

    @Test
    fun `stopで中断すると再生中ではないと通知する`() =
        runTest {
            val changes = mutableListOf<Boolean>()
            val player = FakeSoundPlayer(blockingSound = CAR_LEFT_SOUND)
            val engine = createEngine(player, onPlaybackActiveChanged = { changes += it })
            runCurrent()

            engine.speak(CAR_LEFT)
            runCurrent()
            engine.stop()

            assertEquals(listOf(true, false), changes)
        }

    @Test
    fun `読み上げが例外で終わっても再生中ではないと通知し、公開状態を消す`() =
        runTest {
            val changes = mutableListOf<Boolean>()
            val engine =
                createEngine(
                    FakeSoundPlayer(),
                    onPlaybackActiveChanged = { changes += it },
                    customSpeak = { _, _ -> error("tts failed") },
                )
            runCurrent()

            engine.speak(CAR_LEFT)
            advanceUntilIdle()

            assertEquals(listOf(true, false), changes)
            assertEquals(null, engine.currentKey)
            assertEquals(false, engine.currentIsManual)
        }

    @Test
    fun `キューの先頭が例外で終わっても待機中のイベントへ引き継いで再生中のままにする`() =
        runTest {
            val changes = mutableListOf<Boolean>()
            val player = FakeSoundPlayer()
            val engine =
                createEngine(
                    player,
                    onPlaybackActiveChanged = { changes += it },
                    customSpeak = { event, volume ->
                        if (event == CAR_LEFT) error("tts failed")
                        player.play(bodySound(event), volume)
                    },
                )
            runCurrent()

            engine.speak(CAR_LEFT, queue = true)
            engine.speak(RED_FLAG, queue = true)
            advanceUntilIdle()

            assertEquals(listOf(true, false), changes)
        }

    @Test
    fun `キューで待機中のイベントへ引き継ぐ間は再生中のまま通知を繰り返さない`() =
        runTest {
            val changes = mutableListOf<Boolean>()
            val engine = createEngine(FakeSoundPlayer(), onPlaybackActiveChanged = { changes += it })
            runCurrent()

            engine.speak(CAR_LEFT, queue = true)
            engine.speak(RED_FLAG, queue = true)
            advanceUntilIdle()

            assertEquals(listOf(true, false), changes)
        }

    @Test
    fun `何も再生していないときにキューへ積んだイベントは再生が始まる前から再生中として返す`() =
        runTest {
            val player = FakeSoundPlayer()
            val engine = createEngine(player, isManualEvent = { it == CAR_LEFT })
            runCurrent()

            engine.speak(CAR_LEFT, queue = true)

            // 再生ジョブはまだ実行されていない
            assertEquals(0, player.playedSounds.size)
            assertEquals(CAR_LEFT_KEY, engine.currentKey)
            assertEquals(true, engine.currentIsManual)

            advanceUntilIdle()

            assertEquals(null, engine.currentKey)
            assertEquals(false, engine.currentIsManual)
        }

    @Test
    fun `再生中にキューへ積んだイベントは再生中のイベントの公開状態を変えない`() =
        runTest {
            val cancellationSignal = CompletableDeferred<Unit>()
            val player = FakeSoundPlayer(blockingSound = RED_FLAG_SOUND, cancellationSignal = cancellationSignal)
            val engine = createEngine(player, isManualEvent = { it == CAR_LEFT })
            runCurrent()

            engine.speak(RED_FLAG)
            runCurrent()
            engine.speak(CAR_LEFT, queue = true)
            runCurrent()

            assertEquals(RED_FLAG_KEY, engine.currentKey)
            assertEquals(false, engine.currentIsManual)

            engine.stop()
            cancellationSignal.complete(Unit)
            advanceUntilIdle()
        }

    @Test
    fun `再生が終わったらキューで待機している次のイベントのキーと手動フラグへ公開状態を引き継ぐ`() =
        runTest {
            val gate = CompletableDeferred<Unit>()
            var observed: Pair<String?, Boolean>? = null
            var engineRef: TestEngine? = null
            val engine =
                createEngine(
                    FakeSoundPlayer(),
                    isManualEvent = { it == CAR_LEFT },
                    customSpeak = { event, _ ->
                        if (event == RED_FLAG) {
                            gate.await()
                            // 先頭の再生の終了処理の後、次のジョブが再開する前に実行されるよう、ここで積んでおく
                            launch { observed = engineRef?.let { it.currentKey to it.currentIsManual } }
                        }
                    },
                )
            engineRef = engine
            runCurrent()

            engine.speak(RED_FLAG)
            runCurrent()
            engine.speak(CAR_LEFT, queue = true)
            engine.speak(LEFT_APPROACH, queue = true)
            runCurrent()
            assertEquals(RED_FLAG_KEY, engine.currentKey)
            assertEquals(false, engine.currentIsManual)

            gate.complete(Unit)
            advanceUntilIdle()

            assertEquals(CAR_LEFT_KEY to true, observed)
            assertEquals(null, engine.currentKey)
        }

    @Test
    fun `非キューの割り込みが終わると残したキューのキーと手動フラグへ公開状態を引き継ぐ`() =
        runTest {
            val gate = CompletableDeferred<Unit>()
            var observed: Pair<String?, Boolean>? = null
            var engineRef: TestEngine? = null
            val engine =
                createEngine(
                    FakeSoundPlayer(),
                    isManualEvent = { it == CAR_LEFT },
                    customSpeak = { event, _ ->
                        if (event == LEFT_APPROACH) {
                            gate.await()
                            // 終了処理の後、次のジョブが再開する前に実行されるよう、ここで積んでおく
                            launch { observed = engineRef?.let { it.currentKey to it.currentIsManual } }
                        }
                    },
                )
            engineRef = engine
            runCurrent()

            engine.speak(RED_FLAG)
            engine.speak(CAR_LEFT, queue = true)
            engine.speak(LEFT_APPROACH)
            runCurrent()
            assertEquals(false, engine.currentIsManual)

            gate.complete(Unit)
            advanceUntilIdle()

            assertEquals(CAR_LEFT_KEY to true, observed)
            assertEquals(null, engine.currentKey)
        }

    @Test
    fun `キャンセルされた再生が正常終了しても残したキューの公開状態へ引き継がない`() =
        runTest {
            val gate = CompletableDeferred<Unit>()
            var observed: Pair<String?, Boolean>? = null
            var engineRef: TestEngine? = null
            val engine =
                createEngine(
                    FakeSoundPlayer(),
                    isManualEvent = { it == CAR_LEFT },
                    customSpeak = { event, _ ->
                        if (event == RED_FLAG) {
                            // 協調的でない読み上げを再現するため、キャンセル後も続けて正常終了する
                            withContext(NonCancellable) { gate.await() }
                            // 停止完了待ちが再開する前に実行されるよう、ここで積んでおく
                            launch { observed = engineRef?.let { it.currentKey to it.currentIsManual } }
                        }
                    },
                )
            engineRef = engine
            runCurrent()

            engine.speak(RED_FLAG)
            runCurrent()
            engine.speak(CAR_LEFT, queue = true)
            engine.speak(LEFT_APPROACH)
            runCurrent()
            gate.complete(Unit)
            advanceUntilIdle()

            assertEquals("${LEFT_APPROACH}_key" to false, observed)
        }

    @Test
    fun `読み上げが例外で終わった場合は記録して例外を伝播させない`() =
        runTest {
            val error = IllegalStateException("tts failed")
            val propagated = mutableListOf<Throwable>()
            withCapturedNarratorError(error) {
                val engine =
                    createEngine(
                        FakeSoundPlayer(),
                        exceptionHandler = CoroutineExceptionHandler { _, e -> propagated += e },
                        customSpeak = { _, _ -> throw error },
                    )
                runCurrent()

                engine.speak(CAR_LEFT)
                advanceUntilIdle()

                assertEquals(emptyList(), propagated)
                verify(exactly = 1) { captureNarratorError(error) }
            }
        }

    @Test
    fun `設定Flowの購読が例外で終わった場合は記録して例外を伝播させない`() =
        runTest {
            val error = IllegalStateException("flow failed")
            val propagated = mutableListOf<Throwable>()
            withCapturedNarratorError(error) {
                createEngine(
                    FakeSoundPlayer(),
                    volumeFlow = flow { throw error },
                    exceptionHandler = CoroutineExceptionHandler { _, e -> propagated += e },
                )

                advanceUntilIdle()

                assertEquals(emptyList(), propagated)
                verify(exactly = 1) { captureNarratorError(error) }
            }
        }

    @Test
    fun `開始音のプレビュー再生が例外で終わった場合は記録して例外を伝播させない`() =
        runTest {
            val error = IllegalStateException("play failed")
            val propagated = mutableListOf<Throwable>()
            withCapturedNarratorError(error) {
                val engine =
                    createEngine(
                        FakeSoundPlayer(playFailure = error),
                        exceptionHandler = CoroutineExceptionHandler { _, e -> propagated += e },
                    )
                runCurrent()

                engine.previewStartSound(FORMULA_RADIO)
                advanceUntilIdle()

                assertEquals(emptyList(), propagated)
                verify(exactly = 1) { captureNarratorError(error) }
            }
        }

    private inline fun withCapturedNarratorError(
        error: Throwable,
        block: () -> Unit,
    ) {
        val errorCapture = Class.forName("kurou.kodriver.core.narrator.NarratorErrorCaptureKt").kotlin
        mockkStatic(errorCapture)
        every { captureNarratorError(error) } returns Unit
        try {
            block()
            confirmVerified(errorCapture)
        } finally {
            unmockkStatic(errorCapture)
        }
    }

    @Suppress("LongParameterList")
    private fun TestScope.createEngine(
        player: FakeSoundPlayer,
        volumeFlow: Flow<Int> = flowOf(100),
        startSoundTypeFlow: Flow<String> = flowOf(FORMULA_RADIO),
        startSoundEnabledStatesFlow: Flow<Map<String, Boolean>> = flowOf(emptyMap()),
        manualStartSoundEnabledFlow: Flow<Boolean> = flowOf(true),
        isCustomSpeakEvent: (String) -> Boolean = { true },
        isManualEvent: (String) -> Boolean = { false },
        onPlaybackActiveChanged: (Boolean) -> Unit = {},
        exceptionHandler: CoroutineExceptionHandler = CoroutineExceptionHandler { _, _ -> },
        customSpeak: suspend (String, Int) -> Unit = { event, volume -> player.play(bodySound(event), volume) },
        startSoundResourceLoader: suspend (String) -> ByteArray = { path ->
            when (path) {
                FORMULA_RADIO_PATH -> FORMULA_RADIO_SOUND
                ELECTRONIC_NOISE_PATH -> ELECTRONIC_NOISE_SOUND
                else -> error("unexpected path: $path")
            }
        },
    ): TestEngine =
        NarratorEngine(
            soundPlayer = player,
            resources =
                WavResources(
                    startSoundTypeToFile =
                        mapOf(
                            FORMULA_RADIO to FORMULA_RADIO_PATH,
                            ELECTRONIC_NOISE to ELECTRONIC_NOISE_PATH,
                        ),
                    startSoundResourceLoader = startSoundResourceLoader,
                ),
            eventToKey = { event -> "${event}_key" },
            defaultStartSoundType = FORMULA_RADIO,
            volumeFlow = volumeFlow,
            startSoundTypeFlow = startSoundTypeFlow,
            startSoundEnabledStatesFlow = startSoundEnabledStatesFlow,
            manualStartSoundEnabledFlow = manualStartSoundEnabledFlow,
            customSpeak = customSpeak,
            isCustomSpeakEvent = isCustomSpeakEvent,
            isManualEvent = isManualEvent,
            onPlaybackActiveChanged = onPlaybackActiveChanged,
            scope = CoroutineScope(StandardTestDispatcher(testScheduler) + exceptionHandler),
        )

    private fun bodySound(event: String): ByteArray =
        when (event) {
            CAR_LEFT -> CAR_LEFT_SOUND
            LEFT_APPROACH -> LEFT_APPROACH_SOUND
            RED_FLAG -> RED_FLAG_SOUND
            else -> error("unexpected event: $event")
        }

    private companion object {
        const val TTS_ONLY = "tts_only"
        const val TTS_ONLY_KEY = "tts_only_key"
        const val CAR_LEFT = "car_left"
        const val LEFT_APPROACH = "left_approach"
        const val RED_FLAG = "red_flag"
        const val UNKNOWN_EVENT = "unknown_event"
        const val FORMULA_RADIO = "formula_radio"
        const val ELECTRONIC_NOISE = "electronic_noise"
        const val CAR_LEFT_KEY = "car_left_key"
        const val RED_FLAG_KEY = "red_flag_key"
        const val FORMULA_RADIO_PATH = "files/formula_radio.wav"
        const val ELECTRONIC_NOISE_PATH = "files/electronic_noise.wav"
        val CAR_LEFT_SOUND = byteArrayOf(1)
        val LEFT_APPROACH_SOUND = byteArrayOf(2)
        val RED_FLAG_SOUND = byteArrayOf(3)
        val FORMULA_RADIO_SOUND = byteArrayOf(4)
        val ELECTRONIC_NOISE_SOUND = byteArrayOf(5)
    }
}

private class FakeSoundPlayer(
    private val blockingSound: ByteArray? = null,
    private val cancellationSignal: CompletableDeferred<Unit>? = null,
    private val playFailure: Throwable? = null,
) : SoundPlayer {
    val playedSounds = mutableListOf<ByteArray>()
    val playedVolumes = mutableListOf<Int>()
    var cancelledCount = 0

    override suspend fun play(
        bytes: ByteArray,
        volume: Int,
    ) {
        playedSounds += bytes
        playedVolumes += volume
        playFailure?.let { throw it }
        if (blockingSound != null && bytes.contentEquals(blockingSound)) {
            try {
                awaitCancellation()
            } finally {
                cancelledCount++
                withContext(NonCancellable) {
                    cancellationSignal?.await()
                }
            }
        }
    }
}
