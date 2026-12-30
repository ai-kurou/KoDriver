# アーキテクチャ

Kotlin Multiplatform + Clean Architecture のマルチモジュール構成。

このページに載っているモジュール一覧は `settings.gradle.kts` の `include(...)` と自動同期していない。モジュールを追加・削除した場合は、このページも同じ PR で更新すること（詳細は本ページ末尾の「モジュール一覧の更新漏れ防止」を参照）。

| モジュール | 役割 | モジュール図 |
|---|---|---|
| `:app:desktopApp` | JVM デスクトップアプリのエントリーポイント。Windows 共有メモリ読み取りと Ktor サーバーを同一プロセスで起動する | [図](graphs/app-desktopApp.svg) |
| `:app:androidApp` | Android アプリのエントリーポイント | [図](graphs/app-androidApp.svg) |
| `:app:androidBenchmark` | Macrobenchmark による Baseline Profile 生成（`app:androidApp` 計装テスト） | [図](graphs/app-androidBenchmark.svg) |
| `:app:shared` | Compose Multiplatform 共通 UI・ナビゲーション。各 feature モジュールを組み合わせた画面遷移を担当する | [図](graphs/app-shared.svg) |
| `:core:domain` | ドメインモデル・リポジトリ抽象・ユースケース | [図](graphs/core-domain.svg) |
| `:core:ace-windows-domain` | ACE固有のドメインモデル・シミュレーター固有の sealed `ReadoutItemKey` subtype・registry spec と読み上げ既定値、リポジトリ抽象・ユースケース（`:core:domain` に依存） | [図](graphs/core-ace-windows-domain.svg) |
| `:core:acr-windows-domain` | ACR（Assetto Corsa Rally）固有のドメイン層（車両状態・`AC_STATUS` のモデル・Repository・UseCase） | [図](graphs/core-acr-windows-domain.svg) |
| `:core:iracing-windows-domain` | iRacing（Windows）固有のドメイン層 | [図](graphs/core-iracing-windows-domain.svg) |
| `:core:gt7-ps5-domain` | GT7固有のドメインモデル・シミュレーター固有の sealed `ReadoutItemKey` subtype・registry spec と読み上げ既定値、リポジトリ抽象・ユースケース（`:core:domain` に依存） | [図](graphs/core-gt7-ps5-domain.svg) |
| `:core:lmu-windows-domain` | LMU固有のドメインモデル・シミュレーター固有の sealed `ReadoutItemKey` subtype・registry spec と読み上げ既定値、リポジトリ抽象・ユースケース（`:core:domain` に依存） | [図](graphs/core-lmu-windows-domain.svg) |
| `:core:auto-readout-domain` | 自動読み上げの有効状態・順序・設定リセットのリポジトリ抽象・ユースケース（`:core:domain` に依存） | [図](graphs/core-auto-readout-domain.svg) |
| `:core:telemetry-log-domain` | 読み上げ履歴のモデル・リポジトリ抽象・ユースケース（`:core:domain` に依存） | [図](graphs/core-telemetry-log-domain.svg) |
| `:core:server-connection-domain` | サーバー接続（IPの保存・検出・疎通確認・コンソールIP・ローカルネットワーク権限）のモデル・リポジトリ抽象・ユースケース（`:core:domain` に依存） | [図](graphs/core-server-connection-domain.svg) |
| `:core:overlay-domain` | 読み上げオーバーレイ設定のモデル・リポジトリ抽象・ユースケース（`:core:domain` に依存） | [図](graphs/core-overlay-domain.svg) |
| `:core:manual-readout-domain` | 手動読み上げのセット操作・読み上げ依頼・ホットキーのリポジトリ抽象・ユースケース（`:core:domain` に依存） | [図](graphs/core-manual-readout-domain.svg) |
| `:core:microphone-domain` | マイク入力と「小さい音をカット」設定のモデル・リポジトリ抽象・ユースケース（`:core:domain` に依存） | [図](graphs/core-microphone-domain.svg) |
| `:core:speech-recognition-domain` | 音声認識のモデル・リポジトリ抽象・ユースケース（`:core:domain` に依存） | [図](graphs/core-speech-recognition-domain.svg) |
| `:core:feedback-domain` | フィードバック送信のモデル・リポジトリ抽象・ユースケース（`:core:domain` に依存） | [図](graphs/core-feedback-domain.svg) |
| `:core:debug-domain` | デバッグ表示の読み上げ要求・カード順序のモデル・リポジトリ抽象・ユースケース（`:core:domain` に依存） | [図](graphs/core-debug-domain.svg) |
| `:core:data` | 共通 DataStore、HTTPクライアント、共通リポジトリ実装（JVM / Android） | [図](graphs/core-data.svg) |
| `:core:app-update-data` | アプリ更新の確認（GitHub Releases）・インストーラーのダウンロードと検証・インストール（Windows は MSI、Android は PackageInstaller）のリポジトリ実装（JVM / Android） | [図](graphs/core-app-update-data.svg) |
| `:core:websocket-client` | KoDriver サーバーへ接続する Android 向け WebSocket クライアントの共通部品（再接続付き `Flow`） | [図](graphs/core-websocket-client.svg) |
| `:core:datastore` | Proto DataStore の共通実装（`DataStore` の組み立て・読み取り失敗時のフォールバック・ProtoBuf `Serializer`・プロパティ単位の購読/更新）。どのモジュールにも依存しない葉のモジュール | [図](graphs/core-datastore.svg) |
| `:core:telemetry-log-data` | テレメトリログの Room データベースとリポジトリ実装（JVM / Android） | [図](graphs/core-telemetry-log-data.svg) |
| `:core:feedback-data` | Sentry User Feedback へのフィードバック送信のリポジトリ実装（JVM / Android） | [図](graphs/core-feedback-data.svg) |
| `:core:lmu-windows-data` | LMU Windows共有メモリ読み取り（JVM）、設定永続化（JVM / Android）、Android WebSocketクライアント | [図](graphs/core-lmu-windows-data.svg) |
| `:core:lmu-windows-rest-api-data` | LMU内蔵ローカルREST API利用（JVM）向けのモジュール。現時点ではブレーキ摩耗用に `RepairAndRefuel` の DataSource・`wearables.brakes` のポーリング Repository と Mapper のみ実装（過去に実装した天気予報機能は削除済み、詳細は `docs/lmu-windows-rest-api.md` の調査メモを参照） | [図](graphs/core-lmu-windows-rest-api-data.svg) |
| `:core:gt7-ps5-data` | GT7 PS5 UDP テレメトリ読み取り・設定永続化・リポジトリ実装（JVM / Android） | [図](graphs/core-gt7-ps5-data.svg) |
| `:core:ace-windows-data` | Assetto Corsa EVO Windows共有メモリ読み取り・設定永続化・Android WebSocketクライアント（JVM / Android） | [図](graphs/core-ace-windows-data.svg) |
| `:core:acr-windows-data` | ACR（Assetto Corsa Rally）向けのデータ実装（共有メモリの読み取り・Android WebSocketクライアント） | [図](graphs/core-acr-windows-data.svg) |
| `:core:iracing-windows-data` | iRacing（Windows）向けのデータ実装（共有メモリの読み取り。Android は KoDriver サーバーの WebSocket 受信） | [図](graphs/core-iracing-windows-data.svg) |
| `:core:device-volume-data` | 端末（OS）のマスター音量取得・設定のリポジトリ実装 | [図](graphs/core-device-volume-data.svg) |
| `:core:server-discovery-data` | LAN 内の Windows 版 KoDriver サーバーの検出（Desktop は jmDNS、Android は NsdManager）・PS5 の検出（UDP ブロードキャスト）と TCP 疎通確認のリポジトリ実装 | [図](graphs/core-server-discovery-data.svg) |
| `:core:speech-recognition-data` | マイク入力（Desktop は Java Sound）・音声認識（Android・Desktop とも Vosk）・マイク権限のリポジトリ実装 | [図](graphs/core-speech-recognition-data.svg) |
| `:core:text-to-speech-data` | OS標準の音声合成（Windows SAPI / Android TextToSpeech）と音声設定の起動のリポジトリ実装 | [図](graphs/core-text-to-speech-data.svg) |
| `:core:windows-startup-data` | OS起動時のKoDriver自動起動設定（Windowsレジストリ）のリポジトリ実装 | [図](graphs/core-windows-startup-data.svg) |
| `:core:windows-hotkey-data` | Windowsグローバルホットキーの検出・ManualReadoutHotkeyRepository / WakeWordHotkeyRepository・Koinバインド（domain依存） | [図](graphs/core-windows-hotkey-data.svg) |
| `:core:windows-shared-memory` | Windows共有メモリI/Oの汎用基盤（`lmu-windows-data` / `ace-windows-data` / `acr-windows-data` / `iracing-windows-data` が共通利用） | [図](graphs/core-windows-shared-memory.svg) |
| `:core:designsystem` | アプリ全体で共有する Composable コンポーネント | [図](graphs/core-designsystem.svg) |
| `:core:narrator` | 開始音のWAV再生・TTS読み上げ制御の共通基盤（lmu/gt7/ace/acr/iracing の各narrator featureが共通利用） | [図](graphs/core-narrator.svg) |
| `:feature:splash` | スプラッシュの共通部品（背景写真・光の演出・アイコン）と、デスクトップ起動時の初期化進捗管理・画面表示、Android の OS スプラッシュ直後に重ねるオーバーレイ | [図](graphs/feature-splash.svg) |
| `:feature:lmu-windows-debug-state-detail` | LMUのデバッグ状態表示（18枚のカード・状態集約・カード順序保存を備える専用モジュール。「その他」タブのバージョンを5回タップすると選択中のシミュレーターのペインを表示） | [図](graphs/feature-lmu-windows-debug-state-detail.svg) |
| `:feature:gt7-ps5-debug-state-detail` | GT7（PS5）専用のデバッグ状態表示（6枚のカード・状態集約・カード順序保存。「その他」タブのバージョンを5回タップすると選択中のシミュレーターのペインを表示） | [図](graphs/feature-gt7-ps5-debug-state-detail.svg) |
| `:feature:ace-windows-debug-state-detail` | ACEのデバッグ状態表示（9枚のカード・状態集約・カード順序保存を備える専用モジュール。「その他」タブのバージョンを5回タップすると選択中のシミュレーターのペインを表示） | [図](graphs/feature-ace-windows-debug-state-detail.svg) |
| `:feature:acr-windows-debug-state-detail` | ACR（Assetto Corsa Rally）専用のデバッグ状態表示 | [図](graphs/feature-acr-windows-debug-state-detail.svg) |
| `:feature:iracing-windows-debug-state-detail` | iRacing（Windows）専用のデバッグ状態表示 | [図](graphs/feature-iracing-windows-debug-state-detail.svg) |
| `:feature:main` | アプリ全体のメイン画面状態管理（接続バナー・音量警告・シミュレーター切り替え・ウィンドウ位置・手動タブのホットキー警告バッジ） | [図](graphs/feature-main.svg) |
| `:feature:speech-recognition` | 音声認識（ウェイクワード方式）の状態管理・チップ・状態カード・コマンド照合・入力デバイス選択 | [図](graphs/feature-speech-recognition.svg) |
| `:feature:server-connection` | KoDriver サーバー（Ktor）への接続状態確認を担当する | [図](graphs/feature-server-connection.svg) |
| `:feature:lmu-windows-narrator` | 全読み上げ項目の自由文言によるOS標準TTS読み上げ・開始音のWAV再生とアナウンス制御を担当する | [図](graphs/feature-lmu-windows-narrator.svg) |
| `:feature:other-license-detail` | その他画面のライセンス詳細表示 | [図](graphs/feature-other-license-detail.svg) |
| `:feature:other-android-audio-usage-detail` | Android の読み上げ音声用途に関する説明詳細 | [図](graphs/feature-other-android-audio-usage-detail.svg) |
| `:feature:other-list` | その他画面の一覧表示・選択状態管理 | [図](graphs/feature-other-list.svg) |
| `:feature:other-readout-start-sound-detail` | その他画面の読み上げ開始音設定詳細 | [図](graphs/feature-other-readout-start-sound-detail.svg) |
| `:feature:other-server-ip-detail` | その他画面のWindows版KoDriver接続先IP設定。LAN内サーバーの検出・選択、IPの手入力・疎通確認・保存 | [図](graphs/feature-other-server-ip-detail.svg) |
| `:feature:other-console-ip-detail` | その他画面のPS5 / SimHub接続先IPとGT7 UDP受信ポートの設定（PS5直接接続のポートではLAN内のPS5を検索して選択可能） | [図](graphs/feature-other-console-ip-detail.svg) |
| `:feature:other-theme-detail` | その他画面のテーマ設定詳細 | [図](graphs/feature-other-theme-detail.svg) |
| `:feature:other-overlay-text-size-detail` | その他画面のオーバーレイ文字サイズ設定詳細 | [図](graphs/feature-other-overlay-text-size-detail.svg) |
| `:feature:other-overlay-text-color-detail` | その他画面のオーバーレイ文字色設定詳細（8色のプリセット選択・既定色へのリセット・OKで保存） | [図](graphs/feature-other-overlay-text-color-detail.svg) |
| `:feature:other-overlay-background-opacity-detail` | その他画面のオーバーレイ背景透明度設定詳細 | [図](graphs/feature-other-overlay-background-opacity-detail.svg) |
| `:feature:other-microphone-cut-quiet-sound-detail` | その他画面のマイク設定「小さい音をカット」詳細（段階値のスライダー・既定値へのリセット） | [図](graphs/feature-other-microphone-cut-quiet-sound-detail.svg) |
| `:feature:other-shared-memory-polling-interval-detail` | デスクトップ版のその他画面の接続設定「共有メモリの読み出し間隔」詳細（ラジオボタンで選択） | [図](graphs/feature-other-shared-memory-polling-interval-detail.svg) |
| `:feature:other-wake-word-hotkey-detail` | その他画面のマイク設定「ウェイクワードホットキー」詳細（Windows 版はホットキーの割り当て・手動読み上げとの重複確認・登録状態の表示） | [図](graphs/feature-other-wake-word-hotkey-detail.svg) |
| `:feature:other-voice-speed-detail` | その他画面の読み上げ速度設定詳細 | [図](graphs/feature-other-voice-speed-detail.svg) |
| `:feature:other-voice-pitch-detail` | その他画面の声の高さ設定詳細（保存済みピッチの監視・保存、スライダー・リセット） | [図](graphs/feature-other-voice-pitch-detail.svg) |
| `:feature:other-volume-detail` | その他画面の読み上げ音量設定詳細 | [図](graphs/feature-other-volume-detail.svg) |
| `:feature:other-voice-detail` | その他画面の読み上げ音声設定詳細 | [図](graphs/feature-other-voice-detail.svg) |
| `:feature:other-support-detail` | その他画面の開発支援（Ko-fi）詳細 | [図](graphs/feature-other-support-detail.svg) |
| `:feature:other-help-detail` | その他画面の設定方法・ヘルプ詳細（セットアップ手順ドキュメントへのリンク） | [図](graphs/feature-other-help-detail.svg) |
| `:feature:other-feedback-detail` | その他画面のフィードバック送信詳細 | [図](graphs/feature-other-feedback-detail.svg) |
| `:feature:auto-readout-list` | アナウンス項目の一覧表示・有効/無効の切り替え・優先度のドラッグ&リオーダー | [図](graphs/feature-auto-readout-list.svg) |
| `:feature:manual-readout-list` | 手動読み上げセット一覧・追加・読み上げ依頼と list/detail 切り替え（詳細はスロットで受け取る） | [図](graphs/feature-manual-readout-list.svg) |
| `:feature:manual-readout-detail` | 手動読み上げセット詳細（項目の選択・削除） | [図](graphs/feature-manual-readout-detail.svg) |
| `:feature:speech-recognition-list` | 音声タブの一覧表示（読み上げ項目ごとの語句の一覧） | [図](graphs/feature-speech-recognition-list.svg) |
| `:feature:lmu-windows-auto-readout-flag-detail` | フラッグアナウンスの詳細設定 UI | [図](graphs/feature-lmu-windows-auto-readout-flag-detail.svg) |
| `:feature:lmu-windows-auto-readout-my-best-lap-detail` | LMU 自己ベストラップアナウンスの詳細設定 UI | [図](graphs/feature-lmu-windows-auto-readout-my-best-lap-detail.svg) |
| `:feature:lmu-windows-auto-readout-ffb-clipping-detail` | LMU FFBクリッピングアナウンスの詳細ペイン（説明文と読み上げ文言の編集） | [図](graphs/feature-lmu-windows-auto-readout-ffb-clipping-detail.svg) |
| `:feature:lmu-windows-auto-readout-vehicle-approach-detail` | 車両接近アナウンスの詳細設定 UI | [図](graphs/feature-lmu-windows-auto-readout-vehicle-approach-detail.svg) |
| `:feature:lmu-windows-auto-readout-vehicle-damage-detail` | 車両故障アナウンスの詳細設定 UI | [図](graphs/feature-lmu-windows-auto-readout-vehicle-damage-detail.svg) |
| `:feature:lmu-windows-auto-readout-tyre-temperature-detail` | タイヤ温度アナウンスの詳細設定 UI | [図](graphs/feature-lmu-windows-auto-readout-tyre-temperature-detail.svg) |
| `:feature:lmu-windows-auto-readout-remaining-virtual-energy-detail` | バーチャルエネルギー残量アナウンスの詳細設定 UI | [図](graphs/feature-lmu-windows-auto-readout-remaining-virtual-energy-detail.svg) |
| `:feature:lmu-windows-auto-readout-remaining-fuel-detail` | 燃料残量アナウンスの詳細設定 UI | [図](graphs/feature-lmu-windows-auto-readout-remaining-fuel-detail.svg) |
| `:feature:lmu-windows-auto-readout-tyre-wear-detail` | タイヤ摩耗アナウンスの詳細設定 UI | [図](graphs/feature-lmu-windows-auto-readout-tyre-wear-detail.svg) |
| `:feature:lmu-windows-auto-readout-brake-temperature-detail` | ブレーキ温度アナウンスの詳細設定 UI | [図](graphs/feature-lmu-windows-auto-readout-brake-temperature-detail.svg) |
| `:feature:lmu-windows-auto-readout-brake-wear-detail` | ブレーキ摩耗アナウンスの詳細設定 UI（有効スイッチ・読み上げ文言・車両クラス別の残量閾値） | [図](graphs/feature-lmu-windows-auto-readout-brake-wear-detail.svg) |
| `:feature:lmu-windows-auto-readout-pit-timing-detail` | ピットタイミングアナウンスの詳細設定 UI | [図](graphs/feature-lmu-windows-auto-readout-pit-timing-detail.svg) |
| `:feature:gt7-ps5-auto-readout-my-best-lap-detail` | GT7 自己ベストラップアナウンスの詳細設定 UI | [図](graphs/feature-gt7-ps5-auto-readout-my-best-lap-detail.svg) |
| `:feature:gt7-ps5-auto-readout-remaining-fuel-detail` | GT7 燃料残量アナウンスの詳細設定 UI | [図](graphs/feature-gt7-ps5-auto-readout-remaining-fuel-detail.svg) |
| `:feature:gt7-ps5-auto-readout-remaining-fuel-laps-detail` | GT7 燃料残り周回数アナウンスの詳細設定 UI | [図](graphs/feature-gt7-ps5-auto-readout-remaining-fuel-laps-detail.svg) |
| `:feature:gt7-ps5-auto-readout-tyre-temperature-detail` | GT7 タイヤ温度アナウンスの詳細設定 UI | [図](graphs/feature-gt7-ps5-auto-readout-tyre-temperature-detail.svg) |
| `:feature:gt7-ps5-narrator` | GT7 PS5 向け WAV開始音・OS標準TTS本文の音声再生とアナウンス制御を担当する | [図](graphs/feature-gt7-ps5-narrator.svg) |
| `:feature:ace-windows-narrator` | ACE (Assetto Corsa EVO) 向け WAV開始音・OS標準TTS本文の音声再生とアナウンス制御を担当する | [図](graphs/feature-ace-windows-narrator.svg) |
| `:feature:acr-windows-narrator` | ACR（Assetto Corsa Rally）向けの読み上げ判定とアナウンス制御（現時点ではブレーキ過熱のみ） | [図](graphs/feature-acr-windows-narrator.svg) |
| `:feature:iracing-windows-narrator` | iRacing（Windows）向けの読み上げ判定とアナウンス制御（フラッグ・車両接近・自己ベストラップ・燃料残量・エンジン警告・インシデントポイント） | [図](graphs/feature-iracing-windows-narrator.svg) |
| `:feature:ace-windows-auto-readout-remaining-fuel-detail` | ACE 燃料残量アナウンスの詳細設定 UI | [図](graphs/feature-ace-windows-auto-readout-remaining-fuel-detail.svg) |
| `:feature:ace-windows-auto-readout-flag-detail` | ACE フラッグアナウンスの詳細設定 UI | [図](graphs/feature-ace-windows-auto-readout-flag-detail.svg) |
| `:feature:iracing-windows-auto-readout-flag-detail` | iRacing フラッグアナウンスの詳細設定 UI | [図](graphs/feature-iracing-windows-auto-readout-flag-detail.svg) |
| `:feature:iracing-windows-auto-readout-engine-warning-detail` | iRacing エンジン警告の詳細設定 UI | [図](graphs/feature-iracing-windows-auto-readout-engine-warning-detail.svg) |
| `:feature:iracing-windows-auto-readout-ffb-clipping-detail` | iRacing FFB クリッピングアナウンスの詳細設定 UI | [図](graphs/feature-iracing-windows-auto-readout-ffb-clipping-detail.svg) |
| `:feature:iracing-windows-auto-readout-pit-limiter-detail` | iRacing ピットリミッター入れ忘れアナウンスの詳細設定 UI | [図](graphs/feature-iracing-windows-auto-readout-pit-limiter-detail.svg) |
| `:feature:iracing-windows-auto-readout-my-best-lap-detail` | iRacing 自己ベストラップアナウンスの詳細設定 UI | [図](graphs/feature-iracing-windows-auto-readout-my-best-lap-detail.svg) |
| `:feature:iracing-windows-auto-readout-remaining-fuel-detail` | iRacing 燃料残量アナウンスの詳細設定 UI | [図](graphs/feature-iracing-windows-auto-readout-remaining-fuel-detail.svg) |
| `:feature:iracing-windows-auto-readout-remaining-fuel-laps-detail` | iRacing 燃料残り周回数アナウンスの詳細設定 UI（有効/無効・閾値・文言・試聴） | [図](graphs/feature-iracing-windows-auto-readout-remaining-fuel-laps-detail.svg) |
| `:feature:iracing-windows-auto-readout-incident-point-detail` | iRacing インシデントポイントアナウンスの詳細設定 UI | [図](graphs/feature-iracing-windows-auto-readout-incident-point-detail.svg) |
| `:feature:iracing-windows-auto-readout-vehicle-approach-detail` | iRacing 車両接近アナウンスの詳細設定 UI | [図](graphs/feature-iracing-windows-auto-readout-vehicle-approach-detail.svg) |
| `:feature:ace-windows-auto-readout-tyre-temperature-detail` | ACE タイヤ温度アナウンスの詳細設定 UI | [図](graphs/feature-ace-windows-auto-readout-tyre-temperature-detail.svg) |
| `:feature:ace-windows-auto-readout-vehicle-approach-detail` | ACE 車両接近アナウンスの詳細設定 UI | [図](graphs/feature-ace-windows-auto-readout-vehicle-approach-detail.svg) |
| `:feature:ace-windows-auto-readout-my-best-lap-detail` | ACE 自己ベストラップアナウンスの詳細設定 UI | [図](graphs/feature-ace-windows-auto-readout-my-best-lap-detail.svg) |
| `:feature:ace-windows-auto-readout-remaining-fuel-laps-detail` | ACE 燃料残り周回数アナウンスの詳細設定 UI（有効/無効・閾値・リセット・試聴。設定は Narrator の読み上げ判定に反映） | [図](graphs/feature-ace-windows-auto-readout-remaining-fuel-laps-detail.svg) |
| `:feature:acr-windows-auto-readout-tyre-pressure-detail` | ACR タイヤ空気圧アナウンスの詳細設定 UI | [図](graphs/feature-acr-windows-auto-readout-tyre-pressure-detail.svg) |
| `:feature:acr-windows-auto-readout-remaining-distance-detail` | ACR 残り距離アナウンスの詳細ペイン（読み上げる距離の設定） | [図](graphs/feature-acr-windows-auto-readout-remaining-distance-detail.svg) |
| `:feature:acr-windows-auto-readout-brake-temperature-detail` | ACR ブレーキ温度アナウンスの詳細設定 UI | [図](graphs/feature-acr-windows-auto-readout-brake-temperature-detail.svg) |
| `:feature:ace-windows-auto-readout-brake-temperature-detail` | ACE ブレーキ温度アナウンスの詳細設定 UI | [図](graphs/feature-ace-windows-auto-readout-brake-temperature-detail.svg) |
| `:feature:ace-windows-auto-readout-ffb-clipping-detail` | ACE FFBクリッピングアナウンスの詳細ペイン（説明文と読み上げ文言の編集） | [図](graphs/feature-ace-windows-auto-readout-ffb-clipping-detail.svg) |
| `:feature:other-log-list` | テレメトリログの一覧表示 UI | [図](graphs/feature-other-log-list.svg) |
| `:feature:other-log-detail` | テレメトリログの詳細表示 UI | [図](graphs/feature-other-log-detail.svg) |
| `:feature:narrator-overlay` | TelemetryLog の最新の読み上げ内容と、マイクが聞き取った文言をライブ購読して表示するオーバーレイ | [図](graphs/feature-narrator-overlay.svg) |
| `:server` | デスクトップアプリと同一プロセスで起動する Ktor サーバー。`/ws/<Simulator.id>/<feature>` WebSocket で共有メモリ・LMU REST API 由来の走行情報を配信する | [図](graphs/server.svg) |

