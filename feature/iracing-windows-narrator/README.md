# iracing-windows-narrator

iRacing（Windows）向けの読み上げ判定とアナウンス制御。

現時点の読み上げ対象はフラッグのみ。

- `IracingWindowsNarratorViewModel`: iRacing が選択されている間だけ `ObserveIracingWindowsFlagUseCase` を購読し、`DetermineIracingWindowsFlagReadoutUseCase` が決めたイベントを `IracingWindowsNarratorEventProcessor` へ渡す。選択が外れたら前回のフラッグを破棄する（再選択直後に、すでに立っているフラッグを読み上げないため）。`IracingWindowsNarratorEffect` をアプリ共通の `AppNarratorEffects` で表示中に動かす。
- 有効状態は、自動タブの一覧のスイッチ（`Flag.Root`）と、詳細ペインの個別スイッチ（`Flag.CheckeredFlag` 等）を合成して判定する（`IracingWindowsNarratorFlow.mergedEnabledStates`。同じキーは詳細を優先）。
- `IracingWindowsReadoutTextSpeaker`: 詳細ペインで保存した文言を OS 標準 TTS で読み上げる。空白・TTS 利用不可では読み上げない。判定時に解決した文言（`resolvedText`）はキュー待機中に設定が変わっても発話とログを一致させる。
- `IracingWindowsNarratorEventProcessor`: 優先度・キュー判定（`Flag.Root`）つきで再生し、結果（`SPOKEN`・`QUEUED`・`INTERRUPTED`・`SKIPPED`）をテレメトリログへ保存する。
- `named("iracing_windows")` の音声再生系（`TextToSpeechEngine`・`PlayStartSoundForKeyUseCase`・`SpeakTextUseCase`・`CheckTextToSpeechAvailableUseCase`）は、開始音設定の試聴や手動読み上げセット詳細の依存解決にも使う。

iRacing のデバッグ状態ペインにはデバッグ読み上げ要求がないため、その経路は持たない。手動読み上げ・音声認識は未対応。

<!-- MODULE-GRAPH-START -->
## Module Dependencies

![Module Graph](../../docs/graphs/feature-iracing-windows-narrator.svg)
<!-- MODULE-GRAPH-END -->
