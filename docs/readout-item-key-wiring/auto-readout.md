# 自動読み上げ項目の配線と動作

[`../readout-item-key-wiring.md`](../readout-item-key-wiring.md) の詳細。シミュレーターごとの自動読み上げ項目について、listPane / detailPane のキー・Narrator の判定・既定文言・保存先をまとめる。

## 全項目に共通する動作

- 自由文言は OS 標準 TTS で読み上げ、収録 WAV へはフォールバックしない。
- 判定時に解決した本文をイベントの `resolvedText` に保持し、キュー待機中に設定が変わっても発話とログを一致させる。
- 空白文言・TTS 利用不可では本文も開始音も要求せず、ログに `narratedText` 空文字と `narrationOutcome=SKIPPED` を記録する。
- 詳細画面の試聴は空白文言・TTS 利用不可・音量0以下では再生しない。

以下の各項目の説明にも同じ内容が残っている箇所があるが、上記が共通ルールである。

## 項目表（ACE Windows）

| 項目 | listPane キー | detailPane キー | Narrator の判定 | 既定文言（定数名） | 補足 |
| --- | --- | --- | --- | --- | --- |
| フラッグ（全10種） | `Flag.Root` | 種別ごとの `Flag.WhiteFlag` 等（`Flag.OrangeCircleFlag`・`Flag.RedYellowStripesFlag` を含む10種） | 種別キーと `Flag.Root` の有効状態 | 種別ごとの `ACE_WINDOWS_*_FLAG_READOUT_TEXT_DEFAULT`（例: `ACE_WINDOWS_CHECKERED_FLAG_READOUT_TEXT_DEFAULT`） | 保存文言をOS標準TTSのみで読み上げ（WAVなし）。開始音・優先度・キュー・試聴は `Flag.Root` |
| 車両接近 | `VehicleApproach.Root` | `VehicleApproach.StartReadout` | `Root` と `StartReadout` の有効状態 | `ACE_WINDOWS_VEHICLE_APPROACH_READOUT_TEXT_DEFAULT`（「車両接近」） | 固定文言でプレースホルダーなし。開始音・優先度・キュー・試聴は `Root` |
| タイヤ過熱 | `TyreTemperature.Root` | `TyreTemperature.OverheatWarning` | 過熱・解除判定と `Root` / `OverheatWarning` の有効判定 | `ACE_WINDOWS_TYRE_TEMPERATURE_OVERHEAT_READOUT_TEXT_DEFAULT`（「タイヤ過熱 {wheel} {celsius}度」） | `{celsius}` は判定時の全輪最大カーカス温度を四捨五入、`{wheel}` はその最高温の輪名（フロントレフト等）。保存は `AceWindowsTyreTemperaturePreferences` のフィールド3（`overheatReadoutText`） |
| ブレーキ温度 | `BrakeTemperature.Root` | `BrakeTemperature.OverheatWarning` | 過熱・解除判定と `Root` / `OverheatWarning` の有効判定。いずれかの輪が閾値以上で1回（全輪が閾値より100℃以上下がると再武装） | `ACE_WINDOWS_BRAKE_TEMPERATURE_OVERHEAT_READOUT_TEXT_DEFAULT`（「ブレーキ過熱 {wheel} {celsius}度」） | 詳細画面で過熱警告の有効/無効・文言・閾値を設定でき、`{wheel}`・`{celsius}` の挿入チップを持つ。試聴は `Root` の開始音を使い、`{celsius}` を表示中の閾値、`{wheel}` を「フロントレフト」に置換する。一覧の並び順・読み上げ・開始音・キューの設定は `Root` に保存する。過熱警告の有効/無効・文言・閾値（600〜1000℃、既定800℃）は `AceWindowsBrakeTemperaturePreferencesRepository` に保存する。読み上げの `{celsius}` は判定時の全輪最高ブレーキ温度を四捨五入した値、`{wheel}` はその最高温の輪名（フロントレフト等）。保存済みの文言は変更しない。Android版はKoDriverサーバーの `/ws/ace_windows/brake_temperature` から受信する |
| FFBクリッピング | `FfbClipping.Root` | `FfbClipping.DetailEnabled`（`:feature:ace-windows-auto-readout-ffb-clipping-detail` のカード右上スイッチ。既定ON。説明文と読み上げ文言の編集欄も同画面） | `DetermineAceWindowsFfbClippingReadoutUseCase.determineFfbClipping`（`AceWindowsNarratorViewModel` の `ffbClippingJob`）。非クリッピング→クリッピングへの変化時に `Root` と `DetailEnabled` の両方が有効なら保存文言（既定「FFBクリッピング」）を1回読み上げる。空欄なら読み上げない。Android はデスクトップの `/ws/ace_windows/ffb_clipping` を購読 | `ACE_WINDOWS_FFB_CLIPPING_READOUT_TEXT_DEFAULT`（「FFBクリッピング」）。プレースホルダーなし。保存は `AceWindowsFfbClippingPreferences` のフィールド1（`readoutText`） | `Root` の項目ON/OFF（既定OFF）・キューON/OFF（既定OFF）・開始音ON/OFF（既定OFF）と `DetailEnabled`（未保存なら既定ON）が共通のキー空間で永続化済み。開始音・優先度・キュー・試聴は `Root` を使う。`AceWindowsAutoReadoutListItemType.FfbClipping` から詳細ペインへ遷移する。検出は `ObserveAceWindowsFfbClippingUseCase` |
| 燃料残量 | `RemainingFuel.Root` | `RemainingFuel.DetailEnabled` | 閾値判定と `Root` / `DetailEnabled` の有効判定 | `ACE_WINDOWS_REMAINING_FUEL_READOUT_TEXT_DEFAULT`（「燃料は残り{percent}%」） | `{percent}` は判定時の実残量。閾値は `ACE_WINDOWS_REMAINING_FUEL_THRESHOLD_PERCENT_DEFAULT`。保存は `AceWindowsRemainingFuelPreferences` のフィールド2（`readoutText`） |
| 燃料残り周回数 | `RemainingFuelLaps.Root` | `RemainingFuelLaps.DetailEnabled` | 閾値判定と有効判定は従来どおり | `ACE_WINDOWS_REMAINING_FUEL_LAPS_READOUT_TEXT_DEFAULT`（「燃料は残り約{laps}周」）。0周以下は `ACE_WINDOWS_REMAINING_FUEL_LAPS_EMPTY_READOUT_TEXT_DEFAULT`（「燃料は残り1周未満」） | 閾値は `ACE_WINDOWS_REMAINING_FUEL_LAPS_THRESHOLD_DEFAULT`。保存は `AceWindowsRemainingFuelLapsPreferences` のフィールド2・3。旧データは閾値を維持して既定文言を使用 |
| 自己ベストラップ | `MyBestLap.Root` | `MyBestLap.DetailEnabled` | 更新判定と `Root` / `DetailEnabled` の有効判定 | `ACE_WINDOWS_MY_BEST_LAP_READOUT_TEXT_DEFAULT`（「自己ベストラップ更新 {laptime}」） | `{laptime}` は「1分23秒456」形式。保存は`:core:ace-windows-data` の `MyBestLapPreferences` の `aceWindowsReadoutText`（ProtoNumber 4） |

