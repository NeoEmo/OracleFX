# Стек и правила проекта

## Стек

### Платформа и UI

- **Java 25 (LTS)** — `--release 25`.
- **JavaFX 25.0.5.1 (LTS)** — модули `javafx-controls` и `javafx-fxml`.
- **Maven + обёртка** (`mvnw` / `mvnw.cmd`).

### Сборка и автоматизация

- **mise + Makefile** — фасад команд: `format`, `check`, `test`, `package`,
  `clean`, `preview`, `ui-smoke`, `distribution-check`.
- **Spotless** (`com.diffplug.spotless:spotless-maven-plugin`) — форматирование
  Java-кода: пробелы, размер отступа 4, длина строки 120, `BALANCED`,
  `closingParenOnNewLine`, `trailingCommas`, `javaLanguageLevel 25`,
  `importOrder`, `removeUnusedImports`, `expandWildcardImports`,
  `forbidModuleImports`, `shortenFullyQualifiedTypes`, `replaceStaticImports`,
  `cleanthat`, `tableTestFormatter`, `formatAnnotations`.
- **Версии и релизы** — SemVer в `pom.xml` (базовая `0.4.0`), релизные PR и
  `CHANGELOG.md` создаёт release-please; версия установщика берётся из версии
  проекта.

### Тесты, качество и зависимости

- **JUnit Jupiter** — модульные тесты логики.
- **JaCoCo** — минимум 80% по LINE и BRANCH; из проверки исключены пакеты
  `ui`, `launcher`, `controller` и `utils`.
- **SonarCloud** — `projectKey=NeoEmo_OracleFX`, `organization=neoemo`,
  анализ только из CI, токен в секрете `SONAR_TOKEN`; Automatic Analysis
  выключен; `sonar.coverage.exclusions` повторяет исключения JaCoCo
  (`ui`, `launcher`, `controller`, `utils`), `sonar.cpd.exclusions` исключает `ui`.
- **Dependabot** — обновления Maven-зависимостей и GitHub Actions с
  conventional-префиксами `build(deps)` и `ci(deps)`.

Сторонние библиотеки и их версии описаны в [docs/libraries.md](libraries.md).

## Раскладка ресурсов

- `src/main/resources/org/fxstudy/oraclefx/fixtures/` — JSON-контент:
  `cards.json` и разбитые по режимам файлы в `predictions/`, текст Оракула
  в `text/`; старые постраничные фикстуры удалены.
- `src/main/resources/org/fxstudy/oraclefx/messages.properties` — пользовательские строки.
- `src/main/resources/org/fxstudy/oraclefx/styles/` — CSS.
- `src/main/resources/org/fxstudy/oraclefx/fonts/` — шрифты, подключаемые
  через CSS.
- `src/main/resources/org/fxstudy/oraclefx/hello-view.fxml` — FXML-разметка окна.
- `tarot-preview/` обновляется командой `make preview`; UI-сценарии
  проверяются `make ui-smoke`, дистрибутив — `make distribution-check`.

## Структура пакетов

- `org.fxstudy.oraclefx.logic.model.card` — модель карт.
- `org.fxstudy.oraclefx.logic.model.deck` — виды колод.
- `org.fxstudy.oraclefx.logic.model.prediction` — модели предсказаний.
- `org.fxstudy.oraclefx.logic.service` — загрузка контента, каталог и сервисы.
- `org.fxstudy.oraclefx.controller` — связка UI и логики.
- `org.fxstudy.oraclefx.ui` — публичные JavaFX-компоненты.
- `org.fxstudy.oraclefx.ui.internal.art` — отрисовка карт: фасад
  `TarotCardRenderer`, `CardFaceRenderer`, `CardBackRenderer`, палитра
  `CardPalette`, шрифты `CardFonts`, геометрия `CardGeometry`, визуальные
  метаданные `CardVisuals` и примитивы `CardDrawingPrimitives`; `art.major`
  и `art.minor` — отдельные иллюстрации старших и младших арканов.
- `org.fxstudy.oraclefx.ui.internal.oracle` — палитра, метрики, примитивы,
  рендереры сцены Оракула и модель анимации (`OracleAnimationState`, `OraclePose`).
- `org.fxstudy.oraclefx.utils` — генерация превью, UI-smoke и
  distribution-smoke; входит в модуль `org.fxstudy.oraclefx`, но не
  экспортируется другим модулям, исключён из JaCoCo/Sonar coverage и не требует
  `java.desktop`.

## Правила кода

- Не тянем Lombok и DI-фреймворки.
- Каждый именованный тип (`class`, `record`, `enum`, `interface`) — в
  отдельном файле; вложенных именованных типов в production-коде нет.
- Лямбды и анонимные классы допустимы.
- Служебные типы UI — в неэкспортируемом пакете `org.fxstudy.oraclefx.ui.internal`
  и его подпакетах.
- Шрифты бандлим в `fonts` и подключаем через CSS, не системными именами.
- Production-код не должен зависеть от `java.desktop` (AWT/ImageIO);
  изображения и превью рисуются средствами JavaFX и кодируются без AWT.
- Именование, уровни абстракции и магические числа — по
  [ADR 0004](adr/0004-mental-programming-and-naming.md).
