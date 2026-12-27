# Дистрибуция OracleFX

Релизные сборки OracleFX поставляются как self-contained app-image для
Windows x64 и Linux x64: JDK и JavaFX отдельно устанавливать не нужно,
внутри архива уже есть урезанный runtime с модулями приложения.

## Состав релиза

К каждому GitHub Release прикладываются три файла:

| Файл | Платформа | Содержимое |
|---|---|---|
| `OracleFX-<version>-windows-x64.zip` | Windows x64 | app-image `OracleFX/` с `OracleFX.exe` |
| `OracleFX-<version>-linux-x64.tar.gz` | Linux x64 | app-image `OracleFX/` с `bin/OracleFX` |
| `SHA256SUMS.txt` | все | контрольные суммы обоих архивов |

`<version>` — версия из тега релиза без префикса `v`: тег `v0.7.0` даёт
архивы `OracleFX-0.7.0-windows-x64.zip` и `OracleFX-0.7.0-linux-x64.tar.gz`.
Версия в `pom.xml` на тегированном коммите должна совпадать с тегом и быть
релизной (без `SNAPSHOT`).

### Структура архивов

Оба архива содержат одну корневую папку `OracleFX/`:

```text
# Windows
OracleFX/
  OracleFX.exe
  app/                  # .jpackage.xml, OracleFX.cfg и метаданные launcher
  runtime/              # jlink-runtime + модули и ресурсы приложения
    bin/java.exe
    lib/modules
    ...

# Linux (раскладка jpackage по умолчанию)
OracleFX/
  bin/OracleFX
  lib/
    app/                # OracleFX.cfg и метаданные launcher (или app/)
    runtime/            # jlink-runtime + модули и ресурсы (или runtime/)
      bin/java
      lib/modules
      ...
```

`app/` (или `lib/app/`) содержит конфигурацию и метаданные launcher
(например, `OracleFX.cfg` и `.jpackage.xml`). Runtime (`runtime/` или
`lib/runtime/`) —
это урезанный jlink-runtime с JavaFX, `javafx.media`, Gson, H2
(`com.h2database`) и модулем `org.fxstudy.oraclefx` вместе с ресурсами
приложения, включая музыку, SFX, все три PNG-курсора (`default.png`,
`interactive.png`, `text.png`), 10 локализованных JSON-фикстур и сид
`content/yes_no_seed.json`; модули и ресурсы находятся внутри runtime
(`lib/modules`), а не в `app/`. Бинарная база `content.mv.db` в архив не
входит: она создаётся на машине пользователя при запуске.
В Linux-архиве сохраняются исполняемые права на `bin/OracleFX` и
`runtime/bin/java`.

## Чего в релизе нет

- **Thin JAR не прикладывается.** `target/OracleFX-*.jar` требует
  установленных JDK 25 и JavaFX с нативными библиотеками и не является
  готовым способом запуска для пользователя. JAR остаётся промежуточным
  артефактом сборки (`make check`), а скрипты упаковки отклоняют архивы с
  JAR в корне `OracleFX/`.
- **Установщиков нет.** `.msi`, `.exe`-installer, `.deb` и `.rpm` в этот
  этап не входят — распространяются только portable-архивы.
- **Подписи нет.** Windows-приложение не подписано Authenticode (см. раздел
  про SmartScreen).
- **Других платформ нет.** Сборки для macOS, ARM64 и Android не
  публикуются.

## Как собирается релиз

1. **Release Please** на push в `main` создаёт релизный PR и обновляет
   `CHANGELOG.md` и версию. После мержа PR release-please создаёт тег
   (например `v0.7.0`) и GitHub Release.
2. **Владелец вручную запускает workflow `Distribution`**:
   GitHub → Actions → `Distribution` → **Run workflow** → ветка с
   workflow (обычно `main`) → поле `tag` = точный тег релиза, например
   `v0.7.0`.
