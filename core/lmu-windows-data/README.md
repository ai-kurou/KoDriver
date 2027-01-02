# lmu-windows-data

Le Mans Ultimate 向けのデータ実装を提供する Kotlin Multiplatform モジュール（JVM + Android）です。
`jvmMain` は Windows 共有メモリ読み取りと LMU 固有の構造体パース、`jvmAndroidMain` は DataStore による設定永続化、`androidMain` は KoDriver サーバーの WebSocket クライアントを担当します。共有メモリI/Oの汎用部分は `:core:windows-shared-memory` にあります（JVM source set のみで利用）。

`jvmMain` の各 Repository は、共有メモリのバッファの変換を購読側のスレッド（デスクトップの Narrator では UI スレッド）で実行しないため、変換の後ろに `convertOnDefaultDispatcher()` を適用します。結果は購読側で受け取り、遅い購読側に古い値が滞留しないようバッファは持たせません。Repository を追加する場合も適用してください。`sharedMappedFlow` / `sharedScoringMappedFlow` を使う変換は、共有用スコープで実行するため不要です。

共有メモリに含まれない情報（天候予報、Virtual Energy消費履歴、ピットメニューの状態等）をLMU内蔵のローカルREST APIから補えないかを調査した資料が [`docs/lmu-windows-rest-api.md`](../../docs/lmu-windows-rest-api.md) にあります（未統合の調査メモ）。

`LmuWindowsAutoReadoutSettingsResetter` は LMU の自動読み上げ設定・自由文言を端末ローカルで既定値に戻し、Desktop / Android で `AutoReadoutSettingsResetter` として登録します。PitTiming・TyreTemperature・VehicleApproach の設定と文言は共有 DataStore を設定側から一度だけリセットします。

## DataStore の共通実装と proto の複製

DataStore の共通実装（`DataStore` の組み立て・読み取り失敗時のフォールバック・ProtoBuf `Serializer`・プロパティ単位の購読/更新）は `:core:datastore` を使い、`captureError` を渡す薄いラッパーを `DataStoreHelpers.kt` に置いています。`:core:data` とは moduleGraphAssert によりデータモジュール間の依存が禁止されているため、proto の定義はこのモジュールへ複製します。再接続付きの WebSocket クライアントは `:core:websocket-client` を使います。proto の `FlagReadoutTextPreferences` と `MyBestLapPreferences` もフィールド番号・既定値を維持して複製し、ACE は `:core:ace-windows-data`、GT7 は `:core:gt7-ps5-data` にそれぞれ自モジュールへ複製した定義を持ちます。LMU 固有コードは `kurou.kodriver.core.lmuwindowsdata.preferences` / `.websocket` パッケージに置き、同一クラス名の jar 間衝突を避けます。

## 車両クラス（mVehicleClass）の取りうる値

Scoring セグメントの `mVehicleClass` (char[32]、オフセット +200) は人間可読なクラス名を返す。
2026年12月時点で実機から確認できた値は以下の通り（今後のアップデートで追加・変更される可能性がある）。

- `GT3`
- `GTE`
- `LMP3`
- `LMP2`
- `LMP2_ELMS`
- `Hyper`
- `Innovative`

参照: `LmuWindowsMapper.readVehicleClassName`, `LmuWindowsVehicleClassData`

Virtual Energy を使うのは Hypercar（`Hyper`）と GT3（`GT3`）のみで、それ以外のクラス（`Innovative` を含む）と未知クラスは燃料を使う。判定には `lmuWindowsVehicleClassEnergySource` を使う。

## TimingData のラップタイム

`LmuWindowsMapper` は Scoring セグメントのプレイヤー車両からラップタイム系フィールド（`currentLapTimeMs`, `lastLapTimeMs`, `bestLapTimeMs`, `sector1Ms`, `sector1And2Ms`）を取得する。Scoring のプレイヤー車両が見つからない場合は `0L` にフォールバックする。

## FFB トルク

