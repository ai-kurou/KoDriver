# acr-windows-narrator

ACR（Assetto Corsa Rally）向けの読み上げ判定とアナウンス制御。

`AcrWindowsNarratorViewModel` は ACR 選択中だけ車両データを購読し、`DetermineAcrWindowsBrakeTemperatureReadoutUseCase` の判定結果を
`AcrWindowsNarratorEventProcessor` が優先度・キューに従って読み上げ、テレメトリログに保存する。本文は
`AcrWindowsReadoutTextSpeaker` が保存済みの自由文言をOS標準TTSで読み上げる（WAV は開始音のみ。空白・TTS利用不可なら `SKIPPED`）。

読み上げ項目はブレーキ過熱・タイヤ空気圧・ステージの残り距離。一覧の「ブレーキ温度」と詳細の過熱警告の両方が有効で、いずれかのブレーキが閾値以上になったときに
1回読み上げ（文言の `{wheel}` は最も高温の輪名、`{celsius}` はその温度の四捨五入）、全輪が閾値より100℃以上下がるまで再び読み上げない。メニュー・ポーズ中などの値がない間は直前の状態を維持する。

タイヤ空気圧は `DetermineAcrWindowsTyrePressureReadoutUseCase` が判定する（文言の `{wheel}` は原因の輪名、`{psi}` はその輪の空気圧（psi、小数第一位まで））。いずれかの輪が低下の閾値以下・上昇の閾値以上になったときに
1回ずつ読み上げ、全輪が閾値から5 kPa（約0.7 psi）以上戻るまで再び読み上げない。

残り距離は `DetermineAcrWindowsRemainingDistanceReadoutUseCase` が判定する。ステージ進捗（走行距離とステージ長）は車両データとは別の
ストリームのため、ACR 選択中に `ObserveAcrWindowsStageProgressUseCase` を購読して判定する（`stageProgressJob`）。残り距離（ステージ長 − 走行距離）が
設定値（詳細ペインで変更できる読み上げ距離。既定1000m）以下に入ったときに1回読み上げ、走行距離が前回より減ったらやり直しとみなして再び読み上げられるようにする。
残り距離とコースの区切りは、最新の車両データが走行中（`isActive`）のときだけ判定する。メニュー・ポーズ中などや車両データを受信する前の走行距離は使わず、状態も変えない。最初に受信した時点で既に設定値以下なら読み上げ済みとして扱う。ステージ長が0（取得できない）または走行距離がステージ長を超えるとき（ステージ長の誤り）は読み上げない。
コースの区切りは `DetermineAcrWindowsStageProgressMilestoneUseCase` が判定する。コースを2〜5等分（詳細ペインで設定）した位置（k/N、k=1〜N-1）を通過したとき1回ずつ読み上げ、複数を一度に越えたときは最後の区切りだけを読む。途中から受信した場合の通過済みの区切りは読み上げ済みとして扱い、読み上げ済みの位置より100mを超えて戻るとやり直しとみなす。前回の走行距離は残り距離の判定が更新するため、区切りの判定を先に行う。
ステージ進捗は Desktop の共有メモリから読み取り、Android は KoDriver サーバーの WebSocket（`/ws/acr_windows/stage_progress`）から受信する。Android でも、サーバーに接続していれば Desktop と同じ条件で読み上げる（未接続・Windows 以外のサーバーでは何も流れない）。

手動読み上げは「ブレーキ温度」の現在値（最も高温の輪の輪名と温度）と「タイヤ空気圧」の現在値（最も空気圧が低い輪の輪名と空気圧）と「残り距離」の現在値（ステージ長 − 走行距離。最新のステージ進捗を車両データとは別に保持する）を、セットの保存順に連結して手動優先で読み上げる。開始音・ログ・優先度のキーは先頭の対応項目のキーで、対応項目がなければ `BrakeTemperature.Root`。一覧の ▶・ホットキーの依頼は保存済みセットの文言と開始音を使い、
音声認識の項目単位の依頼は既定文言を開始音なしで読む。受信から5秒を超えた値・メニュー中などの空の値は「<項目名>はデータがありません」を読む。テレメトリログの起点（`NarrationSource`）は、音声認識の依頼なら `VOICE`、タブ・ホットキーの依頼なら `MANUAL` で保存する。
デバッグ読み上げは未実装。

<!-- MODULE-GRAPH-START -->
## Module Dependencies

![Module Graph](../../docs/graphs/feature-acr-windows-narrator.svg)
<!-- MODULE-GRAPH-END -->
