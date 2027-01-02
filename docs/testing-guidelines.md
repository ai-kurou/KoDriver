# テスト方針

**実装コードを書いたら、同時にユニットテストを書くこと。** テストは完了報告前に書くのではなく、実装と並行して書く。

ユニットテストを書ける実装コードを変更・追加した場合は、**変更したモジュールのカバレッジが 100% になるようにすること**。ただし、以下のコードはテスト対象から除外してよい。

- Fake / Stub / Spy などのテストダブル
- Koin などの DI Module
- 単純な Preview・サンプルデータ・定数定義
- Compose Multiplatform が `generated.resources` パッケージに生成するリソースアクセサコード（`Res`・リソースコレクター等）
- プラットフォーム固有の外部 API（JNA, UDP ソケット等）を直接呼び出すためモックが現実的でない箇所

## テストの配置先（commonTest / jvmTest）

`expect` / `actual` を使わない ViewModel・UiState・純粋ロジックのテストは、原則 `jvmTest` に置くこと。`commonTest` は JVM（デスクトップ）と Android の両ターゲットでコンパイル・実行されるため、モック等のプラットフォーム専用ライブラリを使えない。`commonTest` に置く意味があるのは実際にマルチプラットフォームで分岐する実装（`expect` / `actual` を持つコードなど）をテストする場合に限る。

## スクリーンショットテストの配置先

スクリーンショットテストは、原則として Desktop/JVM 向けの `src/jvmTest` のみに実装すること。Android と Desktop で見た目・レイアウト・表示内容が異なる場合に限り、差分を確認するための Android 向けスクリーンショットテストを `src/androidHostTest` に追加する。追加するモジュールには `build-logic` の `android-screenshot` plugin を適用する（`withHostTest`・共有の `RoborazziUtil.kt`・テスト依存を追加する）。

スクリーンショットテストの画面サイズは、目的別にできるだけ以下へ揃えること。

- listPane などの一覧単体: `360.dp x 1080.dp`
- detailPane などの詳細単体: `1560.dp x 1080.dp`
- list/detail などアプリ全体・2ペイン構成: `720.dp x 640.dp` または `840.dp x 640.dp`
  - `840.dp x 640.dp`: `AutoReadoutContent`/`OtherContent` など、ナビゲーション用 chrome（NavigationRail 等）を含まない feature の `XxxContent` 単体をキャプチャする場合。2ペイン部分の表示確認に幅を丸ごと使う。
  - `720.dp x 640.dp`: `AppScreenContent` など、NavigationRail を含むアプリ全体の画面をキャプチャする場合。ボックス内に NavigationRail 自体の幅も含まれるため、2ペイン部分に使える幅は `840.dp` より狭くなる。
- `AppScreenContent` の `NavigationSuiteType.NavigationBar`（スマホ縦画面・1ペイン）をキャプチャする場合: `360.dp x 640.dp`
- ダイアログ表示用のホスト: `480.dp x 320.dp`
- ボトムシート内容のホスト: アプリ内ですべて `480.dp x 1080.dp` に統一する（Android のホストテストは `w480dp-h1080dp`）。スクロールする内容（`verticalScroll`）を撮るシートは、最後の要素が `assertIsDisplayed` で表示されることを検証し、内容が1080dpに収まらなくなったら切れを検知できるようにする。収まらない場合は先頭と末尾を別テストに分けて撮り、先頭側は見出しの表示を検証する。
- ホストの高さは 1080dp 以下にする: 撮影ウィンドウは `composeScreenshotTest` で `1920x1080dp` に固定されているため、それより高い `requiredSize` を指定しても画像は 1080px になり、上下が切れる。
- 内容がホストの高さを超える画面（`verticalScroll` の Pane など）: 最下部が切れた画像を残さない。`swipeUp` を繰り返して最下部まで表示した状態を別テストで撮るか、ホストの高さを内容が収まる値にする。切れていないことは画像の最下行の余白で確認する。
- レジストリやグローバル状態に依存する表示（手動読み上げの項目定義など）: `init` で `registerAllManualReadoutSimulators()` のように明示的に登録する。他のテストの副作用に頼ると、CI でそのクラス単独実行時に本文が空の画像になる。
- デスクトップ Splash・オーバーレイなど独立したウィンドウ: 既存の専用サイズ
- 上記いずれにも該当しない、Pane を構成する個々のコンポーネント（`DetailPaneCard`・`ThresholdSlider` 等）単体をキャプチャする場合: 幅は `360.dp` を基準に、高さはコンポーネントの内容に応じて過不足のないサイズにする