`LmuWindowsMapper` は `LmuWindowsTelemetryData.ffb` に、generic セグメントの `FFBTorque`（+68、float）とプレイヤー車両の `mSteeringShaftTorque`（車両先頭 +452、double）を生値で格納する。`mSteeringShaftTorque` の単位・範囲は実機未確認で、DebugStateDetail の FFB トルクカードで確認する。

`FFBTorque` は実機で、絶対値 1.0 以上のとき FFB がクリッピングしていることを確認済み。`LmuWindowsFfbClippingRepository`（実装: `LmuWindowsFfbClippingRepositoryImpl`）は telemetry・scoring のいずれかの更新ごと（`bufferFlow`）に `LmuWindowsMapper.mapFfbClipping` で `FFBTorque` だけを `LmuWindowsFfbClippingData` として配信する（プレイヤー車両がない間も、scoring の時刻が進めば配信する）。クリッピングは一瞬のことがあるため、`FFBTorque` は 10ms 間隔でも読み取り（`ffbTorqueSampleFlow`）、前回の配信以降の絶対値の最大を配信する（ポーズや切断の前の値が混ざらないよう、200ms より古い値は捨てる）。判定は `LmuWindowsFfbClippingData.isClipping`（絶対値 1.0 以上、非有限値は false）。Android へは、サーバーの配信を `WebSocketLmuWindowsFfbClippingRepository` で受信する。

## 共有メモリのオフセット情報

`LmuWindowsMapper.kt` のコメントに pyLMUSharedMemory の ctypes レイアウト（`_pack_=4`）を記載済み。

## 車両との時間差

`LmuWindowsCarGapRepositoryImpl` はプレイヤー車両の Telemetry +780〜+792 から4種類の時間差を秒単位で読み取る。プレイヤー車両が無効なら配信せず、非 Windows では空 Flow を返す。
全体ギャップ `overallGapAheadSeconds` / `overallGapBehindSeconds` は Scoring の位置関係から自前計算する。同クラス版と共通の計算処理で、クラスを問わず自車以外・ガレージ外の車両を対象に、ラップ内時間差を自車の推定ラップタイムで周回補正して前後それぞれの最小値を取る。対象車両なし・推定ラップタイム無効時は null。Scoring の自車が見つからない場合も全体2項目を null とし、Telemetry の生値は配信する。
既存4項目は実機確認の参考用に生 float を保持し、車両不在時の値の意味（0か負値か）は実機未確認のため解釈しない。
server は `/ws/lmu_windows/car_gap` で同一値も継続配信する。Android は `WebSocketLmuWindowsCarGapRepository` で受信し、`LmuWindowsCarGapData` として復元する。

### 同クラス前後車両との時間ギャップとクラス内順位

`LmuWindowsClassCarGapRepositoryImpl` は Scoring のみを使用し、`mVehicleClass` が自車と完全一致する、自車以外かつ `mInGarageStall` が false の車両を対象とする。TinyPedal の `get_vehicles_info` と同じく、他車と自車の `mTimeIntoLap` の差を自車の `mEstimatedLapTime` で周回補正し、前方・後方それぞれの最小秒差を `LmuWindowsClassCarGapData` で返す。同位置なら両方 0。周回遅れ・周回先行の車両も、順位ではなくコース上の位置関係で前後の対象に含む。

自車が Scoring に存在しなければ配信しない。推定ラップタイムが非有限または 0 以下の場合、あるいは対象車両がない場合は両方 null。非有限の時間差は対象から除外する。非 Windows では空 Flow を返す。全体ギャップとは対象のクラス条件のみ異なり、計算処理を共有する。

