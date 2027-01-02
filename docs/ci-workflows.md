# GitHub Actions ワークフロー詳細

## ワークフロー一覧

| ワークフロー | トリガー | 役割 | 権限・呼び出し関係 |
| --- | --- | --- | --- |
| `on-pull-request.yml` | PR の作成・更新時 | PR の検証一式（静的解析・モジュールグラフ検証・ユニットテスト・スクリーンショット verify・デスクトップ統合テスト・Android 計装テスト・Maestro E2E・デスクトップ版の起動確認・CodeQL 解析・モジュール図の更新）。ジョブ一覧は「各ワークフローの詳細」を参照 | 同一 PR の新しいコミットで古い CI をキャンセル |
| `record-golden-images.yml` | `workflow_dispatch`、または PR に `record-golden-images` ラベル | Desktop・Android のゴールデン画像を記録しコミット | 記録できたモジュール分の画像は失敗があってもアップロード・コミット |
| `on-main-merge.yml` | main へのマージ | Gradle キャッシュの保存（`cache-warmup`）・detekt・ktlint・Android lint・モジュールグラフ検証・モジュール一覧と `docs/architecture.md` の一致確認・ユニットテスト（Codecov へアップロード）・Desktop と Android のスクリーンショット verify・Android デバッグビルド・Windows 上のデスクトップアプリ JAR ビルド・デスクトップ版の起動確認・CodeQL 解析・Dokka の API ドキュメント生成と GitHub Pages デプロイ | `codeql-analyze` ジョブは `security-events: write` が必要。`dokka-pages` は `github-pages` environment を使用し、`concurrency` group `pages` で直列化（デプロイ競合回避）。deploy-pages が失敗した場合は60秒待って同じジョブ内で1回だけ再実行する。`docs/api/` はコミットしない。ワークフロー全体の `concurrency`（group `<workflow>-main`、`cancel-in-progress: false`）で main の run を直列化（ビルドキャッシュの取りこぼし回避）。待機中は最新のみ残り、途中コミットの run はスキップされうる |
| `_build-android-release.yml` | `workflow_call` 専用 | 署名付き Android APK のビルド | `build-apps.yml`・`release-apps.yml` から呼び出し。単体実行不可 |
| `_android-test.yml` | `workflow_call` 専用 | エミュレーター上で `connectedDebugAndroidTest` を実行（`api-level` を入力で指定） | `on-pull-request.yml` の `android-test`（API 36）と `android-test-min-sdk`（`minSdk` と同じ API 28）から呼び出し。単体実行不可。エミュレーターの端末プロファイルは Maestro E2E・Baseline Profile 生成と同じ `pixel_9` に揃えている。エミュレーター起動・イメージ取得失敗などの一時的な障害に備え、失敗時は 1 回だけ再実行する（テスト自体の失敗も再実行されるため、通ったのに前回失敗していた場合は不安定なテストの兆候）。ジョブの `timeout-minutes` は上限の 45 分で、1 回目が依存取得の遅延などで長引いても再試行が完走できるようにするため |
| `_gradle-check.yml` | `workflow_call` 専用 | 指定した Gradle コマンド（`command`）を `timeoutMinutes` の上限で実行する汎用チェック | `on-pull-request.yml`・`on-main-merge.yml` の detekt-ktlint・android-lint・module-graph-assert・desktop-test・android-build と、`on-pull-request.yml` の build-logic-test（`build-logic` のユニットテスト `:build-logic:test`）から呼び出し。単体実行不可。呼び出し側ジョブのチェック名は `<ジョブID> / run` になる |
| `_screenshot-test-verify.yml` | `workflow_call` 専用 | スクリーンショットテストの verify。失敗時のみ該当モジュールの golden 画像を記録してコミット・プッシュし、ジョブを失敗させる | `on-pull-request.yml` の `desktop-screenshot-test-verify`・`android-screenshot-test-verify` から呼び出し。単体実行不可 |
| `_unit-test.yml` | `workflow_call` 専用 | `:koverXmlReport`（スクリーンショットテスト除外）を3台の matrix で実行し、各台から Codecov へアップロード。テスト失敗時のみ `**/build/test-results/**/*.xml` を `unit-test-results-<担当番号>`（保持7日）として成果物にアップロード（`if: failure()`、権限は追加しない） | `on-pull-request.yml`・`on-main-merge.yml` の `unit-test` から `secrets: inherit` で呼び出し。単体実行不可 |
| `_build-windows-msi.yml` | `workflow_call` 専用 | Windows MSI のビルドと `appVersion` の出力 | `build-apps.yml`・`release-apps.yml` から呼び出し。単体実行不可 |
| `_desktop-startup-check.yml` | `on-pull-request.yml`・`on-main-merge.yml`・`release-apps.yml` からの呼び出し、または `workflow_dispatch` | Windows で release の配布物を作り、起動して内蔵サーバーの応答を確認する | `contents: read`。`ref` 入力でビルド対象を指定できる |
| `build-apps.yml` | `workflow_dispatch` | Android APK と Windows MSI を並列にビルド | `_build-android-release.yml`・`_build-windows-msi.yml` を呼び出し |
| `release-apps.yml` | 手動リリース | E2E → バージョンバンプ → baseline profile 再生成・起動確認 → MSI/APK ビルド → リリース作成 | `_e2e-android-maestro.yml`・`_build-android-release.yml`・`_build-windows-msi.yml`・`_desktop-startup-check.yml` を呼び出し。`generate-baseline-profile` は `contents: read`、`commit-baseline-profile` は `contents: write` |
| `_e2e-android-maestro.yml` | `on-pull-request.yml` の `android-maestro-e2e`（PR の head ref を指定）・`release-apps.yml` から呼び出し、または `ref` 指定の手動実行 | Maestro によるボトムナビ（自動・手動・その他）の E2E | `_build-android-release.yml` を呼び出し |
| 夜間調査バッチ（`scripts/nightly-todo-local.sh`） | ユーザーのローカル Mac で launchd が毎日 JST 4:03 に定期実行 | Claude Code CLI による調査と Issue 起票 | GitHub Actions ではない。旧 `nightly-todo.yml` は削除。`gh` / `claude` のローカル認証を使用。許可 Bash は限定 |
| 夜間実装バッチ（`scripts/nightly-implement-local.sh`） | ユーザーのローカル Mac で launchd が定期実行 | 夜間実装 | GitHub Actions ではない。旧 `nightly-implement.yml` は 2026-09-01 に削除 |

