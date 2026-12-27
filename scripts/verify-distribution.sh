#!/usr/bin/env bash
set -euo pipefail

if [ "$#" -gt 1 ]; then
  echo "Использование: $0 [project-root]" >&2
  exit 1
fi

script_dir="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
project_root="${1:-${ORACLEFX_PROJECT_ROOT:-$script_dir/..}}"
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

jar_file="$(ls -t target/OracleFX-*.jar | grep -v '/original-' | head -n 1)"
if [ -z "$jar_file" ]; then
  echo "JAR не найден в target; сначала выполните make check" >&2
  exit 1
fi

module_description="$(jar --describe-module --file "$jar_file")"
echo "$module_description" | grep -q "org.fxstudy.oraclefx"
echo "$module_description" | grep -q "com.google.gson"
echo "$module_description" | grep -q "requires com.h2database"
echo "$module_description" | grep -q "requires javafx.media"
if echo "$module_description" | grep -q "requires java\\.desktop"; then
  echo "Дескриптор модуля не должен требовать java.desktop:" >&2
  echo "$module_description" >&2
  exit 1
fi

entries="$(jar tf "$jar_file")"
required=(
  "module-info.class"
  "org/fxstudy/oraclefx/fixtures/ru/cards.json"
  "org/fxstudy/oraclefx/fixtures/en/cards.json"
  "org/fxstudy/oraclefx/fixtures/ru/predictions/question.json"
  "org/fxstudy/oraclefx/fixtures/en/predictions/question.json"
  "org/fxstudy/oraclefx/fixtures/ru/predictions/full-one.json"
  "org/fxstudy/oraclefx/fixtures/en/predictions/full-one.json"
  "org/fxstudy/oraclefx/fixtures/ru/predictions/major-one.json"
  "org/fxstudy/oraclefx/fixtures/en/predictions/major-one.json"
  "org/fxstudy/oraclefx/fixtures/ru/predictions/three-card.json"
  "org/fxstudy/oraclefx/fixtures/en/predictions/three-card.json"
  "org/fxstudy/oraclefx/fixtures/ru/text/oracle.json"
  "org/fxstudy/oraclefx/fixtures/en/text/oracle.json"
  "org/fxstudy/oraclefx/content/yes_no_seed.json"
  "org/fxstudy/oraclefx/messages.properties"
  "org/fxstudy/oraclefx/messages_en.properties"
  "org/fxstudy/oraclefx/fonts/PT_Serif-Web-Regular.ttf"
  "org/fxstudy/oraclefx/fonts/PT_Serif-Web-Bold.ttf"
  "org/fxstudy/oraclefx/fonts/PT_Serif-Web-Italic.ttf"
  "org/fxstudy/oraclefx/fonts/PT_Serif-Web-BoldItalic.ttf"
  "org/fxstudy/oraclefx/fonts/OFL.txt"
  "org/fxstudy/oraclefx/hello-view.fxml"
  "org/fxstudy/oraclefx/styles/Styles.css"
  "org/fxstudy/oraclefx/styles/Theme.css"
  "org/fxstudy/oraclefx/music/AUTHORS.md"
  "org/fxstudy/oraclefx/music/Nocturnal-Ritual.mp3"
  "org/fxstudy/oraclefx/music/Nocturnal-Ritual-2.mp3"
  "org/fxstudy/oraclefx/music/Fortune-Tellers-Chamber.mp3"
  "org/fxstudy/oraclefx/music/Fortune-Tellers-Chamber-2.mp3"
  "org/fxstudy/oraclefx/sfx/AUTHORS.md"
  "org/fxstudy/oraclefx/sfx/ui/ui-click.wav"
  "org/fxstudy/oraclefx/sfx/ui/reset.wav"
  "org/fxstudy/oraclefx/sfx/cardSound/card-drop.wav"
  "org/fxstudy/oraclefx/sfx/cardSound/card-pick.wav"
  "org/fxstudy/oraclefx/sfx/cardSound/card-flip.wav"
  "org/fxstudy/oraclefx/sfx/cardSound/card-flip-2.wav"
  "org/fxstudy/oraclefx/sfx/cardSound/card-shuffle.wav"
  "org/fxstudy/oraclefx/sfx/prediction/prediction-reveal.wav"
  "org/fxstudy/oraclefx/sfx/oracle/oracle-voice.wav"
  "org/fxstudy/oraclefx/sfx/oracle/oracle-blip.wav"
  "org/fxstudy/oraclefx/cursors/default.png"
  "org/fxstudy/oraclefx/cursors/interactive.png"
  "org/fxstudy/oraclefx/cursors/text.png"
  "org/fxstudy/oraclefx/cards/README.md"
)
for entry in "${required[@]}"; do
  if ! echo "$entries" | grep -qxF "$entry"; then
    echo "В JAR отсутствует $entry" >&2
    exit 1
  fi