デバッグ状態詳細ペインの固定カードからの読み上げ要求は、各 ViewModel → `RequestDebugReadoutUseCase` → `DebugReadoutRequestRepository`（Desktop / Android 共通のインメモリ SharedFlow、replay なし）→ 各 NarratorViewModel の独立した購読 Job → EventProcessor → 通常の優先度・キュー・開始音・TTS・ログ保存の順で処理する。要求は各ペイン固有のシミュレーターと TopLevel 項目を指定し、項目スイッチ・テレメトリ受信・テンプレート置換には依存しない。ログには現在の状態・設定と `observedAtMs`、`debugReadout: true` を記録する。オーバーレイは既存の最新読み上げログ購読で表示する。feature 同士の依存は追加せず domain の要求型・Repository・UseCase を介する。

マイクが聞き取った文言（認識途中の文字列・直近に確定した発話）のオーバーレイ表示は、`:feature:speech-recognition` の `SpeechRecognitionViewModel` → `ReportSpeechRecognitionTranscriptUseCase` → `SpeechRecognitionTranscriptRepository`（Desktop / Android 共通のインメモリ StateFlow）→ `ObserveSpeechRecognitionTranscriptUseCase` → `:feature:narrator-overlay` の順で渡す。`observeRecognition()` は cold でマイク・Vosk を新規に開くため、オーバーレイは音声認識を直接購読しない。

