# iracing-windows-auto-readout-remaining-fuel-laps-detail

直近の1周の燃料消費量から計算した燃料残り周回数を読み上げる機能の詳細設定画面。残り周回数の閾値（1〜5周、デフォルト3周）と有効スイッチを設定する。判定タイミングと判定ロジックは従来どおり。

UI 状態の合成は `IracingWindowsAutoReadoutRemainingFuelLapsDetailFlow` が cold Flow として担う。共有・初期値・`viewModelScope` での実行は ViewModel が管理する。

「1周以上のときの文言」（デフォルト `燃料は残り約{laps}周`）と「残りが1周未満のときの文言」（デフォルト `燃料は残り1周未満`）を個別に設定できる。各欄は `READOUT_CUSTOM_TEXT_MAX_LENGTH` 文字までで、保存時に前後の空白を除去し DataStore に永続化する。1周以上用は挿入チップで `{laps}` を追加でき、未知プレースホルダーには警告を表示する。1周未満用にはプレースホルダー機能を設けない。

試聴は `IracingWindowsReadoutItemKey.RemainingFuelLaps.Root` の開始音の後にOS標準TTSで入力文言を再生する。1周以上用の `{laps}` は保存完了を待たず画面に表示中のスライダー閾値（リセット直後は既定値）に置換し、1周未満用はそのまま再生する。有効スイッチがOFFでも編集・試聴できる。空白文言・TTS利用不可では読み上げず、WAVにはフォールバックしない。試聴時の音量がゼロ以下の場合も開始音・本文を再生しない。

閾値の連続変更やリセット中に途中の保存通知が届いても、最新の表示値と試聴値を巻き戻さない。最後の保存通知で保存待ちを解除し、通知が省略された場合は既定で3秒後に外部更新への追従を再開する。

各文言の「デフォルトに戻す」ボタンで既定文言に戻せる（TTS利用不可、または既にデフォルトと同じ場合は無効）。TTS利用不可では入力・試聴・挿入も無効にし、説明を表示する。保存が非同期でも入力中の最新文言を古い保存値で巻き戻さない。

<!-- MODULE-GRAPH-START -->
## Module Dependencies

![Module Graph](../../docs/graphs/feature-iracing-windows-auto-readout-remaining-fuel-laps-detail.svg)
<!-- MODULE-GRAPH-END -->

試聴中に試聴ボタンを再押しすると停止する。詳細ペインを離れたときも試聴を停止する。