## 項目表（iRacing Windows）

| 項目 | listPane キー | detailPane キー | Narrator の判定 | 既定文言（定数名） | 補足 |
| --- | --- | --- | --- | --- | --- |
| フラッグ（全11種） | `Flag.Root` | 種別ごとの `Flag.CheckeredFlag`・`WhiteFlag`・`GreenFlag`・`YellowFlag`・`RedFlag`・`BlueFlag`・`DebrisFlag`・`CautionFlag`・`BlackFlag`・`DisqualifyFlag`・`RepairFlag` | `DetermineIracingWindowsFlagReadoutUseCase.determineFlag`（`IracingWindowsNarratorViewModel`）。`Flag.Root` と種別キーの有効状態。前回より新しく立ったフラッグだけを読み上げ、初回は読み上げない | 種別ごとの `IRACING_WINDOWS_*_FLAG_READOUT_TEXT_DEFAULT`（例: `IRACING_WINDOWS_CHECKERED_FLAG_READOUT_TEXT_DEFAULT`） | 黄旗の点灯・振動は `YellowFlag`、コーションの点灯・振動は `CautionFlag` に統合（点灯から振動への切り替えでは読み上げない）。保存文言をOS標準TTSのみで読み上げ（WAVなし）。開始音・優先度・キュー・試聴は `Flag.Root`。保存先は `iracing_windows_auto_flag_preferences.pb`（有効状態）と `iracing_windows_auto_flag_readout_text_preferences.pb`（文言） |
| 車両接近 | `VehicleApproach.Root` | `VehicleApproach.StartReadout`（左・右・両側）・`VehicleApproach.Sustained`（継続） | `DetermineIracingWindowsVehicleApproachReadoutUseCase.determineVehicleApproach`（`IracingWindowsNarratorViewModel`）。`Root` と各詳細キーの有効状態。`CarLeftRight` の状況が厳しくなったときに読み上げ、車が減っただけでは読まない。同じ側に継続秒数（既定7秒）いると継続を読み上げる | `IRACING_WINDOWS_VEHICLE_APPROACH_*_READOUT_TEXT_DEFAULT`（左・右・両側・継続左・継続右） | 開始音（既定OFF）・優先度・試聴は `Root`。保存先は `iracing_windows_auto_vehicle_approach_preferences.pb`（有効状態・継続秒数）と `iracing_windows_auto_vehicle_approach_readout_text_preferences.pb`（文言） |
| 燃料残量 | `RemainingFuel.Root` | `RemainingFuel.DetailEnabled` | `DetermineIracingWindowsRemainingFuelReadoutUseCase.determineRemainingFuel`（`IracingWindowsNarratorViewModel`）。`Root` と `DetailEnabled` の有効状態。判定時の残量が閾値以下になったときに1回だけ読み上げ、閾値を上回ると再び読み上げられる状態に戻る。無効中も状態は進み、再有効化だけでは読まない | `IRACING_WINDOWS_REMAINING_FUEL_READOUT_TEXT_DEFAULT`（「燃料は残り{percent}%」） | `{percent}` は判定時の残量（%、四捨五入）。閾値は `IRACING_WINDOWS_REMAINING_FUEL_THRESHOLD_PERCENT_DEFAULT`（30、設定範囲は `_MIN`（5）〜`_MAX`（90））。保存先は `iracing_windows_auto_remaining_fuel_preferences.pb`（閾値・文言）。開始音・キュー（既定ON）・試聴は `Root` |
| 燃料残り周回数 | `RemainingFuelLaps.Root` | `RemainingFuelLaps.DetailEnabled` | `DetermineIracingWindowsRemainingFuelLapsReadoutUseCase.determineRemainingFuelLaps`（`IracingWindowsNarratorViewModel`）。`Root` と `DetailEnabled` の有効状態。直近の有効な1周の消費量から残り周回数（端数切り捨て）を求め、周の経過時間が「ベストラップ − 30秒」を過ぎたら1周に1回、閾値以下で前回と違う値なら読み上げる。給油・コーション・ピットロード・コース外の周などは消費量に使わない | `IRACING_WINDOWS_REMAINING_FUEL_LAPS_READOUT_TEXT_DEFAULT`（「燃料は残り約{laps}周」）、0周は `_EMPTY_READOUT_TEXT_DEFAULT`（「燃料は残り1周未満」） | 閾値は `IRACING_WINDOWS_REMAINING_FUEL_LAPS_THRESHOLD_DEFAULT`（3）。保存先は `iracing_windows_auto_remaining_fuel_laps_preferences.pb`（閾値・文言）。開始音・キュー（既定ON）は `Root`。詳細ペインで `DetailEnabled`・閾値（1〜5周）・文言を設定する |
| インシデントポイント | `IncidentPoint.Root` | `IncidentPoint.DetailEnabled` | `DetermineIracingWindowsIncidentPointReadoutUseCase.determineIncidentPoint`（`IracingWindowsNarratorViewModel`）。`Root` と `DetailEnabled` の有効状態。詳細ペインで選んだ対象（`IracingWindowsIncidentPointTarget`。既定はチーム）の累計が増えたときに読み上げ、初回と減少時は読まない | `IRACING_WINDOWS_INCIDENT_POINT_READOUT_TEXT_DEFAULT`（「インシデント {points}ポイント」） | 保存は `:core:iracing-windows-data` の `IncidentPointPreferences`。詳細ペインで対象の選択・文言編集と試聴ができる。読み上げ・開始音・キューはいずれも既定ONで `Root` |
| エンジン警告 | `EngineWarning.Root` | `EngineWarning.WaterTemperature`・`FuelPressure`・`OilPressure`・`OilTemperature` | `DetermineIracingWindowsEngineWarningReadoutUseCase.determineEngineWarning`（`IracingWindowsNarratorViewModel`）。`Root` と種類ごとのキーの有効状態。前回より新しく立った警告だけを読み上げ、初回は読み上げない | `IRACING_WINDOWS_*_WARNING_READOUT_TEXT_DEFAULT`（水温警告・燃圧警告・油圧警告・油温警告） | 保存先は `iracing_windows_auto_engine_warning_preferences.pb`（有効状態・文言）。開始音・優先度・キュー・試聴は `Root` |
| 自己ベストラップ | `MyBestLap.Root` | `MyBestLap.DetailEnabled` | `DetermineIracingWindowsMyBestLapReadoutUseCase.determineMyBestLap`（`IracingWindowsNarratorViewModel`）。`Root` と `DetailEnabled` の有効状態。`LapBestLapTime` が短縮されたときに読み上げ、初回の受信は読み上げない。`Lap` が戻ったら新しいセッションとして扱う | `IRACING_WINDOWS_MY_BEST_LAP_READOUT_TEXT_DEFAULT`（「自己ベストラップ更新 {laptime}」） | 保存は `:core:iracing-windows-data` の `MyBestLapPreferences`。詳細ペインで文言編集と試聴ができる。開始音・キュー・試聴は `Root` |
| ピットリミッター | `PitLimiter.Root` | `PitLimiter.DetailEnabled` | `DetermineIracingWindowsPitLimiterReadoutUseCase`（`feature/iracing-windows-narrator`）。`Root` と `DetailEnabled` の有効状態 | `IRACING_WINDOWS_PIT_LIMITER_READOUT_TEXT_DEFAULT`（「ピットリミッター」） | `Root` の項目ON/OFF（既定ON）・開始音（既定ON）・キュー（既定OFF）は共通のキー空間に保存する。詳細ペインの `DetailEnabled`（既定ON）も共通のキー空間、文言は `iracing_windows_auto_pit_limiter_preferences.pb`。詳細ペインで文言編集と試聴ができる |
| FFBクリッピング | `FfbClipping.Root` | `FfbClipping.DetailEnabled` | `DetermineIracingWindowsFfbClippingReadoutUseCase.determineFfbClipping`（`IracingWindowsNarratorViewModel`）。`Root` と `DetailEnabled` の有効状態。`SteeringWheelPctTorque` が 1.0 未満から 1.0 以上になったときに読み上げる。無効中も状態は進み、再有効化だけでは読まない | `IRACING_WINDOWS_FFB_CLIPPING_READOUT_TEXT_DEFAULT`（「FFBクリッピング」） | `Root` の項目ON/OFF・開始音・キュー（いずれも既定OFF）は共通のキー空間に保存する。詳細ペインの `DetailEnabled`（既定ON）も共通のキー空間、文言は `iracing_windows_auto_ffb_clipping_preferences.pb`。詳細ペインで文言編集と試聴ができる |

