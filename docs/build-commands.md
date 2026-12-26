# ビルド・実行コマンド

```bash
# デスクトップアプリ起動（通常）
./gradlew :app:desktopApp:run

# デスクトップアプリ起動（Windows 以外でホットキーを動作確認する。詳細は下の「疑似ホットキー」）
KODRIVER_FAKE_HOTKEY=true ./gradlew :app:desktopApp:run

# デスクトップアプリ起動（ホットリロード）
./gradlew :app:desktopApp:hotRun --auto

# Ktor サーバー単体起動（共有メモリ由来のフラッグ情報は配信しない）
./gradlew :server:run

# Windows MSI パッケージビルド（CI: GitHub Actions / ローカル Windows 環境）
./gradlew :app:desktopApp:packageReleaseMsi
# デスクトップのリリースビルドは ProGuard で縮小される（縮小のみ）。keep ルールは app/desktopApp/proguard-rules.pro

# Kover 対象モジュールのテストとカバレッジレポート生成
./gradlew koverXmlReport

# CI の unit-test と同様にスクリーンショットテストを除外してカバレッジレポート生成
# verifyRoborazzi* / recordRoborazzi* タスクを指定した場合は、このプロパティによる除外は行わない
./gradlew koverXmlReport -PexcludeScreenshotTests=true

# 完了報告・PR 作成前の必須チェック一式（全モジュールのdetekt・ktlintCheck・Android lint・
# Android 実機テスト（androidTest）のコンパイル・
# assertModuleGraph・assertArchitectureDocModuleList・全ユニットテスト（カバレッジ付き）・
# 両アプリのビルド・デスクトップ統合テスト）
./gradlew preSubmitChecks

# メモリ削減のため org.gradle.workers.max=2・Kotlin in-process・Gradleヒープ2GBに設定しており、その分実行時間は延びる。
# メモリに余裕がある環境では -Dorg.gradle.workers.max=N や ~/.gradle/gradle.properties で上書きできる。

# Vosk日本語モデルの取得（:app:androidApp・:app:desktopApp のビルドで自動実行される）
# 初回は配布元からの取得にネットワークが必要。zipはSHA-256検証のうえ Gradleユーザーホームの kodriver-vosk-model に
# キャッシュされ、次回以降は再取得しない。取得失敗時は間隔を空けて再試行する（build-logic の PrepareVoskModelTask）。
# CI でキャッシュを使いたい場合は ~/.gradle/kodriver-vosk-model を保存対象にする
./gradlew :app:desktopApp:prepareVoskModel

# 静的解析とモジュール依存関係の検証
./gradlew detekt assertModuleGraph

# ktlint（コードスタイル）チェック・自動整形
./gradlew ktlintCheck
./gradlew ktlintFormat

# Android・デスクトップアプリのビルドと統合テスト
./gradlew :app:androidApp:assembleDebug
./gradlew :app:desktopApp:jar
./gradlew :app:desktopApp:test

# 特定モジュールだけを確認する場合
./gradlew :<module-path>:jvmTest
```

## 疑似ホットキー（Windows 以外の動作確認用）

環境変数 `KODRIVER_FAKE_HOTKEY=true` を付けて開発起動すると、macOS / Linux でもホットキーの画面を表示し、キーを割り当てて押下を確認できる。Windows では指定しても本物のホットキーを使い、配布版では有効にならない。

- 反応するのは KoDriver のウィンドウが手前にある場合だけ。画面の文言は本物と同じ「登録済み」などになる。
- 修飾キーの Alt は、Mac では Option キーを使う。
- 確認できないもの: OS への登録、ほかのアプリとのキーの競合、ゲーム中など KoDriver が手前にないときの動作。これらは Windows で確認する。

## テレメトリログの手動確認用データ投入

ログ一覧の手動UI確認用に、読み上げ結果（`queued` / `spoken` / `interrupted` / `skipped`）を1件ずつ、計4件を `telemetry_logs` へ直接 INSERT するスクリプトがある。アプリを終了した状態で実行し、その後アプリを起動して確認する。`sqlite3` が必要。

