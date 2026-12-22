# Стек и правила проекта

## Стек

- **Java 25 (LTS)** — `--release 25`.
- **JavaFX 25.0.5.1 (LTS)** — `javafx-controls`, `javafx-fxml`.
- **Maven + обёртка** (`mvnw` / `mvnw.cmd`).
- **Spotless** (`com.diffplug.spotless:spotless-maven-plugin`) — конфигурация
  princeOfSpace: пробелы, размер отступа 4, длина строки 120, `BALANCED`,
  `closingParenOnNewLine`, `trailingCommas`, `javaLanguageLevel 25`,
  `importOrder`, `removeUnusedImports`, `expandWildcardImports`,
  `forbidModuleImports`, `shortenFullyQualifiedTypes`, `replaceStaticImports`,
  `cleanthat`, `tableTestFormatter`, `formatAnnotations`.
- **JaCoCo** — минимум 80% по LINE и BRANCH; из проверки исключены пакеты
  `ui`, `launcher`, `controller` и `utils` (генерируемые инструменты проверки).
- **SonarCloud** — `projectKey=NeoEmo_OracleFX`, `organization=neoemo`,
  анализ только из CI, токен в секрете `SONAR_TOKEN`; Automatic Analysis
  выключен; `sonar.coverage.exclusions` повторяет исключения JaCoCo
  (`ui`, `launcher`, `controller`, `utils`), `sonar.cpd.exclusions` исключает `ui`.
- **mise + Makefile** — фасад команд: `format`, `check`, `test`, `package`,
  `clean`, `preview`, `ui-smoke`, `distribution-check`.
- **Версии и релизы** — SemVer в `pom.xml` (базовая `0.4.0`), релизные PR и
  `CHANGELOG.md` создаёт release-please; версия установщика берётся из версии
  проекта.
- **Зависимости** — Dependabot для Maven и GitHub Actions с conventional-префиксами
  `build(deps)` и `ci(deps)`.

## Раскладка ресурсов

- `src/main/resources/org/fxstudy/oraclefx/fixtures/` — JSON-контент:
  `cards.json` и разбитые по режимам файлы в `predictions/`, текст Оракула
  в `text/`; старые постраничные фикстуры удалены.
- `src/main/resources/org/fxstudy/oraclefx/messages.properties` — пользовательские строки.
- `src/main/resources/org/fxstudy/oraclefx/styles/` — CSS.
- `src/main/resources/org/fxstudy/oraclefx/fonts/` — шрифты, подключаемые
  через CSS.
- `hello-view.fxml` — рядом с пакетом.
- `tarot-preview/` обновляется командой `make preview`; UI-сценарии
  проверяются `make ui-smoke`, дистрибутив — `make distribution-check`.

## Правила кода

- Не тянем Lombok и DI-фреймворки.
- Каждый именованный тип (`class`, `record`, `enum`, `interface`) — в
  отдельном файле; вложенных именованных типов в production-коде нет.
- Лямбды и анонимные классы допустимы.
- Служебные типы UI — в неэкспортируемом пакете `org.fxstudy.oraclefx.ui.internal`.
- Шрифты бандлим в `fonts` и подключаем через CSS, не системными именами.
