# server

デスクトップアプリ内で Windows 版と同一プロセスで起動する Ktor WebSocket サーバー。`0.0.0.0:8080` で待ち受ける。

## WebSocket エンドポイント

WebSocket エンドポイントは `/ws/<Simulator.id>/<feature>` のパターンに従う（例: `/ws/lmu_windows/flags`）。パスは `KoDriverServerFeature.webSocketPath(simulator)` で組み立てられ、サーバー側の登録（`LmuWindowsRoutes.kt` / `AceWindowsRoutes.kt` / `AcrWindowsRoutes.kt` / `IracingWindowsRoutes.kt` の `telemetryWebSocket(...)`）とクライアント側の `WebSocket*Repository` で共有される。各エンドポイントは UseCase 経由で Repository を購読し、送信型を JSON として送信する。テレメトリに含まれる非有限値は、JSON 標準外の `NaN` / `Infinity` / `-Infinity` としてそのまま送信するため、受信側の `Json` にも `allowSpecialFloatingPointValues = true` が必要（Android は各 data モジュールの `webSocketJson` を使う）。

### LMU（`/ws/lmu_windows/...`）

| パス | データソース（UseCase） | 送信型 |
| --- | --- | --- |
| `/ws/lmu_windows/telemetry` | `ObserveLmuWindowsUseCase`（共有メモリの `LmuWindowsRepository`） | `LmuWindowsTelemetryData` 全体（同一値も継続配信） |
| `/ws/lmu_windows/flags` | `ObserveLmuWindowsRaceFlagsUseCase`（`LmuWindowsFlagRepository`） | `LmuWindowsRaceFlagsData` |
| `/ws/lmu_windows/vehicle_approach` | `ObserveLmuWindowsNearbyVehiclesUseCase`（`LmuWindowsVehicleApproachRepository`） | `LmuWindowsNearbyVehiclesData`（閾値を適用しない周辺車両の位置。並走判定は受信側の端末の設定で行う） |
| `/ws/lmu_windows/damage` | `ObserveLmuWindowsVehicleDamageUseCase`（`LmuWindowsVehicleDamageRepository`） | `LmuWindowsVehicleDamageData` |
| `/ws/lmu_windows/tyre_carcass_temperature` | `ObserveLmuWindowsTyreCarcassTemperatureUseCase`（`LmuWindowsTyreCarcassTemperatureRepository`） | `LmuWindowsTyreCarcassTemperatureData`（同一値も継続配信） |
| `/ws/lmu_windows/brake_wear` | `ObserveLmuWindowsBrakeWearUseCase`（`LmuWindowsBrakeWearRepository`） | `LmuWindowsBrakeWearData?`（取得失敗時は JSON `null`。車両クラスとの受信順に依存しないよう、同一値も重複排除せず毎回配信） |
| `/ws/lmu_windows/brake_temperature` | `ObserveLmuWindowsBrakeTemperatureUseCase`（`LmuWindowsBrakeTemperatureRepository`） | `LmuWindowsBrakeTemperatureData`（同一値も継続配信） |
| `/ws/lmu_windows/vehicle_class` | `ObserveLmuWindowsVehicleClassUseCase`（`LmuWindowsVehicleClassRepository`） | `LmuWindowsVehicleClassData` |
| `/ws/lmu_windows/tyre_wear` | `ObserveLmuWindowsTyreWearUseCase`（`LmuWindowsTyreWearRepository`） | `LmuWindowsTyreWearData`（同一値も継続配信） |
| `/ws/lmu_windows/virtual_energy` | `ObserveLmuWindowsVirtualEnergyUseCase`（`LmuWindowsVirtualEnergyRepository`） | `LmuWindowsVirtualEnergyData`（同一値も継続配信） |
| `/ws/lmu_windows/pit_status` | `ObserveLmuWindowsPitStatusUseCase`（`LmuWindowsPitStatusRepository`） | `LmuWindowsPitStatusData` |
| `/ws/lmu_windows/tyre_detached` | `ObserveLmuWindowsTyreDetachedUseCase`（`LmuWindowsTyreDetachedRepository`） | `LmuWindowsTyreDetachedData` |
| `/ws/lmu_windows/car_gap` | `ObserveLmuWindowsCarGapUseCase`（`LmuWindowsCarGapRepository`） | `LmuWindowsCarGapData`（同一値も継続配信） |
| `/ws/lmu_windows/class_car_gap` | `ObserveLmuWindowsClassCarGapUseCase`（`LmuWindowsClassCarGapRepository`） | `LmuWindowsClassCarGapData`（同クラスの前後秒差と `classPosition` / `classVehicleCount`。順位・台数は算出不可時 null。同一値も継続配信） |
| `/ws/lmu_windows/ffb_clipping` | `ObserveLmuWindowsFfbClippingUseCase`（`LmuWindowsFfbClippingRepository`） | `LmuWindowsFfbClippingData`（`ffbTorque`。絶対値1.0以上でクリッピング。同一値は重複排除） |

