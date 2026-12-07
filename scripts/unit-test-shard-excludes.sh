#!/usr/bin/env bash
# 担当外モジュールのテストタスクを外す -x 引数を出力する（引数: 担当番号 分割数）
set -euo pipefail
./gradlew :koverXmlReport --dry-run -q -PexcludeScreenshotTests=true |
  awk '{print $1}' |
  grep -E ':(test|jvmTest|testAndroidHostTest|test[A-Za-z]*UnitTest)$' |
  LC_ALL=C sort |
  awk -v shard="$1" -v count="$2" '
    { module = $0; sub(/:[^:]*$/, "", module)
      if (!(module in index_of)) index_of[module] = n++
      if (index_of[module] % count != shard) printf "-x %s ", $0 }'