3. Job `preflight` в workflow `.github/workflows/distribution.yml`
   проверяет формат тега `vX.Y.Z`, существование тега и GitHub Release.
   Затем job `build` делает checkout тега в корень проекта и отдельный
   checkout коммита workflow-файла (`github.sha`) в `ci/`, чтобы скрипты
   `ci/scripts/*` брались из версии workflow, а не из тега. Поэтому старые
   релизные теги без этих скриптов (например `v0.7.0`) можно собрать после
   того, как workflow попал в `main`. После checkout тега workflow сверяет
   commit тега и версию `pom.xml` с тегом (включая запрет `SNAPSHOT`).
4. Job `build` (матрица `windows-latest` → `windows-x64` и `ubuntu-latest` →
   `linux-x64`) ставит JDK 25 Temurin, выполняет `mvnw -B verify`
   (Spotless, тесты, JaCoCo, JAR, jlink, jpackage app-image), затем запускает
   `verify-distribution.ps1` / `verify-distribution.sh` из `ci/scripts` с
   каталогом проекта (tagged checkout): проверяются JAR, jlink-runtime,
   модули (включая `com.h2database` и `javafx.media`), все 10 локализованных
   JSON-файлов контента RU/EN, сид `content/yes_no_seed.json`, аудиоресурсы и
   три PNG-курсора app-image (`default.png`, `interactive.png`, `text.png`).
   `DistributionSmoke` также проверяет загрузку каталогов и «Да или Нет»,
   непустоту/различимость вариантов и создание/чтение H2-базы из сида во
   временном каталоге. После этого app-image
   упаковывается скриптами `scripts/package-distribution.ps1` /
   `scripts/package-distribution.sh` из `ci/scripts`. Каждый архив
   загружается как промежуточный artifact (`OracleFX-windows-x64`,
   `OracleFX-linux-x64`).
5. Job `publish` проверяет, что GitHub Release для тега уже существует,
   скачивает оба архива, формирует `SHA256SUMS.txt` в формате
   `<sha256>  <filename>` (ровно две строки, по одной на архив),
   перепроверяет суммы через `sha256sum -c` и загружает три файла в релиз
   командой `gh release upload <tag> ... --clobber`.

Автоматического запуска по событию `release` нет: release-please создаёт
события через `GITHUB_TOKEN`, поэтому сборка дистрибутива остаётся ручным
шагом. Повторный запуск `Distribution` с тем же тегом безопасен:
`--clobber` заменяет ранее загруженные ассеты в релизе, а `concurrency`
не отменяет уже идущую сборку того же тега.

### Среда сборки и совместимость

Windows-архив собирается на `windows-latest` (Windows x64), Linux-архив —
на `ubuntu-latest` (сейчас Ubuntu 24.04 x64) с JDK 25 Temurin. Linux-архив
содержит нативные библиотеки и runtime, собранные под glibc целевой системы
сборки, поэтому на более старых дистрибутивах Linux он может не запуститься.
Проверяйте Linux-архив на целевой чистой VM.

## Скачивание и проверка SHA256

Скачайте нужный архив и `SHA256SUMS.txt` со страницы GitHub Release в одну
папку. Суммы в `SHA256SUMS.txt` записаны для имён файлов без пути.

### Windows (PowerShell)

`Get-FileHash` возвращает хеш в верхнем регистре, а в `SHA256SUMS.txt` он в
нижнем, поэтому сравнивайте без учёта регистра:

```powershell
$archive = "OracleFX-0.7.0-windows-x64.zip"
$expected = (Select-String -Path .\SHA256SUMS.txt -SimpleMatch $archive).Line -split '\s+', 2 |
    Select-Object -First 1
$actual = (Get-FileHash .\OracleFX-0.7.0-windows-x64.zip -Algorithm SHA256).Hash

if ($actual -ine $expected) {
    throw "SHA256 не совпадает для $archive"
}
"OK: $actual"
```

Можно также выполнить `Get-FileHash .\OracleFX-0.7.0-windows-x64.zip -Algorithm SHA256`
и сравнить значение `Hash` с соответствующей строкой `SHA256SUMS.txt` вручную.

### Linux