## 各ワークフローの詳細

- 共通 `enable-kvm` Action（`.github/actions/enable-kvm`）: Android エミュレーター用に KVM を有効化する。`_android-test.yml`・`_e2e-android-maestro.yml`・`release-apps.yml` の `generate-baseline-profile` が、エミュレーター起動の前に呼び出す。
- 共通setup Action（`.github/actions/setup`）: Java 17 と Gradle を準備する。Gradle のキャッシュは、合計を GitHub の上限（10GB）未満に収めるため、`GRADLE_BUILD_ACTION_CACHE_KEY_JOB=kodriver-shared` で OS ごとに1つを全ジョブで共有する。入力 `cache-read-only` は既定が `true`（復元のみ）で、保存するのは `on-main-merge.yml` の `cache-warmup`（Linux）と `windows-build`（Windows）だけ（`setup-screenshot` も同じ入力を受け取って渡す）。後処理（キャッシュの保存）では、入れ子の composite action の `inputs` が外側の action の値で評価されるため、`setup-gradle` には `inputs.cache-read-only != 'false'` を渡し、外側に同名の入力がない場合（`codeql-analyze`）も復元のみになるようにする。PR の ref にキャッシュが保存されると、同じ PR の後続ジョブが `main` より優先して復元し、足りない依存を Maven Central から取り直して 429 の原因になる。`setup-gradle` の `gradle-home-cache-includes` で、既定の `caches`・`notifications` に加えて `kodriver-vosk-model`（`prepareVoskModel` が取得したVoskモデルのzip）も保存する。さらに `GRADLE_USER_HOME/gradle.properties` に CI 用の `org.gradle.jvmargs=-Xmx6g -XX:MaxMetaspaceSize=2g`（ヒープ 6g）と `org.gradle.workers.max=4`、`systemProp.org.gradle.internal.repository.max.tentatives=5`、`systemProp.org.gradle.internal.repository.initial.backoff=2000`（Maven Central の 429 等による依存取得のリトライ回数・バックオフを増やす）と `org.gradle.logging.stacktrace=all`（依存解決の失敗が `Problems writing to Binary store` のように元の例外を隠した表示になることがあるため、常にスタックトレースを出す）を追記する（公開リポジトリの標準ランナー 4 vCPU / 16 GB に合わせる。リポジトリの `gradle.properties` のローカル向け値（ヒープ 2GB・workers.max=2）は変更しない）。ユーザーホーム側の設定はプロジェクト側より優先される。

