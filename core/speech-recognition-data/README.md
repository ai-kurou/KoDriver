# speech-recognition-data

マイクからの音声入力と音声認識、マイク権限の確認を実装するJVM / Androidマルチプラットフォームモジュールです。`:core:domain` の `SpeechRecognitionRepository` / `MicrophoneRepository` / `AudioInputDeviceRepository` / `RecordAudioPermissionRepository` を実装し、Koin には `speechRecognitionDataModule` で登録します（Desktop は jvmMain、Android は androidMain の同名モジュール）。`Context` は Koin から解決します。

- `speech`: マイクからの聞き取り（音声認識）。
  - `setMode`（`SpeechRecognitionMode`）で聞き取る内容を切り替える。
  - モードは Repository が保持し（初期値はウェイクワード待ちで、聞き取りの開始では上書きしない。開始の前に設定するのは呼び出し側）、`SpeechTranscriber.setMode` へ `TranscriberModeSync` が断片ごとに反映する（変化したときだけ。切り替え時は途中経過を引き継がない）。
  - 実機の Vosk（Desktop・Android 共通の `ModeSwitchingTranscriber`。`Recognizer` は `VoskRecognizerAdapter` で `VoskRecognizerPort` に包む）は、語彙を `wakeWordGrammar`（「コ」「この」付きのウェイクワードを語彙の語に分けた空白区切りの句と `[unk]`。単独の「ドライバー」は渡さない。モデルの語彙に無い語は無視されるため、語彙にある語だけを渡す）に絞った Recognizer（ウェイクワード待ち）と、手動読み上げの語句に絞った Recognizer（コマンド待ち）を持って切り替え、`Paused` の間は音声を捨てる。
  - コマンド待ちの語彙は `commandGrammar`（`CommandGrammar.kt`）が作る。登録済みの全シミュレーターの手動読み上げの語句（`ReadoutItemKeyRegistry`。音声認識の照合と同じ定義）を、モデルの語彙ファイル（`graph/words.txt`）の語の最少個数に分け、空白で区切った句と `[unk]` にする（語彙に無い語はVoskに無視され、その語句が認識されなくなるため）。語彙の語に分けられない語句は文法から外す。項目の語句がすべて文法から外れて音声で呼べなくなった手動読み上げの項目があれば、その項目（シミュレーターID・項目キー・語句）を1回の `captureError` でログに残す（一部の語句だけ外れた項目は記録しない。カタカナ等の残る言い方で呼べるため）。1つも文法にできない・語彙ファイルが無いときは語彙を絞らない。絞り込みは全シミュレーターの和集合で、選択中のシミュレーターの語句だけの照合は従来どおり `SpeechRecognitionCommandHandler` が行う。
  - Android は下の Vosk 版を使う。
  - Desktop は `JvmSpeechRecognitionRepository` が、選択マイク（保存済みの名前が `AudioInputDeviceRepository` の一覧にあればそれ、なければ・未選択なら一覧の先頭、一覧が空なら既定）の音声を `MicrophoneRepository` から受け取り、断片ごとに音量（`Level`）も流し（16bit PCM の RMS をフルスケールに対する dB にして、-60 dB を0、-10 dB を1として正規化する `pcmLevel`。話し声で十分に振れるようにするため線形にしない）、`SpeechTranscriber`（実機は Vosk の `ModeSwitchingTranscriber`）で認識して `Partial` / `Recognized`（確定は信頼度順の最大5候補、空白は除去）として流す。音量ゲートとして、ウェイクワード検出中（`WakeWord`）と、「コマンド受付中もカットする」がオンのときのコマンド受付中（`Command`）に、音量が閾値（その他タブ「マイク設定」の「小さい音をカット」の段階 × 0.05。既定は3段階で0.15、0段階なら常に開く。上記以外のモード（既定ではコマンド受付中、読み上げ中）は常に開き、ホールドも捨てる。「コマンド受付中もカットする」の設定と段階の変更は、聞き取りを続けたまま次の断片から反映する）未満の断片は実音声の代わりに同じ長さの無音を認識器へ渡す（確定を促すため認識器の呼び出し自体は続ける）。閾値以上の断片のあとは500ms（`VOLUME_GATE_HOLD_CHUNKS` = 5断片）だけ実音声を通す。表示用の `Level` は実音量のまま流す。
  - 断片ごとの認識（音量・モード反映・途中経過の重複排除・確定結果）、認識器の生成失敗の扱い、認識中の想定外の例外の `Failed(RecognitionFailed)` 変換は、Desktop・Android 共通の `RecognitionPipeline` / `createOrNull` / `failRecognitionOnError`（commonMain）が担う。
  - 日本語モデル（`vosk-model-small-ja-0.22`）はデスクトップアプリのパッケージにリソースとして同梱し（`:app:desktopApp` の `prepareVoskModel` がビルド時にチェックサムを検証して取得する）、`resolveVoskModelDirectory` が `~/.kodriver/vosk-model-ja`（手動配置。あれば優先）、無ければ同梱先（`compose.application.resources.dir` 配下の `vosk-model-ja`）の順に探す。
  - どちらにも無い・読み込めない（対応外OSのネイティブライブラリを含む）ときは `Failed(Unavailable)` を流して完了する。
  - 認識は `Dispatchers.Default` で行う。
  - マイクの取得失敗は `Failed(MicrophoneUnavailable)`、認識中の想定外の例外は `Failed(RecognitionFailed)` として理由を区別して流し、マイクを開けない失敗・認識モデルの未配置・認識中の例外は `captureError` でログに残す（無音はマイクのミュートやOSの設定が原因のため記録せず、デバイス名も記録しない）。
  - Desktop は、マイクの音声が無音の間と切断されている間も聞き取りを終了せず、`NoSignal` を流し、音声が届いたら `SignalRestored` を流す。マイクを開けない・使えなくなったときは、Android と同じ待ち時間と回数（1秒から倍々に最大30秒、10回連続で失敗したら終了）で開き直す。一度音声を受け取ったあとは、別のマイクに切り替えず同じマイクを開き直す（この間は画面の一覧を取得し直しても切り替えない。利用者がデバイスを選んだ場合は切り替える）。
  - Voskは認識結果をUTF-8で返すが、JNAは既定でOSの文字コード（日本語WindowsではMS932）で読んで文字化けするため、Voskの読み込み前に `jna.encoding=UTF-8` を指定する（`useUtf8ForVoskStrings`）。