スクリーンショットテストの描画対象は、テーマで包むこと。使うテーマは、テストが属するモジュールで決める。`core/*`・`feature/*` のテストは `:core:designsystem` の `KoDriverTheme` を、`app:shared` のテストはアプリ本体と同じ `AppTheme` を使う（`feature/*` は `app:shared` に依存できない）。ただし、アプリテーマ（ライト/ダーク）から独立した固定色で描画する `NarratorOverlayContent` などのオーバーレイは、テーマで包まなくてよい。

新規追加・移動したスクリーンショットテストのゴールデン画像は、手元で生成してコミットしてはならない。ゴールデン画像の追加・更新は CI（`on-pull-request.yml` の verify → 失敗時の自動再記録）で行われる。動作確認などで手元に `**/snapshots/*.png` が生成・更新された場合は、PR 作成や報告の前に必ず破棄すること。Android 向けスクリーンショットテストを追加する場合は、PR 説明に Desktop/JVM 版と見た目が異なる理由を書くこと。

## Koin モジュールグラフの検証

`app:desktopApp`（`DesktopKoinModuleGraphTest`）・`app:androidApp`（`AndroidKoinModuleGraphTest`）には、
Main.kt / KoDriverApplication.kt の composition root と同一のモジュール構成を Koin の
`checkKoinModules()`（`org.koin.test.check`）で実際に解決してみるテストがある。DI の登録漏れ・型不一致・
依存解決不能な構成は、これまで実際にその画面/機能を操作するまで実行時エラーとして顕在化しなかった
（#1445）。これらのテストは Main.kt / KoDriverApplication.kt が束ねるモジュール一覧を変更したときは
必ず追随して更新すること。

Windows 共有メモリ（JNA/kernel32）のように非 Windows 環境でインスタンス化できない single や、
プラットフォーム間で非対称な登録（Android にしかない Repository を Desktop 共通の featureModules が
参照する等）は、各テストファイル内でダミー実装・Fake モジュールに置き換えて検証する。置き換えの理由は
各テストのコメントに明記すること。

## バグ修正時は修正前に再現テストの失敗を確認する

バグ修正では、コードを直す前に再現テストを追加し、そのテストだけを単独実行して失敗することを確認する。

- 失敗したテスト名と、期待値・実際の値を確認してから修正に着手し、PR 説明に残す。
- 失敗の原因が、コンパイルエラーや無関係な前提条件・アサーションではなく、修正対象の不具合を表すアサーションの期待値と実際の値の差であることを確認する。
- 修正後に同じテストが成功することを確認する。
- 非決定的な不具合など、利用できる環境で独立した失敗テストとして再現できない場合は、その理由と代替の検証方法を PR 説明に書く。
- 対象はバグ修正のみ。新機能の実装、カバレッジ補完のためのテスト追加、既存の緑のテストを維持するリファクタリング・テスト統合には適用しない。

## テストパターン

- テスト名は日本語のバッククォート記法（`` `初期状態は Connecting を返す`() ``）
- ViewModel の `uiState` から流れてきた内容を検証するときは `first()` を使う
- テストケース数は最小限に絞ること。正常系・異常系・境界値の 3 軸を意識し、冗長なケースは省く
  - カバレッジを下げない範囲で、同じ分岐を通るだけのケースは書かない
  - 入力値だけが違い分岐が同じケースは 1 つのテストにまとめる（表を `forEach` で回す、`assertNull` を並べる、Compose UI テストでは 1 回の `setContent` で複数項目を確認する）
  - ループで回す場合は、失敗時にどのケースか分かるよう `assertEquals` 等のメッセージにケース名を入れる
  - スクリーンショットテストはゴールデン画像が変わるため統合しない
  - ViewModel・UseCase の「項目が無効なら読み上げない」系は経路ごとに前提が違うため、無理に統合しない
