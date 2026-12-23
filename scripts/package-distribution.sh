#!/usr/bin/env bash
set -euo pipefail

if [ "$#" -lt 1 ] || [ "$#" -gt 2 ]; then
  echo "Использование: $0 <version> [project-root]" >&2
  exit 1
fi

version="$1"
script_dir="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
project_root="${2:-${ORACLEFX_PROJECT_ROOT:-$script_dir/..}}"
if [ ! -d "$project_root" ]; then
  echo "Каталог проекта не найден: $project_root" >&2
  exit 1
fi
project_root="$(cd "$project_root" && pwd)"
if [ ! -f "$project_root/pom.xml" ]; then
  echo "В каталоге проекта нет pom.xml: $project_root" >&2
  exit 1
fi
cd "$project_root"

if ! [[ "$version" =~ ^[0-9]+\.[0-9]+\.[0-9]+$ ]]; then
  echo "Версия должна иметь вид X.Y.Z, получено: $version" >&2
  exit 1
fi

app_image="target/installer/OracleFX"
launcher="$app_image/bin/OracleFX"
if [ ! -x "$launcher" ]; then
  echo "Не найден launcher Linux app-image: $launcher" >&2
  exit 1
fi

runtime_dir=""
for candidate in "$app_image/lib/runtime" "$app_image/runtime"; do
  if [ -d "$candidate" ]; then
    runtime_dir="$candidate"
    break
  fi
done
if [ -z "$runtime_dir" ]; then
  echo "Не найден runtime Linux app-image в $app_image" >&2
  exit 1
fi
if [ ! -x "$runtime_dir/bin/java" ]; then
  echo "Не найден исполняемый runtime: $runtime_dir/bin/java" >&2
  exit 1
fi
if [ ! -f "$runtime_dir/lib/modules" ]; then
  echo "Не найден образ модулей runtime: $runtime_dir/lib/modules" >&2
  exit 1
fi

app_dir=""
for candidate in "$app_image/lib/app" "$app_image/app"; do
  if [ -d "$candidate" ]; then
    app_dir="$candidate"
    break
  fi
done
if [ -z "$app_dir" ]; then
  echo "Не найден каталог app Linux app-image в $app_image" >&2
  exit 1
fi

mkdir -p target/dist
archive="target/dist/OracleFX-${version}-linux-x64.tar.gz"
rm -f "$archive"
tar -czf "$archive" -C target/installer OracleFX

runtime_rel="${runtime_dir#"$app_image"/}"
app_rel="${app_dir#"$app_image"/}"
entries_file="target/dist/linux-x64-entries.txt"
tar -tzf "$archive" > "$entries_file"

if [ ! -s "$entries_file" ]; then
  echo "Архив пуст: $archive" >&2
  exit 1
fi
if grep -qv '^OracleFX/' "$entries_file"; then
  echo "В архиве есть записи вне папки OracleFX/:" >&2
  grep -v '^OracleFX/' "$entries_file" >&2
  exit 1
fi
if grep -Eq '(^|/)target/' "$entries_file"; then
  echo "В архив попал target-мусор" >&2
  exit 1
fi
if grep -Eq '^OracleFX/[^/]+\.jar$' "$entries_file"; then
  echo "В архив попал thin JAR" >&2
  exit 1
fi

required_entries=(
  "OracleFX/bin/OracleFX"
  "OracleFX/${runtime_rel}/bin/java"
  "OracleFX/${runtime_rel}/lib/modules"
)
for entry in "${required_entries[@]}"; do
  if ! grep -qxF "$entry" "$entries_file"; then
    echo "В архиве отсутствует обязательный файл: $entry" >&2
    exit 1
  fi
done
if ! grep -q "^OracleFX/${app_rel}/" "$entries_file"; then
  echo "В архиве отсутствует папка OracleFX/${app_rel}/" >&2
  exit 1
fi

modes="$(tar -tvzf "$archive" | awk -v launcher="OracleFX/bin/OracleFX" -v java="OracleFX/${runtime_rel}/bin/java" '
    $NF == launcher { launcher_mode = $1 }
    $NF == java { java_mode = $1 }
    END { print launcher_mode; print java_mode }
')"
launcher_mode="$(echo "$modes" | sed -n '1p')"
java_mode="$(echo "$modes" | sed -n '2p')"
if [[ "$launcher_mode" != -rwx* ]]; then
  echo "Launcher потерял исполняемые права: ${launcher_mode:-<нет записи>}" >&2
  exit 1
fi
if [[ "$java_mode" != -rwx* ]]; then
  echo "Runtime java потерял исполняемые права: ${java_mode:-<нет записи>}" >&2
  exit 1
fi

rm -f "$entries_file"
echo "Архив создан: $archive"