- デスクトップ: `scripts/insert-test-telemetry-logs-desktop.sh`（`~/.kodriver/telemetry_logs.db` が対象。先にアプリを一度起動してDBを作る）
- Android: `scripts/insert-test-telemetry-logs-android.sh [端末シリアル番号]`（デバッグビルドで `run-as` が使えること。`adb` が必要。DB のバージョンが古いままだと `narrationSource` 列がなく失敗するため、アプリ更新後に一度起動して DB を移行してから実行する）
- `telemetry_logs` の列やドメインの値（`ReadoutItemKey`・`NarrationOutcome`・`NarrationSource`）を変えたら、両スクリプトの INSERT も合わせて更新する。`narrationSource` は NOT NULL で、新規インストールの DB には既定値がないため必ず指定する。

GitHub Actions ワークフローの一覧・詳細な挙動・権限設計は [`docs/ci-workflows.md`](ci-workflows.md) を参照。

## preSubmitChecks を終了が確定できる形で起動する

`preSubmitChecks` はフォアグラウンド実行の上限（10分）を超えやすく、`run_in_background` の終了通知もGradleの子プロセスが残ると届かないことがある。終了を取りこぼして待機し続けないよう、ログと終了コードをファイルに残す形で起動する。

```bash
LOG=<スクラッチパッドのディレクトリ>/preSubmitChecks.log
rm -f "$LOG"
(./gradlew preSubmitChecks --console=plain > "$LOG" 2>&1; echo "EXIT=$?" >> "$LOG") &
```

- 終了の判定は、ログ末尾の `EXIT=<終了コード>` 行だけで行う。`EXIT=0` なら成功、それ以外は失敗として `BUILD FAILED` 周辺のログを読んで修正する。
- 待機は Monitor の until ループで `EXIT=` 行の出現を待ち、上限時間を付ける（例: 60分）。`grep -q '^EXIT=' "$LOG"` が成立するまで一定間隔で確認する。
- 待機のタイムアウトは終了ではない。タイムアウトしたら `ps aux | grep -i gradle`・`./gradlew --status`・ログの最終更新時刻（`stat`）で状態を確認し、更新が数分以上止まっていればハングとみなして、該当プロセスを止めて再実行する。実行中の場合は同じログを引き続き待つ（`preSubmitChecks` を重ねて起動しない）。
- ハングの原因は、ログ末尾の実行中タスク名や `jstack <テストワーカーのPID>` で特定する。

作業中に個別のチェックを素早く回したい場合は、以下も利用できる（完了報告前の `preSubmitChecks` 実行は省略不可）。

```bash
# 変更したモジュールのテストだけを実行（例: feature:auto-readout-list を変更した場合）
./gradlew :feature:auto-readout-list:jvmTest

# server モジュールを変更した場合
./gradlew :server:test

# androidMain に変更がある場合は androidHostTest も実行（例: core:data を変更した場合）
./gradlew :core:data:testAndroidHostTest
```

detekt は全モジュールで標準設定を土台にし（`buildUponDefaultConfig = true`）、差分を `config/detekt/detekt.yml` に書く。無効にするルールには理由をコメントする。

detekt の閾値設定は `config/detekt/detekt.yml` を参照（`MagicNumber` は無効化済みで数値リテラルは許容、`@Composable` は `LongMethod` の対象外）。

## preSubmitChecks に含まれるチェック

`preSubmitChecks` は Codacy や CI で検出される基本的な問題を作業者側で事前に検出するための最低必須チェックであり、モジュール単位の detekt や個別テストだけで代替してはならない。実行できなかった場合は、完了報告で理由を明記する。

- 全モジュールの detekt（モジュール単位の `:xxx:detekt` だけでは `app:shared` 等の連鎖的な問題を見落とすため、全体で実行される）
- 全モジュールのコードスタイル検証（`ktlintCheck`）
- モジュールグラフの検証（`assertModuleGraph`）
- モジュール一覧とアーキテクチャドキュメントの一致確認（`assertArchitectureDocModuleList`）
- 全ユニットテスト＋カバレッジレポート生成（`koverXmlReport`）
- `build-logic` のユニットテスト（`:build-logic:test`。includeBuild のため上記に含まれない。カバレッジ計測の対象外）
- Android アプリの lint（`:app:androidApp:lintDebug`）
- KMP ライブラリモジュールの `androidMain` の lint（`lintAndroidMain`。`lintDebug` はライブラリの本番コードを解析しない）
- Android 実機テスト（androidTest）のコンパイル（`:app:androidApp:compileDebugAndroidTestKotlin`）
- Android アプリ・デスクトップアプリのビルド確認
- デスクトップアプリの統合テスト（Koin モジュール構成の変更は `AppTest` に影響するため）
