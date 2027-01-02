# iracing-windows-data

iRacing（Windows）向けのデータ実装を提供する Kotlin Multiplatform モジュール（JVM + Android）。

iRacing の共有メモリ（`Local\IRSDKMemMapFileName`）は、ヘッダーに変数の定義（名前・型・オフセット）が並ぶ可変レイアウトで、値はリングバッファのうち `tickCount` が最大の1つから読む。LMU / ACE / ACR のような固定オフセットの Mapper は流用できないため、`parser` パッケージの純粋なパーサで読む。

JVM 側は共有メモリ読み取り、Android 側は KoDriver サーバーの WebSocket 受信（`androidIracingWindowsDataModule`）を実装している。

## 設定の保存（jvmAndroidMain）

自動読み上げ設定の DataStore は `iracingWindowsPreferencesDataModule(directory)`（Koin）で登録する。Desktop の `Main.kt` と Android の `KoDriverApplication` から保存先（Desktop はホーム配下の `.kodriver`、Android は `filesDir`）を渡す。

- `IracingWindowsFlagPreferences`（`iracing_windows_auto_flag_preferences.pb`）: フラッグごとの ON/OFF。
- `IracingWindowsFlagReadoutTextPreferences`（`iracing_windows_auto_flag_readout_text_preferences.pb`）: フラッグごとの自由文言。11種のフィールドに ProtoNumber 1〜11 を割り当てており、追加は 12 以降にする。既存番号は変更・再利用しない。
- `IracingWindowsVehicleApproachPreferences`（`iracing_windows_auto_vehicle_approach_preferences.pb`）: 車両接近の項目ごとの ON/OFF と、継続とみなす秒数、1周目スキップの ON/OFF。
- `IracingWindowsVehicleApproachReadoutTextPreferences`（`iracing_windows_auto_vehicle_approach_readout_text_preferences.pb`）: 車両接近の5状況の自由文言。
- `MyBestLapPreferences`（`iracing_windows_auto_my_best_lap_preferences.pb`）: 自己ベストラップ更新の自由文言。
- `FfbClippingPreferences`（`iracing_windows_auto_ffb_clipping_preferences.pb`）: FFB クリッピングの自由文言。
- `IncidentPointPreferences`（`iracing_windows_auto_incident_point_preferences.pb`）: インシデントポイントの自由文言と読み上げる対象。
- `PitLimiterPreferences`（`iracing_windows_auto_pit_limiter_preferences.pb`）: ピットリミッターの入れ忘れの自由文言。
- `IracingWindowsRemainingFuelPreferences`（`iracing_windows_auto_remaining_fuel_preferences.pb`）: 燃料残量の残量閾値と自由文言。
- `IracingWindowsRemainingFuelLapsPreferences`（`iracing_windows_auto_remaining_fuel_laps_preferences.pb`）: 燃料の残り周回数の閾値（周）と自由文言（通常・1周未満）。
- `IracingWindowsEngineWarningPreferences`（`iracing_windows_auto_engine_warning_preferences.pb`）: エンジン警告4種の ON/OFF と自由文言。
- `IracingWindowsAutoReadoutSettingsResetter`: 上の11個を既定値へ戻し、`AutoReadoutSettingsResetter` として登録する。
- DataStore の共通実装は `:core:datastore` を使い、`captureError` を渡す薄いラッパーを `DataStoreHelpers.kt` に置く（ACE と同じ構成）。

## 共有メモリ読み取り（JVM）