ACE の補足（各項目の動作詳細は下の段落を参照）:

- 全項目で判定時に解決した本文を `resolvedText` に保持し、キュー待機中に設定が変わっても発話とログを一致させる。空白文言・TTS利用不可では本文も開始音も要求せず、ログに `narratedText` 空文字と `narrationOutcome=SKIPPED` を記録する。WAVへのフォールバックは行わない。
- 車両接近の保存先は `ace_windows_auto_vehicle_approach_preferences.pb` のフィールド5（`readoutText`）。プレースホルダーはない。
- 試聴は空白・TTS利用不可・音量0以下では再生しない。


ACEの全10フラッグ（Checkered・White・Green・Red・Blue・Yellow・Black・BlackWhite・OrangeCircle・RedYellowStripes）は保存した自由文言をOS標準TTSのみで読み上げ、WAVは使用しない。既定文言はドメイン定数を参照し、OrangeCircleは「オレンジボールフラッグ、車両に不具合があります」、RedYellowStripesは「レッド・イエローストライプフラッグ、路面が滑りやすいです」。保存先は `ace_windows_auto_flag_readout_text_preferences.pb`。既存の `ace_windows_auto_flag_preferences.pb`（enabledStates）は変更せず、詳細の個別キー（`AceWindowsReadoutItemKey.Flag.WhiteFlag` 等）と一覧の `Flag.Root` の有効状態を従来どおり判定する。空白文言またはTTS利用不可の場合は本文と開始音を要求せず、ログに `narratedText` 空文字と `narrationOutcome=SKIPPED` を記録する。全10種の `SpeechEvent.readoutItemKey` は `Flag.Root` のため、開始音・優先度・キュー・詳細画面のTTS試聴の開始音も `Flag.Root` を参照する。試聴は空白・TTS利用不可・音量0以下では再生しない。WAVフォールバックは行わない。
判定時に解決した本文を `resolvedText` に保持し、キュー待機中に設定が変わっても発話とログを一致させる。

ACE車両接近は保存した固定の自由文言をOS標準TTSで読み上げる。保存先は既存の `ace_windows_auto_vehicle_approach_preferences.pb` のフィールド5（`readoutText`）、既定文言はドメイン定数の「車両接近」。一覧の `AceWindowsReadoutItemKey.VehicleApproach.Root` と詳細の `StartReadout` の有効状態は従来どおり判定する。`AceWindowsVehicleApproach` は `VehicleApproach.Root` をキーに持ち、開始音・優先度・キュー・詳細画面のTTS試聴の開始音も `Root` を参照する。Narratorで本文を都度解決し、空白文言またはTTS利用不可の場合は本文と開始音を要求せず、ログに `narratedText` 空文字と `narrationOutcome=SKIPPED` を記録する。試聴は空白・TTS利用不可・音量0以下では再生しない。プレースホルダーはなく、文言は固定文字列として扱う。WAVフォールバックは行わない。
判定時に解決した本文を `resolvedText` に保持し、キュー待機中に設定が変わっても発話とログを一致させる。

