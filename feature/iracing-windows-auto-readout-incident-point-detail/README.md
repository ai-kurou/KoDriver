# iracing-windows-auto-readout-incident-point-detail

UI 状態の合成は `IracingWindowsAutoReadoutIncidentPointDetailFlow` が cold Flow として担う。共有・初期値・`viewModelScope` での実行は ViewModel が管理する。

<!-- MODULE-GRAPH-START -->
## Module Dependencies

![Module Graph](../../docs/graphs/feature-iracing-windows-auto-readout-incident-point-detail.svg)
<!-- MODULE-GRAPH-END -->

インシデントポイント加算の有効/無効・読み上げる対象（自分・現在のドライバー・チーム。既定はチーム）・自由文言を設定する。既定文言は「インシデント {points}ポイント」。
`{points}` 挿入チップ、未知プレースホルダーの警告、既定文言へのリセット、OS標準TTSの試聴を提供する。
試聴は編集中の文言をサンプル値4に置換し、`IncidentPoint.Root` の開始音の後に再生する。
空白文言・TTS利用不可・音量0以下では開始音も本文も再生しない。TTS利用不可の場合は入力・挿入・リセット・試聴を無効にする。
WAVへのフォールバックは行わない。選んだ対象は自動読み上げ・手動読み上げ・音声での問い合わせに共通で使う。

試聴中に試聴ボタンを再押しすると停止する。詳細ペインを離れたときも試聴を停止する。
