# :feature:other-help-detail

その他画面の「設定方法・ヘルプ」詳細を扱う feature モジュール。項目はデスクトップ・Android の一覧の「情報」セクション先頭に表示する。

## 主要なファイルの役割

- `OtherHelpDetailPane.kt`: セットアップ手順ドキュメントへのリンクカードを、やりたいこと別（インストール／接続・操作）に並べるUI。タップすると GitHub 上の `docs/*.md`（main 固定）をブラウザで開く。
- `HelpLinks.kt`: リンク一覧の定義。Windows 専用のカード（Windows 版のインストール・ホットキー設定）は Android では表示しない。リンクを足すときはここと `strings.xml` を更新する。

<!-- MODULE-GRAPH-START -->
## Module Dependencies

![Module Graph](../../docs/graphs/feature-other-help-detail.svg)
<!-- MODULE-GRAPH-END -->