Android の `WebSocketLmuWindowsRepository` は `/ws/lmu_windows/telemetry` から全フィールドを復元する。燃料の `receivedAtMs` は通信に含めず Android の受信時刻を設定し、5秒間受信がなければ燃料を失効させる。既存の個別エンドポイントも継続して提供する。

### ACE（`/ws/ace_windows/...`）

| パス | データソース（UseCase） | 送信型 |
| --- | --- | --- |
| `/ws/ace_windows/fuel` | `ObserveAceWindowsFuelUseCase`（`AceWindowsFuelRepository`） | `AceWindowsFuelData`（同一値も継続配信） |
| `/ws/ace_windows/flags` | `ObserveAceWindowsFlagUseCase`（`AceWindowsFlagRepository`） | `AceWindowsFlagData` |
| `/ws/ace_windows/status` | `ObserveAceWindowsStatusUseCase`（`AceWindowsStatusRepository`） | `AceWindowsStatusData`（同一値も継続配信） |
| `/ws/ace_windows/brake_temperature` | `ObserveAceWindowsBrakeTemperatureUseCase`（`AceWindowsBrakeTemperatureRepository`） | `AceWindowsBrakeTemperatureData`（同一値も継続配信） |
| `/ws/ace_windows/tyre_carcass_temperature` | `ObserveAceWindowsTyreCarcassTemperatureUseCase`（`AceWindowsTyreCarcassTemperatureRepository`） | `AceWindowsTyreCarcassTemperatureData`（同一値も継続配信） |
| `/ws/ace_windows/vehicle_approach` | `ObserveAceWindowsVehicleApproachUseCase`（`AceWindowsVehicleApproachRepository`） | `AceWindowsVehicleApproachData` |
| `/ws/ace_windows/my_best_lap` | `ObserveAceWindowsMyBestLapUseCase`（`AceWindowsMyBestLapRepository`） | `AceWindowsMyBestLapData` |
| `/ws/ace_windows/remaining_fuel_laps` | `ObserveAceWindowsRemainingFuelLapsUseCase`（`AceWindowsRemainingFuelLapsRepository`） | `AceWindowsRemainingFuelLapsData`（同一値も継続配信） |
| `/ws/ace_windows/car_gap` | `ObserveAceWindowsCarGapUseCase`（`AceWindowsCarGapRepository`） | `AceWindowsCarGapData`（同一値も継続配信） |
| `/ws/ace_windows/overall_position` | `ObserveAceWindowsOverallPositionUseCase`（`AceWindowsOverallPositionRepository`） | `AceWindowsOverallPositionData`（同一値も継続配信） |
| `/ws/ace_windows/ffb_clipping` | `ObserveAceWindowsFfbClippingUseCase`（`AceWindowsFfbClippingRepository`） | `AceWindowsFfbClippingData` |

### ACR（`/ws/acr_windows/...`）

