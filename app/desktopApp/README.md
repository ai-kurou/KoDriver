# desktopApp

起動時に `~/.kodriver/kodriver.lock` を OS のファイルロックで確保し（`SingleInstanceLock`）、すでに別のインスタンスが起動している場合は何もせず終了する。
多重起動するとサーバーのポート 8080・グローバルホットキー・読み上げが競合するため。ロックはプロセス終了時に OS が解放するので、異常終了しても次回の起動を妨げない。
ロックファイルを扱えない場合は、起動を妨げずに Sentry へ記録して通常どおり起動する。

<!-- MODULE-GRAPH-START -->
## Module Dependencies

![Module Graph](../../docs/graphs/app-desktopApp.svg)
<!-- MODULE-GRAPH-END -->
