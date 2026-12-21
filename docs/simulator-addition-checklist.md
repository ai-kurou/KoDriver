# シミュレーター追加時のチェックリスト

新しいシミュレーターを追加するときに、**漏れてもコンパイルエラーにならない箇所**の一覧。

次の2種類は載せていない。

- `Simulator` などの sealed class に対する網羅的な `when`（追加漏れはコンパイルエラーになる）
- `Simulator.entries` や `ReadoutItemKeyRegistry` を回していて、自動で追随する箇所

モジュールの配置と依存関係は [`architecture.md`](architecture.md) を正とする。既存の似たシミュレーター（Windows 共有メモリなら LMU / ACE、コンソールの UDP なら GT7）のファイル名で検索すると、対応箇所を追いやすい。

## 起点

- [ ] `core/domain` の `Simulator.kt`: `data object` を追加し、**`Simulator.entries` にも追加する**。`entries` は手書きのリストで、漏れると `entries` を回すすべての箇所から抜ける。`requiresKoDriverServer`・`isPreRelease` の値も決める。

## 登録（呼ばないと機能しない）

- [ ] `core/data` の `ReadoutItemKeys.kt`: `registerReadoutItemKeys()` に読み上げキー一覧の登録を追加する。
- [ ] `app/desktopApp` の `Main.kt` と `app/androidApp` の `KoDriverApplication.kt`: データ層の Koin モジュールを追加する。
- [ ] データ層の Koin モジュール: 自動タブの設定リセット実装を `bind AutoReadoutSettingsResetter::class` で登録する（漏れると「設定を初期化」の対象から外れる）。
- [ ] `app/shared` の `FeatureModules.kt`: Narrator・デバッグ状態ペイン・自動タブの詳細ペインの Koin モジュールを追加する。
- [ ] Narrator の Koin モジュール（例: `feature/ace-windows-narrator` の `AceWindowsNarratorModule.kt`）: シミュレーターを登録する時点で（読み上げの実装を後回しにする場合でも）、次を `named(シミュレーターID)` で登録する。漏れてもコンパイルエラーにはならず、依存解決が実行時に失敗する。
  - `TextToSpeechEngine`: 開始音設定の試聴が解決する（`OtherReadoutStartSoundDetailModule`）。この `TextToSpeechEngine` を作る `NarratorEngine` には `onPlaybackActiveChanged`（再生状態の通知）も渡す。無いと試聴音を音声認識が拾う。
  - `PlayStartSoundForKeyUseCase`・`SpeakTextUseCase`: 手動読み上げセット詳細が解決する（`ManualReadoutSetDetailModule`）。`PlayStartSoundForKeyUseCase` は `TextToSpeechEngine` を、`SpeakTextUseCase` は `ObserveVoiceUseCase`・`ObserveVoiceSpeedUseCase`・`ObserveVoicePitchUseCase` も必要とするため、これらも `named` で登録する。
- [ ] `app/shared` の `AppScreenEffects.kt`: `AppNarratorEffects` に Narrator の Effect を追加する。Narrator は共通化せずコピーして作る（[`narrator-viewmodel-design.md`](narrator-viewmodel-design.md)）。
- [ ] `server`（KoDriver サーバー経由で配信する場合）: `*Routes.kt` と `*ServerUseCases.kt` を作り、`Application.kt` の `KoDriverServerUseCases`・`createKoDriverServer`・`routing` に追加する。

## 文字列 ID・真偽値で分岐している箇所

`core/designsystem` と `app/shared` は `:core:domain` に依存できないため、意図的に文字列 ID や真偽値で分岐している。

- [ ] `core/designsystem` の `SimulatorDisplay.kt`: ID 定数と、各関数の分岐（表示名・画像・ロゴ・プラットフォーム名・短縮名）。漏れると実行時に `error()` になる。
- [ ] `app/shared` の `AppScreenOtherContent.kt`: ID 定数と `DebugStateDetailType`。漏れるとデバッグ状態ペインが空になる。
- [ ] `feature/main` の `ConnectionBannerUiState` と、`app/shared` の `ConnectionBanner.kt`（Android / Desktop）・`ConnectionBannerSnackbarMessage.kt`・`ConnectionBannerNavigation.kt`: `ConnectionBannerSimulatorKind`（`ConnectionBannerUiState.simulatorKind` は `Simulator` への網羅的な `when`）で分岐している。シミュレーターを追加すると `simulatorKind` がコンパイルエラーになるので、enum の値を足し、`ConnectionBannerSnackbarMessage.kt` の `when` も更新する。

## 読み上げキー・項目の型で分岐している箇所

`else` があるため、漏れても気づけない（または実行時に初めて分かる）。

- [ ] `core/designsystem` の `ReadoutItemDisplay.kt`: 読み上げキーの表示名。漏れるとキー文字列がそのまま表示される。
- [ ] `feature/auto-readout-list`:
  - `AutoReadoutListPane.kt` の `itemIcon`（漏れると実行時に `error()`）
  - `AutoReadoutItemCategory.kt` と `AutoReadoutItemBackground.kt`（漏れるとカテゴリ色・背景画像が付かない）
  - `AutoReadoutContent.kt` の `hasBackTransition` と `AutoReadoutSharedBounds.kt`（漏れると共有要素のアニメーションが付かない）
- [ ] `feature/manual-readout-detail` の `ManualReadoutSetDetailContent.kt`: ラップタイム・周回数・温度・ギャップの項目判定。漏れると入力欄のラベルとヒントが「%」用になる。

配線の確認は [`readout-item-key-wiring.md`](readout-item-key-wiring.md) を参照。

## 保存データ・文言

- [ ] 複数シミュレーターで共有する DataStore（`core/data` の設定）: シミュレーター別のフィールドが必要か確認する。
- [ ] `feature/other-list` の `strings.xml`: 自動タブ・手動タブの設定リセット確認文にシミュレーター名を列挙している。

## ビルド・ドキュメント

- [ ] ルートの `build.gradle.kts`: モジュール図の生成設定（`simulatorFeatureGroups` と列の定義）にモジュールを追加する。
- [ ] ルートの `build.gradle.kts` の `moduleGraphAssert`: シミュレーター間の依存禁止ルールを足す必要がある。**このブロックはユーザーの明示的な指示がない限り変更しない**（[`git-workflow.md`](git-workflow.md)）ので、追加前に確認する。
- [ ] [`architecture.md`](architecture.md)・`CLAUDE.md` の概要・`README.md`: 追加したモジュールと対応シミュレーターを反映する。
