# lmu-windows-auto-readout-brake-temperature-detail

ブレーキ過熱警告を自由文言のOS標準TTSで読み上げる。既定文言は「ブレーキ過熱 {wheel} {celsius}度」。文言は全車両クラス共通で、既存の車両クラス別閾値スライダーは維持する。

文言は既存の車両クラス別ブレーキ温度Preferencesへ保存し、保存時に前後の空白を除去して40文字に制限する。挿入チップ・未知プレースホルダー警告・デフォルトへ戻すボタンを提供する。`{wheel}` は警告時点で最も高温のブレーキの輪名（フロントレフト等）、`{celsius}` はそのブレーキ温度（℃、四捨五入）に置き換わる。既定文言は「ブレーキ過熱 {wheel} {celsius}度」で、保存済みの文言は変更しない。`{wheel}`・`{celsius}` の挿入チップを持つ。試聴は `{wheel}` を「フロントレフト」、`{celsius}` を現在の閾値に置換した `LmuWindowsBrakeOverheat` を使う。空白文言・TTS利用不可・音量ゼロ以下では再生しない。収録WAVへのフォールバックは行わない。

試聴の再生条件とTTS利用可否は `:core:domain` の `ReadoutSpeechEventPreviewHelper` で共通化し、文言の解決とイベント生成はViewModelが担当する。

詳細ペインを離れたときも試聴を停止する。

<!-- MODULE-GRAPH-START -->
## Module Dependencies

![Module Graph](../../docs/graphs/feature-lmu-windows-auto-readout-brake-temperature-detail.svg)
<!-- MODULE-GRAPH-END -->