- モックはテストクラスのプロパティとして `private val xxx: Xxx = mockk()` で宣言する。`relaxUnitFun = true` / `relaxed = true` が必要な場合は `mockk(relaxUnitFun = true)` のように引数で指定する。`@MockK` アノテーション + `lateinit var` + `MockKAnnotations.init(this)` は使わない（DeepSource の `KT-W1047` 誤検出を避けるため。#1613）。テストケース内でモックを生成しない点は変わらない。
- `every`/`coEvery` によるスタブ設定は **各テストケース内で行うこと**。`setUp()` でスタブまで済ませると、そのテストケースが何を前提にしているかがテスト本体だけを読んでも分からなくなり、他のテストケースの前提を変更した際に気づかず壊す原因になる。
- モックへの呼び出し自体をテスト対象として検証する場合は、通常関数を `every` でスタブしたら対応する `verify`、suspend 関数を `coEvery` でスタブしたら対応する `coVerify` を書き、メソッド・引数・回数を一致させる。呼び出されないことを期待する場合も `verify(exactly = 0)` / `coVerify(exactly = 0)` で明示する。戻り値や状態を作るためだけのスタブには、実装詳細への過剰な依存を避けるため呼び出し検証を要求しない。
- `verify`/`coVerify` では `exactly = N` を必ず指定し、期待する呼び出し回数を明示する。
- `verify` / `coVerify` を使う各テストケースの最後で、呼び出し検証の対象にしたすべてのモックを `confirmVerified(...)` に渡す。これにより、想定外または未検証の呼び出しがないことを確認する。
- MockK API は import して短い名前で呼び出し、テストコード内に `io.mockk.` の完全修飾名を書かない。
- プロパティとして宣言した `mockk()` はテストクラスのインスタンスごとに新規生成される（JUnit/kotlin.test はテストメソッドごとに新しいインスタンスを作る）ため、`unmockkAll()` や `clearAllMocks()` を追加しない。
- `mockkObject` / `mockkStatic` / `mockkConstructor` でグローバルな差し替えを行う場合に限り、`finally` または `@AfterTest` で対応する `unmockkObject` / `unmockkStatic` / `unmockkConstructor` を必ず呼ぶ。対象を限定せず全グローバルモックを解除する `unmockkAll()` は原則として使わない。
- `Build.VERSION.SDK_INT` による分岐をテストするときは、閾値の両側（閾値未満と閾値以上）を Robolectric の `@Config(sdk = [...])` で検証し、閾値ちょうどのAPIレベル（例: Q=29, S=31, UPSIDE_DOWN_CAKE=34）を「以上」側に使う。例: `AppThemeAndroidTest`・`NsdWindowsServerDiscoveryRepositoryTest`・`AudioSettingsActionsTest`。

### mockk テストでの any() 使用

mockk の `every`/`coEvery`/`verify`/`coVerify` では、**`any()` でないとテストコードが書けない場合を除き `any()` を使わないこと**。引数の実値を検証できず、意図しない値でもテストが通ってしまうため。

- 引数が固定値（`ReadoutItemKey`・`Simulator.id` など）なら、その具体値を直接指定する。
- `verify`/`coVerify` で引数の中身を確認したい場合は `withArg<T> { assert(...) }` を使う（`server/src/test/kotlin/kurou/kodriver/KoDriverServiceAdvertiserTest.kt` を参照）。
- 呼び出しごとに値が変わり検証が現実的でない場合に限り `any()` を残してよい。
- 引数が data class で一部のフィールドだけが変わる場合は、全体を `any()` にせず、変わるフィールドだけを実引数の値にして比較する（例: `saveTelemetryLog(match { it == NewTelemetryLog(createdAt = it.createdAt, ...) })`）。

```kotlin
// NG: 具体値がわかっているのに any()
verify(exactly = 1) { jmdns.registerService(any()) }

// OK: withArg で実値を検証
verify(exactly = 1) {
    jmdns.registerService(
        withArg<ServiceInfo> {
            assert(it.name == "KoDriver-A1B2")
            assert(it.port == 8080)
        },
    )
}
confirmVerified(jmdns)
```

## カバレッジ