| パス | データソース（UseCase） | 送信型 |
| --- | --- | --- |
| `/ws/acr_windows/vehicle` | `ObserveAcrWindowsVehicleUseCase`（`AcrWindowsVehicleRepository`） | `AcrWindowsVehicleData`（同一値も継続配信。接続ごとに送信間隔を100ms以上空ける） |
| `/ws/acr_windows/status` | `ObserveAcrWindowsStatusUseCase`（`AcrWindowsStatusRepository`） | `AcrWindowsStatusData`（同一値も継続配信） |
| `/ws/acr_windows/stage_progress` | `ObserveAcrWindowsStageProgressUseCase`（`AcrWindowsStageProgressRepository`） | `AcrWindowsStageProgressData`（同一値も継続配信。接続ごとに送信間隔を100ms以上空ける） |


### iRacing（`/ws/iracing_windows/...`）

| パス | UseCase | 送信型 |
|---|---|---|
| `/ws/iracing_windows/status` | `ObserveIracingWindowsStatusUseCase`（`IracingWindowsStatusRepository`） | `IracingWindowsStatusData`（同一値も継続配信。接続ごとに送信間隔を100ms以上空ける） |
| `/ws/iracing_windows/telemetry` | `ObserveIracingWindowsTelemetryUseCase`（`IracingWindowsTelemetryRepository`） | `IracingWindowsTelemetryData`（同一値も継続配信。接続ごとに送信間隔を100ms以上空ける） |

配信する変数・単位・JSON の形は [`docs/iracing-windows-telemetry.md`](../docs/iracing-windows-telemetry.md) の「KoDriver が配信する値」を参照。
### シミュレーターの起動検出（`/ws/launched_simulator`）

| パス | データソース（UseCase） | 送信型 |
| --- | --- | --- |
| `/ws/launched_simulator` | `ObserveLaunchedSimulatorUseCase`（`SimulatorProcessRepository`） | `Simulator.id` の JSON 文字列（例: `"acr_windows"`）。接続後に起動を検出するたびに1件送る。接続時点で既に起動中のシミュレーターは送らない |

シミュレーターに属さないため、パスは `KODRIVER_SERVER_LAUNCHED_SIMULATOR_PATH` で共有する。Android はこの通知で、設定が有効なときにシミュレーターを自動で切り替える。Windows のプロセス一覧の取得は、接続数やデスクトップアプリの購読によらず1つを共有する。

`/ws/lmu_windows/car_gap` は既存の配信モデルに全体ギャップ `overallGapAheadSeconds` / `overallGapBehindSeconds` を含める。Scoring の位置関係から自前計算し、対象車両なし・推定ラップタイム無効・Scoring 自車未取得時は null。既存4項目の Telemetry 生 float は実機確認の参考用として残す。Android も同じモデルを復元する。

明記のないエンドポイントでは、同一内容の連続値は送信しない。ACE のステータスは、Android がテレメトリ受信中かどうかの判定（「テレメトリ受信中は画面をスリープさせない」）に使うため、同一値も継続配信する。読み上げ側で受信時刻を鮮度判定に使うエンドポイント（燃料、残り周回数、タイヤ摩耗、バーチャルエネルギー、ブレーキ摩耗、タイヤ温度、ブレーキ温度、前後車両ギャップ、同クラス前後車両ギャップ、総合順位・総台数）では同一値も継続配信する。共有メモリのフレーム識別子（ACE の `packetId`、LMU の `mCurrentET`）が進んだときだけバッファを配信するため、停止したフレームの古い値を再送し続けることはない。

LMU の同一値も継続配信するエンドポイントのうち、ブレーキ摩耗（REST API のポーリング間隔で配信）を除く7つ（`telemetry`、`tyre_carcass_temperature`、`brake_temperature`、`tyre_wear`、`virtual_energy`、`car_gap`、`class_car_gap`）と、ACE の同一値も継続配信する7つ（`fuel`、`status`、`tyre_carcass_temperature`、`brake_temperature`、`remaining_fuel_laps`、`car_gap`、`overall_position`）は、接続ごとに送信間隔を100ms以上空ける（1エンドポイントあたり毎秒10回まで）。最初の値はすぐに送り、待機中に届いた値は最新の1件だけを残す。更新が止まる直前の値も送る。100ms未満で元に戻る変化は受信側に届かないことがある。送信間隔の下限がないエンドポイントは、送信が追いつかない接続では直近64件だけを残して古い値を捨てる。通信が詰まった1台が、全接続と Windows 版の読み上げで共有している共有メモリの読み取りを止めないためである。エンドポイントを追加・変更したときは、この表も同じ PR で更新すること。

