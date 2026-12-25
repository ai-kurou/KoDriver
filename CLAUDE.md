# KoDriver — CLAUDE.md

## プロジェクト概要

Le Mans Ultimate（LMU）・Assetto Corsa EVO（ACE）・Assetto Corsa Rally（ACR）・iRacing から Windows 共有メモリ経由で、Gran Turismo 7（GT7 PS5）から UDP 経由でテレメトリデータを取得し、Compose Multiplatform アプリで表示・OS標準TTSによる自由文言の読み上げと開始音のWAV再生によるアナウンスを行う。マイクからの音声認識はオフラインの Vosk（Android・Desktop 共通、日本語モデルはビルド時に取得して同梱）で行う（詳細は `core/speech-recognition-data/README.md`）。デスクトップアプリ内で Ktor サーバーも起動し、LMU / ACE / ACR / iRacing 由来の走行情報を WebSocket で配信する。

---

## モジュール構成

モジュール一覧・役割・依存関係図は [`docs/architecture.md`](docs/architecture.md) を参照すること。モジュール構成は同ファイルのみを正とし、他の場所（README等）に重複した一覧を作らない。モジュールを追加・削除した場合は `settings.gradle.kts` の変更と同じ PR で `docs/architecture.md` を更新する。

各モジュールの詳細は、対象モジュール配下の `README.md` と実装を参照すること。

新しいシミュレーターを追加するときは [`docs/simulator-addition-checklist.md`](docs/simulator-addition-checklist.md) に従うこと。

---

## 重要な制約・注意事項

### 領域別の補足ルール

該当領域を触るときは [`docs/project-notes.md`](docs/project-notes.md) を参照すること。

- `app:androidBenchmark` の `targetProjectPath` 参照のみ、「app モジュール同士は依存しない」原則の例外として容認する。
- 共有メモリ読み取り（`:core:windows-shared-memory`）は Windows 専用。他OSでは `open()` が `false` を返し続ける（クラッシュしない）。
- Ktor サーバー（`:server`）は `0.0.0.0:8080` で待ち受け、認証・暗号化は未実装のため信頼できる LAN 内でのみ使用する。エンドポイント仕様は `server/README.md`。
- LMU のパース詳細は `core/lmu-windows-data/README.md`、REST API 調査メモは [`docs/lmu-windows-rest-api.md`](docs/lmu-windows-rest-api.md)。
- ユーザー設定のデフォルト値・読み上げキーはシミュレーター固有値なら各シミュレーターのドメインモジュールに置き、feature には仕様値を置かない。命名規則（`XXX_DEFAULT` など）も同ファイルに従う。新しい読み上げキーは、そのシミュレーターの `*ReadoutItemKeys.kt` のキー一覧にも追加する。

### ReadoutItemKey の配線（listPane / detailPane とNarratorの読み上げ判定の一致）
`ReadoutItemKey` を新設・変更する際は、listPane/detailPaneのスイッチの保存先 `DataStore` と、Narrator側の実際の読み上げ判定ロジックへの配線が一致しているかを必ず確認すること。片方だけ実装すると、スイッチが存在するのに効果がない死んだ実装になる。詳細・確認手順は [`docs/readout-item-key-wiring.md`](docs/readout-item-key-wiring.md) を参照。

### 実装前の類似コード確認

新規実装・修正の前に、必ず同一モジュールまたは近い責務の既存コードを確認すること。確認項目・進め方の詳細は [`docs/pr-workflow-checklist.md`](docs/pr-workflow-checklist.md) の「実装前」を参照。

### NarratorViewModel は共通化しない

`Gt7Ps5NarratorViewModel`・`LmuWindowsNarratorViewModel`・`AceWindowsNarratorViewModel`・`AcrWindowsNarratorViewModel`・`IracingWindowsNarratorViewModel` は、共通ViewModel基底やシミュレーター横断の共通購読ロジックへ切り出さない（シミュレーターごとに `ReadoutItemKey`・判定対象・購読するUseCase群が異なるため）。新しいシミュレーター向けには既存の類似ViewModelの構成をそのままコピーして書いてよい。理由・詳細は [`docs/narrator-viewmodel-design.md`](docs/narrator-viewmodel-design.md) を参照。

---

## テスト方針

**実装コードを書いたら、同時にユニットテストを書くこと。** テストは完了報告前に書くのではなく、実装と並行して書く。変更したモジュールのカバレッジは原則100%にする。ただしテストは最小限にし、カバレッジを下げずに同形のケースは統合する。バグ修正では、修正前に再現テストの失敗を確認する。

モックへの呼び出し自体を検証する場合、通常関数は `every` と `verify`、suspend 関数は `coEvery` と `coVerify` を対応させ、メソッド・引数・回数を一致させる。戻り値や状態を作るだけのスタブには呼び出し検証を要求しない。`verify`/`coVerify` には必ず `exactly = N` を指定し、検証対象の全モックを各テストケース末尾の `confirmVerified(...)` に渡す。