- `on-pull-request.yml`: PR 作成・更新時に実行する検証一式。同一 PR に新しいコミットが追加された場合は、実行中の古い CI をキャンセルする。

  | ジョブ | 内容 | 呼び出し先 |
  | --- | --- | --- |
  | `detekt-ktlint` | `./gradlew detekt ktlintCheck :build-logic:ktlintCheck --continue`（detekt と ktlint。`build-logic` は `includeBuild` のため ktlint を別途指定する） | `_gradle-check.yml` |
  | `module-graph-assert` | `./gradlew assertModuleGraph assertArchitectureDocModuleList`（モジュールグラフと `docs/architecture.md` のモジュール一覧） | `_gradle-check.yml` |
  | `android-lint` | `./gradlew :app:androidApp:lintDebug lintAndroidMain --continue` | `_gradle-check.yml` |
  | `build-logic-test` | `./gradlew :build-logic:test`（`build-logic` のユニットテスト） | `_gradle-check.yml` |
  | `unit-test` | ユニットテスト（スクリーンショットテストを除外） | `_unit-test.yml` |
  | `desktop-screenshot-test-verify` / `android-screenshot-test-verify` | スクリーンショットテストの verify（Desktop・Android） | `_screenshot-test-verify.yml` |
  | `desktop-test` | `./gradlew :app:desktopApp:test`（デスクトップ統合テスト） | `_gradle-check.yml` |
  | `android-test` / `android-test-min-sdk` | Android 計装テスト（API 36 と `minSdk` と同じ API 28） | `_android-test.yml` |
  | `android-maestro-e2e` | Maestro E2E（PR の head ref を対象にする） | `_e2e-android-maestro.yml` |
  | `desktop-startup-check` | デスクトップ版の起動確認 | `_desktop-startup-check.yml` |
  | `generate-module-graph` | モジュール図を生成し、差分をパッチとしてアップロードする | なし（`module-graph-assert` の後に実行） |
  | `update-module-graph` | パッチを適用し、差分があれば PR ブランチへコミット・プッシュする | なし（`generate-module-graph` の後に実行） |
  | `codeql-analyze` | CodeQL 解析（`.github/actions/codeql-analyze`） | なし（`security-events: write`） |

  - 静的解析: detekt と ktlint（コードスタイル）は `detekt-ktlint` ジョブでまとめて検証する。モジュールグラフと `docs/architecture.md` のモジュール一覧は `module-graph-assert` ジョブで検証する。
  - `unit-test` ジョブは `timeout-minutes: 30`（PR ではビルドキャッシュのミス量で所要時間が大きく変動するため。`on-main-merge.yml` も同じ）。`gradle.properties` のローカル向け `org.gradle.workers.max=2` を、セットアップ Action が `GRADLE_USER_HOME/gradle.properties` に書き出す `org.gradle.workers.max=4`（CI は 4 vCPU）で上書きして実行する。
  - `-PexcludeScreenshotTests=true` でスクリーンショットテストを除外するため、Codecov のカバレッジにはスクリーンショットテストで通る分が含まれない。
  - テストの失敗詳細を追えるよう、ルートの `build.gradle.kts` で全テストタスクの `testLogging` の例外表示を `FULL`（メッセージ・スタックトレース全文）にしている。失敗時は `_unit-test.yml` が JUnit XML を `unit-test-results-<担当番号>` 成果物として残す。
  - `_unit-test.yml` は所要時間を短縮するためテストの実行を3台で分担する。各台は全モジュールをコンパイル・レポート対象にし、`scripts/unit-test-shard-excludes.sh` が出力する担当外モジュールのテストタスクを `-x` で外す（スクリプトの対象パターンに合わない名前のテストタスクは全台で実行される）。Codecov が3台分を合算するため、`codecov.yml` の `after_n_builds` は台数と合わせる。チェック名は `unit-test / run (0)` のように担当番号が付く。
  - `desktop-screenshot-test-verify` / `android-screenshot-test-verify` は、まず verify を実行し、失敗した場合のみ golden 画像を再記録してコミット・プッシュしたうえでジョブを失敗させる。verify / record の `./gradlew` はワーカー数・ヒープをセットアップ Action の設定に任せる（`gradle.properties` の `workers.max=2` はローカルのメモリ節約用で、CI では上書きされる）。`on-main-merge.yml` のスクリーンショット verify も同様。
  - 日本語フォント（`fonts-noto-cjk`）は、Ubuntu のミラーが遅いとダウンロードだけでジョブがタイムアウトするため、`setup-screenshot` が deb を版ごとのキーでキャッシュする（キャッシュが無い場合だけダウンロードする）。
  - PR のコードで Gradle を実行するジョブ（`generate-module-graph`・スクリーンショット verify・`record-golden-images.yml` の record）には `GH_PAT` を渡さない。同じランナーでは git hooks や git の設定を書き換えて後続の手順から PAT を読めるため、`GH_PAT` で push する処理は別ジョブ（`update-module-graph`・verify ワークフローの `commit`・`record-golden-images.yml` の `commit`）に分ける。差分はパッチ（artifact）で受け渡し、`git apply --include` で適用先をモジュール図・`README.md`・golden 画像に限る。両ジョブはワークフロー開始時の SHA をチェックアウトし、コミット後に `pull --rebase` してから push する（途中でブランチが進んでも、コミットジョブを再実行しても失敗しないようにするため）。