LMU のブレーキ摩耗は `:core:lmu-windows-rest-api-data` がデスクトップ版で取得し、`:server` の `/ws/lmu_windows/brake_wear` から配信する。Android 版は `:core:lmu-windows-data` の WebSocket Repository で受信し、共通の残量計算・Narrator に渡す。取得失敗時の `null` も配信する。

手動読み上げの詳細は `app:shared` → `:feature:manual-readout-detail` → `:core:domain` / `:core:lmu-windows-domain` / `:core:ace-windows-domain` / `:core:gt7-ps5-domain` / `:core:manual-readout-domain` / `:core:speech-recognition-domain` / `:core:designsystem` に依存する。一覧は詳細スロットを公開し、feature 間依存は持たない。両プラットフォームの共通 composition root が詳細の Koin モジュールを登録する。

## domain モジュールの振り分け基準

コードを `:core:domain` と、機能領域ごとの `:core:<領域>-domain` のどちらに置くかは、次の順に判断する。1はファイル（型）ごとに適用するため、同じ領域でも一部が `:core:domain` に残ることがある。

1. **`:core:domain` に置く**（いずれかに該当）
   - `:core:domain` に残るコード、または2つ以上の domain モジュールが使う。domain モジュール同士は `:core:domain` 以外に依存できない。テストからの参照は、テスト用の型に置き換えられるなら数えない。feature・data からの参照は、どの domain にも依存できるため判定に使わない。
   - `:server` が使い、移動先の候補に `:server` が依存できない。
   - アプリ全体の設定・状態（テーマ、画面常時点灯、ハプティック、ウィンドウ位置、自動起動、音量、更新確認など）。機能領域とはみなさない。
   - 読み上げの共通基盤（音声合成、声、開始音、再生状態、音声設定画面の起動、読み上げ実行の動きを決めるキュー設定と開始音の有効状態）。機能領域とはみなさない。
   - 特定のシミュレーターに依存しない単位を表す値の型。