ACEタイヤ過熱は保存した自由文言をOS標準TTSで読み上げる。保存先は `AceWindowsTyreTemperaturePreferences` のフィールド3（`overheatReadoutText`）、既定文言は「タイヤ過熱 {wheel} {celsius}度」。`{celsius}` は判定時点の全輪最大カーカス温度を `roundToInt` で四捨五入した整数に、`{wheel}` はその最高温の輪名（フロントレフト・フロントライト・リアレフト・リアライト）に置換する。保存済みの文言は変更しない。過熱・解除判定と `TyreTemperature.Root` / `OverheatWarning` の有効判定は従来どおりで、開始音・優先度・キューは `AceWindowsReadoutItemKey.TyreTemperature.Root` を使う。Processorで本文を解決してイベントの `resolvedText` に保持し、キュー待機中の設定変更後も発話とログを一致させる。空白文言・TTS利用不可では本文も開始音も要求せず、ログに `narratedText` 空文字と `narrationOutcome=SKIPPED` を記録する。WAVフォールバックは行わない。詳細画面では過熱文言の編集・既定値へのリセット・`{wheel}`・`{celsius}` の挿入チップと未知プレースホルダーの警告を提供する。試聴は画面に表示中の高温閾値をサンプル温度に、輪名「フロントレフト」を使い、`AceWindowsReadoutItemKey.TyreTemperature.Root` の開始音とTTSで再生する。空白文言・TTS利用不可・音量ゼロ以下では試聴の本文も開始音も再生しない。

ACE燃料残量警告は保存した自由文言をOS標準TTSで読み上げる。保存先は `AceWindowsRemainingFuelPreferences` のフィールド2（`readoutText`）、既定文言は「燃料は残り{percent}%」。`{percent}` は判定時の実残量を四捨五入した整数（0〜100）に置換する。閾値判定と `RemainingFuel.Root` / `DetailEnabled` の有効判定は従来どおりで、開始音・優先度・キューは `AceWindowsReadoutItemKey.RemainingFuel.Root` を維持する。Processorで本文を解決してイベントの `resolvedText` に保持し、キュー待機中に設定が変わってもログと発話を一致させる。空白文言・TTS利用不可では本文も開始音も要求せず、ログに空文字と `SKIPPED` を記録する。WAVフォールバックは行わない。詳細画面では自由文言の編集・既定値へのリセット・`{percent}` の末尾挿入と未知プレースホルダーの警告を提供する。試聴は画面に表示中の残量閾値を使い、`RemainingFuel.Root` の開始音とOS標準TTSで再生する。空白文言・TTS利用不可・音量ゼロ以下では開始音も本文も再生しない。

ACE燃料残り周回数警告は保存した自由文言をOS標準TTSで読み上げる。保存先は `AceWindowsRemainingFuelLapsPreferences` のフィールド2（`readoutText`）とフィールド3（`emptyReadoutText`）。通常の既定文言は「燃料は残り約{laps}周」で、`{laps}` を判定時の整数周回数に置換する。0周以下は0周用文言（既定「燃料は残り1周未満」）をそのまま使う。旧データは閾値を維持して既定文言を使用する。閾値・有効判定は従来どおりで、開始音・優先度・キューは `AceWindowsReadoutItemKey.RemainingFuelLaps.Root` を維持する。Processorで確定した文言を `resolvedText` に保持し、キュー待機中の設定変更後も発話とログを一致させる。空白文言・TTS利用不可・文言解決失敗では本文も開始音も要求せず、空文字と `SKIPPED` をログに保存する。WAVへフォールバックしない。詳細画面では通常文言・0周以下用文言の自由文言編集と既定値へのリセットを提供し、通常文言には `{laps}` の末尾挿入と未知プレースホルダーの警告を表示する。試聴は通常文言を画面に表示中の閾値周回数で置換し、0周以下用文言はそのまま使い、`RemainingFuelLaps.Root` の開始音とOS標準TTSで再生する。空白文言・TTS利用不可・音量ゼロ以下では開始音も本文も再生しない。

ACE自己ベストラップ更新は保存した自由文言をOS標準TTSで読み上げる。保存先は`:core:ace-windows-data` の `MyBestLapPreferences` のACE専用 `@ProtoNumber(4) aceWindowsReadoutText`、既定文言は「自己ベストラップ更新 {laptime}」。`{laptime}` は更新後の `bestLapTimeMs`（Int）を「1分23秒456」形式に置換し、1分未満では分を省略、ミリ秒は3桁固定、60分以上も分で表す。更新判定と `MyBestLap.Root` / `DetailEnabled` の有効判定は従来どおりで、開始音・優先度・キューは `AceWindowsReadoutItemKey.MyBestLap.Root` を使う。Processorで確定した文言を `AceWindowsMyBestLap` の `resolvedText` に保持し、キュー待機中の設定変更後も発話とログを一致させる。空白文言・TTS利用不可・文言解決失敗では本文も開始音も要求せず、空文字と `SKIPPED` をログに保存する。詳細画面で文言編集・`{laptime}` 挿入・未知プレースホルダー警告・リセット・サンプルタイム83456msでの試聴を提供する。旧口調設定（`voiceType`）は読み取らず、既存ユーザーは既定文言になる。WAVへのフォールバックは行わない。

## 項目表（ACR Windows）