テストの配置先（commonTest / jvmTest）・スクリーンショットテスト・テストパターン（命名規則、MockKの使い方、any()禁止等）・カバレッジ計測の詳細は [`docs/testing-guidelines.md`](docs/testing-guidelines.md) を参照。

---

## ライブラリバージョン管理

`libs.versions.toml` にライブラリを追加するときは、**致命的なバグや互換性問題がない限り、その時点の最新安定版を使用すること**。追加前に必ず公式リリースページで最新バージョンを確認する。

---

## ビルド・実行コマンド

主要コマンド一覧は [`docs/build-commands.md`](docs/build-commands.md)、GitHub Actions ワークフローは [`docs/ci-workflows.md`](docs/ci-workflows.md) を参照。

**同一セッション内で実行中の `preSubmitChecks` は最大1つとする（ワークツリー・バックグラウンド実行の有無を問わない）。** 実行中なら完了と終了コードを確認してから次を開始する。出力待機のタイムアウトを終了扱いにせず、既存プロセスの状態・出力を確認する。起動方法は [`docs/build-commands.md`](docs/build-commands.md) の「preSubmitChecks を終了が確定できる形で起動する」に従う。別セッションの同時実行は許容する。

---

## Git 操作ルール

ワークツリー運用・PR のタイトル/説明・署名禁止・取り込み済みPRセクション・モジュール図/スクリーンショット画像のステージング禁止など、詳細なルールは [`docs/git-workflow.md`](docs/git-workflow.md) を参照。特に次の2点は必ず守ること。

- **feature ブランチでのコミット・プッシュ・PR の作成は、ユーザーの明示的な指示を待たずに自発的に実行してよい。**
- **`main` ブランチへの直接コミット・プッシュは、実行前に必ずユーザーに確認すること。**

`build.gradle.kts` の `moduleGraphAssert { ... }` ブロックは、ユーザーが明示的に指示した場合を除き変更してはならない（詳細は [`docs/git-workflow.md`](docs/git-workflow.md) を参照）。

---

## 改善案の記録

作業中に気づいた改善案は、依頼されたタスクの範囲外であっても記録しておく。**作業の最後に、記録した改善案を GitHub Issue として起票するかユーザーに確認する。確認前に起票してはならない。** 重複確認・ラベル・本文の書き方・close の運用は [`docs/improvement-issues.md`](docs/improvement-issues.md) を参照。

---

## 作業の完遂

- ユーザーから依頼された作業が残っている間は、確認や続行の申し出で止まらず、通常の障害（エラー・タイムアウト・空の結果など）は原因を調べて乗り越える。`gh pr checks` の再確認のような読み取り専用・冪等な操作の再試行は、確認なしで行ってよい。
- 意図的なブロッカー（触れないよう指定されたファイル、与えられていない権限、安全上のガードレール）は迂回せず、状況を報告する。
- この節は、リスクのある操作・元に戻せない操作の確認を省略する根拠にならない（`main` への直接コミット・プッシュ、Issue 起票前の確認、他セッションのワークツリー削除の制限などは従来どおり守る）。

---

## 作業完了前のルール

作業開始時からPRマージ後の片付けまでの時系列チェックリストは [`docs/pr-workflow-checklist.md`](docs/pr-workflow-checklist.md) を参照。ユーザーが「コミットしない」「PR だけ作る」「ベースブランチは main 以外」などの条件を指定している場合は、その条件を優先する。

### コード変更時の必須確認

コードを変更・追加した場合は、変更範囲・変更規模・対象モジュールに関係なく、**完了報告の前に必ず以下を実行すること**。テストの失敗・detekt の指摘・assertModuleGraph の違反・ビルドエラーがあれば修正してからレポートする。

1. **ユニットテストの追加・更新**（→「[テスト方針](#テスト方針)」を参照）
2. `./gradlew preSubmitChecks`（個別のチェックやモジュール単位の detekt では代替不可。実行できなかった場合は完了報告で理由を明記する。含まれるチェックは [`docs/build-commands.md`](docs/build-commands.md) を参照）
3. `CLAUDE.md`・`README.md`・`docs/` 以下のドキュメントに変更が必要かを確認し、必要であれば更新する

---

## コーディング規約

状態管理・共有メモリ・モジュール構成・デザインシステム（typography/shapes/spacing/color）・DataStore キー・Repository / ViewModel の設計規則・Coroutines のエラーハンドリングなどの詳細は [`docs/coding-conventions.md`](docs/coding-conventions.md) を参照。テストパターン（mockkの`any()`禁止等含む）は [`docs/testing-guidelines.md`](docs/testing-guidelines.md) を参照。