Положите Linux-архив и `SHA256SUMS.txt` в один каталог. Если скачан только
Linux-архив, выполните:

```bash
sha256sum -c --ignore-missing SHA256SUMS.txt
```

Флаг `--ignore-missing` пропускает отсутствующий Windows-архив; строка
Linux-архива должна вывести `OK`. Если скачаны оба архива, подойдёт
`sha256sum -c SHA256SUMS.txt` — обе строки должны вывести `OK`:

```text
OracleFX-0.7.0-windows-x64.zip: OK
OracleFX-0.7.0-linux-x64.tar.gz: OK
```

При несовпадении суммы `sha256sum` завершится с ошибкой и покажет
`FAILED` — такой архив запускать нельзя.

## Запуск

### Windows

1. Распакуйте `OracleFX-<version>-windows-x64.zip` в любой каталог.
2. Запустите `OracleFX\OracleFX.exe`.

JDK устанавливать не нужно. Не переносите один `OracleFX.exe` без папок
`app/` и `runtime/` — приложение запускается только целиком из
распакованной папки `OracleFX/`.

### Linux

```bash
tar -xzf OracleFX-0.7.0-linux-x64.tar.gz
./OracleFX/bin/OracleFX
```

JDK устанавливать не нужно. По умолчанию jpackage на Linux кладёт runtime в
`lib/runtime`. Если архив распакован инструментом, потерявшим права на
исполнение, верните их:

```bash
chmod +x OracleFX/bin/OracleFX OracleFX/lib/runtime/bin/java
```

Если в сборке runtime лежит в `runtime/`, используйте
`OracleFX/runtime/bin/java`:

```bash
chmod +x OracleFX/bin/OracleFX OracleFX/runtime/bin/java
```

## База контента H2 и пользовательские данные

В архив не входит готовая база `content.mv.db`: при запуске приложение
создаёт или обновляет её из встроенного сида `content/yes_no_seed.json` в
пользовательской папке данных (рядом с `history.json`):

- **Windows:** `%APPDATA%\OracleFX\content.mv.db`;
- **Linux:** `$XDG_DATA_HOME/oraclefx/content.mv.db` (обычно
  `~/.local/share/oraclefx/content.mv.db`), fallback — `~/.oraclefx/content.mv.db`;
- путь можно подменить системным свойством `oraclefx.content.file` (используется
  тестами и UI-smoke).

Если файл отсутствует, повреждён, создан другой версией схемы/контента или не
читается, он безопасно пересоздаётся из сида; если папка недоступна для записи
или H2 не может открыть базу, приложение не падает и продолжает работу на
валидированном сиде в памяти. Сейчас в H2 хранится только контент «Да или
Нет»; для записи истории, H2-базы и других пользовательских данных нужна
доступная на запись папка данных пользователя. Старые записи истории без
`readingId` открываются из сохранённого снимка и не ломают историю.

## SmartScreen в Windows

Приложение пока не подписано сертификатом Authenticode, поэтому при первом
запуске Windows SmartScreen может показать предупреждение «Windows защитила
ваш компьютер» / «Unknown publisher». Это ожидаемо для неподписанной сборки.

После проверки SHA256 скачанного архива нажмите **More info** (Подробнее) →
**Run anyway** (Выполнить в любом случае). Не запускайте файл, если его
SHA256 не совпадает с `SHA256SUMS.txt` или архив скачан не со страницы
GitHub Release проекта.

## Linux: звук и GStreamer

JavaFX Media на Linux использует системный GStreamer. Для музыки и
звуковых эффектов нужны GStreamer и плагины для WAV/MP3; на Debian/Ubuntu
обычно требуются `gstreamer1.0-plugins-base` и
`gstreamer1.0-plugins-good`, а для MP3-треков может понадобиться пакет с
MP3-декодером (`gstreamer1.0-plugins-bad` или `gstreamer1.0-plugins-ugly`
в зависимости от дистрибутива). Без подходящих плагинов приложение
запускается и работает, но музыка/эффекты могут быть беззвучны.