| 項目 | listPane キー | detailPane キー | Narrator の判定 | 保存先 |
| --- | --- | --- | --- | --- |
| ブレーキ温度 | `BrakeTemperature.Root` | `BrakeTemperature.OverheatWarning` | `Root` と `OverheatWarning` の有効判定（`DetermineAcrWindowsBrakeTemperatureReadoutUseCase`）。いずれかの輪が閾値以上で1回（全輪が閾値より100℃以上下がると再武装、値がないメニュー・ポーズ中は状態を維持）。`{celsius}` は判定時の全輪最高ブレーキ温度（四捨五入）、`{wheel}` はその最高温の輪名（フロントレフト等）に置換。既定文言は「ブレーキ過熱 {wheel} {celsius}度」で、保存済みの文言は変更しない。詳細画面に `{wheel}`・`{celsius}` の挿入チップがあり、試聴は `{wheel}` を「フロントレフト」、`{celsius}` を表示中の閾値に置換する。手動読み上げは対象外 | 読み上げ・開始音・キューの共通設定に `Root` で保存。過熱警告の有効/無効・文言・閾値（300〜1000℃、既定600℃）は `AcrWindowsBrakeTemperaturePreferencesRepository` |
| タイヤ空気圧 | `TyrePressure.Root` | `TyrePressure.LowWarning` / `TyrePressure.HighWarning` | `Root` と各警告の有効判定（`DetermineAcrWindowsTyrePressureReadoutUseCase`）。いずれかの輪が閾値以下（低下）・以上（上昇）で1回（全輪が閾値から5 kPa以上戻ると再武装、値がないメニュー・ポーズ中は状態を維持）。`{psi}`（保存済みの `{kpa}` も同じ）は判定時の最低（低下）・最高（上昇）空気圧を psi の小数第一位までにした値、`{wheel}` はその輪名（フロントレフト等）に置換。既定文言は「タイヤ空気圧低下/上昇 {wheel} {psi}PSI」で、保存済みの文言は変更しない。詳細画面に `{wheel}`・`{psi}` の挿入チップがあり、試聴は `{wheel}` を「フロントレフト」、`{psi}` を表示中の閾値に置換する。手動読み上げは対象外 | 読み上げ・開始音・キューの共通設定に `Root` で保存。有効/無効・閾値（低下15〜29・既定26、上昇30〜44・既定35 psi。保存は kPa）は `AcrWindowsTyrePressurePreferencesRepository`、文言は `AcrWindowsTyrePressureReadoutTextPreferencesRepository` |
| 残り距離 | `RemainingDistance.Root` | `RemainingDistance.DetailEnabled`（読み上げる距離カードのスイッチ）・`RemainingDistance.ProgressDetailEnabled`（コースの区切りカードのスイッチ）。いずれも共通の自動読み上げ設定に保存 | `Root` と `DetailEnabled` の有効判定（`DetermineAcrWindowsRemainingDistanceReadoutUseCase`）。残り距離とコースの区切りは、最新の車両データが走行中（`isActive`）のときだけ判定し、メニュー・ポーズ中や車両データの受信前は状態を維持する。ステージの残り距離（ステージ長 − 走行距離）が設定値以下に入ったとき1回（走行距離が前回より減り、かつ残り距離が設定値+100mを超えたときだけ再武装（後退・揺らぎでは再武装しない）、最初の受信時点で既に以下なら読み上げ済み扱い、ステージ長が0・走行距離がステージ長超過のときは状態を維持）。文言は保存した自由文言（既定「残り{distance}です」）。`{distance}` は手動読み上げと同じ `spokenAcrWindowsRemainingDistance` の表現（「1キロ」「1.5キロ」「500メートル」）に置換。別カードのコースの区切り（`DetermineAcrWindowsStageProgressMilestoneUseCase`、`Root` と `ProgressDetailEnabled` の有効判定）は、コースを2〜5等分した位置（k/N、k=1〜N-1）を通過したとき1回ずつ。途中参加で通過済みの区切りは読み上げ済み扱い、読み上げ済みの位置より100mを超えて戻るとやり直しとして再武装、文言は保存した自由文言（既定「コースの{progress}です」）。`{progress}` は約分して「半分」「3分の1」に置換 | 読み上げ・開始音・キューの共通設定に `Root` で保存。読み上げる距離（500〜5000m、100m刻み、既定 `ACR_WINDOWS_REMAINING_DISTANCE_METERS_DEFAULT`=1000m）は専用の DataStore（`AcrWindowsRemainingDistancePreferencesRepository`）に保存し、詳細ペインのスライダーと Narrator（`observeThreshold`）が同じ値を使う。距離の文言は同じ DataStore のフィールド3（`distanceReadoutText`）、区切りの文言はフィールド4（`progressReadoutText`）に保存し、Narrator（`AcrWindowsReadoutTextSpeaker`）が発話時に読む。空白文言・TTS利用不可では本文も開始音も要求しない。コースの区切りの等分数（2〜5、既定 `ACR_WINDOWS_STAGE_PROGRESS_DIVISIONS_DEFAULT`=2）は同じ DataStore のフィールド2に保存し、判定は Narrator の `observeProgressDivisions` が購読する |

## 項目表（LMU Windows）