- `record-golden-images.yml`: スクリーンショットテストのゴールデン画像を手動で記録するワークフロー。`workflow_dispatch` での手動実行、または PR に `record-golden-images` ラベルを付けたときに起動し、Desktop（`recordRoborazziJvmTests`）と Android（`recordRoborazziAndroidHostTests`）の画像を記録する。記録に失敗したモジュールがあっても、記録できたモジュール分の画像はアップロード・コミットする
- `on-main-merge.yml`: main へのマージ時に実行。detekt・ktlint・Android lint（`:app:androidApp:lintDebug` と、ライブラリモジュールの `lintAndroidMain`。`on-pull-request.yml` も同じ）・モジュールグラフ検証・モジュール一覧と `docs/architecture.md` の一致確認（`module-graph-assert` ジョブ）・ユニットテスト（Codecov へアップロード）・Desktop と Android のスクリーンショット verify・Android デバッグビルド・Windows 上のデスクトップアプリ JAR ビルド・デスクトップ版の起動確認（`_desktop-startup-check.yml`）を実行する。
  - detekt と ktlint（コードスタイル）は `detekt-ktlint` ジョブ（`./gradlew detekt ktlintCheck :build-logic:ktlintCheck --continue`）でまとめて検証する。
  - `cache-warmup` ジョブは Linux の Gradle キャッシュを保存する専用ジョブ（`timeout-minutes: 130`。超過するとキャッシュが保存されないため、各ステップにも上限を付ける）で、静的解析・ユニットテスト・スクリーンショット verify・Android のデバッグ・リリースビルドと計装テストのビルド・デスクトップ JAR・Dokka をまとめて実行する。ここで実行しない処理の依存とビルドキャッシュは再利用されないため、CI の Linux ジョブで実行する処理を追加したら、このジョブにも追加する。
  - `codeql-analyze` ジョブは、PR の解析結果と比較できるように `main` の解析結果を登録する（PR と同じ `.github/actions/codeql-analyze` を使い、Gradle キャッシュは復元のみ）。比較できるように、解析カテゴリは同アクションで `/language:java-kotlin` に固定している。
  - `dokka-pages` ジョブは Dokka（`./gradlew :dokkaGenerate`）で API ドキュメントを生成し、GitHub Pages（`github-pages` environment）へ自動デプロイする。ドキュメント本体（`docs/api/`）はコミットせず、CI 実行のたびに再生成する。
  - main の run はワークフロー全体の `concurrency`（`cancel-in-progress: false`）で直列化しており、実行中の run はキャンセルしない。待機中は最新のみ残り、途中コミットの run はスキップされうる。
