# acr-windows-narrator

ACR（Assetto Corsa Rally）向けの読み上げ判定とアナウンス制御。

`AcrWindowsNarratorViewModel` は ACR 選択中だけ車両データを購読し、`DetermineAcrWindowsBrakeReadoutUseCase` の判定結果を
`AcrWindowsNarratorEventProcessor` が優先度・キューに従って読み上げ、テレメトリログに保存する。本文は
`AcrWindowsReadoutTextSpeaker` が保存済みの自由文言をOS標準TTSで読み上げる（WAV は開始音のみ。空白・TTS利用不可なら `SKIPPED`）。

読み上げ項目はブレーキ過熱とタイヤ空気圧。一覧の「ブレーキ温度」と詳細の過熱警告の両方が有効で、いずれかのブレーキが閾値以上になったときに
1回読み上げ、全輪が閾値より100℃以上下がるまで再び読み上げない。メニュー・ポーズ中などの値がない間は直前の状態を維持する。

タイヤ空気圧は `DetermineAcrWindowsTyrePressureReadoutUseCase` が判定する。いずれかの輪が低下の閾値以下・上昇の閾値以上になったときに
1回ずつ読み上げ、全輪が閾値から5 kPa以上戻るまで再び読み上げない。

手動読み上げは「ブレーキ温度」の現在値（4輪の最高温度）と「タイヤ空気圧」の現在値（4輪の最低空気圧）を、セットの保存順に連結して手動優先で読み上げる。開始音・ログ・優先度のキーは先頭の対応項目のキーで、対応項目がなければ `BrakeTemperature.Root`。一覧の ▶・ホットキーの依頼は保存済みセットの文言と開始音を使い、
音声認識の項目単位の依頼は既定文言を開始音なしで読む。受信から5秒を超えた値・メニュー中などの空の値は「<項目名>はデータがありません」を読む。
デバッグ読み上げは未実装。

<!-- MODULE-GRAPH-START -->
## Module Dependencies

![Module Graph](../../docs/graphs/feature-acr-windows-narrator.svg)
<!-- MODULE-GRAPH-END -->