Kover でカバレッジを計測する。kover プラグインを適用したモジュールは、ルートの `build.gradle.kts` の `subprojects { }` が自動でカバレッジ集計に加える（手動登録は不要）。KMP ライブラリは convention plugin `kmp-library`（`feature-kmp`・`core-domain`・`kmp-jvm-android`・`compose-screenshot`・`android-screenshot` 経由を含む）で kover を適用する。JVM 専用モジュールは `jvm-library` plugin で適用する。

テストの追加・統合・削除でカバレッジを下げないこと。変更したモジュールで `koverXmlReport` を変更の前後で取り、行・分岐のカバレッジが下がっていないことを確認する。

CI の `unit-test` ジョブは `-PexcludeScreenshotTests=true` でスクリーンショットテストを除外している。

逆に `verifyRoborazzi*` / `recordRoborazzi*` の実行ではスクリーンショットテスト（`*ScreenshotTest`）だけを実行し、通常のユニットテストは `unit-test` ジョブに任せる（`build-logic` の `roborazzi-tasks` plugin）。verify は正解画像の変更だけでも再実行し、record は `UP-TO-DATE` とビルドキャッシュを使わず毎回実行する。PR の `*-screenshot-test-verify` で verify が失敗した場合の record は、失敗したモジュールだけを対象にする（失敗モジュールを特定できない場合のみ全体を record する）。

```bash
# ローカルでカバレッジレポート生成
./gradlew koverXmlReport
```

### Koin モジュールの除外

Koin モジュール定義ファイル（`*DataModule.kt` が生成する `*DataModuleKt`）は、ルートの `build.gradle.kts` の `excludeCommonCoverageTargets()` で Kover の集計から除外している。登録の配線が中心で計算ロジックを持たないためで、`if (isWindows) 実装 else NoOp` のような OS 分岐や `createSpeechSynthesizer()` のようなファクトリも、同じファイルにある限り除外に含まれる。

登録漏れ・型不一致は「Koin モジュールグラフの検証」の `checkKoinModules()` テストで検出できるため、モジュール単体の解決テスト（`koinApplication { modules(...) }.koin.get<...>()`）は原則追加しない。ただし `lmuWindowsDataModule` / `aceWindowsDataModule`（共有メモリ）は上記グラフテストでダミーに差し替え・除外されるため、実体の登録は現状どのテストでも解決されない。OS 分岐など検証したいロジックがある場合は、`*DataModule.kt` の外に関数・クラスとして切り出してテストする。

### Room 生成コードの除外

Room（KSP）が生成する `*Dao_Impl` / `*Database_Impl`（例: `TelemetryLogDao_Impl`）は、ルートの `build.gradle.kts` の `excludeCommonCoverageTargets()` で Kover の集計から除外している。手書きのロジックではないため。DAO のクエリを検証したい場合は、Repository 側のテストで行う。

### テストダブルの除外

`jvmTestFixtures` などに置く `Fake*` クラス（例: `FakeTelemetryLogRepository`）は、ルートの `build.gradle.kts` の `excludeCommonCoverageTargets()`（`*.Fake*`）で Kover の集計から除外している。テスト用の実装であり、未カバーの行が本番コードのカバレッジを下げるのを防ぐ。クラス名が `Fake` で始まらないテストダブルは対象外のため、除外したい場合は命名を `Fake*` に揃える。

server の `private object Empty*Repository`（何もしない空実装）は、ルートの `build.gradle.kts` の `classes("kurou.kodriver.Empty*")` で除外している。ドメインの `*EmptyReadoutTextUseCase` は本番コードのため除外しない。

### Compose の生成分岐と Pane の配線

Compose コンパイラが生成する変更フラグ・デフォルト引数マスクなどの分岐は、ソースの条件分岐と区別する。Kover の Composable 宣言行に残る部分カバーだけを埋めるために、生成マスクの組合せを網羅するテストは追加しない。ソースに記述した条件分岐や UI の振る舞いは引き続きテスト対象とする。

`koinViewModel()` と `collectAsStateWithLifecycle()` を使う Pane のラッパーも、一律にテスト対象外にはしない。PaneContent の表示・操作テストに加え、Koin で取得した ViewModel の状態表示と、選択・試聴・再読み込みなどのコールバック配線を Pane 経由で検証する。`OtherVoiceDetailPaneWiringTest` がその例となる。