В CI звук при smoke-проверках отключается через
`ORACLEFX_AUDIO_DISABLED=1` (или `-Doraclefx.audio.disabled=true`), поэтому
реальное воспроизведение звука на Linux автоматически не проверяется.

## Ручная проверка на чистой VM

Перед объявлением релиза проверьте оба архива на чистых виртуальных
машинах без установленного JDK:

- [ ] **Windows x64:** скачать zip и `SHA256SUMS.txt` с GitHub Release,
      проверить SHA256 через `Get-FileHash`, распаковать, запустить
      `OracleFX.exe` (при предупреждении SmartScreen — More info → Run
      anyway), убедиться, что открывается окно и первым запуском показывается
      обязательное окно знакомства с именем (без него интерфейс недоступен),
      затем работают расклад, вопрос, единое «Гадание на день» из пяти секций,
      «Да или Нет» с тремя картами и созданием `content.mv.db` в папке данных,
      сброс, «Меню», история, копирование/экспорт `.txt`, окно настроек
      (имя пользователя, язык, тема, громкости, mute, ссылки, скорость печати,
      четыре привязки кнопок гаданий, тумблеры анимаций, вариант Оракула,
      режим окна), курсоры и магические кнопки; проверить, что `text.png`
      отображается в поле вопроса и что повреждённый `content.mv.db`
      пересоздаётся из сида.
- [ ] **Linux x64:** скачать tar.gz и `SHA256SUMS.txt`, проверить
      `sha256sum -c --ignore-missing SHA256SUMS.txt`, распаковать, запустить
      `./OracleFX/bin/OracleFX`, пройти тот же базовый сценарий и проверить
      запись `content.mv.db`/`history.json` в `$XDG_DATA_HOME/oraclefx/`.
- [ ] **Linux-звук:** при установленных GStreamer-плагинах проверить
      реальное воспроизведение музыки и SFX, работу громкости, mute и смены
      темы; отдельно отметить, если звук недоступен из-за окружения VM.
- [ ] Зафиксировать версию, ОС и результат проверки в задаче/релизе.

## Локальная проверка

- `make check` — `mvnw -B verify`: Spotless, тесты, JaCoCo 80/80, сборка
  JAR, jlink и jpackage app-image (`target/installer/OracleFX`).
- `make ui-smoke` — сквозные сценарии UI без реального аудиоустройства.
- `make distribution-check` — проверяет JAR, jlink-runtime, упакованный
  app-image (включая модуль `com.h2database`, 10 JSON-фикстур, сид
  `content/yes_no_seed.json`, `DistributionSmoke` с H2) и smoke-запуск
  приложения (`ORACLEFX_AUDIO_DISABLED=1`; на Linux GUI-запуск выполняется при
  наличии `xvfb-run`).
- Локальная упаковка уже собранного app-image:
  - Windows:
    `powershell -NoProfile -ExecutionPolicy Bypass -File scripts/package-distribution.ps1 0.7.0`
  - Linux: `bash scripts/package-distribution.sh 0.7.0`

  Оба скрипта упаковки по умолчанию используют корень репозитория;
  необязательный каталог проекта можно передать вторым аргументом
  (`-ProjectRoot` в PowerShell) или через `ORACLEFX_PROJECT_ROOT`.
  `scripts/verify-distribution.*` также принимает необязательный каталог
  проекта (`-ProjectRoot` / первый аргумент или `ORACLEFX_PROJECT_ROOT`).

  Архивы появятся в `target/dist/` и проходят проверку структуры и
  исполняемых прав, но не заменяют финальную проверку workflow на реальном
  теге релиза.

## Ограничения и дальнейшие шаги

- Нет подписи Windows (Authenticode) и покупки сертификатов.
- Нет установщиков `.msi`, `.exe`-installer, `.deb`, `.rpm`.
- Нет автоматической сборки дистрибутива по событию release-please —
  только ручной `workflow_dispatch` по тегу.
- Нет авто-обновления и сборок под macOS/ARM64/Android.
- Не публикуются thin JAR и developer-сборки.