| 項目 | listPane キー | detailPane キー | Narrator の判定 | 既定文言（定数名） | 補足 |
| --- | --- | --- | --- | --- | --- |
| 車両接近 | `VehicleApproach.Root` | `VehicleApproach.StartReadout` / `VehicleApproach.Sustained` | 両詳細と `Root` の有効状態 | 開始時 左 `LMU_WINDOWS_VEHICLE_APPROACH_START_LEFT_READOUT_TEXT_DEFAULT`（「カーレフト」）・右 `..._START_RIGHT_...`（「カーライト」）。継続時 左 `..._SUSTAINED_LEFT_...`（「キープライト」）・右 `..._SUSTAINED_RIGHT_...`（「キープレフト」） | 開始音・優先度・キュー・試聴は `Root`。開始時・継続時とも `Root` をイベントキーに持つ |
| バーチャルエネルギー残量 | `RemainingVirtualEnergy.Root` | `RemainingVirtualEnergy.WarningReadout` | `Root` と `WarningReadout` の有効判定（VEクラスのみ） | `LMU_WINDOWS_REMAINING_VIRTUAL_ENERGY_READOUT_TEXT_DEFAULT`（「バーチャルエネルギーは残り{percent}%以下」） | `{percent}` は設定閾値に置換。閾値は `LMU_WINDOWS_REMAINING_VIRTUAL_ENERGY_THRESHOLD_PERCENT_DEFAULT`（30） |
| 燃料残量 | `RemainingFuel.Root` | `RemainingFuel.WarningReadout` | `Root` と `WarningReadout` の有効判定（燃料クラスのみ） | `LMU_WINDOWS_REMAINING_FUEL_READOUT_TEXT_DEFAULT`（「燃料は残り{percent}%」） | `{percent}` は設定閾値に置換。閾値は `LMU_WINDOWS_REMAINING_FUEL_THRESHOLD_PERCENT_DEFAULT`（30） |
| バーチャルエネルギー残量（現在値） | `RemainingVirtualEnergy.Root` | `RemainingVirtualEnergy.WarningReadout` | 現在値イベントも同じ2スイッチで判定 | `LMU_WINDOWS_MANUAL_READOUT_REMAINING_VIRTUAL_ENERGY_TEXT_DEFAULT`（「バーチャルエネルギーは残り{percent}%」） | 実残量を四捨五入した整数%を `{percent}` に入れる。閾値警告用の自由文言は参照しない |
| タイヤ摩耗（残存率） | `TyreWear.Root` | `TyreWear.WarningReadout` | `Root` と `WarningReadout` の有効判定 | `LMU_WINDOWS_TYRE_WEAR_READOUT_TEXT_DEFAULT`（「タイヤ摩耗 {wheel} 残り{percent}%」） | `{wheel}` は最も摩耗した輪の輪名、`{percent}` はその輪の実測残存率（四捨五入）に置換。閾値は `LMU_WINDOWS_TYRE_WEAR_THRESHOLD_PERCENT_DEFAULT`（30） |
| ブレーキ摩耗（残量） | `BrakeWear.Root` | `BrakeWear.WarningReadout` | `Root` と `WarningReadout` の有効判定。いずれかの輪が閾値以下で1回（全輪が閾値超で再武装） | `LMU_WINDOWS_BRAKE_WEAR_READOUT_TEXT_DEFAULT`（「ブレーキ摩耗 {wheel} 残り{percent}%」） | `{wheel}` は最も摩耗した輪の輪名、`{percent}` はその輪の実測残量（四捨五入）に置換。閾値は車両クラス別の `LMU_WINDOWS_VEHICLE_CLASS_BRAKE_WEAR_LOW_THRESHOLD_PERCENT_*_DEFAULT`（各20） |
| ブレーキ過熱（温度） | `BrakeTemperature.Root` | `BrakeTemperature.WarningReadout` | `Root` と `WarningReadout` の有効判定 | `LMU_WINDOWS_BRAKE_TEMPERATURE_READOUT_TEXT_DEFAULT`（「ブレーキ過熱 {wheel} {celsius}度」） | 閾値は車両クラス別の `LMU_WINDOWS_VEHICLE_CLASS_BRAKE_TEMPERATURE_HIGH_THRESHOLD_CELSIUS_*_DEFAULT`。`{celsius}` は判定時の全輪最高ブレーキ温度（四捨五入）、`{wheel}` はその最高温の輪名（フロントレフト等）に置換（`DetermineLmuWindowsBrakeReadoutUseCase`）。保存済みの文言は変更しない。詳細画面に `{wheel}`・`{celsius}` の挿入チップがあり、試聴は `{wheel}` を「フロントレフト」、`{celsius}` を選択中クラスの閾値に置換する。手動読み上げは対象外 |
| タイヤ過熱 | `TyreTemperature.Root` | `TyreTemperature.OverheatWarning` | 過熱・解除判定と `Root` / `OverheatWarning` の有効判定 | `LMU_WINDOWS_TYRE_TEMPERATURE_OVERHEAT_READOUT_TEXT_DEFAULT`（「タイヤ過熱 {wheel} {celsius}℃」） | `{wheel}` は判定時に最も高温の輪名（フロントレフト等）、`{celsius}` はその輪のカーカス温度を四捨五入した整数 |
| タイヤ低温 | `TyreTemperature.Root` | `TyreTemperature.LowWarning` | 低温判定と `Root` / `LowWarning` の有効判定 | `LMU_WINDOWS_TYRE_TEMPERATURE_LOW_READOUT_TEXT_DEFAULT`（「タイヤ低温 {wheel} {celsius}℃」） | `{wheel}` は判定時に最も低温の輪名（フロントレフト等）、`{celsius}` はその輪のカーカス温度を四捨五入した整数。低温判定（60℃以下の輪がある）は従来どおり。保存済みの文言は変更しない |
| 車両故障（オーバーヒート） | `VehicleDamage.Root` | `VehicleDamage.Overheat` | `Root` と `Overheat` の有効判定 | `LMU_WINDOWS_VEHICLE_DAMAGE_OVERHEAT_READOUT_TEXT_DEFAULT`（「オーバーヒート」） | 固定文言。開始音・優先度・キュー・試聴は `Root` |
| 車両故障（部品脱落） | `VehicleDamage.Root` | `VehicleDamage.PartDetached` | `Root` と `PartDetached` の有効判定 | `LMU_WINDOWS_VEHICLE_DAMAGE_PART_DETACHED_READOUT_TEXT_DEFAULT`（「部品脱落」） | 固定文言。開始音・優先度・キュー・試聴は `Root` |
| 車両故障（タイヤ脱落） | `VehicleDamage.Root` | `VehicleDamage.TyreDetached` | `Root` と `TyreDetached` の有効判定 | `LMU_WINDOWS_VEHICLE_DAMAGE_TYRE_DETACHED_READOUT_TEXT_DEFAULT`（「タイヤ脱落」） | 固定文言。開始音・優先度・キュー・試聴は `Root` |
| ピットタイミング（バーチャルエネルギー） | `PitTiming.Root` | `PitTiming.VirtualEnergy` | `Root` と `VirtualEnergy` の有効判定（VEクラスのみ発火） | `LMU_WINDOWS_PIT_TIMING_VIRTUAL_ENERGY_READOUT_TEXT_DEFAULT`（「バーチャルエネルギー切れのため{laps}周以内にピットイン」）。切迫時は `LMU_WINDOWS_PIT_TIMING_VIRTUAL_ENERGY_IMMINENT_READOUT_TEXT_DEFAULT`（「バーチャルエネルギー切れのため必ずピットイン」） | 閾値は `LMU_WINDOWS_PIT_TIMING_VIRTUAL_ENERGY_LAPS_DEFAULT`（3） |
| ピットタイミング（タイヤ摩耗） | `PitTiming.Root` | `PitTiming.TyreWear` | `Root` と `TyreWear` の有効判定 | `LMU_WINDOWS_PIT_TIMING_TYRE_WEAR_READOUT_TEXT_DEFAULT`（「タイヤ摩耗のため{laps}周以内にピットイン」）。切迫時は `LMU_WINDOWS_PIT_TIMING_TYRE_WEAR_IMMINENT_READOUT_TEXT_DEFAULT`（「タイヤ摩耗のため必ずピットイン」） | 閾値は `LMU_WINDOWS_PIT_TIMING_TYRE_WEAR_LAPS_DEFAULT`（3） |
| ピットタイミング（燃料） | `PitTiming.Root` | `PitTiming.Fuel` | `Root` と `Fuel` の有効判定（燃料クラスのみ発火） | `LMU_WINDOWS_PIT_TIMING_FUEL_READOUT_TEXT_DEFAULT`（「燃料は残り約{laps}周」）。切迫時は `LMU_WINDOWS_PIT_TIMING_FUEL_IMMINENT_READOUT_TEXT_DEFAULT`（「燃料は残り1周未満」） | 閾値は `LMU_WINDOWS_PIT_TIMING_FUEL_LAPS_DEFAULT`（3）。`ObserveLmuWindowsPitTimingEnabledStatesUseCase` の既定は有効 |
| 自己ベストラップ | `MyBestLap.Root` | `MyBestLap.DetailEnabled` | 更新判定と `Root` / `DetailEnabled` の有効判定 | `LMU_WINDOWS_MY_BEST_LAP_READOUT_TEXT_DEFAULT`（「自己ベストラップ更新 {laptime}」） | `{laptime}` は「1分23秒456」形式 |
| FFBクリッピング | `FfbClipping.Root` | `FfbClipping.DetailEnabled`（`:feature:lmu-windows-auto-readout-ffb-clipping-detail` のカード右上スイッチ。既定ON。説明文と読み上げ文言の編集欄も同画面） | `DetermineLmuWindowsFfbClippingReadoutUseCase.determineFfbClipping`（`LmuWindowsNarratorViewModel` の `ffbClippingJob`）。非クリッピング→クリッピングへの変化時に `Root` と `DetailEnabled` の両方が有効なら保存文言（既定「FFBクリッピング」）を1回読み上げる。空欄なら読み上げない。Android はデスクトップの `/ws/lmu_windows/ffb_clipping` を購読 | `LMU_WINDOWS_FFB_CLIPPING_READOUT_TEXT_DEFAULT`（「FFBクリッピング」）。プレースホルダーなし | `Root` の項目ON/OFF・キューON/OFF・開始音ON/OFF（既定はいずれもOFF）と `DetailEnabled` は共通のキー空間、読み上げ文言は `LmuWindowsFfbClippingPreferencesRepository`（`lmu_windows_auto_ffb_clipping_preferences.pb`）に永続化済み。検出は `ObserveLmuWindowsFfbClippingUseCase`（`|FFBTorque| >= 1.0`） |
| フラッグ（5種） | `Flag.Root` | `Flag.BlueFlag` / `Flag.SectorYellowFlag` / `Flag.FullCourseYellowFlag` / `Flag.RedFlag` / `Flag.CheckeredFlag` | 種別キーと `Flag.Root` の有効状態 | `LMU_WINDOWS_BLUE_FLAG_READOUT_TEXT_DEFAULT`（「ブルーフラッグ」）・`LMU_WINDOWS_SECTOR_YELLOW_FLAG_READOUT_TEXT_DEFAULT`（「イエローフラッグ」）・`LMU_WINDOWS_FULL_COURSE_YELLOW_FLAG_READOUT_TEXT_DEFAULT`（「フルコースイエロー」）・`LMU_WINDOWS_RED_FLAG_READOUT_TEXT_DEFAULT`（「レッドフラッグ」）・`LMU_WINDOWS_CHECKERED_FLAG_READOUT_TEXT_DEFAULT`（「チェッカーフラッグ」） | 自由文言TTSのみ。WAVは使わない。チェッカーは自車の `mFinishStatus` が完走（1）に変わったときに読み上げる |

