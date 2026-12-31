# iracing-windows-narrator

iRacing（Windows）向けの読み上げ判定とアナウンス制御。

読み上げ対象はフラッグ・車両接近（左右の並走車）・自己ベストラップ更新・燃料残量・燃料の残り周回数・エンジン警告・インシデントポイント・FFB クリッピング・ピットリミッターの入れ忘れ。

- `IracingWindowsNarratorViewModel`: iRacing が選択されている間だけ `ObserveIracingWindowsFlagUseCase` を購読し、`DetermineIracingWindowsFlagReadoutUseCase` が決めたイベントを `IracingWindowsNarratorEventProcessor` へ渡す。選択が外れたら前回のフラッグを破棄する（再選択直後に、すでに立っているフラッグを読み上げないため）。`IracingWindowsNarratorEffect` をアプリ共通の `AppNarratorEffects` で表示中に動かす。
- 車両接近は `ObserveIracingWindowsVehicleApproachUseCase` を同様に購読し、`DetermineIracingWindowsVehicleApproachReadoutUseCase` が状態と継続秒数から読み上げを決める。1周目スキップの設定が ON の場合は、フォーメーション中と周回番号（テレメトリの `Lap`）が1以下の間は読み上げない。選択が外れたら状態を破棄する。車両接近の読み上げ（接近・継続）は、キュー再生が無効なら再生中の車両接近の読み上げに割り込む（手動の読み上げには割り込まない）。
- 自己ベストラップは `ObserveIracingWindowsTelemetryUseCase` を同様に購読し、`DetermineIracingWindowsMyBestLapReadoutUseCase` がベストラップの短縮を判定する。初回の受信は読み上げない。周回番号が戻った場合（セッション切り替え）と選択が外れた場合は状態を破棄する。有効状態は `MyBestLap.Root` と `MyBestLap.DetailEnabled`。
- 燃料残量は同じテレメトリを `DetermineIracingWindowsRemainingFuelReadoutUseCase` に渡し、残量が閾値以下になった時点で1回だけ読み上げる（`{percent}` は判定時の残量）。閾値を上回ると再び警告できる。0以下などのデータなしは状態を変えず、選択が外れたら状態を破棄する。有効状態は `RemainingFuel.Root` と `RemainingFuel.DetailEnabled`。
- 燃料の残り周回数は、テレメトリと最後に受信した状態データ（受信から5秒以内。超えた周は消費量に使わない）を `DetermineIracingWindowsRemainingFuelLapsReadoutUseCase` に渡して判定する。直近の有効な1周の消費量で残量を割り（端数切り捨て）、周の経過時間が「ベストラップ − 30秒」を過ぎた時点で1周に1回、閾値以下で前回と違う値なら読み上げる。給油・コーション・ピットロード・コース外を含む周、途中から観測した周、観測が5秒を超えて途切れた周は消費量に使わない。周回番号が戻った場合と選択が外れた場合は計測をやり直す。有効状態は `RemainingFuelLaps.Root` と `RemainingFuelLaps.DetailEnabled`。
- エンジン警告は `ObserveIracingWindowsEngineWarningUseCase` を同様に購読し、`DetermineIracingWindowsEngineWarningReadoutUseCase` が新しく立った警告（水温・燃圧・油圧・油温）だけを読み上げる。初回の受信と立ち続けている間は読まない。選択が外れたら前回の状態を破棄する。有効状態は `EngineWarning.Root` と種類ごとのキー。
- インシデントポイントは `ObserveIracingWindowsIncidentCountUseCase` を同様に購読し、`DetermineIracingWindowsIncidentPointReadoutUseCase` が詳細ペインで選んだ対象（既定はチーム）の累計の増加を読み上げる。対象の切り替えだけでは読まない（`{points}` は判定時の累計）。初回の受信と値が減った場合は読まない。選択が外れたら状態を破棄する。有効状態は `IncidentPoint.Root` と `IncidentPoint.DetailEnabled`。
- FFB クリッピングは同じテレメトリの `steeringWheelPctTorque` を `DetermineIracingWindowsFfbClippingReadoutUseCase` に渡し、1.0 以上になった瞬間を読み上げる。テレメトリの配信（ポーリング間隔は「その他」タブで設定でき、既定は 100ms）の間に収まる一瞬のクリッピングは拾えない。選択が外れたら状態を破棄する。有効状態は `FfbClipping.Root` と `FfbClipping.DetailEnabled`。
- ピットリミッターの入れ忘れは `ObserveIracingWindowsPitLimiterUseCase` の値を `DetermineIracingWindowsPitLimiterReadoutUseCase` に渡して読み上げる。選択が外れたら状態を破棄する。有効状態は `PitLimiter.Root` と `PitLimiter.DetailEnabled`。
- 有効状態は、自動タブの一覧のスイッチ（`Flag.Root`・`VehicleApproach.Root`）と、詳細ペインの個別スイッチ（`Flag.CheckeredFlag`・`VehicleApproach.StartReadout` 等）を合成して判定する（`IracingWindowsNarratorFlow.mergedEnabledStates`。同じキーは詳細を優先）。
- `IracingWindowsReadoutTextSpeaker`: 詳細ペインで保存した文言を OS 標準 TTS で読み上げる。空白・TTS 利用不可では読み上げない。判定時に解決した文言（`resolvedText`）はキュー待機中に設定が変わっても発話とログを一致させる。
- `IracingWindowsNarratorEventProcessor`: 優先度・キュー判定（`Flag.Root`・`VehicleApproach.Root`・`MyBestLap.Root`・`RemainingFuel.Root`・`RemainingFuelLaps.Root`・`EngineWarning.Root`・`IncidentPoint.Root`・`FfbClipping.Root`・`PitLimiter.Root`）つきで再生し、結果（`SPOKEN`・`QUEUED`・`INTERRUPTED`・`SKIPPED`）をテレメトリログへ保存する。
- 手動読み上げ: 一覧の ▶ とホットキーの依頼（`simulator` が iRacing のもの）を受け、`DetermineIracingWindowsManualReadoutUseCase` がセットの項目（燃料残量・燃料残り周回数・自己ベストラップ・エンジン警告・インシデントポイント・FFB出力）を文言にする。燃料残り周回数は、5秒以内の残量を自動読み上げの判定が追跡している直近の有効な1周の消費量で割る（自動読み上げが OFF でも追跡する）。燃料残量と自己ベストラップは最後に受信したテレメトリ、エンジン警告は最後に受信した状態データの警告、インシデントポイントは詳細ペインで選んだ対象（自分・現在のドライバー・チーム。既定はチーム）の最後に受信した累計を使う。燃料残量と FFB 出力は受信から5秒以内の値だけを使う（FFB 出力は依頼時点の瞬間値）。自己ベストラップは値が変化するまで再送されない場合があるため鮮度を判定しない。選択が外れたら破棄する。
- `named("iracing_windows")` の音声再生系（`TextToSpeechEngine`・`PlayStartSoundForKeyUseCase`・`SpeakTextUseCase`・`CheckTextToSpeechAvailableUseCase`）は、開始音設定の試聴や手動読み上げセット詳細の依存解決にも使う。

デバッグ状態ペインからの読み上げ依頼（`simulator` が iRacing のもの）は、選択に関係なく入力された文言をそのまま読み上げる。音声認識の依頼（項目単位）は、iRacing の選択中に1項目の一時セットとして読み、読み上げた場合は音声タブへ通知する。

<!-- MODULE-GRAPH-START -->
## Module Dependencies

![Module Graph](../../docs/graphs/feature-iracing-windows-narrator.svg)
<!-- MODULE-GRAPH-END -->
