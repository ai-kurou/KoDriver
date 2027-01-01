# Assetto Corsa Rally 共有メモリ テレメトリ リファレンス

Assetto Corsa Rally（ACR、Unreal Engine 5）は、初代 Assetto Corsa（AC1）と同じ名前・同じ形式の **Windows の名前付き共有メモリ** `Local\acpmf_*` でテレメトリを公開している。ゲーム自体は UDP を送信しないため、テレメトリはゲームと同じ Windows マシン上のプロセスからしか読めない。UE5 の内部状態を AC 形式に詰め替える互換レイヤーとして実装されているとされ、**構造体の枠はあるが、中身が 0 や定数のまま埋まらないフィールドが多い**。

Kunos による ACR 向けの公式仕様書は見つからなかった。本ドキュメントは、実機で確かめている次の 4 つのコミュニティ実装を照合して書いた。

- [jixy2012/acr-telemetry](https://github.com/jixy2012/acr-telemetry)（Python）: `src/acr_stage_review/layout.py`（ctypes 構造体。6 つのオフセットを 2026-08-15 に実機のバイト走査で確認）、`src/acr_stage_review/inventory.py`（Physics の全フィールドについて、実測の有無と結果）、`docs/finish-detection.md`。2026-12 に「ACR Stage Review」へ改名し、ファイルの場所が変わった。最終コミットは 2026-12-27。
- [FlorentDChamps/acr-overlay](https://github.com/FlorentDChamps/acr-overlay)（C#）: `src/SharedMemory/AcPhysics.cs` / `AcGraphics.cs` / `AcStatic.cs` と README。ゲーム 0.6.0.100866 で確認。最終コミットは 2026-10-28。
- [decnet100/acr_telemetry](https://github.com/decnet100/acr_telemetry)（Rust）: `docs/FIELDS.md`（フィールドごとの実測の有無）。AC Rally 0.2〜0.3 で確認。最終コミットは 2026-05-28。
- [0x0Anna/acr_telemetry](https://github.com/0x0Anna/acr_telemetry)（Rust、上記 decnet100 のフォーク）: `docs/ACR_0.7_DISCOVERY.md`（**0.7 の共有メモリを 2026-11-21 に走行中の生データで調査**）と、0.7 で再確認した `docs/FIELDS.md`。最終コミットは 2026-12-30。

> **確認済みの対象バージョン**: ACR 0.7（2026-11-19 公開、2027-01-01 時点の最新）。0.7 はランチア・デルタ S4、ラリー・スウェーデン、スタッドタイヤ、オンラインのラリーウィークエンドなどを追加した更新で、パッチノートに共有メモリへの言及はない。0x0Anna の実測でも**構造体の並びとサイズは 0.7 より前と同じ**である。

> **注意（早期アクセス）**: ACR は早期アクセス中で、フィールドの埋まり方はバージョンで変わってきた（例: タイヤコア温度は 0.3〜0.5 で固定値だったが、2026 年 9 月のパッチ（0.6）から輪ごとに変化するようになった。空気圧も同じパッチから模擬されている）。Static の `acVersion` / `smVersion` は空で、**共有メモリからゲームのバージョンを判定できない**。「常に 0」という記述はバージョンとセッションに依存するものとして扱い、実装時は手元のビルドでダンプして確かめること。

KoDriver は一部のフィールドを読み取っている（→ 末尾の「KoDriver で読み取っている値」。詳細は [`core/acr-windows-data/README.md`](../core/acr-windows-data/README.md)）。それ以外は対応を検討するための調査資料である。

---

## ACE の共有メモリとの違い

ACR と ACE（→ [`docs/ace-windows-telemetry.md`](ace-windows-telemetry.md)）はどちらも Kunos の AC 系の共有メモリだが、別物である。

| 観点 | ACR | ACE |
|---|---|---|
| 共有メモリ名 | `Local\acpmf_physics` / `acpmf_graphics` / `acpmf_static`（AC1 と同名） | `Local\acevo_pmf_physics` / `acevo_pmf_graphics` / `acevo_pmf_static` |
| Physics | 800 bytes。AC1 / ACC の `SPageFilePhysics` と同じ並び | 800 bytes。先頭 416 bytes は AC1 互換、以降は ACE 独自 |
| Graphics / Static | AC1 / ACC の `SPageFileGraphic` / `SPageFileStatic` の並び。文字列は **`wchar_t`（UTF-16）** | ACE 独自の構造体。文字列は `char[33]`（ASCII） |
| バージョン判定 | 不可（`smVersion` / `acVersion` が空） | Static の `sm_version` |
| 温度の単位 | **ケルビン** | 摂氏 |
| 他車の情報 | なし（ラリーステージでは他車の座標が 0） | 最大 60 台の座標・ID |
| ラップ・順位・ピット | 該当なし（ステージ走行のため値は 0 または空文字列） | あり |

---

## 共有メモリブロック一覧

| ブロック名 | 構造体名（AC SDK の名前） | 実データサイズ | 更新頻度 | 用途 |
|---|---|---|---|---|
| `Local\acpmf_physics` | `SPageFilePhysics` | 800 bytes | 約 320〜330 Hz | 車両ダイナミクス |
| `Local\acpmf_graphics` | `SPageFileGraphic` | 976 bytes 以上（後述） | 描画フレーム毎（約 60 Hz） | 経過タイム・走行距離・座標 |
| `Local\acpmf_static` | `SPageFileStatic` | 600 bytes 以上（後述） | ステージのロード時 | 車種・ステージ名・コース長 |

### 共通の規約

- **リトルエンディアン**、**`pack = 4`**（jixy2012 の ctypes 定義と acr-overlay の C# 定義が一致）。
- **文字列は `wchar_t`（UTF-16LE、1 文字 2 bytes）**。`wchar[15]` は 30 bytes、`wchar[33]` は 66 bytes で、直後の int32 / float の前に 2 bytes のパディングが入ることがある。
- **ホイール順**は `[FL, FR, RL, RR]`。
- **温度はケルビン**（AC1 は摂氏だった）。ACC の公式ドキュメントの単位表記（摂氏、mm、度など）をそのまま当てはめないこと。
- **同期機構はない**。`packetId` は書き込みのたびに進むが、ペイロードが全 0 のあいだも進み続ける（後述）。torn read（書き込み途中の読み取り）を検出する方法を説明している実装は見つからなかった。

### オフセットの確度

公開されているオフセットは次の 8 つだけで、表のその他のオフセットは 2 実装の宣言順と `pack = 4` から計算した値である。計算値は下記の 8 つとすべて一致する。

| ブロック | オフセット | フィールド | 出典 |
|---|---|---|---|
| Physics | 580 | `P2PActivations` 以降の領域の先頭 | acr-overlay `AcPhysics.cs` |
| Physics | 799 | 最終バイト（合計 800 bytes） | acr-overlay `AcPhysics.cs` |
| Graphics | 156 | `distanceTraveled` | jixy2012 `layout.py`（実機確認） |
| Graphics | 256 | `carCoordinates` | jixy2012 `layout.py`（実機確認） |
| Static | 68 | `carModel` | jixy2012 `layout.py`（実機確認） |
| Static | 134 | `track` | jixy2012 `layout.py`（実機確認） |
| Static | 200 | `playerName` | jixy2012 `layout.py`（実機確認） |
| Static | 520 | `trackSplineLength` | jixy2012 `layout.py`（実機確認） |

---

## Physics ブロック（`Local\acpmf_physics`）

合計 800 bytes。「ACR での状態」列は decnet100 の `FIELDS.md`（0.2〜0.3）、0x0Anna の `FIELDS.md`（0.7）、jixy2012、acr-overlay の記述をまとめたもの。食い違う場合は新しい版での実測を優先した。

- **有効**: 走行中に意味のある値が入る。
- **定数**: 値は入るが変化しない。
- **0**: 常に 0 または値なし。

| オフセット | 型 | フィールド | 単位・備考 | ACR での状態 |
|---|---|---|---|---|
| 0 | int32 | `packetId` | シーケンス番号。**ペイロードが全 0 のあいだも増え続ける** | 有効 |
| 4 | float | `gas` | 0–1 | 有効 |
| 8 | float | `brake` | 0–1 | 有効 |
| 12 | float | `fuel` | L（30〜46 程度） | **定数**（燃料消費が再現されていない） |
| 16 | int32 | `gear` | 0=R, 1=N, 2以上=前進ギア | 有効 |
| 20 | int32 | `rpms` | RPM | 有効 |
| 24 | float | `steerAngle` | -1〜1 の正規化値（1=右いっぱい。ACC の文書は「度」） | 有効 |
| 28 | float | `speedKmh` | km/h | 有効 |
| 32 | float[3] | `velocity` | m/s（ワールド XYZ） | 有効 |
| 44 | float[3] | `accG` | G。`[0]`=横（負=右旋回）、`[1]`=上下、`[2]`=前後（負=制動） | 有効 |
| 56 | float[4] | `wheelSlip` | 各輪の複合スリップ（0〜90 程度。0x0Anna は度としている） | 有効 |
| 72 | float[4] | `wheelLoad` | N | 有効 |
| 88 | float[4] | `wheelsPressure` | psi（jixy2012 の実測で走行中 29〜32.5、0x0Anna の記録では 10〜40） | 有効（2026 年 9 月のパッチ以降）。**生存判定に使われる** |
| 104 | float[4] | `wheelAngularSpeed` | rad/s | 有効 |
| 120 | float[4] | `tyreWear` | | **0** |
| 136 | float[4] | `tyreDirtyLevel` | | **0** |
| 152 | float[4] | `tyreCoreTemperature` | K | 有効（2026 年 9 月のパッチ以降、輪ごとに変化）。0.3〜0.5 は固定値（363.15 K など）だった。0.7 の記録には、走行中ずっと気温のままだった例と約 60 ℃ まで上がった例がある |
| 168 | float[4] | `camberRAD` | | **0** |
| 184 | float[4] | `suspensionTravel` | m（-0.04〜0.24 程度。ACC の文書は mm） | 有効 |
| 200 | float | `drs` | | **0** |
| 204 | float | `tc` | 初期の版では作動時に 1 | **0**（0.7） |
| 208 | float | `heading` | rad | 有効 |
| 212 | float | `pitch` | rad | 有効 |
| 216 | float | `roll` | rad | 有効 |
| 220 | float | `cgHeight` | | **0** |
| 224 | float[5] | `carDamage` | | **0**（ダメージは共有メモリに出ない） |
| 244 | int32 | `numberOfTyresOut` | | **0** |
| 248 | int32 | `pitLimiterOn` | | **0** |
| 252 | float | `abs` | 0 または 1（作動中のフラグ。**設定レベルではない**） | 有効 |
| 256 | float | `kersCharge` | | **0** |
| 260 | float | `kersInput` | | **0** |
| 264 | int32 | `autoShifterOn` | | **0** |
| 268 | float[2] | `rideHeight` | | **0** |
| 276 | float | `turboBoost` | | **0** |
| 280 | float | `ballast` | | **0** |
| 284 | float | `airDensity` | | **0** |
| 288 | float | `airTemp` | K（269〜297 K 程度。ゲーム内の天候予報と一致） | 有効 |
| 292 | float | `roadTemp` | K | **定数**（304 K） |
| 296 | float[3] | `localAngularVel` | rad/s（車体座標系） | 有効 |
| 308 | float | `finalFF` | -3.2〜2.4 程度（単位不明） | 有効 |
| 312 | float | `performanceMeter` | | **0** |
| 316 | int32 | `engineBrake` | | **0** |
| 320 | int32 | `ersRecoveryLevel` | | **0** |
| 324 | int32 | `ersPowerLevel` | | **0** |
| 328 | int32 | `ersHeatCharging` | | **0** |
| 332 | int32 | `ersIsCharging` | | **0** |
| 336 | float | `kersCurrentKJ` | | **0** |
| 340 | int32 | `drsAvailable` | | **0** |
| 344 | int32 | `drsEnabled` | | **0** |
| 348 | float[4] | `brakeTemp` | K | 有効 |
| 364 | float | `clutch` | 0–1（**1=踏んでいない**） | 有効 |
| 368 | float[4] | `tyreTempI` | | **0** |
| 384 | float[4] | `tyreTempM` | | **0** |
| 400 | float[4] | `tyreTempO` | | **0** |
| 416 | int32 | `isAIControlled` | | **0** |
| 420 | `float[4][3]` | `tyreContactPoint` | ワールド XYZ（m） | 有効 |
| 468 | `float[4][3]` | `tyreContactNormal` | 単位ベクトル | 有効 |
| 516 | `float[4][3]` | `tyreContactHeading` | 単位ベクトル | 有効 |
| 564 | float | `brakeBias` | 0.5〜0.67 程度（フロント側の割合） | 有効 |
| 568 | float[3] | `localVelocity` | m/s（車体座標系） | 有効 |
| 580 | int32 | `P2PActivations` | | **0** |
| 584 | int32 | `P2PStatus` | | **0** |
| 588 | int32 または float | `currentMaxRpm` | RPM（7250〜8500 程度）。**型が実装で食い違う**（acr-overlay は int32 で「SDK の名前は float 風だが int」と注記、jixy2012 は float） | **定数**（車種ごと） |
| 592 | float[4] | `mz` | N·m。jixy2012 はセルフアライニングトルクとして扱う | 有効（意味は実装で食い違う） |
| 608 | float[4] | `fx` / `fz` | N。jixy2012 は `fx`（前後方向のタイヤ力）として扱う。decnet100 は `fz` とし、中でも「前後方向の力」と「鉛直方向の力」で記述が食い違う | 有効（意味は実装で食い違う） |
| 624 | float[4] | `fy` / `my` | N。jixy2012 は `fy`（横方向のタイヤ力）として扱う。decnet100 は `my` とし、中でも「ヨーモーメント」と「転倒モーメント」で記述が食い違う | 有効（意味は実装で食い違う） |
| 640 | float[4] | `slipRatio` | 無次元 | 有効 |
| 656 | float[4] | `slipAngle` | rad（-1.5〜1.5 程度。ACC の文書は「度」） | 有効 |
| 672 | int32 | `tcInAction` | | **0** |
| 676 | int32 | `absInAction` | | **0** |
| 680 | float[4] | `suspensionDamage` | | **0** |
| 696 | float[4] | `tyreTemp` | K | 有効。ただし `tyreCoreTemperature` と同じ値で、表面温度としては使えない（jixy2012・0x0Anna） |
| 712 | float | `waterTemp` | K | 有効（走り始めは不自然に低い） |
| 716 | float[4] | `brakePressure` | | ほぼ 0（まれに値が入る報告あり） |
| 732 | int32 | `frontBrakeCompound` | | **0** |
| 736 | int32 | `rearBrakeCompound` | | **0** |
| 740 | float[4] | `padLife` | | ほぼ定数（車種ごと） |
| 756 | float[4] | `discLife` | | ほぼ定数（車種ごと） |
| 772 | int32 | `ignitionOn` | | **定数**（1） |
| 776 | int32 | `starterEngineOn` | | **定数**（1） |
| 780 | int32 | `isEngineRunning` | | **定数**（1） |
| 784 | float | `kerbVibration` | | **0**（0x0Anna） |
| 788 | float | `slipVibrations` | -1〜1 | 有効 |
| 792 | float | `gVibrations` | 0〜48 程度 | 有効 |
| 796 | float | `absVibrations` | -1〜1 | 有効 |

**ハンドブレーキの入力値は共有メモリにない**（acr-overlay はゲームのプロセスメモリから読んでいる）。

---

## Graphics ブロック（`Local\acpmf_graphics`）

ラリーはステージを 1 回走るだけなので、ラップ・順位・ピット系のフィールドは使われない。jixy2012 の `finish-detection.md` は「`completedLaps`, `lastTime`, `bestTime`, `split`, `iCurrentTime`, `isInPit`, `currentSectorIndex`, `sessionTimeLeft` はすべて 0 か空文字列」としている。**実用になるのは `currentTime`・`distanceTraveled`・`carCoordinates` の 3 つ**である。0x0Anna が 0.7 で車内操作をしながら調べたときも、値が変わったのはこの 3 つと `packetId` だけで、ラップ・セクター、TC / ABS のレベル、エンジンマップ、ワイパー、ライト、燃料、フラッグ、タイヤセットは操作しても 0 のままだった。

| オフセット | 型 | フィールド | 単位・備考 | ACR での状態 |
|---|---|---|---|---|
| 0 | int32 | `packetId` | | 有効 |
| 4 | int32 | `status` | `AC_STATUS`（下記） | **0（`AC_OFF`）のまま**（0x0Anna。走行中も変わらないため、走行中の判定に使えない） |
| 8 | int32 | `session` | `AC_SESSION_TYPE`（下記） | 変化しない（0x0Anna、0.7） |
| 12 | wchar[15] | `currentTime` | **ステージの経過タイム**。`"07:22.516"` 形式の文字列。スタートラインで `"00:00.000"` | 有効。**唯一のタイム源** |
| 42 | wchar[15] | `lastTime` | | 空 |
| 72 | wchar[15] | `bestTime` | | 空 |
| 102 | wchar[15] | `split` | | 空 |
| 132 | int32 | `completedLaps` | | **0** |
| 136 | int32 | `position` | | 未確認 |
| 140 | int32 | `iCurrentTime` | ms | **0**（文字列の `currentTime` を解析して使う） |
| 144 | int32 | `iLastTime` | | 未確認 |
| 148 | int32 | `iBestTime` | | 未確認 |
| 152 | float | `sessionTimeLeft` | | **0** |
| 156 | float | `distanceTraveled` | m（**ステージの走行距離**） | 有効 |
| 160 | int32 | `isInPit` | | **0** |
| 164 | int32 | `currentSectorIndex` | | **0** |
| 168 | int32 | `lastSectorTime` | | 未確認 |
| 172 | int32 | `numberOfLaps` | | 未確認 |
| 176 | wchar[33] | `tyreCompound` | | 未確認 |
| 244 | float | `replayTimeMultiplier` | （242 に 2 bytes のパディング） | 未確認 |
| 248 | float | `normalizedCarPosition` | | **0**（`distanceTraveled / trackSplineLength` で代用する） |
| 252 | int32 | `activeCars` | | 未確認 |
| 256 | `float[60][3]` | `carCoordinates` | ワールド XYZ（m）。自車は `[0]` で読める | `[0]` は有効。**他車はラリーステージでは 0** |

### 976 bytes 以降（不確か）

jixy2012 は `carCoordinates` までの 976 bytes しか定義していない。acr-overlay は AC1 / ACC の続きとして次を定義しているが、自身のコメントで「`Flag` より後ろは、実行中のビルドが新しい `penalty` フィールドを挟んでいるとフィールド 1 つ分ずれている可能性が最も高い」と注意している。

| オフセット | 型 | フィールド |
|---|---|---|
| 976 | int32[60] | `carID` |
| 1216 | int32 | `playerCarID` |
| 1220 | float | `penaltyTime` |
| 1224 | int32 | `flag`（`AC_FLAG_TYPE`） |
| 1228 | int32 | `idealLineOn` |
| 1232 | int32 | `isInPitLane` |
| 1236 | float | `surfaceGrip` |
| 1240 | int32 | `mandatoryPitDone` |
| 1244 | float | `windSpeed` |
| 1248 | float | `windDirection` |

---

## Static ブロック（`Local\acpmf_static`）

| オフセット | 型 | フィールド | 単位・備考 | ACR での状態 |
|---|---|---|---|---|
| 0 | wchar[15] | `smVersion` | | 空 |
| 30 | wchar[15] | `acVersion` | | **空**（ゲームのバージョンを取れない） |
| 60 | int32 | `numberOfSessions` | | 未確認 |
| 64 | int32 | `numCars` | | 未確認 |
| 68 | wchar[33] | `carModel` | 車種 ID | 有効 |
| 134 | wchar[33] | `track` | ステージ ID | 有効 |
| 200 | wchar[33] | `playerName` | | 有効 |
| 266 | wchar[33] | `playerSurname` | | 未確認 |
| 332 | wchar[33] | `playerNick` | | 未確認 |
| 400 | int32 | `sectorCount` | （398 に 2 bytes のパディング） | 未確認 |
| 404 | float | `maxTorque` | | 未確認 |
| 408 | float | `maxPower` | | 未確認 |
| 412 | int32 | `maxRpm` | | 未確認（Physics の `currentMaxRpm` が車種ごとの定数として使える） |
| 416 | float | `maxFuel` | | 未確認 |
| 420 | float[4] | `suspensionMaxTravel` | | 未確認 |
| 436 | float[4] | `tyreRadius` | | 未確認 |
| 452 | float | `maxTurboBoost` | | 未確認 |
| 456 | float | `deprecated_1` | | — |
| 460 | float | `deprecated_2` | | — |
| 464 | int32 | `penaltiesEnabled` | | 未確認 |
| 468 | float | `aidFuelRate` | | 未確認 |
| 472 | float | `aidTireRate` | | 未確認 |
| 476 | float | `aidMechanicalDamage` | | 未確認 |
| 480 | int32 | `aidAllowTyreBlankets` | | 未確認 |
| 484 | float | `aidStability` | | 未確認 |
| 488 | int32 | `aidAutoClutch` | | 未確認 |
| 492 | int32 | `aidAutoBlip` | | 未確認 |
| 496 | int32 | `hasDRS` | | 未確認 |
| 500 | int32 | `hasERS` | | 未確認 |
| 504 | int32 | `hasKERS` | | 未確認 |
| 508 | float | `kersMaxJ` | | 未確認 |
| 512 | int32 | `engineBrakeSettingsCount` | | 未確認 |
| 516 | int32 | `ersPowerControllerCount` | | 未確認 |
| 520 | float | `trackSplineLength` | m（**ステージ長**） | 有効だが**一部のステージで誤り**（下記） |
| 524 | wchar[33] | `trackConfiguration` | | 未確認 |
| 592 | float | `ersMaxJ` | （590 に 2 bytes のパディング） | 未確認 |
| 596 | int32 | `isTimedRace` | | 未確認 |

acr-overlay はこの後に `hasExtraLap`（600）、`tyreCompoundsName0〜3`（各 `wchar[33]`、604〜）、`pitWindowStart`（868）、`pitWindowEnd`（872）、`isOnline`（876）を定義している（合計 880 bytes）。jixy2012 は 600 bytes までしか定義しておらず、ACR が実際に何 bytes 書き込むかを明記した情報源はない。タイヤコンパウンド名は 0.6 では空である（acr-overlay）。

**`trackSplineLength` の誤り**: jixy2012 の調査では 11 ステージ中 9 ステージで実走距離とほぼ一致した（比 0.98〜0.997）。残り 2 ステージでは別ステージの長さがそのまま入っていた（例: 約 5.4 km の Greece New Loutraki で 10,773.6 m、Monte Carlo Turini Montée で 18,676.8 m）。KoDriver はこの誤りを補正せず、走行距離がステージ長を超えたときは残り距離・コースの区切りを読み上げない（手動の残り距離は「データがありません」を読む）。ステージ長の誤りは ACR 側の不具合として扱う。

---

## 列挙値（enum）

AC SDK の定義（acr-overlay の `AcStatus.cs` / `AcSessionType.cs` / `AcFlag.cs` の宣言順）。ACR では `status` が走行中も 0（`AC_OFF`）のまま、`session`・`flag` も変化しないと報告されており（0x0Anna）、**実用にはならない**。

### AC_STATUS（`graphics.status`）

| 値 | 名前 |
|---|---|
| 0 | `AC_OFF` |
| 1 | `AC_REPLAY` |
| 2 | `AC_LIVE` |
| 3 | `AC_PAUSE` |

### AC_SESSION_TYPE（`graphics.session`）

| 値 | 名前 |
|---|---|
| -1 | `AC_UNKNOWN` |
| 0 | `AC_PRACTICE` |
| 1 | `AC_QUALIFY` |
| 2 | `AC_RACE` |
| 3 | `AC_HOTLAP` |
| 4 | `AC_TIME_ATTACK` |
| 5 | `AC_DRIFT` |
| 6 | `AC_DRAG` |

### AC_FLAG_TYPE（`graphics.flag`）

| 値 | 名前 |
|---|---|
| 0 | `AC_NO_FLAG` |
| 1 | `AC_BLUE_FLAG` |
| 2 | `AC_YELLOW_FLAG` |
| 3 | `AC_BLACK_FLAG` |
| 4 | `AC_WHITE_FLAG` |
| 5 | `AC_CHECKERED_FLAG` |
| 6 | `AC_PENALTY_FLAG` |

---

## 状態の判定方法（既存実装の手法）

ACR はステージの開始・ゴールのフラグを公開していないため、既存実装は値の変化から判定している。

### 走行中かどうか（生存判定）

- **Physics はメニュー・ポーズ中・ステージ終了画面で全 0 になるが、`packetId` だけは約 330 Hz で増え続ける**。そのため `packetId` の変化は生存判定に使えない。
- jixy2012: `wheelsPressure[0] != 0` を生存判定に使う（走行中は常に 29〜32.5 psi）。ページが全 0 になるのは、メニューなどに加えて**車が動いていないとき**も含むとしている。
- 0x0Anna: `fuel > 0` または `rpms > 0` なら走行中とみなす。`graphics.status` が `AC_OFF` のまま変わらず、それを条件にしていた版では 1 件も記録できなかったため、Physics の値に切り替えた。
- acr-overlay: `airTemp`・`roadTemp`・`tyreCoreTemperature` がすべて 0 なら空ページとみなす（ケルビンなので走行中に 0 にはならない）。
- KoDriver: jixy2012 と同じく `wheelsPressure[0]` が 0 でないかで判定する。
- リプレイ中は Physics のギア・向きを含めて 0 になる（acr-overlay）。

### ステージ開始

- `currentTime` はスタートラインで `"00:00.000"` を示し、スタートで 0 を超えて進み出す。acr-overlay はこの `0 → 0 より大` の変化を開始とする。
- 開始直後の Graphics の 1 フレーム目は、前回の走行の `distanceTraveled` が残っていることがある（jixy2012）。

### ゴール

- **ゴールのフラグはない**。フライングフィニッシュで `currentTime` が止まり、車は惰性で走り続ける。
- acr-overlay: 時計が止まった後も `distanceTraveled` が増え続けたらゴールとみなす。
- jixy2012: 「時計が止まり、距離が 20 m 以上増えた」をゴールとする。ゴール地点は、時計が最後に進んだ距離を後ろから走査して求める（前から走査すると取りこぼしで誤判定した）。完走時の惰性走行は 125〜290 m、未完走は 0 m だった。
- ポーズ中は時計と距離が同時に止まるので、ゴールと区別できる（acr-overlay）。

### リザルト画面

- **リザルト画面とポーズ中は Graphics ブロック全体が止まる**（acr-overlay）。最終タイムと距離はリザルト画面のあいだも読める（jixy2012）。
- 同じ間も Physics の `packetId` は進み続ける。

---

## 取得できない情報

| 情報 | 状況 |
|---|---|
| ダメージ（車体・サスペンション・パンク） | `carDamage` / `suspensionDamage` は 0（0.7 で衝突させても 0 のまま）。acr-overlay はゲームのプロセスメモリから非公式に読んでいる |
| タイヤ摩耗・汚れ・接地面温度（内・中・外） | 0。温度で読めるのはコア温度だけ |
| TC・ABS・エンジンマップの設定レベル | 共有メモリにはない。保存済みセットアップの ABS / TC のレベルだけは、セーブファイル `%LOCALAPPDATA%\acr\Saved\SaveGames\CarSetupsDataSaveSlot.sav` に入っている（0x0Anna） |
| 燃料消費 | 残量の値はあるが、消費が再現されていない |
| ハンドブレーキの入力 | フィールドがない |
| スプリットタイム・セクタータイム | ない。`distanceTraveled` と `currentTime` から自前で計算する |
| ステージの進捗率 | `normalizedCarPosition` は 0。`distanceTraveled / trackSplineLength` で代用する |
| コ・ドライバーのペースノート | ない |
| 路面の種類（グラベル・ターマック・スノー） | ない |
| ゲームのバージョン | `acVersion` / `smVersion` が空 |
| セットアップ・天候 | 共有メモリにはない（外気温 `airTemp` のみ）。acr-overlay はプロセスメモリから読んでいる |

**追加の値を出す設定は見つかっていない**。0x0Anna の 0.7 での調査では、ゲームはテレメトリ用の UDP / TCP ポートを開かず、設定ファイルにもテレメトリ・共有メモリの項目はなかった。ゲーム内部では摩耗・ダメージ・TC・エンジンマップを模擬しているが、共有メモリへの書き込み処理が公開していない。

---

## 実装上の注意

- **レイアウトを起動時に検証する**。共有メモリからバージョンを判定できないため、jixy2012 は「オフセットの確度」の表のうち実機で確かめた 6 つ（Graphics の `distanceTraveled`・`carCoordinates`、Static の `carModel`・`track`・`playerName`・`trackSplineLength`）を確かめ、値が妥当でなければ起動しない。ゲームの更新で並びが変わる可能性がある。
- **`packetId` で生存判定しない**。`wheelsPressure` や温度で、走行中のページかを判定する。
- **重複サンプルを捨てる**。Physics は約 330 Hz で書き換わる。jixy2012 は 100 Hz でポーリングし、`packetId` が変わったときだけ記録する（実測で 95.5〜96.2 Hz）。
- **温度はケルビンから摂氏に変換する**（-273.15）。
- **経過タイムは文字列を解析する**。`iCurrentTime` は 0 である。
- **ステージ長は誤りうる**。`trackSplineLength` を残り距離に使うときは、実走距離との食い違いに備える（KoDriver は補正せず、走行距離がステージ長を超えたら読み上げない）。

---

## KoDriver で読み取っている値

`AcrWindowsMapper`（`core/acr-windows-data`）が読み取るフィールド。

| 値 | フィールド | ブロック・オフセット | 備考 |
|---|---|---|---|
| 走行中かどうか | `wheelsPressure[0]` | Physics 88 | 0 なら走行中でないとみなす |
| 速度 | `speedKmh` | Physics 28 | |
| エンジン回転数 | `rpms` | Physics 20 | |
| ギア | `gear` | Physics 16 | 生値から 1 を引く（-1=R, 0=N, 1以上=前進） |
| ブレーキ温度（4 輪） | `brakeTemp` | Physics 348 | ケルビンから摂氏に変換 |
| タイヤ空気圧（4 輪） | `wheelsPressure` | Physics 88 | 内部は kPa で持ち、表示・読み上げは psi |
| ステータス | `status` | Graphics 4 | ACR では 0 のまま変わらないとされる。走行中の判定には使わない |
| 走行距離 | `distanceTraveled` | Graphics 156 | |
| ステージ長 | `trackSplineLength` | Static 520 | 残り距離・コースの区切りの計算に使う。補正はしない |
| ステージ ID | `track` の先頭 8 文字 | Static 134 | 値は使わず、ステージが変わったことの検出だけに使う |

---

## KoDriver で対応する場合の候補

ACE の既存機能に対応するフィールドの候補を挙げる（読み取り済みのものを含む）。モジュール構成は [`docs/architecture.md`](architecture.md) を正とし、実装時の配置はそちらに従う。シミュレーターの追加手順は [`docs/simulator-addition-checklist.md`](simulator-addition-checklist.md) を参照。

| KoDriver の機能 | ACR のフィールド | 備考 |
|---|---|---|
| エンジン回転数・レブリミット | `rpms`、`currentMaxRpm` | `currentMaxRpm` の型（int32 / float）を実機で確かめる |
| ギア | `gear` | |
| スロットル・ブレーキ・クラッチ・ステアリング | `gas` / `brake` / `clutch` / `steerAngle` | ハンドブレーキはない |
| 速度 | `speedKmh` | |
| G | `accG` | |
| ステージの経過タイム | `currentTime`（文字列） | |
| ステージの走行距離・残り距離・進捗率 | `distanceTraveled`、`trackSplineLength` | ステージ長の誤りに注意 |
| ゴール | `currentTime` の停止と `distanceTraveled` の増加 | ゴールのフラグはない |
| ブレーキ温度 | `brakeTemp`（K） | |
| タイヤ空気圧 | `wheelsPressure`（psi） | 2026 年 9 月のパッチ以降 |
| 水温・外気温 | `waterTemp` / `airTemp`（K） | 路面温度は定数 |
| ABS の作動・ブレーキバランス | `abs`（0/1） / `brakeBias` | 設定レベルはない。`tc` は 0.7 で 0、`absInAction` / `tcInAction` も 0 |
| 燃料 | なし | 消費が再現されていない |
| タイヤ温度 | `tyreCoreTemperature`（K） | コア温度のみ。2026 年 9 月のパッチ以降。気温のまま変わらない記録もあるため、実機で確かめる |
| タイヤ摩耗 | なし | |
| ダメージ | なし | |
| ラップ・セクター・順位・ピット・フラッグ | 該当なし | ステージ走行のため使われない |
| 周辺車両・ギャップ | なし | ラリーステージに他車はいない |

---

## 参考リポジトリ・情報源

| リポジトリ | 言語 | 概要 |
|---|---|---|
| [jixy2012/acr-telemetry](https://github.com/jixy2012/acr-telemetry) | Python | 全レートで記録し、MoTeC i2 に書き出す。`src/acr_stage_review/layout.py` は 6 つのオフセットを実機で確認済み。`inventory.py` にフィールドごとの実測結果、`docs/finish-detection.md` にゴール判定とステージ長の誤り、`docs/i2-channels.md` に単位 |
| [FlorentDChamps/acr-overlay](https://github.com/FlorentDChamps/acr-overlay) | C# | 基準走行とのデルタを表示するオーバーレイ。`src/SharedMemory/` に構造体定義（0.6.0.100866 で確認）。README に開始・ゴール判定と、共有メモリにない情報の一覧 |
| [decnet100/acr_telemetry](https://github.com/decnet100/acr_telemetry) | Rust | 記録と UDP / HTTP ブリッジ。`docs/FIELDS.md` にフィールドごとの実測の有無（0.2〜0.3）。ACC のフィールド定義（`vendor/acc_shared_memory_rs/*_MAP.md`）を流用しているため、単位は ACR の実測と食い違う箇所がある |
| [0x0Anna/acr_telemetry](https://github.com/0x0Anna/acr_telemetry) | Rust | 上記のフォーク。[`docs/ACR_0.7_DISCOVERY.md`](https://github.com/0x0Anna/acr_telemetry/blob/main/docs/ACR_0.7_DISCOVERY.md) に 0.7 での実測（変化するフィールド、設定ファイル・セーブファイルの調査）、`src/acc_wait.rs` に走行中の判定 |
| [Assetto Corsa Rally の Steam ニュース](https://store.steampowered.com/news/app/3917090/) | — | 各アップデートのパッチノート |
| [DR Sim Manager: Assetto Corsa Rally](https://docs.departedreality.com/dr-sim-manager/general/sources/assetto-corsa-rally/) | — | 第三者製品のドキュメント。共有メモリ方式で設定不要としている |