- `NoOpIracingWindowsStatusRepository` / `NoOpIracingWindowsTelemetryRepository`（jvmAndroidMain）: 何も流さず未接続を返す。Windows 以外の JVM で使う。
- `WebSocketIracingWindowsStatusRepository` / `WebSocketIracingWindowsTelemetryRepository`（androidMain）: `/ws/iracing_windows/status`・`/telemetry` を `:core:websocket-client` で受信する。サーバー IP が未設定の間は何も流さない。`/status` は全購読で1本の接続を共有する（購読がなくなると切断し、後からの購読には過去の値を流さない。処理の遅い購読には直近64件を残し、あふれた分は古い値から捨てる）。`/telemetry` は購読ごとに接続する。Android は共有メモリを読まないため `isConnected()` は常に false で、接続状態はバナーのサーバー疎通で判定する。
- `iracingWindowsDataModule`（Koin）: 状態・テレメトリの Repository を登録する。両者は同じ `IracingWindowsSharedMemorySource` を共有し、共有メモリの読み取りを重複させない。Desktop の `Main.kt` で登録する。

- `IracingWindowsSharedMemorySource`: `Local\IRSDKMemMapFileName` を `SharedMemoryPollingSource` でポーリングし、最新バッファの `tickCount` が変わるたびにバッファを配信する（変化判定は `IracingWindowsHeaderReader.latestTickCount`）。コピーの前後で最新バッファの `tickCount` と `tickCountBegin` を比べ（`isLatestBufferComplete`）、書き込みと重なったコピーは配信せず次のポーリングで読み直す。`sharedMappedFlow` で、変換を購読の数によらず1回にまとめる。
- 接続判定（`isConnected()`）: `SharedMemoryConnectionMonitor` に最新バッファの `tickCount` を読ませ、`IRACING_WINDOWS_TICK_COUNT_STALE_THRESHOLD_MS` 以上変化しなければ切断とみなす。さらにヘッダーの `status` の接続ビットが立っていることを条件にする。共有メモリが開けない場合（Windows 以外を含む）は false になる。
- `IracingWindowsMapper`: パーサの `IracingWindowsFrame` を `IracingWindowsStatusData` / `IracingWindowsTelemetryData` に変換する。変数が見つからない・型が違う場合は初期値（false・0）にする。
- `IracingWindowsStatusRepositoryImpl` / `IracingWindowsTelemetryRepositoryImpl`: それぞれ専用のパーサ（変数表のキャッシュを持つ）で変換する。
- セッション情報（YAML の `sessionInfo`）は読まない。
- 1ティックごとに共有メモリ全体（約1.1MiB）をヒープへコピーする。iRacing は 60Hz で更新され、ポーリング間隔が既定の100msなら毎秒最大10回、約11MiB/s になる。設定で間隔を短くすると、その分増える（25msなら毎秒最大40回、約44MiB/s）。負荷が問題になった場合は、最新バッファだけをコピーする reader を別PRで検討する。

## パーサ（`parser` パッケージ）

- `IracingWindowsLayoutParser`: `ByteBuffer`（共有メモリ全体）からヘッダーと変数ヘッダーを読み、`IracingWindowsFrame` を返す。ヘッダーが範囲外などで読めない場合は null。変数名からオフセットへの表は、変数ヘッダー領域の内容が前回から変わったときだけ作り直す（数と開始位置が同じまま並びが変わっても追従する）（インスタンスは状態を持つので、共有メモリごとに1つ使う）。
- `IracingWindowsFrame`: `tickCount` が最大のバッファから、`getInt` / `getBitField` / `getFloat` / `getDouble` / `getBoolean` で名前を指定して値を読む。見つからない・型が違う・配列の範囲外・バッファからはみ出す場合は null（iRacing のバージョンで変数が増減するため）。
- バイトオーダーは渡された `ByteBuffer` の設定にかかわらずリトルエンディアンとして読む。
- 共有メモリのサイズ（`IRACING_SHARED_MEMORY_SIZE_BYTES = 1164 * 1024`）は pyirsdk などの実装が使う値で、公式 SDK（`irsdk_defines.h`）と実機での確認は未実施。

<!-- MODULE-GRAPH-START -->
## Module Dependencies

![Module Graph](../../docs/graphs/core-iracing-windows-data.svg)
<!-- MODULE-GRAPH-END -->