LMU の補足（各項目の動作詳細は下の段落を参照）:

- 車両故障の文言は1つずつのグローバル文言で、保存先は `LmuWindowsVehicleDamagePreferences`。保存時は `trim().take(READOUT_CUSTOM_TEXT_MAX_LENGTH)`（40文字）で正規化する。
- 車両クラス別の閾値（ブレーキ・ピットタイミング等）と `{percent}` / `{celsius}` の置換値の扱いは表の補足と下の段落を参照する。
- 空白文言・TTS利用不可では本文と開始音を要求せず、ログに空文字と `SKIPPED` を記録する。収録WAVへのフォールバックは行わない。


LMU車両接近では、詳細ペインの `StartReadout` / `Sustained` と一覧の `Root` の有効状態を既存どおり判定する。開始時・継続時の自由文言TTSはともに `VehicleApproach.Root` をイベントキーに持つため、開始音・優先度・キュー設定も `Root` を参照する。開始時・継続時の文言が空白またはTTS利用不可の場合は本文と開始音を要求せず、ログに空文字と `SKIPPED` を記録する。

LMUバーチャルエネルギー残量警告では、一覧の `RemainingVirtualEnergy.Root` と詳細の `WarningReadout` の有効状態を判定する。警告イベントは設定した残量閾値を持ち、自由文言の `{percent}` をその閾値（%）に置換する。実際の残量は置換値に使用しない。文言が空白またはTTS利用不可の場合は本文と開始音を要求せず、ログに空文字と `SKIPPED` を記録する。開始音・優先度・キュー設定は `RemainingVirtualEnergy.Root` を参照する。詳細画面の試聴も現在の閾値に置換し、同じキーの開始音とOS標準TTSを使用する。残量警告の収録WAVは使用せず、WAVへはフォールバックしない。

LMU燃料残量警告は、一覧の `RemainingFuel.Root` と詳細の `WarningReadout` がともに有効な燃料クラスでのみ判定する。燃料クラスでは `{percent}` を閾値（%）に置換してOS標準TTSで読み上げ、`RemainingFuel.Root` の開始音・優先度・キューを使う。バーチャルエネルギークラスではVE警告のみを判定し、燃料警告は発生しない。逆に燃料クラスではVE警告を判定しない。警告は閾値を下回った瞬間に一度だけ発生し、閾値を上回ると再武装する。

LMUタイヤ摩耗警告では、一覧の `TyreWear.Root` と詳細の `WarningReadout` の有効状態を判定する。警告イベントは最も摩耗した輪とその実測残存率（四捨五入）を持ち、自由文言の `{wheel}` を輪名（フロントレフト・フロントライト・リアレフト・リアライト）に、`{percent}` をその残存率（%）に置換する。手動読み上げは対象外。文言が空白またはTTS利用不可の場合は本文と開始音を要求せず、ログに空文字と `SKIPPED` を記録する。開始音・優先度・キュー設定は `TyreWear.Root` を参照する。詳細画面の試聴も現在の閾値と編集中の文言を解決したイベントを再生し、同じキーの開始音とOS標準TTSを使用する。摩耗警告の収録WAVは使用せず、WAVへはフォールバックしない。

GT7燃料残量警告では、一覧の `RemainingFuel.Root` と詳細の `DetailEnabled` の有効状態を既存どおり判定する。
自由文言の `{percent}` は `gasLevel / gasCapacity * 100` を `roundToInt()` で四捨五入し、0..100 に収めた実際の残量（整数%）に置換する。
LMUバーチャルエネルギー残量の閾値置換とは異なり、GT7では設定閾値を置換値に使用しない。
文言が空白またはTTS利用不可の場合は本文と開始音を要求せず、ログに空文字と `SKIPPED` を記録する。
開始音・優先度・キュー設定は `RemainingFuel.Root` を参照し、OS標準TTSのみを使用してWAVへフォールバックしない。
判定時に解決した文言をイベントに保持し、キュー待機中の設定変更によってログと発話がずれないようにする。
詳細画面で自由文言を設定でき、試聴では現在の閾値をサンプル残量として `{percent}` に置換する。`RemainingFuel.Root` キーの開始音とOS標準TTSを使用し、空白文言・TTS利用不可・音量0以下では本文も開始音も再生しない。