LAN 内の Android 端末からは `ws://<Windows PC のローカル IP>:8080/ws/<Simulator.id>/flags` 等へ接続する。外部端末から接続するには Windows ファイアウォールで TCP 8080 番ポートの受信を許可する必要がある場合がある。現時点では認証・暗号化を実装していないため、信頼できる LAN 内でのみ使用すること。

`src/main/kotlin/kurou/kodriver/TelemetryWebSocket.kt` の `telemetryWebSocket` は、WebSocket 接続に `Origin` ヘッダが含まれる場合は `CloseReason.Codes.VIOLATED_POLICY` で切断する。WebSocket はブラウザの CORS（Same-Origin Policy）の対象外のため、LAN 内の別端末で開かれた悪意あるページの JavaScript から接続されてテレメトリ情報を読み取られる恐れがある（CSWSH: Cross-Site WebSocket Hijacking）。Android アプリ等のネイティブクライアントは通常 `Origin` ヘッダを送らないため接続に影響しない。

## mDNS 広告（サーバー自動検出）

`KoDriverServer.start()` は Ktor サーバー起動と同時に `KoDriverServiceAdvertiser`（`javax.jmdns.JmDNS` によるラッパー）でサービスタイプ `_kodriver._tcp.local.`（`core:domain` の `MdnsConstants.KO_DRIVER_SERVICE_TYPE` として `:server` と `:core:server-discovery-data`（JVM 実装）から共有）を LAN 内へ mDNS 広告する。インスタンス名には OS のホスト名（PC所有者名などの個人情報を含みうる）を使わず、`KoDriver-<ランダムな英数字4桁>`（例: `KoDriver-A1B2`）という固定プレフィックス＋ランダムサフィックスの識別子を使用する。ランダムサフィックスは `KoDriverServiceAdvertiser` のインスタンス生成時に一度だけ生成し、サーバーが再起動するまで同一の値を維持するため、複数台の Windows PC が同一 LAN 上で起動している場合でも Android 側が識別子で区別できる。`InetAddress.getLocalHost()` は Hyper-V / WSL / VPN などの仮想 NIC のアドレスを返すことがあるため、起動中でマルチキャストに対応するインターフェースの IPv4 アドレス（ループバックとリンクローカルを除く）ごとに `JmDNS` を生成して広告する。対象がない場合は `getLocalHost()` のアドレスを使う。対象アドレスは広告の開始時に決め、開始後に追加されたインターフェースには広告しない。`start()` は呼び出しごとに既存の `JmDNS` インスタンスを `stop()` してから新規生成するため、多重起動してもソケットはリークしない。mDNS の登録・解除に失敗しても（`IOException`）ログ出力と Sentry への記録のみで Ktor サーバー自体の起動・停止は妨げず、一部のアドレスで失敗しても残りのアドレスでは広告する。

`:feature:other-server-ip-detail` の接続先 IP 入力画面（detailPane）は、画面が表示されている間だけ `DiscoverWindowsServersUseCase`（実装は `:core:server-discovery-data`。JVM は JmDNS、Android は `NsdManager`）で上記の mDNS 広告を検出する。`OtherServerIpDetailViewModel` は検出結果を `SharingStarted.WhileSubscribed` で `uiState` の購読に連動させており、アプリ起動時ではなく detailPane 表示中のみ検出が動作する。検出できた場合は広告の識別子・IPアドレスを選べるダイアログを自動表示し、「選択する」で選択した IPアドレスを入力欄へ自動入力する。

<!-- MODULE-GRAPH-START -->
## Module Dependencies

![Module Graph](../docs/graphs/server.svg)
<!-- MODULE-GRAPH-END -->