- `_build-android-release.yml`: 署名付き Android APK をビルドする再利用可能ワークフロー（`workflow_call` 専用、単体では実行不可）。ファイル名・表示名を `_` で始め、Actions の実行一覧では手動起動対象として表示されないようにしている。`ref` 入力でビルド対象のブランチ・タグ・コミットを指定する。`build-apps.yml` と `release-apps.yml` の両方から呼び出される
- `_build-windows-msi.yml`: Windows MSI をビルドする再利用可能ワークフロー（`workflow_call` 専用、単体では実行不可）。`_build-android-release.yml` と同様に `ref` 入力でビルド対象を指定し、`gradle.properties` の `appVersion` を出力する。`build-apps.yml` と `release-apps.yml` の両方から呼び出される
- `_desktop-startup-check.yml`: ProGuard の削りすぎ等で配布版が起動しなくなるのを検出する（#4256）。`windows-latest` で `:app:desktopApp:createReleaseDistributable` の `KoDriver.exe` を起動し、`http://127.0.0.1:8080/version` が応答して、その30秒後もプロセスが動いていて、標準エラーに捕捉されない例外（`Exception in thread`）が出ていないことを確認する。CI のエラーを本番の Sentry へ送らないよう `KODRIVER_DISABLE_SENTRY=true` を指定し、GPU のないランナー向けに `SKIKO_RENDER_API=SOFTWARE_FAST` を指定する。失敗時は標準出力・標準エラーを成果物 `desktop-startup-logs`（保持7日）に残す。`on-pull-request.yml` では全 PR で、`on-main-merge.yml` では main へのマージごとに実行し、`release-apps.yml` ではバージョンバンプのコミットを対象に実行して、成功を `create-release` の条件にする
- `build-apps.yml`: `workflow_dispatch` で起動し、Android APK と Windows MSI を並列にビルドする。Android APK のビルドは `_build-android-release.yml`、Windows MSI のビルドは `_build-windows-msi.yml` を呼び出す
- `release-apps.yml`: 手動でリリースする際に実行。まず `_e2e-android-maestro.yml`（`ref: main`）を実行し、成功した場合のみバージョンバンプ・MSI/APK ビルド・リリース作成に進む。バージョンバンプ後、`generate-baseline-profile` ジョブが Android エミュレーター上で `./gradlew :app:androidApp:generateReleaseBaselineProfile` を実行して `baseline-prof.txt` を再生成し artifact としてアップロードし、`commit-baseline-profile` ジョブがそれをダウンロードして差分があれば main へコミット・プッシュする（差分がなければコミットしない）。ジョブを分けているのは、main へ push 可能な `GH_PAT` を、サードパーティ Action（`reactivecircus/android-emulator-runner`）や任意の Gradle ビルド実行と同じジョブに同居させない（該当コードが侵害された場合の `GH_PAT` 漏洩・不正 push を避ける）ため。両ジョブとも `permissions` を明示（`generate-baseline-profile` は `contents: read` のみ、`commit-baseline-profile` は `contents: write`）し、`commit-baseline-profile` の `checkout` は `persist-credentials: false` としたうえで push 時のみ `GH_TOKEN` を使って認証ヘッダを都度指定する（zizmor の `artipacked`: チェックアウトした認証情報がジョブ内に永続化されたままになるリスクを避けるため）。Android APK のビルド（`_build-android-release.yml`）もこの再生成後の main を対象に `permissions: contents: read` で実行され、Windows MSI のビルド（`_build-windows-msi.yml`）と起動確認（`_desktop-startup-check.yml`）はバージョンバンプ後すぐに並行して実行される。確認した内容と配布する MSI が食い違わないよう、どちらもバージョンバンプのコミットを `ref` に指定する。起動確認が失敗した場合、GitHub Release は作成されない（バージョンバンプのコミットは main に残る）
- `_e2e-android-maestro.yml`: `_build-android-release.yml` で署名付き APK をビルドし、Android エミュレーター上で Maestro（`.maestro/tap-bottom-tabs.yaml`）を実行してボトムナビゲーションの各タブ（自動・手動・その他）をタップする E2E テスト。`matrix.target` で最新の API 36（`latest`）と `gradle/libs.versions.toml` の `android-minSdk`（`min-sdk`。値はワークフロー内で読み取るため、`minSdk` 変更時の修正は不要）の 2 つのエミュレーターで実行する（デバッグ artifact 名には target が付く）。Maestro CLI はバージョン（`MAESTRO_VERSION`）と zip の SHA256（`MAESTRO_SHA256`）を固定し、検証に成功した zip のみを展開する。更新時は新バージョンの zip の SHA256 を `curl -sL <zipのURL> | shasum -a 256` で取得し、両方の値を `Install Maestro` ステップで更新する。起動直後の adb 接続切れ（`device offline`）を避けるため、`maestro test` の前に `adb shell am wait-for-broadcast-idle` で端末の後続処理の完了を待つ（最大 120 秒。待てなくてもテストは実行する）。一時的な障害に備え、失敗時は 1 回だけ再実行する。`on-pull-request.yml`（`android-maestro-e2e`、PR の head ref を指定）と `release-apps.yml` から呼び出されるほか、Actions の画面から `ref` を指定して手動実行できる
- 夜間実装バッチは GitHub Actions ではなく、ユーザーのローカル Mac 上で `scripts/nightly-implement-local.sh` を launchd 経由で定期実行する方式に移行した（旧 `nightly-implement.yml` は削除、2026-09-01）。詳細は「[夜間実装バッチ（ローカル実行）](#夜間実装バッチローカル実行)」を参照
- 夜間調査バッチ（旧 `nightly-todo.yml`）: ローカル Mac の launchd が `scripts/nightly-todo-local.sh` を毎日 JST 4:03 に実行する（手動実行は `launchctl kickstart gui/$(id -u)/local.kodriver.nightly-todo` または `./scripts/nightly-todo-local.sh`）。
  - 実行の流れ: `origin/main` の専用ワークツリー（`.claude/worktrees/nightly-todo-run`、終了時に削除）で、`docs/nightly-todo-list.md` の毎晩の全項目と当日の曜日ローテーションの調査を Claude Code CLI に依頼し、必要な Issue をラベルなしで起票する。
  - CLI の権限: `--permission-mode dontAsk`。`--setting-sources project` と `--strict-mcp-config` で、実行 Mac のユーザー設定・ローカル設定（`.claude/settings.local.json`）と claude.ai コネクタを読み込まない。Edit/Write/RemoteTrigger/CronCreate/SendMessage は禁止。
  - 許可する Bash: `gh issue list/view`、`gh pr list/view`、`gh run list`、`scripts/gh-readonly-api.sh`（Actions の実行履歴・check-runs の annotation・security-advisories を GET で取得するラッパー。ジョブログは取得できない。`unit-test / run` ジョブの失敗テスト名は `_unit-test.yml` が `scripts/unit-test-failure-annotations.py` で annotation に出す。`gh api` は書き込みもできるため直接は許可しない）。水曜のみ `./gradlew detekt` と `./gradlew ktlintCheck` を追加で許可する。
  - 火曜は Claude 呼び出しの前に `./gradlew koverXmlReport` を実行し、Claude は `build/reports/kover/report.xml` を読むだけにする。
  - Qiita の記事一覧は Claude 呼び出しの前にスクリプトが `curl` と `jq` で取得し、`build/nightly-todo/qiita.tsv` として渡す（取得に失敗したキーワードはファイルに「取得不可」と記録して続行する）。
  - Issue 起票: Claude に `gh issue create` を実行させない。`--output-format json --json-schema` で得た構造化出力の `issues` をもとにスクリプトが1件ずつ起票する。CLI 終了コード・エラー・結果欠落・blocked を検出した場合や、調査中にファイルが変更された場合は起票しない。外部サイト・フィードの取得失敗は「取得不可」として記録し、残りの調査が完了すれば completed として扱う。
  - ログ: `/tmp/kodriver-nightly-todo-YYYYMMDD_HHMMSS.log`。結果 JSON・サマリーは一時ディレクトリに保存し、パスをログに出力する。CLI が権限不足で拒否したツール呼び出し（結果 JSON の `permission_denials`）は、件数・ツール名・入力をログに出力する（拒否だけでは失敗扱いにしない）。
  - 通知: Mac がスリープ中に発火時刻を過ぎた回はスキップされる。異常終了（起票の失敗を含む）と、前回のワークツリーが残っていることによるスキップは、macOS の通知と GitHub Issue「夜間調査バッチが失敗またはスキップしています」（未クローズのものがあればコメントを追記し、なければ作成する。解消したら手で閉じる）で知らせる。`SIGKILL` や電源断の回と launchd が起動しなかった回は通知されない（ワークツリーが残った場合は次の回のスキップで通知される）。
  - 後始末: 残ったワークツリーは自動削除しない。実行中の夜間調査がないことを確認して `git worktree remove --force .claude/worktrees/nightly-todo-run` で削除する。

### 定期実行系機能の使い分け

KoDriverの夜間バッチ・自動化フローでは、Claude Code自体が持つ `/goal`（完了条件駆動）・`/loop`（時間駆動）・`Cron`（`CronCreate` によるセッション内スケジューラ）・`Workflow`（複数エージェント協調）はいずれも使用せず、ユーザーのローカル Mac 上の `launchd`（`nightly-todo-local.sh`・`nightly-implement-local.sh`、詳細は次節）に統一している。

- `/goal` ・`/loop` ・`Workflow`: いずれも対話セッションに紐づく機能であり、無人・定期実行が前提の夜間バッチとは実行モデルが合わないため採用していない。
- `Cron`（`CronCreate`）: セッション起動中のみ発火し、セッション終了で消える・7日で自動失効するため、無人の夜間バッチの置き換えには使わない（詳細は次節「[夜間実装バッチ（ローカル実行）](#夜間実装バッチローカル実行)」の「移行した理由・制約」を参照）。
- 暴走時のキルスイッチ: ローカル `launchd` 側は `launchctl bootout gui/$(id -u)/local.kodriver.nightly-todo`（夜間調査）・`launchctl bootout gui/$(id -u)/local.kodriver.nightly-implement`（夜間実装）で即座に停止できる（詳細は次節「登録解除する場合」を参照）。`CLAUDE_CODE_DISABLE_CRON=1` 等の環境変数によるキルスイッチは、`Cron`（`CronCreate`）自体を使っていないため対象外。
- トークン消費監視: `nightly-todo-local.sh`・`nightly-implement-local.sh` はローカル `claude` CLI の認証設定に依存するため、課金形態を断定しない。想定外の実行量になっていないかは、認証設定に応じて `/usage`（Claude Code CLI）または該当する請求画面で確認する。

## 夜間実装バッチ（ローカル実行）

旧 `nightly-implement.yml`（GitHub Actions版）は削除し、`scripts/nightly-implement-local.sh` をユーザーのローカル Mac から launchd で定期実行する方式に置き換えた（2026-09-01）。ロジック自体（`claude-implementable` ラベル付きの最古issueを選定し、専用ワークツリーで Claude Code CLI に実装させ、`./gradlew preSubmitChecks` 通過後にコミット・プッシュ・PR作成する一連の流れ）は旧ワークフローと同一で、実行主体を GitHub Actions ランナーからローカル Mac に変えただけ。Claude Code CLI は `--setting-sources project --strict-mcp-config` で起動し、実行 Mac のユーザー設定・ローカル設定（`.claude/settings.local.json`）と claude.ai コネクタを読み込まない（`--disallowedTools` は追加していない）。

1回の実行で処理するissue件数はスクリプト先頭の `MAX_ISSUES_PER_RUN`（デフォルト5件）で制御する。`claude-implementable` ラベル付きの未ブロックissueを番号順に最大でこの件数だけ選び、issueごとに独立したワークツリー・ブランチで上記の一連の流れ（実装→`preSubmitChecks`→コミット・プッシュ・PR作成）を順番に実行する。`preSubmitChecks` が失敗した場合は、失敗ログの末尾200行を添えて Claude Code CLI に最大2回（`MAX_PRESUBMIT_FIX_ATTEMPTS`）修正させて再実行し、それでも失敗したら変更を破棄する。あるissueの処理が保留・失敗しても、後続のissueの処理は継続する。

### 移行した理由・制約

このリポジトリの `CronCreate`（Claude Codeセッション内のスケジューラ）はセッション起動中のみ発火し、セッション終了で消える・7日で自動失効するため、無人の夜間バッチの置き換えには使わず、macOS 標準の `launchd` を使う。launchd はセッションに依存せず、Mac の電源が入っていれば動作する（スリープ中に発火時刻を過ぎた場合はその回はスキップされる。次回の予定時刻には動く）。

### 初回セットアップ（ユーザーがローカル Mac で1回だけ実行）

1. `scripts/launchd/local.kodriver.nightly-implement.plist` をコピーし、`REPO_ROOT` をこのリポジトリの絶対パスに書き換える。
   ```bash
   cp scripts/launchd/local.kodriver.nightly-implement.plist ~/Library/LaunchAgents/local.kodriver.nightly-implement.plist
   sed -i '' "s#REPO_ROOT#$(pwd)#" ~/Library/LaunchAgents/local.kodriver.nightly-implement.plist
   ```
2. `claude` CLI・`gh` CLI がローカルで認証済み（`gh auth status` が通ること）であることを確認する。
3. launchd に登録する。
   ```bash
   launchctl bootstrap gui/$(id -u) ~/Library/LaunchAgents/local.kodriver.nightly-implement.plist
   ```
4. ログは実行ごとに `/tmp/kodriver-nightly-implement-YYYYMMDD_HHMMSS.log`（実行開始時刻付き）へ出力される。plistの `StandardOutPath`/`StandardErrorPath`（`/tmp/kodriver-nightly-implement.log`固定）は、スクリプトがこのリダイレクト設定に到達する前に失敗した場合のフォールバック用。

登録解除する場合は `launchctl bootout gui/$(id -u)/local.kodriver.nightly-implement` を実行し、plist ファイルを削除する。

launchd は `.zshrc` を読まないため、Gradle を使う実行（火・水曜の夜間調査、夜間実装の `preSubmitChecks`）が Java を見つけられるよう、両スクリプトは `JAVA_HOME` が未設定なら Android Studio 同梱の JBR（`/Applications/Android Studio.app/Contents/jbr/Contents/Home`）を使う。JDK の場所が異なる場合は plist の `EnvironmentVariables` に `JAVA_HOME` を追加する。

夜間調査バッチも同じ手順で登録する（plist は `scripts/launchd/local.kodriver.nightly-todo.plist`、ラベルは `local.kodriver.nightly-todo`、毎日 JST 4:03 に `scripts/nightly-todo-local.sh` を実行）。

`scripts/nightly-implement-local.sh` は単独でも `./scripts/nightly-implement-local.sh` として手動実行できる（動作確認・デバッグ用途）。
