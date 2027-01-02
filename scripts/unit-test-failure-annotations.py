#!/usr/bin/env python3
"""JUnit XML から失敗テスト名を読み、GitHub Actions の error annotation として出力する。

夜間調査はジョブログを読まないため、不安定テストの特定にはこの annotation を使う。
使い方: python3 -I scripts/unit-test-failure-annotations.py [探索するディレクトリ]
"""
import pathlib
import sys
import xml.etree.ElementTree as ET

MAX_LENGTH = 200


def failed_tests(root):
    for path in sorted(pathlib.Path(root).glob("**/build/test-results/**/*.xml")):
        try:
            tree = ET.parse(path)
        except ET.ParseError:
            continue
        for case in tree.iter("testcase"):
            if case.find("failure") is not None or case.find("error") is not None:
                yield f"{case.get('classname', '')} > {case.get('name', '')}"


def main():
    root = sys.argv[1] if len(sys.argv) > 1 else "."
    for name in failed_tests(root):
        # 改行などで別のワークフローコマンドとして解釈されないようにする。
        message = name[:MAX_LENGTH].replace("%", "%25").replace("\r", "%0D").replace("\n", "%0A")
        print(f"::error title=Unit test failed::{message}")


if __name__ == "__main__":
    main()