ピットタイミング（バーチャルエネルギー）の自動警告は `energySource == LmuWindowsEnergySource.VirtualEnergy` の場合のみ発火する。燃料クラスでも消費量の追跡・状態更新・評価周の更新は継続する。

LMUピットタイミングでは、一覧の `Root` と詳細の `VirtualEnergy` / `TyreWear` / `Fuel` の有効状態を既存どおり判定する。3ソースの警告は自由文言TTSで読み上げ、残り1周以上は通常文言の `{laps}` を予想残り周回数で置換し、0周以下は専用の切迫時文言を使用する。文言が空白またはTTS利用不可の場合は本文と開始音を要求せず、ログに空文字と `SKIPPED` を記録する。開始音・優先度・キュー設定は `PitTiming.Root` を参照する。詳細画面で通常・切迫時文言を設定でき、試聴も `PitTiming.Root` キーの開始音と自由文言TTSを使用する（通常文言は `{laps}` を各スライダーに表示中の周回数に置換、切迫時は置換なし）。3ソースとも自由文言TTSを使用し、ピットタイミング用の収録WAVは使用しない。

GT7タイヤ過熱警告は自由文言のOS標準TTSのみを使用する。既定文言は「タイヤ過熱 {wheel} {celsius}度」（保存済みの文言は変更しない）。
`{wheel}` は判定時に最も高温のタイヤの輪名（フロントレフト・フロントライト・リアレフト・リアライト）、`{celsius}` はそのタイヤの温度を整数に丸めた摂氏に置換し、解決文言をイベントの
`resolvedText` に保持するためキュー待機中も発話とログが一致する。判定条件・閾値・ヒステリシスは従来どおり。
空白文言・TTS利用不可では開始音も本文も要求せず、空文字と `SKIPPED` を記録する。
WAVへのフォールバックは行わない。開始音・優先度・キュー設定は
`TyreTemperature.Root` を参照する。詳細画面の試聴は現在の高温閾値をサンプル温度として同じキーの開始音とTTSで再生する。

LMUのタイヤ過熱・低温警告、車両故障、自己ベストラップ、自由文字列イベントの共通処理は [`feature/lmu-windows-narrator/README.md`](../../feature/lmu-windows-narrator/README.md) を参照。

LMUブレーキ過熱警告では一覧の `BrakeTemperature.Root` と詳細の `WarningReadout` の有効状態を判定する。イベントは判定時の全輪最高ブレーキ温度（四捨五入の整数℃）とその輪（`WheelIndex`）を持ち、全クラス共通文言の `{celsius}` をその温度に、`{wheel}` をその輪名（フロントレフト等）に置換する（既定文言「ブレーキ過熱 {wheel} {celsius}度」。保存済みの文言は変更しない）。既存の `LmuWindowsVehicleClassBrakeTemperaturePreferences` に文言を保存する。判定時に `resolvedText` を確定してログと発話を一致させる。空白・TTS利用不可では本文と開始音を要求せず空文字と `SKIPPED` を記録する。開始音・優先度・キューと試聴は `BrakeTemperature.Root` を参照する。詳細ペインの試聴は選択中クラスのスライダー閾値を使う。WAVへはフォールバックしない。

GT7の自己ベストラップ更新は保存した自由文言をOS標準TTSで読み上げる。既定文言は「自己ベストラップ更新 {laptime}」。
`{laptime}` は判定時の更新後の `bestLapTimeMs` を「1分23秒456」の形式に置換する。1分未満では分を省略し、
ミリ秒は3桁固定、60分以上も時間にせず分で表す。解決した文言は `resolvedText` に保持し、キュー待機中も発話とログを一致させる。
判定条件と `MyBestLap.Root` / `DetailEnabled` の有効状態は従来どおり。開始音・優先度・キューは `MyBestLap.Root` を参照する。
空白文言・TTS利用不可では開始音も本文も要求せず、空文字と `SKIPPED` を記録する。
WAVへフォールバックしない。共有protoの `voiceType` は旧データの互換性のため残し、GT7は `readoutText`、LMUは `lmuWindowsReadoutText`、ACEは `aceWindowsReadoutText` を使用する。

LMUブレーキ摩耗警告では一覧の `BrakeWear.Root` と詳細の `WarningReadout` の有効状態を判定する。`LmuWindowsNarratorViewModel` は `ObserveLmuWindowsBrakeWearRemainingUseCase`（REST APIの `wearables.brakes` と車両クラスから、観測した最大の厚さを新品時とみなして残量%を計算）の値を `determineBrakeWearLow` で判定し、いずれかの輪が車両クラス別の残量閾値以下になった時点で1回だけ読み上げる（全輪が閾値を超えるまで再読み上げしない）。イベントは最も摩耗した輪とその実測残量（四捨五入）を持ち、全クラス共通文言の `{wheel}` を輪名（フロントレフト・フロントライト・リアレフト・リアライト）に、`{percent}` をその残量（%）に置換する。手動読み上げは対象外。文言と閾値は `LmuWindowsVehicleClassBrakeWearPreferences` に保存する。判定時に `resolvedText` を確定してログと発話を一致させる。空白・TTS利用不可では本文と開始音を要求せず空文字と `SKIPPED` を記録する。開始音・優先度・キューと試聴は `BrakeWear.Root` を参照する。詳細ペインの試聴は選択中クラスのスライダー閾値と代表の輪名（フロントレフト）を使う。WAVへはフォールバックしない。デスクトップ版はLMU REST APIから取得し、Android版はKoDriverサーバーの `/ws/lmu_windows/brake_wear` から受信して同じ残量判定・読み上げを行う。取得失敗時はJSON `null` が配信される。

自由文言TTSの本文と詳細画面の試聴は`SpeakTextUseCase`を通し、呼び出し時点の保存済み音声ID・読み上げ速度・声の高さを使う。音声IDを明示した試聴でも速度と声の高さは保存値を使用する。`TextToSpeechRepository.speak(text, queue, options)`の`SpeechOptions.speed`・`SpeechOptions.pitch`はともに既定1.0、範囲0.5〜2.0で、Android・Windows実装で範囲外を制限する。開始音のWAVには速度・声の高さを適用しない。
