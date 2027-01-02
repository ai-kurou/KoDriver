#!/usr/bin/env bash
# 夜間調査から GitHub API を読み取るためのラッパー。
# 許可ルールで `gh api` を直接許可すると -f / -X などで書き込みもできてしまうため、
# 対象のエンドポイントと引数を限定し、常に GET で実行する。
# 使い方: ./scripts/gh-readonly-api.sh <エンドポイント> [--paginate] [--jq <式>]
set -euo pipefail

reject() {
  echo "gh-readonly-api: $*" >&2
  exit 2
}

[ "$#" -ge 1 ] || reject "エンドポイントを指定してください。"
endpoint="$1"
shift

pattern='^repos/[A-Za-z0-9_.-]+/[A-Za-z0-9_.-]+/(actions/runs|security-advisories)(/[A-Za-z0-9_-]+)*([?][A-Za-z0-9_.=&-]*)?$'
# 失敗テスト名を読むため、ジョブ（check-run）の annotation だけは追加で許可する。ジョブログは許可しない。
annotations_pattern='^repos/[A-Za-z0-9_.-]+/[A-Za-z0-9_.-]+/check-runs/[0-9]+/annotations([?][A-Za-z0-9_.=&-]*)?$'
printf '%s' "${endpoint}" | grep -Eq -e "${pattern}" -e "${annotations_pattern}" || reject "許可していないエンドポイントです: ${endpoint}"
# grep は行単位で判定するため、改行を含む値は先に拒否する。
[[ "${endpoint}" != *$'\n'* ]] || reject "許可していないエンドポイントです。"
# actions/runs 配下にもログ取得（.../logs）があるため、ログは明示的に拒否する。
case "${endpoint}" in
  */logs | */logs/* | */logs\?*) reject "ログの取得は許可していません: ${endpoint}" ;;
esac
[[ "${endpoint}" != *..* ]] || reject "許可していないエンドポイントです: ${endpoint}"

args=(--method GET "${endpoint}")
while [ "$#" -gt 0 ]; do
  case "$1" in
    --paginate)
      args+=(--paginate)
      shift
      ;;
    --jq)
      [ "$#" -ge 2 ] || reject "--jq の式がありません。"
      # jq の env / $ENV は環境変数を読めるため拒否する。
      [[ ! "$2" =~ (^|[^A-Za-z0-9_.])(env|ENV)($|[^A-Za-z0-9_]) ]] || reject "--jq で env は使えません。"
      args+=(--jq "$2")
      shift 2
      ;;
    *) reject "許可していない引数です: $1" ;;
  esac
done

exec gh api "${args[@]}"
