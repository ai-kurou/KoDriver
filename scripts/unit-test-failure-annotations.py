#!/usr/bin/env python3
"""JUnit XML から失敗テスト名を読み、GitHub Actions の error annotation として出力する。

夜間調査はジョブログを読まないため、不安定テストの特定にはこの annotation を使う。
使い方: python3 -I scripts/unit-test-failure-annotations.py [探索するディレクトリ]
"""
import pathlib
import sys
# 解析するのは同じジョブの Gradle が生成した JUnit XML だけで、テスト名はエスケープされるため、
# 依存を追加して defusedxml にはしない。
import xml.etree.ElementTree as ET  # nosec B405 # nosemgrep

MAX_LENGTH = 200
# GitHub は1ステップあたりの error annotation を10件までしか残さない。
MAX_ANNOTATIONS = 10


def failed_tests(root):
    for path in sorted(pathlib.Path(root).glob("**/build/test-results/**/*.xml")):
        try:
            tree = ET.parse(path)  # nosec B314 # nosemgrep
        except ET.ParseError:
            yield f"解析できないテストレポート: {path.name}"
            continue
        for case in tree.iter("testcase"):
            if case.find("failure") is not None or case.find("error") is not None:
                yield f"{case.get('classname', '')} > {case.get('name', '')}"


def main():
    root = sys.argv[1] if len(sys.argv) > 1 else "."
    names = list(failed_tests(root))
    if len(names) > MAX_ANNOTATIONS:
        # 上限を超えた分は黙って捨てられるため、最後の1件で省略を知らせる。
        omitted = len(names) - (MAX_ANNOTATIONS - 1)
        names = names[: MAX_ANNOTATIONS - 1] + [f"ほか {omitted} 件"]
    for name in names:
        # 改行などで別のワークフローコマンドとして解釈されないようにする。
        message = name[:MAX_LENGTH].replace("%", "%25").replace("\r", "%0D").replace("\n", "%0A")
        print(f"::error title=Unit test failed::{message}")


if __name__ == "__main__":
    main()
