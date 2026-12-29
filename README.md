# KoDriver

[![On Main Merge](https://github.com/ai-kurou/KoDriver/actions/workflows/on-main-merge.yml/badge.svg?branch=main)](https://github.com/ai-kurou/KoDriver/actions/workflows/on-main-merge.yml)
[![codecov](https://codecov.io/gh/ai-kurou/KoDriver/graph/badge.svg?token=DSR32EAS87)](https://codecov.io/gh/ai-kurou/KoDriver)
[![Maintainability](https://qlty.sh/gh/ai-kurou/projects/KoDriver/maintainability.svg)](https://qlty.sh/gh/ai-kurou/projects/KoDriver)
[![Codacy Badge](https://app.codacy.com/project/badge/Grade/a22a1b1a759e48b1a4551f277d34ea6d)](https://app.codacy.com/gh/ai-kurou/KoDriver/dashboard?utm_source=gh&utm_medium=referral&utm_content=&utm_campaign=Badge_grade)
[![Reliability Rating](https://sonarcloud.io/api/project_badges/measure?project=ai-kurou_KoDriver&metric=reliability_rating)](https://sonarcloud.io/summary/new_code?id=ai-kurou_KoDriver)
[![Quality Gate Status](https://sonarcloud.io/api/project_badges/measure?project=ai-kurou_KoDriver&metric=alert_status)](https://sonarcloud.io/summary/new_code?id=ai-kurou_KoDriver)
[![Duplicated Lines (%)](https://sonarcloud.io/api/project_badges/measure?project=ai-kurou_KoDriver&metric=duplicated_lines_density)](https://sonarcloud.io/summary/new_code?id=ai-kurou_KoDriver)
[![Lines of code](https://sonarcloud.io/api/project_badges/measure?project=ai-kurou_KoDriver&metric=ncloc)](https://sonarcloud.io/summary/new_code?id=ai-kurou_KoDriver)
![CodeRabbit Pull Request Reviews](https://img.shields.io/coderabbit/prs/github/ai-kurou/KoDriver?utm_source=oss&utm_medium=github&utm_campaign=ai-kurou%2FKoDriver&labelColor=171717&color=FF570A&link=https%3A%2F%2Fcoderabbit.ai&label=CodeRabbit+Reviews)
[![License](https://img.shields.io/github/license/ai-kurou/KoDriver)](LICENSE)
[![GitHub Release](https://img.shields.io/github/v/release/ai-kurou/KoDriver)](https://github.com/ai-kurou/KoDriver/releases)
![Kotlin](https://img.shields.io/badge/Kotlin-2.4.21-7F52FF?logo=kotlin)
![Compose Multiplatform](https://img.shields.io/badge/Compose_Multiplatform-1.13.0-4285F4?logo=jetpackcompose)
[![Ask DeepWiki](https://deepwiki.com/badge.svg)](https://deepwiki.com/ai-kurou/KoDriver)
[![Ko-fi](https://img.shields.io/badge/Ko--fi-%E9%96%8B%E7%99%BA%E3%82%92%E6%94%AF%E6%8F%B4%E3%81%99%E3%82%8B-FF5E5B?logo=kofi&logoColor=white)](https://ko-fi.com/saitouyusuke)

Le Mans Ultimate（LMU）、Gran Turismo 7（GT7 PS5）、Assetto Corsa EVO（ACE）、Assetto Corsa Rally（ACR）、iRacing の走行情報に応じて、開始音の WAV 再生や OS 標準の音声合成（TTS）による自由文言の読み上げをリアルタイムに行う Compose Multiplatform アプリ。

| バーチャルエネルギー残り周回数 | ブレーキ温度 |
| -- | -- |
| https://github.com/user-attachments/assets/d69643f2-fc03-407d-88b3-8482a10cf29b | https://github.com/user-attachments/assets/f86ed399-0e16-40ff-bda9-57b21f0dfb58 |
| 前後ギャップ | 燃料残量 |
| https://github.com/user-attachments/assets/9bcb2050-02c6-48e0-8804-00c750e30ddd | https://github.com/user-attachments/assets/d4fc6274-f5dd-44bc-a5e5-94055af42fae |

| 自動読み上げ | 手動読み上げ |
| -- | -- |
| <img width="1340" height="845" alt="自動読み上げの項目一覧と詳細設定（LMU のピットタイミング）" src="https://github.com/user-attachments/assets/cb522c19-0bb0-44e9-9c3d-cf2e544cb621" /> | <img width="1340" height="845" alt="手動読み上げのセット一覧と編集画面" src="https://github.com/user-attachments/assets/8f665824-7944-4a79-aa97-c9b59738b544" /> |
| **音声認識** | **設定** |
| <img width="1340" height="845" alt="音声認識の呼びかけ方と言える語句の一覧" src="https://github.com/user-attachments/assets/021deb7e-3702-4676-8f44-484df8ec422f" /> | <img width="1340" height="845" alt="接続・読み上げ・オーバーレイの設定" src="https://github.com/user-attachments/assets/b52254d9-2fab-4636-9c58-bb56e0a222f0" /> |

## 機能

- アナウンスする項目の選択・有効/無効の切り替え
- アナウンス優先度のドラッグ＆ドロップによる並び替え
- 開始音の WAV 再生と、全項目の OS 標準 TTS（自由文言）によるリアルタイムアナウンス
- 読み上げ音声（Windows / Android）の選択と試聴、音量・読み上げ速度・声の高さの調整、開始音の種類の選択
- 手動読み上げ: よく聞く項目をセットにまとめ、ボタンを押したときに現在値を読み上げる（LMU / GT7 / ACE / ACR / iRacing。iRacing は燃料残量・燃料残り周回数・自己ベストラップ・エンジン警告・インシデントポイント・FFB出力のみ。Windows 版はホットキーにも割り当て可能）
- 読み上げ内容を最前面の小さなウィンドウに表示するオーバーレイ（Windows）
- LMU (Windows版) / ACE (Windows版) / ACR (Windows版) / iRacing 由来の走行情報を WebSocket で配信（Android アプリで受信・表示可能）
- GT7 PS5 のテレメトリを UDP で直接受信（Android / Windows 対応、SimHub 経由も可）
- テレメトリログの記録・一覧表示・詳細確認
- ウェイクワード「コドライバー」に続けて語句を言うと対応する項目を読み上げる音声認識（オフライン。Android / Windows）。言うと何が読み上げられるかは「音声」タブで確認できる

## 動作要件

**デスクトップアプリ（Windows）**

- Windows 10 以降
- Le Mans Ultimate（Windows版、LMU 使用時）、Gran Turismo 7 PS5（GT7 使用時）、Assetto Corsa EVO（Windows版、ACE 使用時）、Assetto Corsa Rally（Windows版、ACR 使用時）、または iRacing（iRacing 使用時）
- 音声認識を使う場合: マイク（入力デバイス）

**Android アプリ**

- Android 9.0 以降
- LMU (Windows版) / ACE (Windows版) / ACR (Windows版) / iRacing 情報を受信する場合: デスクトップアプリと同一 LAN への接続
- GT7 PS5 テレメトリを受信する場合: PS5 または SimHub を実行している PC と同一 LAN への接続
- 音声認識を使う場合: マイク（マイクの権限の許可が必要）

## インストール

**デスクトップアプリ（Windows）**

[Releases](https://github.com/ai-kurou/KoDriver/releases) から最新の MSI インストーラーをダウンロードして実行してください。

Windows 版 KoDriver をあらかじめ起動しておいてください。LMU (Windows版)・ACE (Windows版)・ACR (Windows版)・iRacing のいずれかが起動すると KoDriver が自動的に接続します。

インストール時に Windows SmartScreen の警告が表示される場合があります。詳しい手順、ファイアウォール設定、既知の制限は [Windows 版のインストール手順](docs/windows-install.md) を参照してください。

**Android アプリ**

[Releases](https://github.com/ai-kurou/KoDriver/releases) から最新の APK をダウンロードしてインストールしてください。新しいバージョンがある場合は、「その他」タブの「アプリ内で更新」からも更新できます（OS の確認画面が表示され、更新後はアプリを起動し直す必要があります）。詳しい手順と、Android の開発者認証（Developer verification）に関する注意は [Android 版のインストール手順](docs/android-install.md) を参照してください。

読み上げには、日本語に対応した音声合成（TTS）エンジンと日本語の音声データが必要です。利用できない場合は「その他」に表示される「音声合成アプリをインストール」または「音声合成の日本語データを設定」から準備してください。「その他 → 読み上げ音声」で音声を選択・試聴できます。

Android 17（API 37）以降では、「その他」の接続先IPアドレス設定画面を開いたときに許可を求められます。見逃した場合は、画面上部の接続バナー（「ローカルネットワークの許可が必要です」）をタップして、ローカルネットワークへのアクセスを許可してください。許可しないとWindows版KoDriverやPS5・SimHubとの通信ができません。拒否を繰り返した場合は、バナーのタップでアプリの設定が開きます（「その他 → ローカルネットワークへのアクセス許可」からも開けます）。

LMU (Windows版) / ACE (Windows版) / ACR (Windows版) / iRacing との接続先の設定は、[Windows版のインストール手順](docs/windows-install.md#android-アプリと連携する場合)を参照してください。

## 音声認識の使い方

音声認識は、画面右下の丸いチップをタップして ON / OFF を切り替えます。認識はオフラインで行われ、Android / Windows で使えます。

- 起動時にマイクの権限が許可済み（Android）なら、自動で ON になります。Android で権限が未許可のときは権限ダイアログを出さないため、チップをタップして開始してください。Windows 版は「音声」タブの状態カードで入力デバイスを選んで保存しておくと、次回起動時に自動で ON になります。
- 「コドライバー」と呼びかけると確認音が鳴ります。続けて語句を言うと、対応する項目を読み上げます。
- Windows 版は、呼びかける代わりにウェイクワードホットキーを押すこともできます。「その他」タブの「ウェイクワードホットキー」でキーを割り当てます（呼びかけを待っている間はコマンドの受付が始まり、音声認識が OFF のときは ON になります）。
- 言える語句は「音声」タブで項目ごとに確認できます。
- 読み上げ中は聞き取りを止め、読み上げが終わってから再開します（読み上げの音を拾って反応しないため）。

マイクの許可や入力デバイスの詳しい手順は、[Android 版のインストール手順](docs/android-install.md#マイクの許可音声認識)・[Windows 版のインストール手順](docs/windows-install.md#マイクの設定音声認識)を参照してください。

## ステアリングのボタンから KoDriver のホットキーを押す

Windows 版では、手動読み上げセットやウェイクワードホットキーに割り当てたホットキーを、SimHub の Control mapper でステアリングのボタンから実行できます。
設定手順は [ステアリングのボタンから KoDriver のホットキーを押す設定](docs/simhub-hotkey-setup.md) を参照してください。

## GT7 (PS5) 接続設定

GT7 (PS5) と接続する場合は、PS5 へ直接接続する構成と SimHub の UDP フォワーディングを利用する構成があります。
設定手順は [GT7 (PS5) 接続設定ガイド](docs/gt7-ps5-connection-setup.md) を参照してください。

## Contributing

このプロジェクトはプルリクエストを受け付けていません。
[GPL-3.0 ライセンス](LICENSE) の範囲内で自由にフォーク・改変・再配布できます。

## ライセンス

[GPL-3.0](LICENSE)

音声認識には Vosk（Apache-2.0）と、アプリに同梱する日本語モデル `vosk-model-small-ja-0.22`（Apache-2.0）を使っています。詳細は [`core/speech-recognition-data/README.md`](core/speech-recognition-data/README.md#ライセンス) を参照してください。

## アーキテクチャ

Kotlin Multiplatform + Clean Architecture のマルチモジュール構成。モジュール構成とモジュールグラフの詳細は [アーキテクチャドキュメント](docs/architecture.md) を参照してください。

## API ドキュメント

[API ドキュメント（Dokka）](https://ai-kurou.github.io/KoDriver/)

<!-- MODULE-GRAPH-START -->
## Module Graph

![Module Graph](docs/graphs/full-graph.svg)
<!-- MODULE-GRAPH-END -->

## Test Coverage Graph

![Test Coverage Graph](https://codecov.io/gh/ai-kurou/KoDriver/graphs/icicle.svg?token=DSR32EAS87)
