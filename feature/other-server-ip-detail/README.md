# other-server-ip-detail

LMU Windows 版デスクトップアプリ（`:server`）の接続先IPアドレスを設定する画面を提供する feature モジュール。`:server` の `KoDriverServer.start()` が mDNS（`_kodriver._tcp.local.`）でLAN内へ広告するサーバーを検出し、接続先IPの自動入力に使う（詳細は `docs/project-notes.md` の「Ktor サーバー」節を参照）。

## 主要なファイルの役割

- `OtherServerIpDetailPane.kt`: IPアドレス設定画面のUI。
- `OtherServerIpDetailViewModel.kt`: 操作状態の保持、stateIn による購読管理、保存・検出操作と副作用。
- `OtherServerIpDetailFlow.kt`: 保存済みIP、操作状態、検出結果から画面状態を合成する冷たい Flow。保存済みIPが null の場合の空文字への正規化、入力検証、検出ダイアログの表示判定と選択サーバーのフォールバックを担当。
- `OtherServerIpDetailUiState.kt`: 入力中のIPアドレス、バリデーション結果、疎通確認結果などの画面状態。
- `OtherServerIpDiscoveryDialog.kt`: 検出したサーバー一覧から選択するダイアログ。
- `ValidateServerIpAddressUseCase.kt`: 入力されたIPアドレス文字列の形式検証。
- `SaveServerIpWithConnectivityCheckUseCase.kt`: 疎通確認を行った上でIPアドレスを保存するUseCase。
- `OtherServerIpDetailModule.kt`: この feature の Koin モジュール定義。

サーバーの検出と疎通確認は `core:server-connection-domain` の `DiscoverWindowsServersUseCase` / `CheckServerConnectivityUseCase` を介して利用する。実装は `:core:server-discovery-data` にある。

<!-- MODULE-GRAPH-START -->
## Module Dependencies

![Module Graph](../../docs/graphs/feature-other-server-ip-detail.svg)
<!-- MODULE-GRAPH-END -->