クラス内順位も同じモデルの `classPosition` / `classVehicleCount` で返す。`VehicleScoringInfo.mPlace`（オフセット +199、unsigned byte）は 1 始まりの総合順位。`ScoringInfo.mNumVehicles`（Scoring 先頭 +104）を 0〜104 に制限して全車両を走査し、クラス名が自車と完全一致するガレージ外の車両に、自車を含めた台数を求める。自車はガレージ内でも含める。クラス内順位は「1 + 自車より `mPlace` が小さい該当他車の数」とする。自車の `mPlace` が 0（未設定）の場合は順位・台数とも null。対象の他車に `mPlace` が 0 の車両がある場合は順位のみ null（台数は維持）。ギャップ計算の可否には依存しない。`classPosition == 1` でトップ、両項目が非 null かつ `classPosition == classVehicleCount` で最後尾と判定できる。

server は `/ws/lmu_windows/class_car_gap` で同一値も継続配信する。Android は `WebSocketLmuWindowsClassCarGapRepository` で受信し、`LmuWindowsClassCarGapData` として復元する。

FFB クリッピング（`FFBTorque` の絶対値が 1.0 以上）は server が `/ws/lmu_windows/ffb_clipping` で配信し、Android は `WebSocketLmuWindowsFfbClippingRepository` で受信して `LmuWindowsFfbClippingData` として復元する。

<!-- MODULE-GRAPH-START -->
## Module Dependencies

![Module Graph](../../docs/graphs/core-lmu-windows-data.svg)
<!-- MODULE-GRAPH-END -->

## 燃料残量警告設定

`LmuWindowsRemainingFuelPreferences` は閾値%と自由文言を `lmu_windows_auto_remaining_fuel_preferences.pb` に保存する。既定値・文言置換は ACE 燃料警告と同じ。燃料テレメトリ自体は新規Repositoryを作らず `LmuWindowsRepository.telemetryStream()` から取得する。

Android では `WebSocketLmuWindowsRepository` が timing と fuel を WebSocket で受信して補う。fuel 未受信時および実受信から5秒間更新がない場合は容量0の値で timing の配信を継続する。再接続後に新しい fuel を受信すると復帰する。`telemetryStream()` は全購読で1本の WebSocket 接続を共有し、購読がなくなると切断する。後からの購読には過去の値を流さず、次の受信から配信する。処理が追いつかない購読には直近64件を残し、あふれた分は他の購読を止めないよう古い値から捨てる。fuel の実受信時刻は通信に含めないローカルなメタデータとして保持し、timing の更新で鮮度を延長しない。


LMUピットタイミングの燃料は `LmuWindowsReadoutItemKey.PitTiming.Fuel`（`lmu_windows_auto_pit_timing_fuel`）で保存する。
詳細のスイッチ・閾値（既定3周、1〜5周）・通常／切迫時文言は既存の PitTiming DataStore を共有し、
ProtoNumber 8〜10を追加する。既存フィールド1〜7は維持し、旧データでは燃料の既定値を使う。
`ObserveLmuWindowsPitTimingEnabledStatesUseCase` の既定値は有効で、Narratorのマージ済み有効状態と
`determinePitTimingFuel` が `PitTiming.Root`／`PitTiming.Fuel` を判定する。
燃料警告は `energySource == LmuWindowsEnergySource.Fuel`（P2/P2Elms/P3/GTE/Innovative/Unknown）でのみ発火し、
VEクラス・無効設定でも燃料消費の追跡と評価周の更新を続ける。詳細の燃料設定はクラスに関わらず表示し、listPaneは変更しない。
`pitTimingJob` が `exactPercent / 100.0` を一度だけ追跡し、手動の燃料残り周回数と `pitTimingFuel.trackingState` を共有する。
VE・タイヤ・燃料の候補の最小周回数を選び、共通の `PitTimingLapGate` を通った候補だけ読み上げ履歴へ記録する。
給油周を消費量の推定から除外し、給油で警告履歴を再武装、周回巻き戻りで追跡・評価履歴を初期化する。
通常の既定文言は「燃料は残り約{laps}周」、0周以下は「燃料は残り1周未満」。保存文言の解決・開始音・優先度・キュー・ログは
既存の `PitTiming.Root` の流儀を使い、ログに燃料スナップショットと判定状態を含める。
