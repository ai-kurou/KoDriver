# narrator

開始音の再生と TTS 読み上げを制御する narrator feature（`feature:lmu-windows-narrator` / `feature:gt7-ps5-narrator` /
`feature:ace-windows-narrator` / `feature:acr-windows-narrator` / `feature:iracing-windows-narrator`）が共通で利用する、開始音の WAV 再生基盤モジュールです（読み上げ本文は各 feature が OS 標準 TTS で処理します）。

`SoundPlayer` はプラットフォームごとに JVM（`javax.sound.sampled`）/ Android（`SoundPool`）の
実装を提供します。JVM/Android 実装は Bluetooth A2DP 接続時の音切れ対策（末尾への無音追記・アンロードタイミングの調整）を
含みます。`NarratorErrorCapture` は再生失敗を Sentry へ送出する expect/actual です。

開始音の `formula_radio.wav` と `electronic_noise.wav`、Compose Multiplatform Resources による読み込み関数
`readStartSoundBytes`、各 feature が共有するリソースパス定数を提供します。リソースは `commonMain/composeResources/files/`
に置き、実 WAV として読み取れることを `jvmTest` で検証します。

`wavDurationMs`（`WavDuration.kt`）は WAV（RIFF）ヘッダから再生時間を求める純粋関数です。再生完了を通知しない
`SoundPool` を使う Android 実装が、再生時間だけ待ってから `stop()` するために利用します（JVM 実装は
`SourceDataLine.drain()` で完了を検知できるため不要）。`fmt ` が先頭に無い WAV や `fmt ` と `data` の間に `LIST` などを
挟む WAV、奇数サイズのチャンク・本文が空のチャンクに対応し、壊れたチャンクサイズ（負値・オーバーフローする
巨大値）や `byteRate` を含まない短い `fmt ` では走査を打ち切って `null`（再生時間不明）を返します。Android 実装は `null` のとき Sentry へ報告したうえで、音声が全く鳴らなく
なるのを避けるためフォールバックの待ち時間を使います。プラットフォーム非依存の純粋なバイト列解析なので
`commonMain` に置き、`jvmTest` でテストしています（`androidMain` の `private companion object` に置くとテストできません）。

`NarratorEngine<EVENT, START_TYPE, KEY>` は開始音の WAV 再生とカスタム読み上げ（OS標準TTS）の共通実装です。`:core:domain` の
`SpeechEvent` / `ReadoutStartSoundType` / `ReadoutItemKey` を型パラメータとして受け取る形にすることで、
`:core:narrator` 自体は `:core:domain` に依存しません（`moduleGraphAssert` の `maxHeight` 制約を超えないため）。
開始音タイプ→ファイルパスのマップ・開始音を読み込む `startSoundResourceLoader`・イベントからキーへの変換関数 `eventToKey` をコンストラクタで
受け取ることで、5つの narrator feature がそのまま利用できます。各 feature は `TextToSpeechEngine` を実装する薄い
アダプタ（`LmuWindowsNarratorEngine` など）でこのエンジンをラップします。非キューの `speak` や `stop()` が
連続して呼ばれても、直前にキャンセルした再生ジョブの停止処理が完了するまで新しい再生を
始めないよう `stopBarrier` で待ち合わせます。

`currentKey` / `currentIsManual` は、再生中だけでなくキューで再生待ちのイベントも公開します。何も再生していないときに
`speak(queue = true)` したイベントは、`play()` に入る前から再生中として返します（非キューの `speak` と同じ）。
再生中・再生待ちがあるときに積んだイベントは待機リストに保持し、先行する再生が終わった時点で、次の待機イベントの
キー・手動フラグへ公開状態を引き継ぎます。公開しないと、再生待ちの間に届いた別のイベントが「再生中なし」と判定して
待機中のジョブをキャンセルしたり、直前のイベントの手動フラグが次のイベントの優先度判定に残ったりします。
非キューの `speak` は再生中のイベントを止めて割り込みます。止めたイベントは再開しませんが、キューで追加してまだ
再生を始めていないイベント（停止完了待ちの先頭を含む）は残し、割り込んだイベントの後に元の順で再生します。
再生開始と割り込みがほぼ同時の場合は、冒頭が鳴ったイベントが最初から再生し直される可能性があります。
`stop()`・`previewStartSound()`・`playStartSoundForKey()` は待機リストもすべて破棄します。

`NarratorEngine` の `isCustomSpeakEvent` が true のイベントは、開始音の後に `customSpeak` へ本文と音量を渡す。false のイベントは再生対象外で、イベント別のWAV本文は持たない。
本文は`SpeakTextUseCase`を通じ、保存済み音声ID・読み上げ速度（0.5〜2.0、既定1.0）・声の高さ（0.5〜2.0、既定1.0）を使う。
速度と声の高さはUseCaseの呼び出し時に取得し、OS標準TTSの本文に適用する。開始音のWAVには適用しない。