- `speech`（Android）: OSの `SpeechRecognizer` は認識を始めるたびに開始音（ポロン・テロン）を鳴らすため、`AndroidVoskSpeechRecognitionRepository` が `AudioRecord`（`PcmRecorder`）でマイクを開きっぱなしにし、Desktop と同じ `SpeechTranscriber`（Vosk、`AndroidVoskSpeechTranscriberFactory`）で認識して `Level` / `Partial` / `Recognized` を流す。
  - 日本語モデル（`vosk-model-small-ja-0.22`）は `:app:androidApp` の `prepareVoskModel` がビルド時に取得し、全ビルドの assets に同梱する。
  - Vosk の `Model` は assets を直接読めないため、初回とアプリの更新後に端末の内部ストレージへ展開する（`VoskModelInstaller`。展開先の `.ready` に、アプリの最終更新時刻を version として展開の完了後に書き、無い・version が違うときは古い内容を消して展開し直す。同梱モデルを差し替えても古いモデルのまま残らない）。
  - 権限不足は `Failed(PermissionDenied)`、モデルの未同梱・読み込み失敗は `Failed(Unavailable)`、マイクを開けない・読み取れない場合は `Failed(MicrophoneUnavailable)`、認識中の例外は `Failed(RecognitionFailed)` を流して完了する。
- `speech`（確認音）: ウェイクワード検出時の確認音を鳴らす `SpeechRecognitionChimePlayer` の実装（`JvmSpeechRecognitionChimePlayer` は `javax.sound.sampled`、`AndroidSpeechRecognitionChimePlayer` は静的な `AudioTrack`）。
  - Android の確認音は読み上げ・開始音と同じ用途（その他タブで選んだ音声用途。`android_sound_audio_usage` の provider）で鳴らす。システム効果音の用途は、おやすみモードなどで消音されるため使わない。
  - 音は資源を持たず、確認音の種類（`SpeechRecognitionChime`）ごとの波形が計算で作る（モノラル16ビット44.1kHz）。
  - ウェイクワード検出は `wakeWordChimePcm()`（880Hz→1318.5Hzの短い上昇2音、約220ms）、コマンド待ちの時間切れは `commandTimeoutChimePcm()`（660Hz→440Hzの短い下降2音、約200ms）で、向きを逆にして聞き分けられるようにしている。
  - 読み上げの開始音（WAV）は `:core:narrator` にあるが、`:core:*data` から `:core:narrator` へは依存できないため（`moduleGraphAssert`）、このモジュールで別に鳴らす。
  - Desktop は `write` / `drain` が取り消しに応じないため、取り消されたら別スレッドから出力ラインを `stop` / `flush` して戻らせ（読み上げの開始で打ち切った確認音が読み上げに重ならないようにする）、ラインを閉じる。
  - 出力デバイス・`AudioTrack` の生成は差し替え可能にしてあり、テストでは実機の出力なしで検証する（実際に音が鳴ることは実機でしか確認できない）。
