# acr-windows-narrator

ACR（Assetto Corsa Rally）向けの読み上げ判定とアナウンス制御。

読み上げ判定は未実装。ACR 選択中も設定画面で開始音の試聴などができるように、`named("acr_windows")` の `TextToSpeechEngine`・`PlayStartSoundForKeyUseCase`・`SpeakTextUseCase` だけを `acrWindowsNarratorModule` で登録している。

<!-- MODULE-GRAPH-START -->
## Module Dependencies

![Module Graph](../../docs/graphs/feature-acr-windows-narrator.svg)
<!-- MODULE-GRAPH-END -->