`platformSoundModule(qualifier)` は `SoundPlayer` のプラットフォーム実装を、呼び出し側が指定した Koin の named
修飾子付きでバインドする expect/actual です。5つの narrator feature は同一の Koin コンテナに同時にロードされるため、
`named("lmu_windows")` / `named("gt7_ps5")` / `named("ace_windows")` / `named("acr_windows")` / `named("iracing_windows")` のように feature ごとに異なる修飾子を渡すことで、
`SoundPlayer` の登録が衝突しないようにしています。

`speakWithPriority<KEY>(...)`（`NarratorPriority.kt`）は、5つの narrator feature の `XxxNarratorEventProcessor` が
共通で利用する優先度判定ロジックです。処理は次の4経路に分岐します。

| # | 条件 | 動作 | 対応する `NarrationOutcome` |
| --- | --- | --- | --- |
| 1 | キュー再生が有効 | 優先度判定をせず `speak(queue = true)` でキューへ追加 | `QUEUED` |
| 2 | キュー再生が無効・再生中のイベントあり・優先度が負けた | `speak` を呼ばない | `SKIPPED` |
| 3 | キュー再生が無効・再生中のイベントあり・優先度が勝った | `speak(queue = false)` で割り込み | `INTERRUPTED` |
| 4 | キュー再生が無効・再生中のイベントなし | `speak(queue = false)` | `SPOKEN` |

`autoReadoutOrder` に含まれないキーは最も優先度が低いものとして扱います。

手動読み上げ用の引数 `isManual` / `currentIsManual` は、上の4経路とは別の分岐を持ちます。どちらも既定値は `false` で、
指定しない呼び出しは従来の挙動のままです（自動イベントの呼び出しは指定せず、手動読み上げの呼び出しだけが `isManual = true` を渡します）。

| 条件 | 動作 | 対応する `NarrationOutcome` |
| --- | --- | --- |
| `isManual`・再生中が自動 | 優先度判定をせず `speak(queue = false)` で割り込み | `INTERRUPTED` |
| `isManual`・再生中が手動 | `speak(queue = true)` で末尾へ追加 | `QUEUED` |
| `isManual`・再生中なし | `speak(queue = false)` | `SPOKEN` |
| 自動・キュー無効・再生中が手動（`currentIsManual`） | `speak` を呼ばない | `SKIPPED` |

手動読み上げ（`isManual = true`）の開始音は、項目ごとの有効状態（自動タブの設定）を参照せず、コンストラクタの `manualStartSoundEnabledFlow`（手動タブ全体の設定）だけで決まる。引数の既定値は常にON（`flowOf(true)`）だが、実アプリでは各narrator featureが `ObserveManualReadoutStartSoundEnabledUseCase` の値を渡すため、保存値の既定は OFF になる。ウェイクワードは `playStartSound = false` のため設定にかかわらず鳴らさない。

読み上げ元ごとの扱いは次のとおり。手動タブ（ホットキーを含む）とウェイクワード（音声認識）は、どちらも同じ手動読み上げ依頼として届き `isManual = true` で渡される（ウェイクワードは既定で開始音を鳴らさないだけの違い）。優先度とキュー設定の対象になるのは自動ルートだけで、自動タブの項目に加え、デバッグ状態詳細ペインからの読み上げ要求も同じ自動ルート（自動読み上げ順とキュー設定）で処理する。

| 読み上げ元 | 扱い | 優先度 | キュー |
| --- | --- | --- | --- |
| 自動タブ | 自動 | `autoReadoutOrder` の並び順 | 項目ごとの設定 |
| 手動タブ・ホットキー | 手動 | 判定しない | 設定なし（再生中の内容で決まる） |
| ウェイクワード | 手動 | 判定しない | 設定なし（再生中の内容で決まる） |

自動イベントでキュー再生が有効な場合は、再生中が手動でも従来どおりキューへ追加します。`NarratorEngine.currentIsManual` は、

再生中または再生待ちのイベントがあるかが変わったときは、コンストラクタの `onPlaybackActiveChanged` が変わった後の値で呼ばれます（キューで次のイベントへ引き継ぐ間は再生中のままで、通知を繰り返しません）。開始音だけを鳴らす `previewStartSound` と `playStartSoundForKey` も、前の再生の停止完了を待った後から音が終わる（または中断される）までは再生中として通知します。各 narrator はこれを `ReportSpeechPlaybackActiveUseCase` へ渡し、音声認識が読み上げ中に聞き取りを止めるために使います。
`speak(event, queue, isManual = true)` で手動として渡したイベント、またはコンストラクタの `isManualEvent` で手動と判定したイベントの再生中だけ `true` を返します（`currentKey` と同様に停止後は `false`）。LMU・GT7・ACE・ACR の各 narrator は `TextToSpeechEngine.speak(event, queue, isManual)` / `currentIsManual` を通じて手動読み上げをこの分岐に渡します。iRacing は手動読み上げに未対応で、`IracingWindowsNarratorEventProcessor` は常に `isManual = false` で呼び、優先度判定に `currentIsManual` を参照するだけです。`speak(queue = false)` で割り込んだ直後は、前の再生の停止待ちの間も新しいイベントの `currentKey` / `currentIsManual` を返すため、待機中の手動読み上げが後続のイベントにキャンセルされません。