- `speech`（コマンドの案内）: 音声タブの一覧に出す「読み上げ項目と、それを読み上げさせる語句」を返す `RegistrySpeechCommandGuideRepository`（Desktop・Android 共通、commonMain）。
  - `ReadoutItemKeyRegistry` の手動読み上げ spec（`ManualReadoutSimulatorSpec`）の項目定義と `itemPhrases` から、`ManualReadoutItemCategory` の順にカテゴリでまとめ、項目は定義順に並べる。語句を持たない項目・カテゴリ、未登録・手動読み上げ非対応のシミュレーターは含めない（空を返す）。
  - 語句は音声認識の照合（各シミュレーターの `match*ManualReadoutPhrase`）と同じ定義なので、一覧に出る言い方と実際に反応する言い方は一致する。
- `microphone`: Desktop（JVM）のマイク入力。
  - `JvmAudioInputDeviceRepository` が入力デバイスの名前一覧を、`JvmMicrophoneRepository` が指定デバイス（null は既定）の音声を16kHz・モノラル・16bit PCM の100ミリ秒ごとの断片（`MicrophoneAudioEvent.Chunk`）として流す。
  - OS依存部分は `AudioInputSource` / `AudioCapture` に分け、実機は `JavaSoundAudioInputSource`（`javax.sound.sampled`）が担う。
  - デバイスを開けない・取得中に使えなくなったときは `Failed` を流して完了する。完全な無音（全バイト0）が5秒続いたら `NoSignal` を流して取得を続け、音声が届いたら `SignalRestored` を流す。
  - Windows のデスクトップアプリにはマイク権限のダイアログがなく、プライバシー設定でブロックされていても開けて全ゼロが届くため、権限の代わりに無音で検出する。
  - デバイスは名前で選ぶが、名前は安定したIDではない。
  - 取得は別コルーチンで行い、収集のキャンセル時は読み込み中でもデバイスを閉じて解除する。
  - 0バイトの読み込みが100回続いたときも `Failed(Unavailable)` にする。
  - 同名のデバイスは一覧に1件で、開くときは名前が一致するものを順に試す。
  - Desktop では上記の音声認識がこの断片を使う。
  - Android には登録しない。
- `device`: マイク（RECORD_AUDIO）権限の確認。Android は `AndroidRecordAudioPermissionRepository`、Desktop は常に許可済みを返す `JvmRecordAudioPermissionRepository`。

<!-- MODULE-GRAPH-START -->
## Module Dependencies

![Module Graph](../../docs/graphs/core-speech-recognition-data.svg)
<!-- MODULE-GRAPH-END -->

## ライセンス

- Vosk 本体は Apache-2.0。Desktop は `com.alphacephei:vosk`、Android は `com.alphacephei:vosk-android`（バージョンは `gradle/libs.versions.toml` が正）。
- 同梱の日本語モデル `vosk-model-small-ja-0.22` は Apache-2.0。配布元は https://alphacephei.com/vosk/models 。
- Vosk が実行時に使う JNA（`net.java.dev.jna:jna`）は LGPL-2.1 と Apache-2.0 のデュアルライセンス。ライセンス画面には Apache-2.0 として登録している。
- vosk-android の AAR（`libvosk.so`）には LICENSE・NOTICE が同梱されていない。上流の `android/lib/build-vosk.sh` によると、Kaldi（Apache-2.0）・OpenFst 1.8.0（Apache-2.0）・OpenBLAS 0.3.20（BSD-3-Clause）・CLAPACK 3.2.1（BSD-3-Clause）を静的にリンクしている。これらはライセンス画面に個別に登録している。
- Desktop 用 `vosk` の JAR の Windows 版には MinGW ランタイム（`libstdc++-6.dll`、`libgcc_s_seh-1.dll`、`libwinpthread-1.dll`）が同梱されている。これらの表記は未対応（ランタイム例外付きライセンス）。

ライセンス画面への登録は [`feature/other-license-detail/README.md`](../../feature/other-license-detail/README.md) を参照。
