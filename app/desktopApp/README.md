# desktopApp

起動時に `~/.kodriver/kodriver.lock` を OS のファイルロックで確保し（`SingleInstanceLock`）、すでに別のインスタンスが起動している場合は何もせず終了する。
多重起動するとサーバーのポート 8080・グローバルホットキー・読み上げが競合するため。ロックはプロセス終了時に OS が解放するので、異常終了しても次回の起動を妨げない。
ロックファイルを扱えない場合は、起動を妨げずに Sentry へ記録して通常どおり起動する。

## リリースビルドの ProGuard

リリースビルド（`packageReleaseMsi` / `createReleaseDistributable`）は ProGuard で未使用クラスを除く（縮小のみ。難読化・最適化はしない）。
keep ルールは `proguard-rules.pro` にある。リフレクション・JNI・ServiceLoader・シリアライザ経由で参照されるクラスだけを残しており、
新しいリフレクション依存（JNA の Library、シリアライズ対象、ServiceLoader など）を追加したら、リリースビルドで欠けていないかこのファイルを確認すること。

<!-- MODULE-GRAPH-START -->
## Module Dependencies

![Module Graph](../../docs/graphs/app-desktopApp.svg)
<!-- MODULE-GRAPH-END -->