done
for ((card_id = 0; card_id < 78; card_id++)); do
  entry="$(printf 'org/fxstudy/oraclefx/cards/card-%02d.png' "$card_id")"
  if ! echo "$entries" | grep -qxF "$entry"; then
    echo "В JAR отсутствует PNG-ассет карты: $entry" >&2
    exit 1
  fi
done

jlink_java="target/OracleFX/bin/java"
if [ ! -x "$jlink_java" ]; then
  echo "Не найден jlink-образ: $jlink_java" >&2
  exit 1
fi
if ! "$jlink_java" --list-modules | grep -q "com.google.gson"; then
  echo "В jlink-образе нет модуля com.google.gson" >&2
  exit 1
fi
if ! "$jlink_java" --list-modules | grep -q "com.h2database"; then
  echo "В jlink-образе нет модуля com.h2database" >&2
  exit 1
fi
if ! "$jlink_java" --list-modules | grep -q "javafx.media"; then
  echo "В jlink-образе нет модуля javafx.media" >&2
  exit 1
fi

gson="$(find "$HOME/.m2/repository/com/google/code/gson/gson" -name 'gson-*.jar' ! -name '*-sources.jar' ! -name '*-javadoc.jar' | sort -V | tail -n 1)"
if [ -z "$gson" ]; then
  echo "Не найден Gson в локальном Maven-репозитории" >&2
  exit 1
fi
h2_jar="$(find "$HOME/.m2/repository/com/h2database/h2" -name 'h2-*.jar' ! -name '*-sources.jar' ! -name '*-javadoc.jar' | sort -V | tail -n 1)"
if [ -z "$h2_jar" ]; then
  echo "Не найден H2 в локальном Maven-репозитории" >&2
  exit 1
fi
java -cp "$jar_file:$gson:$h2_jar" org.fxstudy.oraclefx.utils.DistributionSmoke

packaged_runtime_java=""
for candidate in "target/installer/OracleFX/runtime/bin/java" "target/installer/OracleFX/lib/runtime/bin/java"; do
  if [ -x "$candidate" ]; then
    packaged_runtime_java="$candidate"
    break
  fi
done
if [ -z "$packaged_runtime_java" ]; then
  echo "Не найден runtime упакованного приложения" >&2
  exit 1
fi
packaged_modules="$("$packaged_runtime_java" --list-modules)"
if ! echo "$packaged_modules" | grep -q "javafx.media"; then
  echo "В runtime упакованного приложения нет модуля javafx.media" >&2
  exit 1
fi
if ! echo "$packaged_modules" | grep -q "com.h2database"; then
  echo "В runtime упакованного приложения нет модуля com.h2database" >&2
  exit 1
fi
if ! echo "$packaged_modules" | grep -q "org.fxstudy.oraclefx"; then
  echo "В runtime упакованного приложения нет модуля org.fxstudy.oraclefx" >&2
  exit 1
fi
"$packaged_runtime_java" -m org.fxstudy.oraclefx/org.fxstudy.oraclefx.utils.DistributionSmoke

app="target/installer/OracleFX/bin/OracleFX"
if [ -x "$app" ]; then
  mkdir -p target/dist-check
  if command -v xvfb-run >/dev/null; then
    set +e
    ORACLEFX_AUDIO_DISABLED=1 timeout 12s xvfb-run -a "$app" >target/dist-check/app-out.log 2>target/dist-check/app-err.log
    code=$?
    set -e
    if [ "$code" -ne 124 ]; then
      echo "Упакованное приложение не прошло smoke-запуск (exit $code)" >&2
      cat target/dist-check/app-err.log >&2 || true
      exit 1
    fi
    if grep -qE "Exception in thread|Caused by:|java\.lang\.[A-Za-z]+Exception" target/dist-check/app-err.log; then
      echo "В stderr упакованного приложения есть ошибки:" >&2
      cat target/dist-check/app-err.log >&2
      exit 1
    fi
  else
    echo "xvfb-run не найден — GUI smoke-запуск пропущен"
  fi
fi

echo "Distribution smoke OK: $jar_file, jlink и упакованное приложение"
