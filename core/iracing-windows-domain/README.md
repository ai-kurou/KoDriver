# core:iracing-windows-domain

iRacing（Windows）固有のドメイン層（モデル・Repository インターフェース・UseCase）。

## 提供するもの

- `IracingWindowsStatusData`: 接続ビット・`tickCount`・`IracingWindowsSessionState`・コース上／ガレージ／ピットロードの状態・`SessionFlags` のビット値・左右の並走車（`CarLeftRight`。旧版のサーバーから受信した場合は `OFF`）・`EngineWarnings` のビット値（旧版のサーバーから受信した場合は 0）・自分／現ドライバー／チームのインシデント数（`PlayerCarMyIncidentCount` など。旧版のサーバーから受信した場合は 0）・速度（m/s。旧版のサーバーから受信した場合は 0）。
- `IracingWindowsTelemetryData`: 速度（m/s）・RPM・ギア・周回番号・完了周回数・直近／ベストのラップタイム・燃料（L・割合）。変数の選定は最小限にしている。
- `IracingWindowsStatusRepository`（`statusStream()` と、共有メモリの接続ビットと `tickCount` の進行で判定する `isConnected()`）、`IracingWindowsTelemetryRepository`（`telemetryStream()`）。
- `ObserveIracingWindowsStatusUseCase` / `ObserveIracingWindowsTelemetryUseCase` / `CheckIracingWindowsConnectionUseCase`。
- `ObserveIracingWindowsFlagUseCase`: 状態の `sessionFlags`（`irsdk_Flags`）から作った `IracingWindowsFlagData`（立っているフラッグの集合）を、変化したときだけ流す。専用の Repository は持たず、`IracingWindowsStatusRepository` の値から導くため Android（WebSocket）でも同じ値になる。
- `ObserveIracingWindowsEngineWarningUseCase`: 状態の `engineWarnings`（`irsdk_EngineWarnings`）から作った `IracingWindowsEngineWarningData`（水温・燃圧・油圧・油温の警告の集合）を、変化したときだけ流す。`IracingWindowsStatusRepository` の値から導くため Android（WebSocket）でも同じ値になる。
- `DetermineIracingWindowsEngineWarningReadoutUseCase`: 前回と今回の警告の集合を比べ、新しく立った警告の読み上げイベント（`IracingWindowsEngineWarningSpeechEvent`）を返す。初回・`EngineWarning.Root` が無効・個別の警告が無効な場合は返さない。
- `ObserveIracingWindowsIncidentCountUseCase`: 状態のインシデント数（`IracingWindowsIncidentCountData`。自分・現ドライバー・チーム）を、変化したときだけ流す。`IracingWindowsStatusRepository` の値から導くため Android（WebSocket）でも同じ値になる。
- `DetermineIracingWindowsFlagReadoutUseCase`: 前回と今回のフラッグ状態を比べ、新しく立ったフラッグの読み上げイベント（`IracingWindowsFlagSpeechEvent`）を返す。黄旗の点灯・振動、コーションの点灯・振動は同じフラッグとして扱い、初回・`Flag.Root` が無効・個別のフラッグが無効な場合は返さない。優先度・キュー・開始音は `Flag.Root` で判定する。
- `ObserveIracingWindowsVehicleApproachUseCase`: 状態の `CarLeftRight`・`IsOnTrack`・`SessionState` を流す。継続時間の判定に使うため、同じ値でも流す。
- `DetermineIracingWindowsVehicleApproachReadoutUseCase`: `CarLeftRight` の変化から車両接近の読み上げイベント（`IracingWindowsVehicleApproachSpeechEvent`）を返す。接近は状況が50ms以上続いてから、継続は側ごとに数え、片側だけの状況が50ms以上続いていれば読む。通知が1秒を超えて途切れた場合は状態を破棄する。同じ側に2台いる場合は1台と同じ扱いで、両側から片側に減った場合は読まない。1周目スキップが ON の場合、フォーメーション中と1周目は読まない。
- `DetermineIracingWindowsMyBestLapReadoutUseCase`: `LapBestLapTime` の短縮から自己ベストラップの読み上げイベント（`IracingWindowsMyBestLapSpeechEvent`）を返す。初回の受信は読まず、読み上げの有無にかかわらず観測した最速値を記録する。周回番号が戻ったら状態を作り直す。
- `DetermineIracingWindowsRemainingFuelLapsReadoutUseCase`: 燃料残量（L）と周回番号から直近の有効な1周の消費量を求め、残り周回数の読み上げイベント（`IracingWindowsRemainingFuelLapsSpeechEvent`）を返す。給油・コーション・ピットロードなどの周は消費量に使わない。閾値と文言は `IracingWindowsRemainingFuelLapsPreferencesRepository` が保存する。
- `ObserveIracingWindowsPitLimiterUseCase`: 状態の `IsOnTrack`・`OnPitRoad`・`pitSpeedLimiter` ビット・速度を流す（同じフレームの値）。
- `DetermineIracingWindowsPitLimiterReadoutUseCase`: ピットロードをリミッターなしで走り出したら1回だけ知らせる。走行中にリミッターが入った後は知らせず、停車・ピットロード外・コース外で状態を戻す。文言は `IracingWindowsPitLimiterPreferencesRepository` が保存する。項目（`PitLimiter.Root`・`DetailEnabled`）が無効な間も状態は進める。`:feature:iracing-windows-narrator` が読み上げる。
- 車両接近の設定（項目の有効状態・継続秒数・1周目スキップ・文言）の Repository と UseCase。
- `IRACING_WINDOWS_TICK_COUNT_STALE_THRESHOLD_MS`: `tickCount` が止まったとみなすまでの時間（実機での確認は未実施）。

モデルは KoDriver サーバーの配信と Android の受信で使うため `@Serializable`。読み上げ項目（`ReadoutItemKey`）は `IracingWindowsReadoutItemKey`（`Flag.Root` と詳細ペインで設定するフラッグ11種、`VehicleApproach.Root`・`StartReadout`・`Sustained`、`MyBestLap.Root`・`DetailEnabled`、`RemainingFuel.Root`・`DetailEnabled`、`RemainingFuelLaps.Root`・`DetailEnabled`、`EngineWarning.Root` と詳細ペインで設定する `WaterTemperature`・`FuelPressure`・`OilPressure`・`OilTemperature`、`IncidentPoint.Root`・`DetailEnabled`、`PitLimiter.Root`・`DetailEnabled`）で、`registerIracingWindowsReadoutItemKeys()` で登録する。フラッグ・車両接近・自己ベストラップ・燃料残量・燃料の残り周回数・エンジン警告・インシデントポイント・FFB クリッピング・ピットリミッターは `:feature:iracing-windows-narrator` が読み上げる。残量閾値は燃料の残量割合（%）で、`IracingWindowsRemainingFuelPreferencesRepository` が保存する。エンジン警告の詳細ペインの設定は `IracingWindowsEngineWarningPreferencesRepository` が保存する。

<!-- MODULE-GRAPH-START -->
## Module Dependencies

![Module Graph](../../docs/graphs/core-iracing-windows-domain.svg)
<!-- MODULE-GRAPH-END -->
