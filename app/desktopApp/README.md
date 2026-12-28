# desktopApp

起動時に `~/.kodriver/kodriver.lock` を OS のファイルロックで確保し（`SingleInstanceLock`）、すでに別のインスタンスが起動している場合は何もせず終了する。
多重起動するとサーバーのポート 8080・グローバルホットキー・読み上げが競合するため。ロックはプロセス終了時に OS が解放するので、異常終了しても次回の起動を妨げない。
ロックファイルを扱えない場合は、起動を妨げずに Sentry へ記録して通常どおり起動する。

## Sentry

`configureSentry` で、release（`kurou.kodriver.desktop@<バージョン>`）と environment（`desktop`）を設定する。
送信するのは配布版（`jpackage.app-path` がある場合）だけで、開発環境で実行したときはエラーもフィードバックも送らない。
配布版でも環境変数 `KODRIVER_DISABLE_SENTRY=true` を指定すると送らない（CI の起動確認で使う）。

## リリースビルドの ProGuard

リリースビルド（`packageReleaseMsi` / `createReleaseDistributable`）は ProGuard で未使用クラスを除く（縮小のみ。難読化・最適化はしない）。
keep ルールは `proguard-rules.pro` にある。リフレクション・JNI・ServiceLoader・シリアライザ経由で参照されるクラスを残す。
ただし Ktor・Netty・Sentry・Koin・logback などはライブラリ単位（パッケージ全体）で keep しているため、これらの未使用クラスは縮小されない。
クラス単位に絞るには Windows 実機での動作確認が要るので、今は絞っていない。
新しいリフレクション依存（JNA の Library、シリアライズ対象、ServiceLoader など）を追加したら、リリースビルドで欠けていないかこのファイルを確認すること。

<!-- MODULE-GRAPH-START -->
## Module Dependencies

![Module Graph](../../docs/graphs/app-desktopApp.svg)
<!-- MODULE-GRAPH-END -->