2. **既存の domain モジュールに置く**: 1に該当せず、その型を使う領域の domain モジュールがすでにある。
3. **新しい `:core:<領域>-domain` を作る**: 1と2に該当せず、次の両方を満たす。
   - 1つの名前で責務を説明できる。種類の違う設定などの寄せ集めは作らない。
   - Repository と、それを使う UseCase がある。値の型や定数だけのモジュールは作らない。
4. どれにも該当しないものは `:core:domain` に置く。

特定のシミュレーターだけに関わるものは、1に該当しなければ `:core:<シミュレーター>-domain` に置く。シミュレーターのドメインモジュールは機能領域とは別の分け方で、ファイル数が少なくても `:core:domain` にはまとめない。

ファイル数の下限は設けない。依存の向きは `moduleGraphAssert` が検証するが、置き場所と分割漏れは検証できないため、レビューで確認する。

## モジュール一覧の更新漏れ防止

このページのモジュール一覧は手書きの表であり、`settings.gradle.kts` に `include(...)` を追加・削除しても自動で更新されない。過去に ACE (Assetto Corsa EVO) 対応一式や複数の readout detail モジュールが追加された際、このページへの反映が漏れて長期間放置されていたことがある。

モジュールを追加・削除する PR では、以下を必ず実施すること。

- `settings.gradle.kts` の `include(...)` を変更した場合、同じ PR で本ページの表も更新する（追加時は行を追加、削除時は行を削除）。
- 本ページを更新したかどうかを判断に迷う場合は、以下のコマンドで `settings.gradle.kts` の宣言数と本ページの行数を突き合わせて確認できる。

```bash
# settings.gradle.kts の include数
grep -c '^include(' settings.gradle.kts

# 本ページのモジュール行数（先頭のヘッダー・区切り行を除く）
grep -c '^| `:' docs/architecture.md
```

両者の数が一致しない場合、本ページの更新漏れの可能性が高い。