**戻り値の `Boolean` だけでは4経路を区別できません**（経路1・3・4がいずれも `true` になります）。テレメトリログへ
保存する `NarrationOutcome` のように4経路を区別したい呼び出し側は、同ファイルの
`speakWithOutcome<KEY, OUTCOME>(...)` を利用します。`speakWithPriority` と同じ判定の経路に応じて、呼び出し側から渡された `SpeakOutcomes`（`skipped` / `queued` / `interrupted` / `spoken`）の値を返します。
特に経路4は再生中のイベントがない通常再生であり、経路3の割り込み再生と取り違えないようにしています（PR #1626）。

`NarratorEngine` と同様に `:core:domain` に依存しないよう、イベントのキーと結果の型を型パラメータで受け取り、
`speak` の実行や現在再生中のキーの取得もラムダで受け取ります。各 feature が `NarrationOutcome` の各値を渡します。

`runCatchingTelemetryLogSave`（`RunCatchingTelemetryLogSave.kt`）は、ログ保存処理を suspend ラムダで受け取ります。
ログ保存は読み上げの補助機能のため、保存失敗で以後の読み上げを止めず、`captureNarratorError` で例外を記録します。
`CancellationException` は再スローします。シミュレーター固有の保存引数や UseCase は各 feature に残します。

`narrateEvents`（`NarrateEvents.kt`）は、読み上げイベントを順に本文の確定・再生・ログ保存まで処理する共通ループです。
LMU と ACE の `XxxNarratorEventProcessor` が利用します。本文の解決に失敗した、または本文が空のイベントは再生せず
スキップとして記録し、本文があるのに再生側がスキップ（優先度負け）したイベントがあれば `true` を返します。
`:core:domain` に依存しないよう、本文の解決・再生・ログの組み立てと保存はラムダで受け取ります。

`TelemetryLogJson`（`TelemetryLogJson.kt`）は、LMU・GT7・ACE・ACR の narrator feature が読み上げイベントをテレメトリログとして
保存する際に使う kotlinx.serialization の共通設定（`encodeDefaults` / `explicitNulls`）です。UDP/共有メモリ由来の
Float/Double フィールドが NaN/Infinity を取りうる GT7/ACE/ACR では、
`TelemetryLogJsonAllowingSpecialFloatingPoint` を利用します。同ファイルの `String.toJsonStringLiteral()` は、
ログ JSON の値として埋め込む文字列をエスケープします。`Any.toRawTelemetryLogJson()` は、状態や設定の
`toString()` をエスケープし、`{"raw":"..."}` 形式の JSON を生成します。

<!-- MODULE-GRAPH-START -->
## Module Dependencies

![Module Graph](../../docs/graphs/core-narrator.svg)
<!-- MODULE-GRAPH-END -->

LMU・GT7・ACE・ACR・iRacingの読み上げ文言イベントは共通のsealed interface `ReadoutTextEvent` を実装する。
LMUは `ReadoutTextEvent` の型判定を `isCustomSpeakEvent` に渡し、フラッグ・車両接近・ピットタイミングを含む全自由文字列イベントを処理する。
本文は判定時に確定してイベントへ保持し、キュー再生でもログと一致させる。共通エンジンの `customSpeak` と `isCustomSpeakEvent` パラメータは維持する。

## JVM音声再生のテスト

`JvmSoundPlayer` は `JvmAudioBackend`、IO Dispatcher、エラー報告関数を差し替え可能にし、
音声デバイスを使わずに再生・音量・末尾の無音・キャンセル・異常時の解放を検証します。
音量設定や再生開始の失敗時にもデバイスを閉じ、停止・解放が失敗しても再生状態を解除します。
`JavaSoundAudioBackendTest` は `AudioSystem.getSourceDataLine` をstaticモックして、
フォーマットの引き渡し、戻り値、デバイス取得失敗時の例外伝播を検証します。
WAVの読み取りはメモリ上で生成した音声で検証し、同クラスもカバレッジ対象に含めます。
実デバイスの音声出力とBluetoothでの音切れ改善は実機での確認が必要です。

## Android音声再生のテスト

`AndroidSoundPlayer` は `SoundPool`、IO Dispatcher、エラー報告関数をテスト時に差し替え、
`androidHostTest` で再生時間・音量の制限・連続再生時のアンロード順序・ロード失敗・タイムアウト・
キャンセル時の停止と一時ファイル削除を検証します。コールバックはテスト側で通知し、待機は仮想時間で進めます。
公開コンストラクタの生成は Robolectric で確認します。実際の音声出力とBluetooth接続の品質は実機確認が必要です。

Androidの開始音WAVにも、`:core:text-to-speech-data` が提供する保存済みAndroid音声用途を適用します。
用途が変わったときだけ `SoundPool` を作り直し、同じ用途ではBluetooth A2DPセッションを保つためプールを再利用します。
