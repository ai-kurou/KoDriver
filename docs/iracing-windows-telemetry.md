# iRacing 共有メモリ（iRacing SDK / irsdk）フィールドリファレンス

iRacing は公式の **iRacing SDK（irsdk）** として、Windows の名前付き共有メモリ **`Local\IRSDKMemMapFileName`** でテレメトリを公開している。LMU の `LMU_Data`（→ [`docs/lmu-windows-telemetry.md`](lmu-windows-telemetry.md)）や ACE の共有メモリ（→ [`docs/ace-windows-telemetry.md`](ace-windows-telemetry.md)）と違い、**変数の並びとオフセットは固定ではない**。共有メモリ内の「変数ヘッダ表」が変数名・型・オフセットを毎回宣言する自己記述型の形式で、読み手は名前で変数を引いてからオフセットを使う。

構造体定義の正典は iRacing が配布する SDK 同梱の C++ ヘッダ `irsdk_defines.h` である。配布元（iRacing のフォーラム）はログインが必要なため、SDK 1.20 のヘッダは有志リポジトリに同梱された写しで確認した。本ドキュメントは、その写しと次の移植・ダンプを照合して書いた。

- [Friss/iracing-sdk-js `irsdk_defines.h`](https://github.com/Friss/iracing-sdk-js/blob/main/src/cpp/irsdk/irsdk_defines.h)（SDK 1.20 のヘッダの写し）: 構造体・定数・enum とそのコメント。
- [kutu/pyirsdk `irsdk.py`](https://github.com/kutu/pyirsdk/blob/master/irsdk.py)（Python 移植、VERSION 1.3.8）: 定数・ヘッダのオフセット・全 enum。
- [mpapenbr/goirsdk `irsdk/types.go`](https://github.com/mpapenbr/goirsdk/blob/main/irsdk/types.go)（Go 移植）: 構造体のパディング。
- [goirsdk `variables.md`](https://github.com/mpapenbr/goirsdk/blob/main/variables.md) と [pyirsdk `vars.txt`](https://github.com/kutu/pyirsdk/blob/master/vars.txt): 実機の変数ヘッダのダンプ。
- [sajax/irsdkdocs](https://sajax.github.io/irsdkdocs/): 有志によるセッション情報 YAML のキー一覧。

> **確認済みの対象バージョン**: iRacing 2027 Season 1 Patch 1（2026.12.16.02、2027-01-01 時点で確認できた最新ビルド）。共有メモリのヘッダ（`irsdk_header` / `irsdk_varHeader` / `irsdk_varBuf`）のサイズと既存フィールドの位置は変わっていない。ただし SDK 1.20 で、パディングだった領域に最新バッファの番号と書き込み開始時の tick が割り当てられた（`IRSDK_VER` は 2 のまま）。
>
> **2027 Season 1（2026.12.08.01）は、既存の読み取りツールに影響しうる変更を含む**（[公式リリースノート](https://support.iracing.com/support/solutions/articles/31000180089-2027-season-1-initial-release-notes-2026-12-08-01-)）。
>
> - **`CarIdx*` 配列が既定で全車を含むようになった**（従来は 64 台）。従来の動作に戻す app.ini の設定は、リリースノートでは `[Misc] irsdkLogAllCar=0` と書かれている。
> - **セッション情報が既定で UTF-8 になり、YAML の文字列が正しくクォートされるようになった**。従来の形式に戻すには app.ini で `[Misc] irsdkUTF8SessionString=0` とする。
> - セッション情報に、選択中のロケールが追加された（`WeekendInfo:Locale`。例: `en-US`）。
>
> それ以前のリリースノートでテレメトリ・SDK に触れた主な項目は次のとおり。いずれも変数やセッション情報の追加・修正である。
>
> - 2025 Season 4（2025-09）: 変数 `PitRepairNeeded` / `PitOptRepairNeeded`（bool）が追加された。
> - 2026 Season 1 Patch 2（2026-01）: セッション情報に `IncidentWarningInitialLimit` / `IncidentWarningSubsequentLimit` が追加された。
> - 2026 Season 3 Patch 1（2026.06.12.02）: app.ini に `[Misc] irsdkLogAllCars=0` が追加された。1 にすると `CarIdx*` 配列がエントリ表の実サイズまで伸びる（当時の既定は 64 台。2027 Season 1 で既定が全車に変わった）。
> - 2026 Season 3 Patch 2（2026.06.24.02）: ペースカーのテレメトリ収集の不具合を修正した。
> - 2026 Season 3 Patch 3（2026.07.10.04）: ペースカー観戦中に `CamCarIdx` が誤る不具合を修正した。GT3 クラスでは、SDK が報告する TC 値が車載表示と食い違う不具合を修正した。
> - 2026 Season 4（2026.09.09.01）: セッション情報に `WeekendInfo:AltAssetTag:` が追加された（空、`IMSA`, `NEC`, `NOTC`, `PMNA`, `INDY`, `NOABSTC`, `NOABS`, `ROOKIE`, `WSC2017`, `DTM` のいずれか）。
> - 2026 Season 4 Patch 1（2026.10.01.01）: セッション情報の `TrackPaceSpeed` を kph 単位に修正した。
> - 2027 Season 1 Patch 1（2026.12.16.02）: テレメトリの項目はゲーム内グラフのクラッシュ修正のみで、共有メモリの変更はない。コース外（オフトラック）の判定は、4 輪すべてが完全に外へ出たときに変わった（インシデント数の増え方に影響する）。
>
> アップデート後は、iRacing のリリースノート（[サポートサイト](https://support.iracing.com/) / [Steam のお知らせ](https://steamcommunity.com/app/266410/announcements/)）の「Telemetry」節を確認すること。

KoDriver は iRacing の状態とテレメトリの一部（最小限の変数）を読み取り、KoDriver サーバーから配信している（→ 末尾の「KoDriver が配信する値」）。ほかの変数は、対応を検討するための事前調査資料である。

---

## LMU / ACE の共有メモリとの違い

| 観点 | iRacing（irsdk） | LMU（`LMU_Data`） / ACE |
|---|---|---|
| 共有メモリ名 | `Local\IRSDKMemMapFileName`（1 セグメント） | `LMU_Data`（1 セグメント） / ACE は複数セグメント |
| レイアウト | **自己記述型**。変数ヘッダ表に名前・型・オフセットが載る | 固定の C 構造体。オフセットはドキュメントの値で決まる |
| 変数の有無 | 車種・セッションで増減する（例: ハイブリッド車のみの変数、`dc*` の車載調整） | 構造体は常に同じ。非対応の値は 0 などになる |
| 書き込みの整合性 | **3 面のリングバッファ**（上限 4）。最新のバッファを読む | 単一領域（LMU はイベントカウンタ、ACE は `packetId`） |
| 更新通知 | 名前付きイベント `Local\IRSDKDataValidEvent` | なし（ポーリング） |
| 更新レート | 60 Hz（`tickRate`）。一部の変数は 360 Hz のサブサンプル配列 `_ST` を持つ | 構造体ごとにゲーム側の更新周期で書き換わる |
| 他車の情報 | `CarIdx*` 配列（2027 Season 1 以降は既定で全車。長さは変数ヘッダの `count`）。車両の固定情報はセッション情報 YAML の `DriverInfo.Drivers[]` | 車両配列（LMU は最大 104 台） |
| 準静的な情報 | **セッション情報 YAML 文字列**（トラック・天候設定・ドライバー一覧・リザルトなど） | 構造体のフィールド |
| ゲームへのコマンド | `IRSDK_BROADCASTMSG` ウィンドウメッセージでカメラ・リプレイ・ピット指示を送れる | なし（LMU は REST API で一部可能） |

---

## 共有メモリの全体像

| 項目 | 値 |
|---|---|
| 共有メモリ名 | `Local\IRSDKMemMapFileName` |
| マッピングサイズ | `1164 * 1024` = **1,191,936 bytes**（pyirsdk・goirsdk の `MEMMAPFILESIZE`） |
| データ更新イベント | `Local\IRSDKDataValidEvent`（`OpenEventW` を `SYNCHRONIZE`=0x00100000 で開き、`WaitForSingleObject` で待つ。pyirsdk はタイムアウト 32 ms） |
| ブロードキャストメッセージ名 | `IRSDK_BROADCASTMSG`（`RegisterWindowMessage` で ID を得る） |
| 最大バッファ数 `IRSDK_MAX_BUFS` | 4（実際に使うのは `numBuf` 個で、ヘッダのコメントでは現状 3） |
| 変数名の最大長 `IRSDK_MAX_STRING` | 32 |
| 説明文の最大長 `IRSDK_MAX_DESC` | 64 |
| 接続状態の確認（HTTP） | `http://127.0.0.1:32034/get_sim_status?object=simStatus`（pyirsdk が iRacing の起動確認に使う） |

すべてリトルエンディアン。ヘッダ部は `curBuf`（1 byte）を除いて int32 で構成され、各構造体は 16 bytes 境界にそろえられている。

メモリ内の配置は次のとおり。オフセットはすべてマッピング先頭からの値で、ヘッダが宣言する。

```
0                     irsdk_header（112 bytes）
varHeaderOffset       irsdk_varHeader × numVars（各 144 bytes）
sessionInfoOffset     セッション情報 YAML（sessionInfoLen bytes、NUL 終端）
varBuf[0].bufOffset   変数データ行（bufLen bytes）
varBuf[1].bufOffset   変数データ行（bufLen bytes）
varBuf[2].bufOffset   変数データ行（bufLen bytes）
```

---

## irsdk_header（オフセット 0、112 bytes）

| フィールド | 型 | オフセット | 説明 |
|---|---|---|---|
| `ver` | int32 | 0 | API バージョン（`IRSDK_VER`、現在 2。SDK 1.20 でも変わっていない）。pyirsdk は `ver >= 1` かつバッファ 1 面以上で初期化済みとみなす |
| `status` | int32 | 4 | 状態ビットフィールド（`irsdk_StatusField`。bit0 `irsdk_stConnected`=1 のとき iRacing が接続中） |
| `tickRate` | int32 | 8 | 更新レート（ticks/s、通常 60。ヘッダのコメントは「60 or 360 etc」） |
| `sessionInfoUpdate` | int32 | 12 | セッション情報 YAML の更新カウンタ。値が変わったら YAML を読み直す |
| `sessionInfoLen` | int32 | 16 | セッション情報 YAML の長さ（bytes） |
| `sessionInfoOffset` | int32 | 20 | セッション情報 YAML の先頭オフセット |
| `numVars` | int32 | 24 | 変数ヘッダの個数 |
| `varHeaderOffset` | int32 | 28 | 変数ヘッダ表の先頭オフセット |
| `numBuf` | int32 | 32 | 有効なバッファ数（`IRSDK_MAX_BUFS` 以下、現状 3） |
| `bufLen` | int32 | 36 | 1 バッファ（データ行）の長さ（bytes） |
| `curBufTickCount` | int32 | 40 | 最後に書き込んだバッファの tick 番号。古い SDK の形式では未使用で 0（goirsdk は `Pad` として定義） |
| `curBuf` | uint8 | 44 | 最後に書き込んだバッファの番号（`varBuf` の添字）。古い形式では 0 |
| `pad1[3]` | char[3] | 45 | パディング |
| `varBuf[4]` | irsdk_varBuf×4 | 48 | バッファ記述子（下表、stride 16 bytes。使うのは先頭 `numBuf` 個） |

### irsdk_varBuf（16 bytes）

`varBuf[i]` の絶対オフセット = `48 + i × 16`。

| フィールド | 型 | オフセット（相対） | 説明 |
|---|---|---|---|
| `tickCount` | int32 | +0 | このバッファに書かれたデータの tick 番号（書き込み完了後に更新） |
| `bufOffset` | int32 | +4 | データ行の先頭オフセット（マッピング先頭から） |
| `tickCountBegin` | int32 | +8 | このバッファへの**書き込み開始前**に更新される tick 番号。`tickCount` と食い違えば書き込み中。古い形式では 0 |
| `pad[1]` | int32 | +12 | パディング |

### irsdk_varHeader（変数ヘッダ、144 bytes）

`n` 番目の変数ヘッダの絶対オフセット = `varHeaderOffset + n × 144`。

| フィールド | 型 | オフセット（相対） | 説明 |
|---|---|---|---|
| `type` | int32 | +0 | 変数の型（`irsdk_VarType`、下表） |
| `offset` | int32 | +4 | データ行の先頭からのオフセット |
| `count` | int32 | +8 | 要素数（スカラーは 1、`_ST` は 6、`CarIdx*` は可変。2027 Season 1 のダンプでは 72） |
| `countAsTime` | bool | +12 | ディスク記録用。`count` 個を時系列サンプルとして扱うか |
| `pad[3]` | char[3] | +13 | パディング |
| `name[32]` | char[32] | +16 | 変数名（NUL 終端） |
| `desc[64]` | char[64] | +48 | 説明文 |
| `unit[32]` | char[32] | +112 | 単位文字列（例: `m/s`, `kPa`, `C`, `irsdk_Flags`） |

値の絶対オフセット = `varBuf[最新].bufOffset + varHeader.offset + 要素番号 × 型のサイズ`。

### irsdk_VarType

| 値 | 名前 | サイズ | 備考 |
|---|---|---|---|
| 0 | `irsdk_char` | 1 | |
| 1 | `irsdk_bool` | 1 | |
| 2 | `irsdk_int` | 4 | int32 |
| 3 | `irsdk_bitField` | 4 | uint32 として扱う |
| 4 | `irsdk_float` | 4 | |
| 5 | `irsdk_double` | 8 | |
| 6 | `irsdk_ETCount` | — | 列挙の個数（型ではない） |

### irsdk_diskSubHeader（.ibt ファイルのみ、ファイルオフセット 112）

ライブの共有メモリには存在しない。`.ibt` テレメトリファイルでは `irsdk_header` の直後に置かれる。

| フィールド | 型 | オフセット（絶対） | 説明 |
|---|---|---|---|
| `sessionStartDate` | time_t（int64） | 112 | 記録開始日時 |
| `sessionStartTime` | double | 120 | 記録開始時のセッション時刻（s） |
| `sessionEndTime` | double | 128 | 記録終了時のセッション時刻（s） |
| `sessionLapCount` | int32 | 136 | 記録したラップ数 |
| `sessionRecordCount` | int32 | 140 | 記録した行（tick）数 |

---

## 読み取り手順

1. `OpenFileMappingW(FILE_MAP_READ, FALSE, "Local\\IRSDKMemMapFileName")` と `MapViewOfFile` でマッピングする。iRacing が起動していなければ開けない。
2. `OpenEventW(SYNCHRONIZE, FALSE, "Local\\IRSDKDataValidEvent")` でイベントを開き、`WaitForSingleObject` で更新を待つ（ポーリングでも読める）。
3. `status & irsdk_stConnected` が 0 なら未接続（メニュー画面など）として扱う。iRacing の終了後もマッピングが残る場合があるため、`status` で判定する。
4. 変数ヘッダ表を読み、変数名 → (`type`, `offset`, `count`) の表を作る。**`numVars` と変数の顔ぶれは車種・セッションで変わる**ため、`sessionInfoUpdate` の変化時や再接続時に作り直す。
5. 最新バッファを選ぶ。どの版でも使えるのは、`varBuf[0..numBuf-1]` のうち `tickCount` が最大のものを選ぶ方法である。SDK 1.20 以降の形式では `curBuf` が最新バッファの番号を直接示す。
6. 最新バッファの `bufLen` bytes をローカルにコピーし、書き込みと重なっていないことを確かめる。重なっていれば読み直す。iRacing は 16 ms ごとに 1 行を書き、3 面のバッファで読み手に最低 16 ms の猶予を与える設計のため、ヘッダのコメントも先にコピーしてから処理することを勧めている。
   - **SDK 1.20 以降の形式**: コピー前に `tickCountBegin == tickCount` を確かめ、コピー後に両方の値が変わっていないことを確かめる。`tickCountBegin` は書き込みの最初の 1 byte より前に更新されるため、コピー中に始まった書き込みも検出できる（iracing-sdk-js の実装）。
   - **古い形式**（`curBufTickCount`・`curBuf` と全バッファの `tickCountBegin` が 0）: コピー後に `tickCount` が変わっていないことだけを確かめる。`tickCount` は書き込み完了後に更新されるため、コピーの途中で同じスロットへの次の書き込みが始まり、コピーの終了時点で終わっていない場合は検出できない。ただし同じスロットが再利用されるのは 3 tick（60 Hz で約 50 ms）ごとで、1 行（数 KB）のコピーはそれより桁違いに短いため、実用上はまれである。
   - `IRSDK_VER` は変わっていないので、形式の違いはバージョンではなく、これらの値が 0 かどうかで見分ける。
   - pyirsdk はコピーを取らず、フリーズしていない場合は 2 番目に新しいバッファを読んで書きかけを避ける。
   - KoDriver は共有メモリ全体をヒープへコピーし、コピーの前後で `tickCount` が最大のバッファの `tickCount` と `tickCountBegin` を比べる（`IracingWindowsHeaderReader.isLatestBufferComplete`）。重なったコピーは捨てて、次のポーリングで読み直す。`curBuf` は使わない。実機では未確認。
7. 必要な変数を名前で引き、**ローカルコピーの先頭からの `offset`**（配列なら `offset + 要素番号 × 型のサイズ`）で値を取り出す。共有メモリの `bufOffset + offset` を直接読むとコピーした意味がなくなり、書き込みと重なった値を読みうる。
8. `sessionInfoUpdate` が前回から変わっていれば、セッション情報 YAML を読み直す。YAML もコピーの前後で `sessionInfoUpdate` を比べ、変わっていたら書き換えと重なったものとしてコピーし直す。

---

## セッション情報 YAML（セッション文字列）

`sessionInfoOffset` から `sessionInfoLen` bytes の NUL 終端文字列。60 Hz で更新する必要のない準静的な情報が YAML で入る。iRacing の内部では 60 Hz より遥かに低い頻度で更新され、更新ごとに `sessionInfoUpdate` が増える。

### 文字コードと解析上の注意

- **2027 Season 1 以降は既定で UTF-8** になり、文字列の値もクォートされる。app.ini で `[Misc] irsdkUTF8SessionString=0` を設定している環境では従来の形式のままなので、両方に備える。
- 従来の形式は **cp1252** で、先頭が `---\nWeekendInfo:\n Encoding: UTF8` で始まる場合だけ UTF-8 とされてきた。cp1252 には未定義のバイト（0x81, 0x8D, 0x8F, 0x90, 0x9D）がある。実装ごとの対応は分かれている: pyirsdk は 1.3.8 で復号できないバイトを置換文字にするようになり、goirsdk は cp1252 の処理をやめて UTF-8 前提になった。iracing-sdk-js は UTF-8 で読めなければ Latin-1 として読む。
- 従来の形式は**厳密な YAML ではない**。ドライバー名・チーム名・セットアップ名（`UserName`, `TeamName`, `AbbrevName`, `Initials`, `DriverSetupName`）に `:` や `"` などの記号がエスケープなしで入るため、汎用パーサーではエラーになる。pyirsdk は値をクォートし直してから解析している。新しい形式で自前のクォートを重ねると二重になりうる点に注意する。
- 日付らしき値（`WeekendOptions.Date` など）は YAML パーサーの timestamp 解釈で型が変わるため、文字列のまま扱う（pyirsdk は timestamp の暗黙解決を外している）。
- 末尾には `CarSetup` セクション（セットアップ値）も付く。セクションの区切りは空行（`\n\n`）。

### トップレベルセクション

| セクション | 内容 |
|---|---|
| `WeekendInfo` | トラック・イベント・天候設定・ビルド情報 |
| `SessionInfo` | セッション一覧（練習・予選・決勝）と各セッションのリザルト |
| `QualifyResultsInfo` | 予選結果 |
| `CameraInfo` | カメラグループとカメラ |
| `RadioInfo` | ゲーム内無線（ボイスチャット）の周波数 |
| `DriverInfo` | 自車の諸元と、全エントリー（`Drivers[]`） |
| `SplitTimeInfo` | セクター区切り |
| `CarSetup` | 自車のセットアップ値（車種依存） |

### WeekendInfo の主なキー

| キー | 説明 |
|---|---|
| `TrackName` / `TrackDisplayName` / `TrackDisplayShortName` / `TrackConfigName` | トラック名・表示名・レイアウト名 |
| `TrackID` | トラック ID |
| `TrackLength` | トラック長（文字列。例: `5.79 km`） |
| `TrackCity` / `TrackCountry` / `TrackLatitude` / `TrackLongitude` / `TrackAltitude` / `TrackNorthOffset` | 所在地・座標 |
| `TrackNumTurns` / `TrackType` / `TrackDirection` | コーナー数・種別・周回方向 |
| `TrackPitSpeedLimit` | ピットレーン制限速度（文字列。例: `60.00 kph`） |
| `TrackPaceSpeed` | ペースカー速度（2026 Season 4 Patch 1 で kph に修正） |
| `TrackWeatherType` | 天候モデル（`Realistic`, `Static`, `Timeline`, `Classic Specified / Dynamic Sky` など） |
| `TrackSkies` / `TrackSurfaceTemp` / `TrackAirTemp` / `TrackAirPressure` / `TrackRelativeHumidity` / `TrackFogLevel` / `TrackPrecipitation` / `TrackWindVel` / `TrackWindDir` | セッション開始時の天候 |
| `TrackDynamicTrack` / `TrackCleanup` | ダイナミックトラック（ラバー）の有無・リセット |
| `SeriesID` / `SeasonID` / `SessionID` / `SubSessionID` / `LeagueID` / `LeagueSeasonID` | イベント識別子 |
| `Official` / `RaceWeek` / `EventType` / `Category` / `SimMode` | 公式戦か・週番号・イベント種別（`Race`, `Practice` など）・カテゴリ（`Road` など）・モード |
| `TeamRacing` / `MinDrivers` / `MaxDrivers` / `DCRuleSet` | チーム戦とドライバー交代のルール |
| `QualifierMustStartRace` / `NumCarClasses` / `NumCarTypes` / `HeatRacing` | その他のイベント設定 |
| `AltAssetTag` | 代替アセット（シリーズ別の塗装やロゴ）のタグ（2026 Season 4 で追加） |
| `Locale` | 選択中のロケール（例: `en-US`。2027 Season 1 で追加） |
| `WeekendOptions.*` | `NumStarters`, `StartingGrid`, `QualifyScoring`, `CourseCautions`, `StandingStart`, `Restarts`, `WeatherType`, `Skies`, `WindDirection`, `WindSpeed`, `WeatherTemp`, `RelativeHumidity`, `FogLevel`, `TimeOfDay`, `Date`, `EarthRotationSpeedupFactor`, `Unofficial`, `CommercialMode`, `NightMode`, `IsFixedSetup`, `StrictLapsChecking`, `HasOpenRegistration`, `HardcoreLevel`, `NumJokerLaps`, `IncidentLimit`, `IncidentWarningInitialLimit`, `IncidentWarningSubsequentLimit`（この 2 つは 2026 Season 1 Patch 2 で追加。`unlimited` または数値）, `FastRepairsLimit`, `GreenWhiteCheckeredLimit` |
| `TelemetryOptions.TelemetryDiskFile` | 記録中の .ibt ファイルパス |

### SessionInfo.Sessions[]

| キー | 説明 |
|---|---|
| `SessionNum` | セッション番号（テレメトリ変数 `SessionNum` と対応） |
| `SessionLaps` / `SessionTime` | 周回数・時間（無制限は `unlimited`。時間は `xxx.0000 sec` 形式の文字列） |
| `SessionNumLapsToAvg` | 平均ラップの計算に使う周回数 |
| `SessionType` / `SessionName` / `SessionSubType` | 種別（`Practice`, `Lone Qualify`, `Open Qualify`, `Race` など）・名前 |
| `SessionTrackRubberState` | ラバー状態（`clean`〜`maximum usage` の 9 段階の文字列） |
| `SessionSkipped` / `SessionRunGroupsUsed` | スキップされたか・ランググループ |
| `ResultsPositions[]` | 順位表。`Position`, `ClassPosition`, `CarIdx`, `Lap`, `Time`, `FastestLap`, `FastestTime`, `LastTime`, `LapsLed`, `LapsComplete`, `JokerLapsComplete`, `LapsDriven`, `Incidents`, `ReasonOutId`, `ReasonOutStr` |
| `ResultsFastestLap[]` | 最速ラップ（`CarIdx`, `FastestLap`, `FastestTime`） |
| `ResultsAverageLapTime` / `ResultsNumCautionFlags` / `ResultsNumCautionLaps` / `ResultsNumLeadChanges` / `ResultsLapsComplete` / `ResultsOfficial` | セッション集計（一部はセッション終了まで計算されない） |

### DriverInfo

| キー | 説明 |
|---|---|
| `DriverCarIdx` | 自車の `CarIdx`（テレメトリ変数 `PlayerCarIdx` と同じ） |
| `DriverUserID` | 自分のユーザー ID |
| `PaceCarIdx` | ペースカーの `CarIdx` |
| `DriverHeadPosX` / `Y` / `Z` | ドライバー頭部位置 |
| `DriverCarIdleRPM` / `DriverCarRedLine` | アイドル回転数・レッドライン |
| `DriverCarFuelKgPerLtr` / `DriverCarFuelMaxLtr` / `DriverCarMaxFuelPct` | 燃料比重・タンク容量・最大充填率（`FuelLevel` から残量割合を計算する際に使う）。`DriverCarMaxFuelPct` は名前に Pct とあるが、テレメトリの `%` 単位と同じく 0.0–1.0 の割合で書かれている例が多い。0–100 の値で来る可能性もあるため、実装時は実機の値で形式を確かめる |
| `DriverCarSLFirstRPM` / `DriverCarSLShiftRPM` / `DriverCarSLLastRPM` / `DriverCarSLBlinkRPM` | シフトライト回転数 |
| `DriverPitTrkPct` | ピットストールのラップ位置（0.0–1.0） |
| `DriverCarEstLapTime` | 推定ラップタイム |
| `DriverSetupName` / `DriverSetupIsModified` / `DriverSetupLoadTypeName` / `DriverSetupPassedTech` | セットアップ情報 |
| `DriverIncidentCount` | 自分のインシデント数 |
| `Drivers[]` | 全エントリー（下表） |

#### DriverInfo.Drivers[]

配列の各要素が 1 エントリー（チーム戦では 1 チーム）。要素の `CarIdx` が、テレメトリの `CarIdx*` 配列の添字と対応する。

| キー | 説明 |
|---|---|
| `CarIdx` | 車両インデックス |
| `UserName` / `AbbrevName` / `Initials` / `UserID` | ドライバー名・略称・ID |
| `TeamID` / `TeamName` | チーム |
| `CarNumber` / `CarNumberRaw` | ゼッケン（文字列）。`CarNumberRaw` は先頭ゼロを上位桁にエンコードした整数で、ブロードキャストの `CamSwitchNum` に渡す |
| `CarPath` / `CarID` / `CarScreenName` / `CarScreenNameShort` | 車種 |
| `CarClassID` / `CarClassShortName` / `CarClassRelSpeed` / `CarClassColor` / `CarClassLicenseLevel` / `CarClassMaxFuelPct` / `CarClassWeightPenalty` | 車両クラス（`CarIdxClass` と `CarClassID` が対応） |
| `CarIsPaceCar` / `CarIsAI` | ペースカー・AI か |
| `IRating` / `LicLevel` / `LicSubLevel` / `LicString` / `LicColor` | iRating・ライセンス |
| `IsSpectator` | 観戦者か |
| `ClubName` / `DivisionName` | クラブ・ディビジョン |
| `CurDriverIncidentCount` / `TeamIncidentCount` | インシデント数 |
| `CarDesignStr` / `HelmetDesignStr` / `SuitDesignStr` / `CarNumberDesignStr` / `CarSponsor_1` / `CarSponsor_2` | 外観 |

### SplitTimeInfo / QualifyResultsInfo / CameraInfo / RadioInfo

| セクション | キー |
|---|---|
| `SplitTimeInfo.Sectors[]` | `SectorNum`（セクター番号）、`SectorStartPct`（セクター開始位置。`LapDistPct` と同じ 0.0–1.0） |
| `QualifyResultsInfo.Results[]` | `Position`, `ClassPosition`, `CarIdx`, `FastestLap`, `FastestTime` |
| `CameraInfo.Groups[]` | `GroupNum`, `GroupName`, `Cameras[]`（`CameraNum`, `CameraName`） |
| `RadioInfo` | `SelectedRadioNum`, `Radios[]`（`RadioNum`, `HopCount`, `NumFrequencies`, `TunedToFrequencyNum`, `ScanningIsOn`, `Frequencies[]`） |

セクター区切りは共有メモリのテレメトリ変数にはなく、`SplitTimeInfo` の `SectorStartPct` と `LapDistPct` を比べて現在セクターを求める。

---

## テレメトリ変数（60 Hz）

以下は 2026年12月時点のダンプ（goirsdk `variables.md`、pyirsdk `vars.txt`。いずれも 2027 Season 1 公開後の更新）にある変数の分類別一覧。型の `[n]` は配列長。**変数は車種・セッションによって存在しないことがある**ため、変数ヘッダ表に名前がなければ「非対応」として扱う。単位は変数ヘッダの `unit` 文字列のとおり。

### セッション・時間

| 変数 | 型 | 単位 | 説明 |
|---|---|---|---|
| `SessionTime` | double | s | セッション開始からの経過時間 |
| `SessionTick` | int | — | 更新番号 |
| `SessionNum` | int | — | セッション番号（`SessionInfo.Sessions[].SessionNum` と対応） |
| `SessionState` | int | irsdk_SessionState | セッション状態（下表） |
| `SessionUniqueID` | int | — | セッション ID |
| `SessionFlags` | bitfield | irsdk_Flags | 自車に提示中のフラッグ（下表） |
| `SessionTimeRemain` | double | s | セッション残り時間 |
| `SessionTimeTotal` | double | s | セッションの総時間 |
| `SessionLapsRemain` | int | — | 旧版の残り周回（`SessionLapsRemainEx` を使う） |
| `SessionLapsRemainEx` | int | — | 残り周回（改良版） |
| `SessionLapsTotal` | int | — | セッションの総周回数 |
| `SessionTimeOfDay` | float | s | ゲーム内時刻（0時からの秒） |
| `SessionJokerLapsRemain` | int | — | 残りのジョーカーラップ数 |
| `SessionOnJokerLap` | bool | — | ジョーカーラップを走行中か |
| `RaceLaps` | int | — | レースで完了した周回数 |
| `PaceMode` | int | irsdk_PaceMode | ペーシング状態（下表） |
| `PaceFormUp` | bool | — | ペーシング: 隊列を整える段階（2027 Season 1 のダンプで追加を確認） |
| `PaceMaintainSpeed` | bool | — | ペーシング: 速度を維持する段階（同上） |
| `PaceSpeedSlowDown` | bool | — | ペーシング: 減速の指示（同上） |
| `PaceStartZoneEnabled` | bool | — | ペーシング: スタートゾーンが有効（同上） |
| `DisplayUnits` | int | — | UI の単位設定（0=ヤード・ポンド法, 1=メートル法） |

### 自車の状態・位置

| 変数 | 型 | 単位 | 説明 |
|---|---|---|---|
| `PlayerCarIdx` | int | — | 自車の `CarIdx` |
| `IsOnTrack` | bool | — | 自分が乗った状態で物理演算が走っている |
| `IsOnTrackCar` | bool | — | 車両の物理演算が走っている（自分が乗っていなくても） |
| `IsInGarage` | bool | — | ガレージで物理演算中 |
| `IsGarageVisible` | bool | — | ガレージ画面を表示中 |
| `IsReplayPlaying` | bool | — | リプレイ再生中 |
| `OnPitRoad` | bool | — | ピットロード上（コーン間）にいる |
| `PlayerCarInPitStall` | bool | — | 自分のピットストールに正しく停車している |
| `PlayerTrackSurface` | int | irsdk_TrkLoc | 自車の位置区分（下表） |
| `PlayerTrackSurfaceMaterial` | int | irsdk_TrkSurf | 自車直下の路面材質（下表） |
| `CarLeftRight` | int | irsdk_CarLeftRight | 左右の並走車（スポッター情報、下表） |
| `CarDistAhead` / `CarDistBehind` | float | m | 自車の前・後ろで最も近い車までの距離 |
| `PlayerCarPosition` / `PlayerCarClassPosition` | int | — | 総合順位・クラス順位 |
| `PlayerCarClass` | int | — | 自車のクラス ID |
| `PlayerCarTowTime` | float | s | 牽引中なら 0 より大きい（残り時間） |
| `PlayerCarWeightPenalty` | float | kg | ウェイトペナルティ |
| `PlayerCarPowerAdjust` | float | % | パワー調整（BoP） |
| `EnterExitReset` | int | — | リセットキーの動作（0=乗車, 1=降車, 2=リセット） |
| `DriverMarker` | bool | — | ドライバーマーカーを押した |
| `PushToTalk` / `PushToPass` | bool | — | ボタン状態 |
| `Speed` | float | m/s | GPS 車速 |
| `VelocityX` / `VelocityY` / `VelocityZ` | float | m/s | 車両座標系の速度 |
| `LatAccel` / `LongAccel` / `VertAccel` | float | m/s^2 | 横・前後・上下加速度（重力込み） |
| `Yaw` / `YawNorth` / `Pitch` / `Roll` | float | rad | 姿勢（`YawNorth` は北基準） |
| `YawRate` / `PitchRate` / `RollRate` | float | rad/s | 角速度 |
| `Lat` / `Lon` / `Alt` | double/float | deg / m | 緯度・経度・高度（**.ibt のみ**。irsdkdocs で `Lat` が「Disk Only」と明記） |

`_ST` の付く変数（`VelocityX_ST`, `LatAccel_ST`, `YawRate_ST`, `SteeringWheelTorque_ST`, 各輪の `shockDefl_ST` / `shockVel_ST` など）は、60 Hz の 1 tick 内の **360 Hz サンプル 6 個**を持つ float[6] 配列である。

### ラップ・タイム

| 変数 | 型 | 単位 | 説明 |
|---|---|---|---|
| `Lap` | int | — | 開始したラップ数 |
| `LapCompleted` | int | — | 完了したラップ数 |
| `LapDist` | float | m | 今周の S/F からの走行距離 |
| `LapDistPct` | float | % | 周回位置（0.0–1.0） |
| `LapCurrentLapTime` | float | s | 今周の推定ラップタイム（F3 ボックスの表示） |
| `LapLastLapTime` | float | s | 前周のラップタイム |
| `LapBestLapTime` / `LapBestLap` | float / int | s / — | 自己ベストのタイムと周番号 |
| `LapLastNLapTime` / `LapBestNLapTime` / `LapBestNLapLap` / `LapLasNLapSeq` | float / int | s / — | 直近 N 周平均・ベスト N 周平均・連続クリーンラップ数（名前の綴りは原文どおり） |
| `LapDeltaToBestLap` | float | s | 自己ベストとのデルタ |
| `LapDeltaToOptimalLap` | float | s | 自己オプティマル（ベストセクター合計）とのデルタ |
| `LapDeltaToSessionBestLap` | float | s | セッションベストとのデルタ |
| `LapDeltaToSessionOptimalLap` | float | s | セッションオプティマルとのデルタ |
| `LapDeltaToSessionLastlLap` | float | s | セッション内の前周とのデルタ（`Lastl` は原文の綴り） |
| 上記の `_DD` / `_OK` | float / bool | s/s / — | デルタの変化率・デルタが有効か。**`_OK` が false の間はデルタ値を使わない** |

### エンジン・ドライバー入力

| 変数 | 型 | 単位 | 説明 |
|---|---|---|---|
| `RPM` | float | revs/min | エンジン回転数 |
| `Gear` | int | — | ギア（-1=リバース, 0=ニュートラル, 1..n=前進） |
| `Throttle` / `Brake` / `Clutch` | float | % | 実効値（0.0–1.0。`Clutch` は 0=切れ, 1=完全につながる） |
| `ThrottleRaw` / `BrakeRaw` / `ClutchRaw` / `HandbrakeRaw` | float | % | 生の入力値（0.0–1.0） |
| `BrakeABSactive` | bool | — | ABS がブレーキ圧を下げている |
| `SteeringWheelAngle` / `SteeringWheelAngleMax` | float | rad | ステアリング角・最大角 |
| `SteeringWheelTorque` | float | N*m | ステアリングシャフトの出力トルク |
| `SteeringWheelPctTorque` / `SteeringWheelPctTorqueSign` / `SteeringWheelPctTorqueSignStops` | float | % | FFB トルク（最大比） |
| `SteeringWheelPctIntensity` / `SteeringWheelPctSmoothing` / `SteeringWheelPctDamper` / `SteeringWheelLimiter` / `SteeringWheelMaxForceNm` / `SteeringWheelPeakForceNm` / `SteeringWheelUseLinear` / `SteeringFFBEnabled` | — | — | FFB 設定 |
| `Shifter` | int | — | シフターの操作入力の記録 |
| `ShiftGrindRPM` / `ShiftPowerPct` | float | RPM / % | シフトのギア鳴り |
| `ShiftIndicatorPct` | float | % | 非推奨（`PlayerCarSL*RPM` を使う） |
| `PlayerCarSLFirstRPM` / `PlayerCarSLShiftRPM` / `PlayerCarSLLastRPM` / `PlayerCarSLBlinkRPM` | float | revs/min | シフトライト回転数 |
| `EngineWarnings` | bitfield | irsdk_EngineWarnings | 警告灯（下表） |
| `WaterTemp` / `OilTemp` | float | C | 冷却水温・油温 |
| `WaterLevel` / `OilLevel` | float | l | 冷却水量・油量 |
| `OilPress` / `FuelPress` / `ManifoldPress` | float | bar | 油圧・燃圧・マニホールド圧 |
| `Voltage` | float | V | 電圧 |
| `Engine0_RPM` | float | revs/min | エンジン 0 の回転数（複数エンジン車向け） |
| `ManualBoost` / `ManualNoBoost` | bool | — | ハイブリッドの手動ブースト状態 |
| `P2P_Status` / `P2P_Count` | bool / int | — | 自車のプッシュ・トゥ・パス作動中・使用回数（レースでは残り回数） |

### 燃料

| 変数 | 型 | 単位 | 説明 |
|---|---|---|---|
| `FuelLevel` | float | l | 燃料残量 |
| `FuelLevelPct` | float | % | 燃料残量割合（0.0–1.0） |
| `FuelUsePerHour` | float | kg/h | 瞬間燃費。L/h にするにはセッション情報の `DriverCarFuelKgPerLtr` で割る |

### タイヤ・ブレーキ・サスペンション（各輪）

接頭辞 `LF`（左前）・`RF`（右前）・`LR`（左後）・`RR`（右後）が付く。ライブで読めるのは次の変数のみで、**タイヤ表面温度（`LFtempL` など）・走行中の空気圧（`LFpressure` など）はライブには存在しない**。pyirsdk `vars.txt` と goirsdk のライブダンプのどちらにも含まれず、有志のドキュメントでは `.ibt` 記録側の変数として扱われている。

| 変数（`LF` の例） | 型 | 単位 | 説明 |
|---|---|---|---|
| `LFtempCL` / `LFtempCM` / `LFtempCR` | float | C | **カーカス温度**（左/中央/右）。表面温度ではない。ライブでは主にピットストールで更新され、走行中はほとんど変化しないとされる（コミュニティでの説明。原典未確認） |
| `LFwearL` / `LFwearM` / `LFwearR` | float | % | 残溝割合（左/中央/右、1.0=新品） |
| `LFcoldPressure` | float | kPa | ガレージで設定した冷間空気圧 |
| `LFbrakeLinePress` | float | bar | ブレーキライン圧 |
| `LFodometer` | float | m | このタイヤを装着してからの走行距離 |
| `LFshockDefl` / `LFshockVel` | float | m / m/s | ダンパーのストロークと速度（`_ST` は 360 Hz） |
| `CFshockDefl` / `CRshockDefl` / `HFshockDefl` / `HRshockDefl` など | float | m | 中央前後・第3ダンパー（車種依存） |
| `TireLF_RumblePitch` | float | Hz | 縁石音のピッチ |

タイヤの温度・摩耗の左右（L/R）は、**車両の進行方向から見た左右**である。内側・外側ではないため、左側の輪と右側の輪で内外が逆になる。

### タイヤ交換・コンパウンド・修理

| 変数 | 型 | 単位 | 説明 |
|---|---|---|---|
| `PlayerTireCompound` | int | — | 装着中のコンパウンド番号 |
| `PitSvTireCompound` | int | — | 次のピットで履くコンパウンド |
| `PlayerCarDryTireSetLimit` | int | — | ドライタイヤのセット数上限 |
| `TireSetsUsed` / `TireSetsAvailable` | int | — | 使用・残りのタイヤセット数（255=無制限） |
| `FrontTireSetsUsed` / `RearTireSetsUsed` / `LeftTireSetsUsed` / `RightTireSetsUsed`（と `*Available`） | int | — | 前後・左右別のセット数 |
| `LFTiresUsed` / `LFTiresAvailable` など | int | — | 輪ごとの本数 |
| `FastRepairUsed` / `FastRepairAvailable` / `PlayerFastRepairsUsed` | int | — | ファストリペアの使用・残り回数（255=無制限） |
| `PitRepairLeft` / `PitOptRepairLeft` | float | s | 必須・任意修理の残り時間 |
| `PitRepairNeeded` / `PitOptRepairNeeded` | bool | — | 必須・任意修理が必要か（2025 Season 4 のリリースノートで追加。pyirsdk・goirsdk のダンプには載っていない） |

### ピット

| 変数 | 型 | 単位 | 説明 |
|---|---|---|---|
| `PitsOpen` | bool | — | 自車がピットストップしてよい状態 |
| `PitstopActive` | bool | — | ピットサービスを受けている最中 |
| `PlayerCarPitSvStatus` | int | irsdk_PitSvStatus | ピットサービスの状態（下表） |
| `PitSvFlags` | bitfield | irsdk_PitSvFlags | ピットサービスのチェック項目（下表） |
| `PitSvFuel` | float | l or kWh | 給油量 |
| `PitSvLFP` / `PitSvRFP` / `PitSvLRP` / `PitSvRRP` | float | kPa | 交換後のタイヤ空気圧 |
| `dpFuelFill` / `dpFuelAddKg` / `dpFuelAutoFillEnabled` / `dpFuelAutoFillActive` | float | — / kg | ピット給油設定 |
| `dpTireChange` / `dpLFTireChange` / `dpLFTireColdPress` など | float | — / Pa | タイヤ交換（全輪・輪ごと）・空気圧設定 |
| `dpFastRepair` / `dpWindshieldTearoff` / `dpWingFront` / `dpWingRear` | float | — | ピット作業設定 |

### インシデント・ドライバー交代

| 変数 | 型 | 単位 | 説明 |
|---|---|---|---|
| `PlayerCarMyIncidentCount` | int | — | 自分のインシデント数 |
| `PlayerCarDriverIncidentCount` | int | — | チームの現ドライバーのインシデント数 |
| `PlayerCarTeamIncidentCount` | int | — | チームのインシデント数 |
| `PlayerIncidents` | int | irsdk_IncidentFlags | 直近に受けたインシデントの種類とペナルティ（下表） |
| `DCLapStatus` / `DCDriversSoFar` | int | — | ドライバー交代の周回要件・スティントを走ったドライバー数 |

### 車載調整（`dc*`、車種依存）

`dcBrakeBias`, `dcAntiRollFront`, `dcAntiRollRear`, `dcFuelMixture`, `dcWeightJackerRight`, `dcDashPage`, `dcPitSpeedLimiterToggle`, `dcPushToPass`, `dcStarter`, `dcToggleWindshieldWipers`, `dcTriggerWindshieldWipers` などがある。TC・ABS・エンジンブレーキ・MGU-K デプロイなどは車両に装備がある場合だけ `dcTractionControl`, `dcTractionControl2`, `dcTractionControlToggle`, `dcABS`, `dcEngineBraking`, `dcThrottleShape`, `dcPowerSteering`, `dcBoostLevel`, `dcLowFuelAccept`, `dcHeadlightFlash` などの名前で現れる。調整値は車載ダイヤルの位置（float）で、物理量ではない。`*Toggle` などの操作系は bool で、`dcPitSpeedLimiterToggle` の説明文は「ピットリミッターが有効か」である。車種による違いが大きいため、名前の存在確認を前提に扱う。

### 他車（`CarIdx*`）

添字はセッション情報 `DriverInfo.Drivers[].CarIdx`。エントリーのない添字やガレージにいる車両は、`CarIdxTrackSurface` が -1（`irsdk_NotInWorld`）になる。**配列の長さは固定ではない**。2027 Season 1 以降は既定で全車を含み（同版のダンプでは 72 要素）、それ以前の版や、app.ini で従来の動作に戻した環境では 64 要素になる。72 も上限ではない。**下表の `[n]` の長さは、必ず変数ヘッダの `count` から読む**こと。

| 変数 | 型 | 単位 | 説明 |
|---|---|---|---|
| `CarIdxLap` / `CarIdxLapCompleted` | int[n] | — | 開始・完了したラップ数 |
| `CarIdxLapDistPct` | float[n] | % | 周回位置（0.0–1.0） |
| `CarIdxPosition` / `CarIdxClassPosition` | int[n] | — | 総合順位・クラス順位（レース中のみ有効。走行前は 0） |
| `CarIdxClass` | int[n] | — | クラス ID |
| `CarIdxOnPitRoad` | bool[n] | — | ピットロード上か |
| `CarIdxTrackSurface` | int[n] | irsdk_TrkLoc | 位置区分 |
| `CarIdxTrackSurfaceMaterial` | int[n] | irsdk_TrkSurf | 路面材質 |
| `CarIdxEstTime` | float[n] | s | 現在位置までの推定所要時間（ラップ内） |
| `CarIdxF2Time` | float[n] | s | レースではトップとの差、それ以外では最速ラップとの差 |
| `CarIdxLastLapTime` / `CarIdxBestLapTime` / `CarIdxBestLapNum` | float[n] / int[n] | s / — | 前周・ベストラップ |
| `CarIdxGear` / `CarIdxRPM` / `CarIdxSteer` | int[n] / float[n] | — / revs/min / rad | ギア・回転数・ステアリング角 |
| `CarIdxSessionFlags` | bitfield[n] | irsdk_Flags | 各車へのフラッグ |
| `CarIdxPaceLine` / `CarIdxPaceRow` / `CarIdxPaceFlags` | int[n] / bitfield[n] | — / irsdk_PaceFlags | ペーシングの列・行・フラグ（ペーシング外は -1） |
| `CarIdxTireCompound` / `CarIdxQualTireCompound` / `CarIdxQualTireCompoundLocked` | int[n] / bool[n] | — | コンパウンド |
| `CarIdxFastRepairsUsed` | int[n] | — | ファストリペア使用回数 |
| `CarIdxP2P_Status` / `CarIdxP2P_Count` | bool[n] / int[n] | — | プッシュ・トゥ・パス |

### 天候・路面

| 変数 | 型 | 単位 | 説明 |
|---|---|---|---|
| `AirTemp` | float | C | 気温（S/F ライン） |
| `TrackTempCrew` | float | C | クルーが計測した路面温度 |
| `TrackTemp` | float | C | 非推奨（`TrackTempCrew` と同じ値） |
| `AirPressure` | float | Pa | 気圧（古い資料では `Hg`。単位は変数ヘッダの `unit` で確認する） |
| `AirDensity` | float | kg/m^3 | 空気密度 |
| `RelativeHumidity` / `FogLevel` / `Precipitation` | float | % | 湿度・霧・降水 |
| `WindVel` / `WindDir` | float | m/s / rad | 風速・風向 |
| `Skies` | int | — | 空模様（0=快晴, 1=晴れ時々曇り, 2=ほぼ曇り, 3=曇天） |
| `TrackWetness` | int | irsdk_TrackWetness | 路面の平均的な濡れ具合（下表） |
| `WeatherDeclaredWet` | bool | — | スチュワードがレインタイヤの使用を認めた |
| `SolarAltitude` / `SolarAzimuth` | float | rad | 太陽高度・方位 |

### カメラ・リプレイ・システム

| 変数 | 型 | 単位 | 説明 |
|---|---|---|---|
| `CamCarIdx` / `CamCameraNumber` / `CamGroupNumber` | int | — | 表示中のカメラと注視車両 |
| `CamCameraState` | bitfield | irsdk_CameraState | カメラ状態 |
| `ReplayFrameNum` / `ReplayFrameNumEnd` / `ReplayPlaySpeed` / `ReplayPlaySlowMotion` / `ReplaySessionNum` / `ReplaySessionTime` | — | — | リプレイ（フレームは 60/s） |
| `RadioTransmitCarIdx` / `RadioTransmitRadioIdx` / `RadioTransmitFrequencyIdx` | int | — | 無線で話している人（-1=なし） |
| `IsDiskLoggingEnabled` / `IsDiskLoggingActive` | bool | — | .ibt 記録の有効・記録中 |
| `FrameRate` / `CpuUsageFG` / `CpuUsageBG` / `GpuUsage` / `MemPageFaultSec` / `MemSoftPageFaultSec` | float | fps / % | 性能 |
| `ChanLatency` / `ChanAvgLatency` / `ChanQuality` / `ChanPartnerQuality` / `ChanClockSkew` | float | s / % | 通信品質 |
| `VidCapEnabled` / `VidCapActive` / `OkToReloadTextures` / `LoadNumTextures` | bool | — | 動画記録・テクスチャ |

---

## 列挙値・ビットフィールド

### irsdk_StatusField

| 値 | 名前 | 意味 |
|---|---|---|
| 0x01 | `irsdk_stConnected` | iRacing が共有メモリに接続中 |

### irsdk_SessionState

| 値 | 意味 |
|---|---|
| 0 | Invalid |
| 1 | GetInCar（乗車待ち） |
| 2 | Warmup |
| 3 | ParadeLaps（パレード・フォーメーション） |
| 4 | Racing |
| 5 | Checkered（チェッカー後） |
| 6 | CoolDown（クールダウン） |

### irsdk_Flags（`SessionFlags` / `CarIdxSessionFlags`）

| ビット | 名前 | 意味 |
|---|---|---|
| 0x00000001 | `checkered` | チェッカー |
| 0x00000002 | `white` | ホワイト（最終周） |
| 0x00000004 | `green` | グリーン |
| 0x00000008 | `yellow` | イエロー |
| 0x00000010 | `red` | レッド |
| 0x00000020 | `blue` | ブルー |
| 0x00000040 | `debris` | デブリ |
| 0x00000080 | `crossed` | クロスフラッグ（レース中間） |
| 0x00000100 | `yellowWaving` | 振動イエロー |
| 0x00000200 | `oneLapToGreen` | グリーンまで 1 周 |
| 0x00000400 | `greenHeld` | グリーン保持 |
| 0x00000800 | `tenToGo` | 残り 10 周 |
| 0x00001000 | `fiveToGo` | 残り 5 周 |
| 0x00002000 | `randomWaving` | ランダム振動 |
| 0x00004000 | `caution` | コーション |
| 0x00008000 | `cautionWaving` | 振動コーション |
| 0x00010000 | `black` | ブラック（ドライバー別） |
| 0x00020000 | `disqualify` | 失格 |
| 0x00040000 | `servicible` | ピットサービス可（綴りは原文どおり） |
| 0x00080000 | `furled` | 巻いたブラック（警告） |
| 0x00100000 | `repair` | ミートボール（要修理） |
| 0x00200000 | `dqScoringInvalid` | スコアリング無効による失格 |
| 0x10000000 | `startHidden` | スタートライト非表示 |
| 0x20000000 | `startReady` | スタートライト Ready |
| 0x40000000 | `startSet` | スタートライト Set |
| 0x80000000 | `startGo` | スタートライト Go |

上位ビットを含むため、uint32 として扱う（int32 で読むと `startGo` で負になる）。

### irsdk_EngineWarnings

| ビット | 名前 | 意味 |
|---|---|---|
| 0x0001 | `waterTempWarning` | 水温警告 |
| 0x0002 | `fuelPressureWarning` | 燃圧警告 |
| 0x0004 | `oilPressureWarning` | 油圧警告 |
| 0x0008 | `engineStalled` | エンスト |
| 0x0010 | `pitSpeedLimiter` | ピットリミッター作動中 |
| 0x0020 | `revLimiterActive` | レブリミッター作動中 |
| 0x0040 | `oilTempWarning` | 油温警告 |
| 0x0080 | `mandRepNeeded` | 必須修理が必要（ミートボール） |
| 0x0100 | `optRepNeeded` | 任意修理が可能 |

### irsdk_TrkLoc（`PlayerTrackSurface` / `CarIdxTrackSurface`）

| 値 | 意味 |
|---|---|
| -1 | NotInWorld（ワールドにいない：ガレージ・未エントリー） |
| 0 | OffTrack（コース外） |
| 1 | InPitStall（ピットストール内） |
| 2 | AproachingPits（ピットロードへの進入路と、ピットロード自体。綴りは原文どおり。ピットロード上かどうかは `OnPitRoad` / `CarIdxOnPitRoad` で判定する） |
| 3 | OnTrack（コース上） |

### irsdk_TrkSurf（`PlayerTrackSurfaceMaterial` / `CarIdxTrackSurfaceMaterial`）

| 値 | 意味 |
|---|---|
| -1 | NotInWorld |
| 0 | Undefined |
| 1–4 | Asphalt 1–4 |
| 5–6 | Concrete 1–2 |
| 7–8 | RacingDirt 1–2 |
| 9–10 | Paint 1–2（白線など） |
| 11–14 | Rumble 1–4（縁石） |
| 15–18 | Grass 1–4 |
| 19–22 | Dirt 1–4 |
| 23 | Sand |
| 24–25 | Gravel 1–2 |
| 26 | Grasscrete |
| 27 | Astroturf |

### irsdk_CarLeftRight

| 値 | 意味 |
|---|---|
| 0 | Off（スポッター無効） |
| 1 | Clear（周囲に車なし） |
| 2 | CarLeft（左に 1 台） |
| 3 | CarRight（右に 1 台） |
| 4 | CarLeftRight（左右に 1 台ずつ、挟まれている） |
| 5 | 2CarsLeft（左に 2 台） |
| 6 | 2CarsRight（右に 2 台） |

### irsdk_PitSvFlags

| ビット | 意味 |
|---|---|
| 0x01 | 左前タイヤ交換 |
| 0x02 | 右前タイヤ交換 |
| 0x04 | 左後タイヤ交換 |
| 0x08 | 右後タイヤ交換 |
| 0x10 | 給油 |
| 0x20 | ウインドシールドのティアオフ |
| 0x40 | ファストリペア |

### irsdk_PitSvStatus

| 値 | 意味 |
|---|---|
| 0 | None |
| 1 | InProgress（作業中） |
| 2 | Complete（完了） |
| 100 | TooFarLeft（停車位置が左すぎ） |
| 101 | TooFarRight |
| 102 | TooFarForward |
| 103 | TooFarBack |
| 104 | BadAngle（停車角度が悪い） |
| 105 | CantFixThat（修理不可能な損傷） |

### irsdk_PaceMode / irsdk_PaceFlags

| `PaceMode` 値 | 意味 |
|---|---|
| 0 | SingleFileStart |
| 1 | DoubleFileStart |
| 2 | SingleFileRestart |
| 3 | DoubleFileRestart |
| 4 | NotPacing |

| `PaceFlags` ビット | 意味 |
|---|---|
| 0x0001 | EndOfLine（最後尾へ） |
| 0x0002 | FreePass（フリーパス） |
| 0x0004 | WavedAround（ウェーブアラウンド） |

### irsdk_TrackWetness

| 値 | 意味 |
|---|---|
| 0 | Unknown |
| 1 | Dry |
| 2 | MostlyDry |
| 3 | VeryLightlyWet |
| 4 | LightlyWet |
| 5 | ModeratelyWet |
| 6 | VeryWet |
| 7 | ExtremelyWet |

### irsdk_IncidentFlags（`PlayerIncidents`）

下位 8 ビットが報告種別、上位 8 ビットがペナルティ（インシデントポイント）。かっこ内の表示名は SDK 1.20 のヘッダのコメントによる。

| 値 | 意味 |
|---|---|
| 0x0000 | 報告なし |
| 0x0001 | コントロール喪失（Loss of Control 2x） |
| 0x0002 | コースアウト（Off Track 1x） |
| 0x0003 | コースアウト（継続中）。現在は送られない |
| 0x0004 | 壁などとの接触（Contact 0x） |
| 0x0005 | 壁などとの衝突（Contact 2x） |
| 0x0006 | 壁などとの衝突（継続中）。現在は送られない |
| 0x0007 | 他車との接触（Car Contact 0x） |
| 0x0008 | 他車との衝突（Car Contact 4x） |
| 0x00FF | 報告種別のマスク |
| 0x0100 | 0x（ペナルティなし） |
| 0x0200 | 1x |
| 0x0300 | 2x |
| 0x0400 | 4x |
| 0xFF00 | ペナルティのマスク |

### irsdk_CameraState

| ビット | 意味 |
|---|---|
| 0x0001 | IsSessionScreen（セッション画面。カメラ操作不可） |
| 0x0002 | IsScenicActive（観客視点のシーニックカメラ） |
| 0x0004 | CamToolActive |
| 0x0008 | UIHidden |
| 0x0010 | UseAutoShotSelection |
| 0x0020 | UseTemporaryEdits |
| 0x0040 | UseKeyAcceleration |
| 0x0080 | UseKey10xAcceleration |
| 0x0100 | UseMouseAimMode |

---

## ブロードキャストメッセージ（ゲームへのコマンド）

`RegisterWindowMessage("IRSDK_BROADCASTMSG")` で得た ID を、`SendNotifyMessage(HWND_BROADCAST, msgId, MAKELONG(cmd, var1), MAKELONG(var2, var3))` で送る（pyirsdk の実装は `SendNotifyMessageW(0xFFFF, msg_id, cmd | var1 << 16, var2 | var3 << 16)`）。iRacing へ書き込む唯一の経路で、共有メモリは読み取り専用である。

| 値 | コマンド | 引数 |
|---|---|---|
| 0 | CamSwitchPos | 順位（`irsdk_csMode`: -1=注目の場面（`irsdk_csFocusAtExiting`）, -2=先頭, -3=インシデント も指定可）, カメラグループ, カメラ |
| 1 | CamSwitchNum | ゼッケン（`CarNumberRaw`）, カメラグループ, カメラ |
| 2 | CamSetState | `irsdk_CameraState` |
| 3 | ReplaySetPlaySpeed | 速度, スローモーションか |
| 4 | ReplaySetPlayPosition | `irsdk_RpyPosMode`（0=先頭, 1=現在, 2=末尾）, フレーム |
| 5 | ReplaySearch | `irsdk_RpySrchMode`（0=先頭へ, 1=末尾へ, 2=前のセッション, 3=次のセッション, 4=前の周, 5=次の周, 6=前のフレーム, 7=次のフレーム, 8=前のインシデント, 9=次のインシデント） |
| 6 | ReplaySetState | `irsdk_RpyStateMode`（0=テープ消去） |
| 7 | ReloadTextures | `irsdk_ReloadTexturesMode`（0=全車, 1=指定 CarIdx）, CarIdx |
| 8 | ChatCommand | `irsdk_ChatCommandMode`（0=マクロ, 1=チャット開始, 2=返信, 3=キャンセル）, マクロ番号 |
| 9 | PitCommand | `irsdk_PitCommandMode`（下表）, 値 |
| 10 | TelemCommand | `irsdk_TelemCommandMode`（0=記録停止, 1=記録開始, 2=新規ファイルで再開） |
| 11 | FFBCommand | `irsdk_FFBCommandMode`（0=最大力の設定）, 値 |
| 12 | ReplaySearchSessionTime | セッション番号, セッション時刻（ms） |
| 13 | VideoCapture | `irsdk_VideoCaptureMode`（0=スクリーンショット, 1=開始, 2=終了, 3=切り替え, 4=タイマー表示, 5=タイマー非表示） |

`irsdk_PitCommandMode`: 0=全クリア, 1=ティアオフ, 2=給油（L、0 なら前回値）, 3–6=LF/RF/LR/RR 交換（kPa、0 なら前回値）, 7=タイヤ交換クリア, 8=ファストリペア, 9=ティアオフクリア, 10=ファストリペアクリア, 11=給油クリア, 12=タイヤコンパウンドの変更（`irsdk_PitCommand_TC`）。

---

## 注意事項

- **オフセットを固定値で持たない**。変数データのオフセットは iRacing のバージョン・車種・セッションで変わる。毎回変数ヘッダ表から名前で引く。存在しない変数は「非対応」として扱う。
- **3 面バッファの最新を選ぶ**。`tickCount` が最大の `varBuf`（SDK 1.20 以降の形式なら `curBuf` でも可）を読む。コピー後に `tickCount` と `tickCountBegin` を再確認し、書き込みと重なっていたら読み直す。値はコピーから読む。版による違いは「読み取り手順」の 5・6 を参照。
- **`status & irsdk_stConnected` で接続を判定する**。iRacing の終了後もマッピングが残ることがあり、マッピングが開けたことは接続中を意味しない。
- **`IsOnTrack` が false のとき、自車のテレメトリは止まっている**か無効値になる（ガレージ・リプレイ・観戦中）。`IsReplayPlaying` 中の値はリプレイの車両のもの。
- **割合は 0.0–1.0**。`%` 単位の変数（`Throttle`, `FuelLevelPct`, `LapDistPct`, `LFwearM` など）は 0–100 ではなく 0.0–1.0 である。
- **単位系が混在する**。速度は m/s、温度は摂氏、タイヤ冷間圧・ピット空気圧は kPa（`dp*TireColdPress` だけ Pa）、油圧・燃圧・ブレーキライン圧は bar、燃料は L、瞬間燃費は kg/h、角度は rad。UI の単位設定（`DisplayUnits`）にかかわらず SI 系で返る。
- **タイヤのライブ温度はカーカス温度のみ**。`LFtempCL` などは変化の遅い値とされ、走行中のリアルタイムな表面温度はライブでは読めない。走行中の空気圧も同様。
- **`CarIdx*` 配列の無効要素**。エントリーのない添字は `CarIdxTrackSurface` = -1、`CarIdxLapDistPct` = -1 などになる。順位（`CarIdxPosition`）はレースのグリーン後まで 0 のことがある。
- **タイム系は無効時に 0 や負値**になる（未計測の `LapBestLapTime` = 0、`CarIdxLastLapTime` = -1 など）。正値のみを有効値として扱う。
- **セッション情報 YAML の形式は版と設定で変わる**。2027 Season 1 以降は既定で UTF-8・クォート済み、それ以前や `irsdkUTF8SessionString=0` では cp1252 で名前フィールドのエスケープが不足する。日付の型変換にも注意する。`sessionInfoUpdate` が変わったときだけ解析し直す（解析は重い）。
- **`SessionLapsRemain` は旧版**。`SessionLapsRemainEx` を使う。時間制レースでは周回数が `32767`（`IRSDK_UNLIMITED_LAPS`）、周回制レースでは残り時間が `604800`（`IRSDK_UNLIMITED_TIME`、7日）になる。この 2 つの値は SDK 1.20 のヘッダの定数と一致する。
- **ブロードキャストは iRacing のウィンドウがない環境では効かない**。また、レース中のピット操作の自動化はリーグ規約に触れうるため、読み上げ用途では使わない前提とする。
- **app.ini の設定**。共有メモリの公開は既定で有効とされる（追加の設定なしで pyirsdk などが読める）。`[Misc]` の次の設定で内容が変わるため、読み手は両方の状態に備える。
  - 全車の記録: 2027 Season 1 以降は既定で有効。無効にすると `CarIdx*` は 64 要素になる。キー名は 2026 Season 3 Patch 1 のノートで `irsdkLogAllCars`、2027 Season 1 のノートで `irsdkLogAllCar` と食い違っており、どちらが正しいかは未確認。
  - `irsdkUTF8SessionString`: 2027 Season 1 以降は既定で有効。0 にすると従来の文字コードと YAML の形式になる。

---

## KoDriver で対応する場合の候補

LMU / ACE の既存機能に対応する変数の候補を挙げる（配信済みのものは次節）。モジュール構成は [`docs/architecture.md`](architecture.md) を正とし、実装時の配置はそちらに従う。

| KoDriver の機能 | iRacing の変数 | 備考 |
|---|---|---|
| エンジン回転数・レブリミット | `RPM`、`DriverInfo.DriverCarRedLine`、`PlayerCarSLShiftRPM` | レブリミットは YAML から |
| ギア | `Gear` | |
| スロットル・ブレーキ・クラッチ・ステアリング | `Throttle` / `Brake` / `Clutch` / `SteeringWheelAngle` | |
| 燃料残量・タンク容量 | `FuelLevel`、`DriverInfo.DriverCarFuelMaxLtr` × `DriverCarMaxFuelPct` | `DriverCarMaxFuelPct` が割合か百分率かを実機で確かめる（DriverInfo の表を参照） |
| 現在ラップ・最大ラップ | `Lap` / `LapCompleted`、`SessionLapsTotal` / `SessionLapsRemainEx` | |
| セッション経過時間・残り時間 | `SessionTime`、`SessionTimeRemain` | |
| ベスト・前周ラップタイム | `LapBestLapTime`、`LapLastLapTime` | |
| ベストとのデルタ | `LapDeltaToBestLap`（`_OK` で有効判定） | |
| セクタータイム | `LapDistPct` と `SplitTimeInfo.Sectors[]` から自前で計算 | 共有メモリにセクタータイムはない |
| ピットレーン走行中・ピット状態 | `OnPitRoad`、`PlayerCarInPitStall`、`PitstopActive`、`PlayerCarPitSvStatus` | |
| フラッグ | `SessionFlags`（`irsdk_Flags`） | |
| セッション状態 | `SessionState`、`PaceMode` | |
| 車両クラス | `PlayerCarClass`、`DriverInfo.Drivers[].CarClassShortName` | |
| 周辺車両の接近 | `CarLeftRight`（スポッター）、`CarDistAhead` / `CarDistBehind` | LMU のような座標計算は不要 |
| 同クラスのギャップ | `CarIdxClass`、`CarIdxEstTime`、`CarIdxLapCompleted`、`CarIdxLapDistPct` | `CarIdxF2Time` はレース時のみトップ差 |
| タイヤ摩耗 | `LFwearM` など（0.0–1.0、1.0=新品） | LMU の `mWear` と同じ向き |
| タイヤ温度 | `LFtempCM` など（カーカス、摂氏） | 走行中のリアルタイム値ではない点に注意 |
| タイヤ空気圧 | `LFcoldPressure`（冷間設定値、kPa） | 走行中の空気圧はライブでは取れない |
| ブレーキ温度 | なし | ライブ変数に存在しない |
| ダメージ | `EngineWarnings` の `mandRepNeeded` / `optRepNeeded`、`PitRepairLeft` | 部位別のダメージ量はない |
| インシデント | `PlayerCarMyIncidentCount`、`PlayerIncidents` | iRacing 固有 |
| 天候・路面 | `TrackWetness`、`Precipitation`、`WeatherDeclaredWet`、`AirTemp`、`TrackTempCrew` | |

---

## KoDriver が配信する値

KoDriver サーバーは、共有メモリから次の2つを読み取って WebSocket で配信する（`/ws/iracing_windows/status`・`/ws/iracing_windows/telemetry`。接続ごとに送信間隔を100ms以上空け、同一値も継続して送る）。変数が共有メモリにない、または型が違う場合は、型ごとの初期値（false・0）になる。`CarIdx*` 配列とセッション情報は読まないため、2027 Season 1 の全車記録・UTF-8 化の影響は受けない（コードからの判断で、同版の実機では未確認）。

### status（`IracingWindowsStatusData`）

| JSON のキー | 元の値 | 備考 |
|---|---|---|
| `isConnected` | ヘッダーの `status` の接続ビット（`irsdk_stConnected`） | |
| `tickCount` | 最新バッファの `tickCount` | iRacing が動いている間は進む。一定時間（3秒）進まなければ切断とみなす（実機未確認） |
| `sessionState` | `SessionState`（`irsdk_SessionState`） | `INVALID`・`GET_IN_CAR`・`WARMUP`・`PARADE_LAPS`・`RACING`・`CHECKERED`・`COOL_DOWN`。未定義の値は `UNKNOWN` |
| `isOnTrack` | `IsOnTrack` | |
| `isInGarage` | `IsInGarage` | |
| `onPitRoad` | `OnPitRoad` | |
| `sessionFlags` | `SessionFlags`（`irsdk_Flags`） | ビット値そのまま |
| `carLeftRight` | `CarLeftRight`（`irsdk_CarLeftRight`） | `OFF`・`CLEAR`・`CAR_LEFT`・`CAR_RIGHT`・`CAR_LEFT_RIGHT`・`TWO_CARS_LEFT`・`TWO_CARS_RIGHT`。未定義の値は `UNKNOWN`。旧版のサーバーは配信しないため、受信側は `OFF` として扱う |
| `engineWarnings` | `EngineWarnings`（`irsdk_EngineWarnings`） | ビット値そのまま。旧版のサーバーは配信しないため、受信側は 0 として扱う |
| `myIncidentCount` | `PlayerCarMyIncidentCount` | 自分のインシデント数。旧版のサーバーは配信しないため、受信側は 0 として扱う |
| `driverIncidentCount` | `PlayerCarDriverIncidentCount` | チームの現ドライバーのインシデント数。旧版のサーバーは配信しないため、受信側は 0 として扱う |
| `teamIncidentCount` | `PlayerCarTeamIncidentCount` | チームのインシデント数。旧版のサーバーは配信しないため、受信側は 0 として扱う |
| `speedMetersPerSecond` | `Speed` | m/s。ピットロードの状態と同じフレームの値。旧版のサーバーは配信しないため、受信側は 0 として扱う |

### telemetry（`IracingWindowsTelemetryData`）

| JSON のキー | 元の変数 | 単位 |
|---|---|---|
| `speedMetersPerSecond` | `Speed` | m/s |
| `rpm` | `RPM` | rpm |
| `gear` | `Gear` | -1=リバース、0=ニュートラル、1以上=前進 |
| `lap` | `Lap` | 現在走行中の周回番号 |
| `lapCompleted` | `LapCompleted` | 完了した周回数 |
| `lastLapTimeSeconds` | `LapLastLapTime` | 秒。計測前は負の値のまま |
| `bestLapTimeSeconds` | `LapBestLapTime` | 秒。計測前は負の値のまま |
| `fuelLevelLiters` | `FuelLevel` | L |
| `fuelLevelPercent` | `FuelLevelPct` | 0〜1 |
| `steeringWheelPctTorque` | `SteeringWheelPctTorque` | 0〜1（FFB 出力の最大比、符号なし）。旧版のサーバーは配信しないため、受信側は 0 として扱う |

JSON の例（`/ws/iracing_windows/telemetry`）:

```json
{"speedMetersPerSecond":50.0,"rpm":6500.0,"gear":3,"lap":4,"lapCompleted":3,"lastLapTimeSeconds":92.5,"bestLapTimeSeconds":91.5,"fuelLevelLiters":42.5,"fuelLevelPercent":0.425,"steeringWheelPctTorque":0.8}
```

---

## 参考リポジトリ・情報源

| リポジトリ | 言語 | 概要 |
|---|---|---|
| iRacing SDK（`irsdk_defines.h` / `irsdk_utils.cpp`） | C++ | iRacing 公式配布の SDK。構造体・enum の正典。iRacing のフォーラムから入手する |
| [Friss/iracing-sdk-js](https://github.com/Friss/iracing-sdk-js) | C++ / TypeScript | Node.js 用ラッパー。SDK 1.20 の `irsdk_defines.h` を同梱し、`src/cpp/IRSDKWrapper.cpp` に `curBuf` / `tickCountBegin` を使う読み取りと古い形式への対応がある。2027 Season 1 の実機で確認済みとしている |
| [kutu/pyirsdk `irsdk.py`](https://github.com/kutu/pyirsdk/blob/master/irsdk.py) | Python | SDK の Python 移植。本ドキュメントの定数・ヘッダのオフセット・enum の主な照合元 |
| [kutu/pyirsdk `vars.txt`](https://github.com/kutu/pyirsdk/blob/master/vars.txt) | — | ライブの変数ヘッダのダンプ（330 変数、2026-12-10 更新） |
| [kutu/pyirsdk `tutorials/`](https://github.com/kutu/pyirsdk/tree/master/tutorials) | Python | 読み取り手順・`freeze_var_buffer_latest` によるバッファ固定・セッション情報の扱い |
| [mpapenbr/goirsdk](https://github.com/mpapenbr/goirsdk) | Go | `irsdk/types.go` に構造体（パディング込み）、`variables.md` に変数一覧（型・単位、2026-12-19 更新） |
| [sajax/irsdkdocs](https://sajax.github.io/irsdkdocs/) | — | 有志のドキュメント。セッション情報 YAML のキー一覧と、一部変数の Disk Only の区別 |
| [apihlaja/node-irsdk](https://github.com/apihlaja/node-irsdk) | JavaScript | Node.js 用ラッパー。ブロードキャストコマンドの引数 |
| [SVappsLAB/iRacingTelemetrySDK](https://github.com/SVappsLAB/iRacingTelemetrySDK) | C# | .NET 用 SDK。ライブと .ibt で変数の有無が異なる点に触れている |
| [iRacing サポート：リリースノート](https://support.iracing.com/) / [Steam のお知らせ](https://steamcommunity.com/app/266410/announcements/) | — | テレメトリの変更は各リリースノートの「Telemetry」節に記載される |
