# iracing-windows-narrator

iRacing（Windows）向けの読み上げ判定とアナウンス制御。

現時点では読み上げ判定を持たず、`named("iracing_windows")` の音声再生系（`TextToSpeechEngine`・`PlayStartSoundForKeyUseCase`・`SpeakTextUseCase`・`CheckTextToSpeechAvailableUseCase`）だけを提供する。
開始音設定の試聴や手動読み上げセット詳細の依存解決に必要なため、読み上げの実装前に登録している。

<!-- MODULE-GRAPH-START -->
## Module Dependencies

![Module Graph](../../docs/graphs/feature-iracing-windows-narrator.svg)
<!-- MODULE-GRAPH-END -->
