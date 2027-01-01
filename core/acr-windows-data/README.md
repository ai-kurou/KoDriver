# acr-windows-data

ACR（Assetto Corsa Rally）向けのデータ実装を提供する Kotlin Multiplatform モジュール（JVM + Android）。

`jvmMain` は Windows 共有メモリ（`Local\acpmf_physics` / `Local\acpmf_graphics` / `Local\acpmf_static`）の読み取りと変換を担当する。現時点で読み取るのは、車両の状態（走行中かどうか・速度・回転数・ギア・ブレーキ温度・タイヤ空気圧）、`AC_STATUS`、ステージの走行距離（Graphics）とステージ長（Static。一部のステージで誤った値が入る。補正はせず、走行距離がステージ長を超えたら利用側で読み上げない）。ステージ進捗は Desktop が共有メモリから読み、Android へはサーバーが `/ws/acr_windows/stage_progress` で配信する。

- 走行中かどうかは空気圧（`wheelsPressure[0]`）が 0 でないかで判定する。Physics の `packetId` はメニューやポーズ中も進むため使えない。
- ブレーキ温度はケルビンから摂氏に、タイヤ空気圧は psi から kPa に変換する（画面表示・読み上げは psi に戻して小数第一位まで出す）。
- 接続判定は Physics の `packetId` が進んでいるかで行う。
- オフセットは実機で未確認。
- Koin モジュール（`acrWindowsDataModule`）はデスクトップアプリに登録している。Windows 以外では何も読み取らない。Android 版は `androidAcrWindowsDataModule` で、KoDriver サーバーの WebSocket（`androidMain`）から車両の状態・ステータス・ステージ進捗を受信する。
- ACR の 2026 年 9 月パッチ以降が前提。それより前の版では空気圧が提供されないため、走行中と判定できない。

再接続付きの WebSocket クライアントは `:core:websocket-client` を使う。

DataStore の共通実装は `:core:datastore` を使い、`captureError` を渡す薄いラッパーを `DataStoreHelpers.kt` に置く。

自動読み上げの設定（ブレーキ温度の過熱警告、タイヤ空気圧の低下・上昇警告、ステージの残り距離・コースの区切り。閾値や分割数と文言）は `jvmAndroidMain` で DataStore に保存する。Desktop は `desktopAcrWindowsPreferencesDataModule`、Android は `androidAcrWindowsDataModule` で登録し、「設定を初期化」の対象にする。

共有メモリのフィールドは [`docs/acr-windows-telemetry.md`](../../docs/acr-windows-telemetry.md) を参照。

<!-- MODULE-GRAPH-START -->
## Module Dependencies

![Module Graph](../../docs/graphs/core-acr-windows-data.svg)
<!-- MODULE-GRAPH-END -->
