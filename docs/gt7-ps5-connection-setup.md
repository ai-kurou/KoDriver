# GT7 (PS5) 接続設定ガイド

> **注意：** PS5は1台のデバイスにのみテレメトリを送信するため、Android版とWindows版を同時にPS5へ直接接続することはできない。両方を使いたい場合はSimHubを経由する構成（ケース2）を使用すること。

## Android版のローカルネットワークアクセス許可

Android 17（API 37）以降では、「その他」の接続先IPアドレス設定画面を開いたときに許可を求められる。見逃した場合は、画面上部の接続バナー（「ローカルネットワークの許可が必要です」）をタップして、ローカルネットワークへのアクセスを許可する。PS5への直接接続・SimHub経由のどちらの構成でも必要になる。拒否を繰り返した場合は、バナーのタップでアプリの設定が開く（KoDriverの「その他 → ローカルネットワークへのアクセス許可」からも開ける）。

## ケース 1：KoDriver のみをGT7(PS5)に接続する場合

SimHubを含むその他のダッシュボードアプリ等を使用せず、Windows版またはAndroid版KoDriver 1台のみをPS5に直接接続するシンプルな構成。

### 設定手順

1. PS5のIPアドレスを確認する
   - PS5の「設定 → ネットワーク → 接続状態を確認する」からIPアドレスを確認する
   - 受信ポート `33740` を選んでいるときは、KoDriverが同じネットワーク内のPS5を自動で検索する。見つかるとダイアログで選べるため、手順2でIPアドレスを入力する代わりにそれを選んでもよい（見つからない場合は手入力する）。起動中のPS5でGT7のテレメトリが返った場合は、ダイアログに「GT7起動中」と表示される（表示されなくてもGT7が動いていないとは限らない）
2. Windows版・Android版とも、KoDriverの「その他 → ゲーム機・SimHubへ接続するIPアドレス」にPS5のIPアドレスを入力し、受信ポートとして `33740` を選択して保存する

**Windows版の追加手順：**

WindowsファイアウォールでUDP 33740の受信を許可する必要がある。詳細は [windows-install.md](windows-install.md) を参照。

---

## ケース 2：SimHubを利用しながらKoDriverをGT7(PS5)に接続する場合

SimHubがPS5との通信を担い、KoDriverにはSimHubがUDPパケットを転送する構成。
SimHubとKoDriverを同時に使う場合はこの構成を使用する。

### SimHub側の設定

SimHubの Gran Turismo 7 テレメトリ設定を以下のように構成する。
`Forward UDP packets` を有効にし、KoDriverを実行している端末へUDPパケットを転送する。

![SimHub GT7設定画面](images/simhub_gt7_ps5_ip_settings.png)

| 項目 | 設定値 |
|---|---|
| Telemetry mode | Latest Mode (C Format) |
| Console IP | PS5のIPアドレス（例: `192.168.1.26`） |
| Game telemetry UDP port | `33740` |
| Forward UDP packets | 有効にする |
| Forward先ポート | `33741`（複数のForward先を追加する場合もすべて同じポート） |
| Forward先IPアドレス | KoDriverを実行している端末のIPアドレスを追加する（複数追加可） |

Forward先IPアドレスは、使用するKoDriverの種類に合わせて設定する。
Windows版とAndroid版の両方を使う場合は、画像のようにForward先を複数追加する。

| KoDriverの実行先 | SimHubのForward先IPアドレス |
|---|---|
| Windows版KoDriverをSimHubと同じPCで実行する | `127.0.0.1` |
| Windows版KoDriverをSimHubとは別のWindows PCで実行する | Windows版KoDriverを実行しているPCのIPアドレス |
| Android版KoDriverを実行する | Android端末のIPアドレス |

### KoDriver Windows側の設定

KoDriverの「その他 → ゲーム機・SimHubへ接続するIPアドレス」にSimHubを実行しているWindowsのIPアドレスを入力し、受信ポートとして `33741` を選択して保存する。
SimHubとWindows版KoDriverを同じPCで実行している場合は `127.0.0.1` を入力する。

| 項目 | 設定値 |
|---|---|
| ゲーム機・SimHubへ接続するIPアドレス | SimHubを実行しているWindowsのIPアドレス（同一PCの場合は `127.0.0.1`） |
| 受信ポート | `33741`（SimHubのForward先ポートと一致させる） |

SimHubから別のWindows PCへ転送する場合は、KoDriverを実行するPCのWindowsファイアウォールでUDP `33741` の受信を許可する。同一PCの `127.0.0.1` 宛てに転送する構成で受信できている場合は追加設定不要。手順は [Windows版のインストール手順](windows-install.md#gt7-ps5-と接続する場合) を参照し、ポート番号に `33741` を指定する。

### KoDriver Android側の設定

KoDriverの「その他 → ゲーム機・SimHubへ接続するIPアドレス」にSimHubを実行しているWindowsのIPアドレスを入力し、受信ポートとして `33741` を選択して保存する。

| 項目 | 設定値 |
|---|---|
| ゲーム機・SimHubへ接続するIPアドレス | SimHubを実行しているWindowsのIPアドレス（例: `192.168.1.10`） |
| 受信ポート | `33741`（SimHubのForward先ポートと一致させる） |

### ネットワーク構成の例（Windows版KoDriverの場合）

```
  PS5        : 192.168.1.26
  Windows PC : 192.168.1.10  （SimHubとKoDriver Windowsを実行）

SimHub設定:
  Console IP      : 192.168.1.26  （PS5のIP）
  Forward先IP     : 127.0.0.1     （同一PCのKoDriver Windows宛て）
  Forward先ポート : 33741

KoDriver Windows設定:
  ゲーム機・SimHubへ接続するIPアドレス : 127.0.0.1
  受信ポート : 33741
```

### ネットワーク構成の例（Android版KoDriverの場合）

```
  PS5          : 192.168.1.26
  Windows PC   : 192.168.1.10  （SimHub実行）
  Android端末  : 192.168.1.3   （KoDriver実行）

SimHub設定:
  Console IP      : 192.168.1.26  （PS5のIP）
  Forward先IP     : 192.168.1.3   （AndroidのIP）
  Forward先ポート : 33741

KoDriver Android設定:
  ゲーム機・SimHubへ接続するIPアドレス : 192.168.1.10  （WindowsのIP）
  受信ポート : 33741
```

### ネットワーク構成の例（Windows版とAndroid版KoDriverを同時に使う場合）

```
  PS5          : 192.168.1.26
  Windows PC   : 192.168.1.10  （SimHubとKoDriver Windowsを実行）
  Android端末  : 192.168.1.3   （KoDriver実行）

SimHub設定:
  Console IP         : 192.168.1.26  （PS5のIP）
  Forward先IP（1）   : 127.0.0.1     （同一PCのKoDriver Windows宛て）
  Forward先IP（2）   : 192.168.1.3   （AndroidのIP）
  Forward先ポート    : 33741（全Forward先共通）

KoDriver Windows設定:
  ゲーム機・SimHubへ接続するIPアドレス : 127.0.0.1
  受信ポート : 33741

KoDriver Android設定:
  ゲーム機・SimHubへ接続するIPアドレス : 192.168.1.10  （WindowsのIP）
  受信ポート : 33741
```
