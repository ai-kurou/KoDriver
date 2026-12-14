# :feature:other-support-detail

その他画面の開発支援（Ko-fi）詳細を扱う feature モジュール。項目はデスクトップ・Android の一覧に表示する。

## 主要なファイルの役割

- `OtherSupportDetailPane.kt`: 支援の案内と、Ko-fi のページを開くボタンを表示するUI。
- `composeResources/drawable/`: [Ko-fi 公式のブランド素材](https://more.ko-fi.com/brand-assets)を PNG に変換・縮小したカップ画像。色や形は加工しない。支援ボタンは `:core:designsystem` の `KofiSupportButton` を使う。

<!-- MODULE-GRAPH-START -->
## Module Dependencies

![Module Graph](../../docs/graphs/feature-other-support-detail.svg)
<!-- MODULE-GRAPH-END -->
