# Стек и правила проекта

## Стек

### Платформа и UI

- **Java 25 (LTS)** — `--release 25`.
- **JavaFX 25.0.5.1 (LTS)** — модули `javafx-controls`, `javafx-fxml` и
  `javafx-media`; `java.prefs` используется для сохранения языка интерфейса,
  настроек звука (включая речь Оракула), настроек графики (частицы, анимации
  карт, анимация Оракула, левитация магических кнопок, плавная прокрутка,
  вариант Оракула, режим окна, интерактивные объекты, фоновые события,
  видимость и размер магических кнопок), раскладки клавиш и настроек
  приложения (`ApplicationSettings`: скорость печати, имя пользователя,
  привязки четырёх кнопок гаданий и активная колода; активная колода
  восстанавливается в `ReadingFlowCoordinator`). История гаданий хранится
  отдельно — в
  версионированном JSON-файле `history.json` в пользовательской папке данных
  приложения (`ApplicationDataDirectory`), а не в `Preferences`; там же рядом
  лежит файловая база H2 `content.mv.db` для контента «Да или Нет».
- **H2 Database 2.4.240** (`com.h2database:h2`) — встроенная локальная
  файловая БД для контента «Да или Нет» (`content.mv.db` в пользовательской
  папке данных приложения). База создаётся/обновляется из версионированного
  JSON-сида `content/yes_no_seed.json`; бинарный файл БД в репозиторий не
  входит. Модуль `com.h2database` получает дескриптор через Moditect и входит
  в jlink-образ и упакованное приложение.
- **Локальное логирование** — собственный сервис
  `logic.service.logging` без новых зависимостей и сети: UTF-8-файл
  `logs/oraclefx.log` в пользовательской папке данных с ротацией
  5 МБ × 3 архива, override `oraclefx.log.file`, форматом
  `ISO-8601 timestamp LEVEL [component] message` и stacktrace для WARN/ERROR;
  матрица событий, приватность (redacted-ошибки без имени пользователя,
  вопроса, предсказаний, карт и буфера обмена) и отказ файла (один раз в
  stderr, приложение продолжает работу) описаны в
  [docs/logging.md](logging.md).
- **Maven + обёртка** (`mvnw` / `mvnw.cmd`).

### Сборка и автоматизация

- **mise + Makefile** — фасад команд: `format`, `check`, `test`, `package`,
  `clean`, `preview`, `ui-smoke`, `full-smoke`, `distribution-check`.
- **Spotless** (`com.diffplug.spotless:spotless-maven-plugin`) — форматирование
  Java-кода: пробелы, размер отступа 4, длина строки 120, `BALANCED`,
  `closingParenOnNewLine`, `trailingCommas`, `javaLanguageLevel 25`,
  `importOrder`, `removeUnusedImports`, `expandWildcardImports`,
  `forbidModuleImports`, `shortenFullyQualifiedTypes`, `replaceStaticImports`,
  `cleanthat`, `tableTestFormatter`, `formatAnnotations`.
- **Moditect Maven Plugin 1.3.0.Final** — добавляет H2 дескриптор модуля
  `com.h2database` (`requires java.logging`, `requires java.sql`, экспорт
  `org.h2`/`org.h2.api`, провайдер `java.sql.Driver`) в
  `target/module-path` и собирает jlink-образ `target/OracleFX` из модуля
  `org.fxstudy.oraclefx`, H2 и остальных runtime-зависимостей.
- **Maven Dependency Plugin 3.11.0** — копирует runtime-зависимости для
  jlink-образа в `target/jlink-deps`, исключая H2 (она поставляется из
  модульного пути Moditect).
- **Версии и релизы** — SemVer в `pom.xml`; релизные PR и `CHANGELOG.md`
  создаёт release-please, версия установщика берётся из версии проекта.
  Сборка релизных архивов, проверка SHA256 и требования к запуску описаны в
  [docs/distribution.md](distribution.md). Политика версий:
  - **patch** (последняя цифра) — исправления и полировка без `feat`-коммитов;
    release-please двигает последнюю цифру автоматически;
  - **minor** — новый этап или пользовательская фича с `feat:`-коммитом;
  - **major** — только осознанный релиз `1.0.0` с готовым дистрибутивом.
  В `release-please-config.json` и `.release-please-manifest.json` нельзя
  оставлять `release-as`; footer `Release-As:` в коммите допустим только как
  осознанное исключение для конкретного релиза. Текущая ветка/PR этапа не
  меняет версию вручную.

### Тесты, качество и зависимости

- **JUnit Jupiter** — модульные тесты логики.
- **JaCoCo** — минимум 80% по LINE и BRANCH; из проверки исключены пакеты
  `ui`, `launcher`, `controller`, `utils`, `engine.pipe` (генерация ассетов
  не является рантайм-слоем приложения) и `module-info`.
- **SonarCloud** — `projectKey=NeoEmo_OracleFX`, `organization=neoemo`,
  анализ только из CI, токен в секрете `SONAR_TOKEN`; Automatic Analysis
  выключен; `sonar.coverage.exclusions` повторяет исключения JaCoCo
  (`ui`, `launcher`, `controller`, `utils`, `engine.pipe`, `module-info`),
  `sonar.cpd.exclusions` исключает `ui`.
- **Dependabot** — обновления Maven-зависимостей и GitHub Actions с
  conventional-префиксами `build(deps)` и `ci(deps)`.

Сторонние библиотеки и их версии описаны в [docs/libraries.md](libraries.md).

## Раскладка ресурсов

Пути к ресурсам в Java-коде централизованы в
`org.fxstudy.oraclefx.resources.ResourcePaths`: FXML-разметка, CSS-стили,
корни фикстур и H2-сида (`CONTENT_DIRECTORY`, `YES_NO_SEED`), шрифтов, музыки,
SFX, курсоров и PNG-карт, а также имя bundle сообщений. Ниже — фактическая
раскладка файлов.

- `src/main/resources/org/fxstudy/oraclefx/fixtures/` — симметричные
  языковые каталоги `ru/` и `en/` (по 5 JSON-файлов каждый): `cards.json`,
  `predictions/daily.json`, `predictions/question.json`,
  `predictions/three-card.json` и `text/oracle.json`; старые постраничные
  фикстуры, общий корень без языка и прежние раздельные дневные
  `full-one.json`/`major-one.json` удалены. Схема: `cards.json` — `{id, name}`
  для 78 карт; `predictions/daily.json` — `{id, variants: [{energy, attention,
  advice, possibilities, lesson}, ...]}` для всех 78 карт (три согласованных
  непустых различимых варианта из пяти чистых текстовых полей без служебных
  префиксов; для старших арканов используется подмножество id 0–21);
  `predictions/question.json` — `{id, variants: [3 строки]}` для 78 карт;
  `predictions/three-card.json` — `{id, past: [3], present: [3], future: [3]}`
  для 78 карт. `text/oracle.json` — массивы по 3 варианта для `welcome`
  (поддерживает плейсхолдер `{name}`), `intro`, `drawPrompt`, `pastPrompt`,
  `presentPrompt`, `futurePrompt` и `reshufflePhrase`; фиксированные
  `pastLabel`, `presentLabel`, `futureLabel` остаются строками. Каждая
  динамическая запись содержит ровно три непустых варианта, id полны и
  уникальны; загрузчик и каталог падают при нарушении контракта. Все 10 файлов
  входят в JAR, jlink-образ и упакованное приложение; их наличие и читаемость
  проверяют `DistributionSmoke` и `make distribution-check`.
- `src/main/resources/org/fxstudy/oraclefx/content/yes_no_seed.json` —
  версионированный JSON-сид «Да или Нет» (`schemaVersion: 1`,
  `contentVersion: 2`): локализованные RU/EN подписи блоков (`yes`, `no`,
  `outcomeLine` с `{verdict}`, `recommendation`), шаблоны пяти классов итога
  (`YES`, `PROBABLY_YES`, `UNCLEAR`, `PROBABLY_NO`, `NO` с `label` и
  `template` с `{fragments}`) и по 78 карт с `id`, полярностью `-1`/`0`/`1` и
  тремя содержательно различными непустыми вариантами
  `yes`/`no`/`recommendation` (смысловая часть после двоеточия у трёх
  вариантов одной позиции не повторяется — простой перестановкой префикса
  регрессия не проходит валидацию).
  Единственный источник для H2-базы `content.mv.db`: база создаётся в
  пользовательской папке данных при первом запуске (этап подготовки «каталоги
  контента») или первом обращении к «Да или Нет», пересоздаётся из сида при
  отсутствии, повреждении или смене `schemaVersion`/`contentVersion`, а при
  невозможности записи приложение работает на валидированном сиде в памяти.
  Путь к файлу БД можно подменить системным свойством
  `oraclefx.content.file` (используется UI-smoke и тестами); сам бинарный
  `*.mv.db` не коммитится (`.gitignore`). Сид входит в JAR, jlink-образ и
  упакованное приложение; его наличие, загрузку и пересоздание H2 проверяют
  `DistributionSmoke` и `make distribution-check`.
- `src/main/resources/org/fxstudy/oraclefx/messages.properties` и
  `messages_en.properties` — пользовательские строки интерфейса для RU и EN
  (включая окно знакомства, имя пользователя, подписи четырёх кнопок гаданий,
  названия гаданий и заголовки пяти секций дневного гадания, строки «Да или
  Нет», реакции интерактивных объектов по три варианта на объект и
  локализованные RU/EN пометки/сообщения занятых пар, отсутствия свободной
  колоды и несовместимой пары для кнопок гаданий).
  FXML не содержит зашитых переводимых подписей: кнопки, меню, счётчик и
  подсказку поля вопроса выставляет контроллер из `Messages`.
- `src/main/resources/org/fxstudy/oraclefx/styles/` — CSS (`Styles.css`,
  `Theme.css`).
- `src/main/resources/org/fxstudy/oraclefx/fonts/` — шрифты PT Serif (четыре
  начертания `PT_Serif-Web-*.ttf`) и `OFL.txt`, подключаемые через CSS.
- `src/main/resources/org/fxstudy/oraclefx/cursors/` — PNG-курсоры 32×32 RGBA
  с прозрачным фоном: `default.png` (спокойный магический указатель),
  `interactive.png` (более яркий вариант с дополнительным свечением, искрами
  и бирюзовым акцентом) и `text.png` (магический I-beam для поля вопроса).
  Hotspot `default`/`interactive` — (4, 4), `text` — (16, 16). Runtime только
  загружает PNG; воспроизводимая генерация — `engine.pipe.CursorAssetGenerator`
  через единый пайплайн `engine.pipe.AssetPipelineCli` (`cursors [output]`) и
  `engine.pipe.PngWriter` на JavaFX Canvas, без AWT; устаревшая точка входа
  `utils/CursorAssetGenerator` делегирует в пайплайн. Все три PNG входят в JAR,
  jlink-образ и упакованное приложение; их наличие проверяют
  `DistributionSmoke` и `make distribution-check`.
- `src/main/resources/org/fxstudy/oraclefx/cards/` — 78 PNG-ассетов лиц карт
  `card-00.png … card-77.png` (900×1560): рамка, декор, иллюстрация,
  скруглённое внутреннее окно, виньетка и золотой кант без текста; подписи,
  ранги и значки масти дорисовываются в рантайме через `CardFaceLabels`.
  Рядом лежит `README.md` с таблицей `card-NN → id → название → источник`.
  Ассеты собраны `engine.pipe.CardMockupGenerator` (режим `mockups` единого
  `AssetPipelineCli`; устаревшая точка входа `utils/CardMockupGenerator`
  делегирует в пайплайн) из сгенерированных иллюстраций (Muse Image 2 по
  мотивам Rider–Waite–Smith 1909, public domain); их наличие проверяют
  `DistributionSmoke` и `make distribution-check`.
- `src/main/resources/org/fxstudy/oraclefx/music/` — четыре MP3-трека
  двух музыкальных тем (`Nocturnal-Ritual`, `Nocturnal-Ritual-2`,
  `Fortune-Tellers-Chamber`, `Fortune-Tellers-Chamber-2`) и `AUTHORS.md`
  (источник Suno AI, бесплатный тариф; лицензия не заявлена — владелец
  проекта должен проверить условия Suno AI до распространения или публикации).
- `src/main/resources/org/fxstudy/oraclefx/sfx/` — WAV-эффекты,
  `oracle/oracle-blip.wav` (короткий фрагмент, вырезанный локально из
  `oracle-voice.wav`) и `AUTHORS.md` (источники, авторы, Pixabay Content
  License и дата доступа). `javafx.media` и все аудиоресурсы входят в JAR,
  jlink-образ и упакованное приложение; их наличие проверяет
  `make distribution-check`.
- `src/main/resources/org/fxstudy/oraclefx/hello-view.fxml` — FXML-разметка окна
  с верхней панелью, областью карт, правой панелью и нижней панелью.
- `tarot-preview/` обновляется командой `make preview` (запускает
  `engine.pipe.AssetPipelineCli` без аргументов: режим `preview` пишет
  `contact-0.png … contact-6.png` и `back.png` в `tarot-preview/`); UI-сценарии
  проверяются `make ui-smoke`, дистрибутив — `make distribution-check`.
  Генерация ассетов всегда явная (CLI/сборка/тесты) и не выполняется при
  холодном запуске приложения.

## Пайплайн генерации ассетов

- Единая CLI-точка входа — `engine.pipe.AssetPipelineCli`
  (`org.fxstudy.oraclefx.engine.pipe.AssetPipelineCli`):
  `AssetPipelineCli [preview|cursors|mockups|all] [output-directory] [options]`,
  `AssetPipelineCli --assets=preview,cursors --output=DIR [options]` или
  `AssetPipelineCli --output=DIR [options]` для режима `preview` по умолчанию.
  Без аргументов выбран `preview` в `tarot-preview` (совместимо с
  `make preview`); при нескольких наборах без `--output` используется
  `target/generated-assets`. Режим указывается только первым аргументом или
  через `--assets=`, а позиционный каталог вывода допустим только после явно
  указанного режима (иначе используется `--output=DIR`), поэтому опечатка в
  режиме вроде `mockup` отклоняется, а не трактуется как каталог. Для `mockups`
  сохранены прежние флаги `--root=`,
  `--input=`, `--ids=`, `--overwrite`, `--textless`, `--overview`,
  `--no-overview`; для всех режимов доступны `--output=` и `--assets=`.
- `AssetPipeline` последовательно запускает выбранные `AssetGenerator` в одном
  каталоге вывода внутри общего JavaFX-цикла (`JavaFxToolkit`), создавая
  каталог при необходимости. Генераторы детерминированы: повторный запуск в
  другой каталог даёт побайтно совпадающие PNG; тесты `engine.pipe` пишут
  только во временные каталоги (`@TempDir`) и не затрагивают реальные ресурсы
  `src/main/resources` и `tarot-preview/`. Эталонные PNG курсоров сравниваются
  в тестах через `RgbaPngImage` и `CursorImageComparator` по декодированным
  пикселям с допуском на различия растеризации ОС и графического pipeline
  (размеры, прозрачность, цвета и границы формы проверяются явно), поэтому
  проверка не зависит от аппаратного рендера и работает на Linux и Windows,
  сохраняя побайтовый детерминизм двух прогонов генератора.
- `PngWriter` кодирует PNG (RGBA, без AWT/`java.desktop`) и используется
  генераторами, `UiSmoke` и preview; `PreviewGenerator` строит контактные листы
  карт через `TarotCardRenderer`, `CursorAssetGenerator` рисует три курсора,
  `CardMockupGenerator` собирает mockup-карты и overview-листы из
  иллюстраций. Старые классы `utils/CardMockupGenerator`,
  `utils/CursorAssetGenerator` и `utils/PreviewGenerator` оставлены только как
  тонкие обёртки над `AssetPipelineCli`.

## Контракт палитры

- Брендовые цвета Java-кода объявлены один раз в
  `org.fxstudy.oraclefx.engine.scene.ScenePalette`: `GOLD`, `TEAL`, `PALE_CREAM`,
  `SOFT_GOLD`, `VIOLET` и `TEXT_GOLD`; прозрачность задаётся
  `ScenePalette.withAlpha(color, alpha)` с ограничением диапазона 0..1.
  `org.fxstudy.oraclefx.ui.internal.AppPalette` реэкспортирует эти константы и
  делегирует `withAlpha` в `ScenePalette` для обратной совместимости UI-слоя.
- `CardPalette` не наследует `AppPalette`, а композиционно использует её как
  источник брендовых цветов: алиасы и операции `goldColor`/`withAlpha`
  делегируют в `AppPalette`, а `rgbaColor`/`mixColors` — в `ScenePalette`;
  в `CardPalette` остаются только карточные оттенки.
- В CSS темы `Theme.css` корневой блок `.root` объявляет looked-up colors
  `-app-gold`, `-app-teal`, `-app-cream`, `-app-text-gold`, `-app-violet`,
  `-app-lilac-text`, токены панелей/попапов (`-app-panel-background`,
  `-app-popup-background-start`, `-app-popup-background-end`) и теней
  (`-app-shadow-soft`, `-app-shadow-popup`), а также семантические
  alpha-токены для повторяющихся брендовых `rgba`; правила ссылаются на эти
  токены вместо повторения hex-литералов и сырых `rgba`.
- Иллюстративные градиенты и уникальные локальные оттенки могут оставаться в
  своих рендерерах по [ADR 0004](adr/0004-mental-programming-and-naming.md);
  общие брендовые цвета берутся из `ScenePalette`/`AppPalette`/`CardPalette` и
  корневых CSS-токенов.

## Контракт курсоров

- `org.fxstudy.oraclefx.ui.internal.AppCursors` лениво загружает PNG через
  `ResourcePaths.DEFAULT_CURSOR`/`INTERACTIVE_CURSOR`/`TEXT_CURSOR`
  (построенные из `ResourcePaths.cursor(...)`), кэширует `ImageCursor` с
  hotspot (4, 4) для `default`/`interactive` и (16, 16) для `text` и при
  недоступности ресурса откатывается к системному курсору: `default` →
  `Cursor.DEFAULT`, `interactive` → `Cursor.HAND`, `text` → `Cursor.TEXT`.
- Спокойный `default` применяется глобально к сцене/корню и Canvas карт в
  покое, раздаче, перевороте, перемешивании, завершённом раскладе и после
  сброса. Выразительный `interactive` применяется к кнопкам нижней панели,
  кнопкам «Копировать»/«Экспорт…», кнопке «Меню» и пунктам встроенной панели
  меню, кнопкам, флажкам, радиокнопкам, вкладкам и ползункам окна настроек,
  элементам окна истории и допустимым обложкам карт. Поле вопроса
  (`questionField`) получает магический курсор `text.png`; read-only области
  `card` и `prediction` оформляются `AppCursors.applyReadOnlyTextAreaPolicy`:
  они не редактируются и не выделяются мышью/клавиатурой, сохраняют прокрутку
  и спокойный магический курсор. Речевое облако Оракула не получает фокус и не
  перехватывает клики. CSS-правило `-fx-cursor: hand` у кнопок не
  используется.

## Структура пакетов

- `org.fxstudy.oraclefx.launcher` — точка входа `Launcher`/`TarotApplication`,
  ручная сборка зависимостей (без DI-фреймворка), выполнение на FX-потоке
  (`FxThreadRunner`/`JavaFxThreadRunner`), `HostServicesLinkOpener`, загрузочный
  конвейер `StartupPipeline`/`StartupPreparation`/`StartupStage`/
  `StartupProgress` с `StartupSplashPolicy` (порог показа 300 мс) и
  `StartupSplashWindow`, а также `WindowModeApplier` для применения
  `WindowMode` к главному окну. `StartupPreparation` создаёт/прогревает
  единственный `YesNoContentRepository` и сохраняет его в `StartupContext`, а
  `TarotApplication.createDependencies` передаёт этот экземпляр в
  `TarotControllerDependencies`/`TarotService` без второго экземпляра;
  `Launcher`/`TarotApplication` инициализируют `AppLog`, ставят обработчики
  необработанных исключений через общий `UncaughtExceptionHandlers` (redacted
  ERROR в лог и stacktrace в stderr) и логируют старт, этапы загрузки и
  завершение.
- `org.fxstudy.oraclefx.engine` — фундамент движка рисования в одном
  Maven-модуле (без отдельных Maven-модулей и новых зависимостей):
  `engine.pipe` (генерация ассетов, не рантайм), `engine.scene` (рантайм-слой
  процедурной отрисовки) и `engine.sdk` (контракты описаний колод и гаданий).
  Пакеты `engine.scene` и `engine.sdk` экспортируются в `module-info.java`,
  `engine.pipe` — нет.
- `org.fxstudy.oraclefx.engine.pipe` — единый пайплайн/CLI генерации ассетов:
  контракт `AssetGenerator`, наборы `AssetKind`, последовательный запуск
  `AssetPipeline`, разбор аргументов `CliOptions`, точка входа и разбор
  `AssetPipelineCli`, генераторы `PreviewGenerator`, `CursorAssetGenerator`,
  `CardMockupGenerator` с `CardMockupOptions`, PNG-кодировщик `PngWriter` и
  жизненный цикл JavaFX-toolkit `JavaFxToolkit`. Пакет не экспортируется,
  исключён из JaCoCo/Sonar coverage и не используется рантаймом приложения;
  его тесты проверяют CLI, размеры/повторяемость PNG и ошибки аргументов во
  временных каталогах.
- `org.fxstudy.oraclefx.engine.scene` — рантайм-примитивы и слои процедурной
  отрисовки на JavaFX Canvas: геометрия (`SceneGeometry`, `ScenePoint`,
  `SceneBounds`), палитра и кисти (`ScenePalette`, `SceneBrushes`), формы и
  примитивы (`SceneShapes`), именованный шаг отрисовки (`SceneDrawable`) и
  композиция кадра (`SceneFrame`, `SceneLayer`, `SceneLayerStack`,
  `SceneEngine`). Стек слоёв неизменяемый, поддерживает видимость, прозрачность
  и изоляцию состояния `GraphicsContext`; слой не зависит от `controller`,
  `launcher`, `ui`, `utils` и `Preferences`, не читает ресурсы и пока не
  заменяет собой рендереры сцены Оракула — миграция на `SceneEngine`
  планируется отдельно.
- `org.fxstudy.oraclefx.engine.sdk` — декларативные контракты описаний колод и
  гаданий без реальной загрузки внешних колод: `AssetReference`,
  `CardDescriptor`, `DeckDescriptor` (идентификатор, название, версия
  контента, ссылка на обложку и список карт), `ReadingPositionDescriptor`,
  `ReadingDescriptor` (идентификатор, название, версии контента и раскладки,
  поддерживаемые колоды и позиции; число карт равно числу позиций),
  `DescriptorValidator` (проверка обязательных полей, идентификаторов, версий,
  относительных путей ассетов, уникальности карт/позиций/индексов/колод и
  совместимости расклада с колодой) и `DescriptorValidationException` со
  списком всех нарушений. Типы контрактов зависят только от JDK и самих
  контрактов SDK, не ссылаются на `ui`/`controller`/`Preferences`/логику
  приложения.
- `org.fxstudy.oraclefx.logic.model.card` — модель карт.
- `org.fxstudy.oraclefx.logic.model.deck` — виды колод и `TarotDeck`.
- `org.fxstudy.oraclefx.logic.model.prediction` — модели предсказаний:
  `TextPrediction`, `DailyPrediction` (три варианта `DailyPredictionVariant` с
  полями `energy`/`attention`/`advice`/`possibilities`/`lesson`),
  `ThreeCardPrediction`, `Reading`, `VariantIndices`, `OracleTextVariants`,
  `QuestionText`, `SpreadPosition`, `SpreadSize`; реестр и «Да или Нет»:
  `ReadingId` (`daily`, `three_card`, `yes_no` с ключами локализованных
  названий), `ReadingDefinition` (`readingId`, число карт, совместимые
  колоды; `isDeckSupported`), `YesNoCardMeaning` (полярность и три
  содержательно различных варианта для «Да»/«Нет»/рекомендации),
  `YesNoPosition` (позиции `YES`/`NO`/`RECOMMENDATION` вместо «магических»
  индексов), `YesNoComposition`, `YesNoLabels` (подписи блоков `yesLabel` и
  `noLabel`, шаблон строки итога и заголовок рекомендации — имена по ADR
  0004), `YesNoVerdict` (пять классов итога по сумме полярностей),
  `YesNoVerdictTemplate`. Модель `logic.model`
  не зависит от `logic.service`: `YesNoContent` и `YesNoSeed` относятся к
  сервисному слою контента.
- `org.fxstudy.oraclefx.logic.model.spread` — доменный ход расклада
  `SpreadSession` (вытягивание по одной карте на клик, позиции по порядку
  кликов, опциональный `ReadingId`, сборка итогового предсказания) и
  `ReadingComposer`.
- `org.fxstudy.oraclefx.logic.service` — корневой пакет без production-классов;
  сервисы разложены по подпакетам ниже.
- `org.fxstudy.oraclefx.logic.service.content` — загрузка и выбор контента:
  каталог `TarotCatalog` (стандартный каталог загружается лениво и кэшируется
  отдельно для `RU` и `EN`), загрузчик `TarotContentLoader` (читает
  `fixtures/<code>/` и валидирует id, дубли, непустые значения, ровно три
  различимых варианта и полноту 78/22 карт дневного контента), JSON-форма
  `OracleTextJson`, `RandomVariantSelector` (выбор индекса/элемента через
  внедряемый `RandomGenerator`), сервис текста Оракула `OracleTextService`
  (выбирает вариант перед каждой репликой и возвращает полный локализованный
  fallback выбранного языка при ошибке загрузки), реестр гаданий
  `ReadingRegistry` (описания `daily`/`three_card`/`yes_no`, проверка
  совместимости колоды `isCompatible`), `YesNoSeedLoader` (читает и
  валидирует `content/yes_no_seed.json`), `YesNoContent` и `YesNoSeed`
  (валидированный локализованный глоссарий и версионированный сид),
  `YesNoComposer` (чистая детерминированная композиция
  блоков «Да»/«Нет»/итога/рекомендации по упорядоченной тройке карт и
  индексу варианта; стабильное вычисление индекса варианта из упорядоченной
  тройки id карт через `mod 3`) и `YesNoContentRepository`
  (интерфейс репозитория контента «Да или Нет» с фабриками
  `applicationDefaults()`/`embedded(Path)`). Неэкспортируемая реализация
  `logic.service.content.internal.H2YesNoContentRepository` создаёт/обновляет
  файловую H2 (`content.mv.db`; таблицы `content_meta`, `content_label`,
  `verdict_template`, `card_glossary`), сверяет версии схемы/контента,
  пересоздаёт базу из сида при повреждении/устаревании и откатывается на
  валидированный сид в памяти при ошибке файла или БД; `tryLoadCurrent()`
  перехватывает только ожидаемую `SQLException` (отсутствие/повреждение/
  несовпадение версии → пересоздание из сида), а неожиданные runtime-ошибки
  чтения логирует redacted с контекстом и пробрасывает, не маскируя под «нет
  БД». В приложении один экземпляр репозитория создаётся при прогреве
  (`StartupPreparation`), сохраняется в `StartupContext` и переиспользуется
  `TarotService` через `TarotControllerDependencies` без повторной
  инициализации; потребители не зависят от способа хранения.
- `org.fxstudy.oraclefx.logic.service.game` — `TarotService`: гадание на двух
  колодах, запуск гадания из реестра
  `startReading(ReadingId, DeckKind)` (`daily` — единое дневное гадание на
  обеих колодах из пяти секций, `three_card` — расклад на три карты, `yes_no`
  — три позиции «Да»/«Нет»/«Рекомендация» с контентом из H2), ходы расклада,
  ответы на вопросы (всегда полная колода), случайный выбор вариантов для
  дневного гадания, трёх карт и вопроса (для «Да или Нет» индекс варианта
  детерминированно выводится из упорядоченной тройки карт), пересборка
  активного расклада при смене языка с сохранением выбранных индексов
  вариантов и `restoreReading(...)` для истории по `ReadingId` с fallback на
  снимок. Репозиторий контента «Да или Нет» передаётся в `TarotService` из
  композиционного корня (`StartupPreparation` → `StartupContext` →
  `TarotControllerDependencies`); ленивое создание остаётся только для старых
  конструкторов и тестов.
- `org.fxstudy.oraclefx.logic.service.settings` — хранение настроек в
  `Preferences` на одном корневом узле без взаимной перезаписи ключей
  (`PreferenceValues`): `InterfaceLanguagePreferences` (язык интерфейса; по
  умолчанию и при повреждённом значении — русский),
  `SoundSettings`/`SoundSettingsPreferences` (громкость музыки 35%, эффектов
  60%, mute off, тема «Ночной ритуал» и флаг речи Оракула on по умолчанию),
  `GraphicsSettings`/`GraphicsSettingsPreferences` (частицы, интерактивные
  объекты и фоновые события on, анимации карт, анимация Оракула, левитация
  магических кнопок и плавная прокрутка on, магические кнопки видимы и 100% по
  умолчанию; диапазон размера 60–140%; вариант Оракула `OracleVariant` —
  `FAST` или `DETAILED`, по умолчанию `FAST`; режим окна `WindowMode` —
  максимизировано по умолчанию, пресеты `1280×720`/`1600×900`/`1920×1080` и
  полный экран), `KeyBindings`/`KeyBindingsPreferences` (14 действий: 10
  магических слотов 1–0, `TAB`, `ESC`, `ENTER`, `F11` для полного экрана;
  конфликты, замена, отвязка, сброс, явное «не назначено»; повреждённые
  значения откатываются к дефолтам, коллизия — к дефолтной раскладке),
  `ApplicationSettings`/`ApplicationSettingsPreferences` хранят скорость печати
  10–100 мс (по умолчанию 50), опциональное имя пользователя, привязки четырёх
  кнопок и вид активной колоды под ключами `application.typing.frameMillis`,
  `application.user.name`, `application.button.reading.N`,
  `application.button.deck.N`, `application.active.deck`; отсутствующие или
  повреждённые значения откатываются к значениям по умолчанию (активная колода
  по умолчанию и при повреждении — `FULL`), а несовместимая пара «гадание +
  колода» или сохранённые legacy-дубликаты привязок — к дефолтной четвёрке
  привязок без сброса остальных настроек приложения (скорость печати, имя
  пользователя, активная колода и других). `UserName` нормализует имя (1–32
  символа после обрезки пробелов), `ReadingButtonBinding` — пара `ReadingId` +
  совместимая `DeckKind` (проверяется через `ReadingRegistry`),
  `ReadingButtonBindings` — неизменяемый снимок четырёх слотов (по умолчанию
  день/полная, день/старшие, три карты/полная, три карты/старшие) с проверкой
  уникальности пар в разных слотах (дубликаты отклоняются
  `IllegalArgumentException`) и доменными помощниками проверки занятых пар и
  выбора свободной совместимой колоды для окна настроек. Также `MusicTheme`, `OracleVariant`,
  `WindowMode`, `KeyBindingAction` и `PreferenceValues`.
- `org.fxstudy.oraclefx.logic.service.storage` — нейтральное разрешение
  пользовательской папки данных приложения `ApplicationDataDirectory`
  (Windows `%APPDATA%\OracleFX`, Linux `$XDG_DATA_HOME/oraclefx` или
  `~/.local/share/oraclefx`, fallback `~/.oraclefx`, подмена файла системным
  свойством); используется историей, контентом «Да или Нет» и логом без цикла
  пакетов.
- `org.fxstudy.oraclefx.logic.service.logging` — локальное логирование:
  потокобезопасный `LoggingService` (файл `logs/oraclefx.log` в папке данных,
  UTF-8, `ISO-8601 timestamp LEVEL [component] message`, внутренний
  `LogLevel` для имени/выравнивания уровня и наличия stacktrace,
  redacted-варианты для пользовательских операций, ротация 5 МБ × 3,
  override `oraclefx.log.file`, внедряемые часы/путь, безопасный отказ файла
  с однократным сообщением в stderr) и статический фасад `AppLog` с
  компонентами `app`/`startup`/`settings`/`reading`/`history`/`export`/
  `content`/`uncaught`. Подробности и матрица событий — в
  [docs/logging.md](logging.md).
- `org.fxstudy.oraclefx.logic.service.history` — история последних 100
  завершённых гаданий: `ReadingHistoryEntry` (новые записи хранят опциональный
  `ReadingId`, старые остаются legacy), `ReadingHistoryView`, `ReadingKind`,
  `ReadingHistoryService` (добавление записи один раз на гадание с явным
  `Optional<ReadingId>`, вытеснение старых записей сверх лимита, очистка,
  восстановление записи на текущем языке по `ReadingId` с fallback на
  сохранённый снимок), `ReadingHistoryStore` (версионированный JSON
  `history.json`, обратно совместимое чтение без `readingId`, атомарная запись
  через временный файл; повреждённый файл или неизвестная версия дают пустую
  историю). Путь по умолчанию — пользовательская папка данных приложения; для
  UI-smoke путь подменяется системным свойством `oraclefx.history.file`. Ошибка
  записи файла не прерывает гадание.
- `org.fxstudy.oraclefx.logic.service.export` — экспорт и копирование
  предсказания: `ReadingExportWriter` (безопасная запись UTF-8 через временный
  файл с атомарным перемещением, дополнение `.txt`, имя по умолчанию
  `oraclefx-reading-<дата>.txt`) и `ReadingTextFormatter` (`.txt`-шаблон с
  заголовком, датой, необязательным вопросом, картами и предсказанием на
  текущем языке).
- `org.fxstudy.oraclefx.logic.service.audio` — звуковой и музыкальный слой:
  `SoundEffect`, `SoundEffects`, `SilentSoundEffects`, `MusicEngine`,
  `SilentMusicEngine`, плейлист `MusicPlaylist`, кривые затухания `ShuffleFade`
  и появления/crossfade `MusicFade`, ритм и вариация blip-речи Оракула
  `OracleBlipRhythm`, `OracleBlipVariation`.
- `org.fxstudy.oraclefx.logic.service.link` — внешние ссылки `ExternalLink`,
  `LinkOpener` и `ResilientLinkOpener`.
- `org.fxstudy.oraclefx.logic.service.i18n` — локализация `Messages`,
  `InterfaceLanguage`, `OracleInteractionSubject` и `UserNamePlaceholder`: коды
  `ru`/`en` выбирают `messages*.properties` и языковой каталог контента
  `fixtures/ru`/`fixtures/en`; `Messages` принимает необязательное имя
  пользователя, подставляет `{name}` в приветствие Оракула и шаблон ответа на
  вопрос (без имени плейсхолдер и лишние знаки аккуратно удаляются), отдаёт
  локализованные названия/короткие подписи гаданий, подписи слотов кнопок,
  заголовки пяти секций дневного гадания и строки окна знакомства; для
  каждого объекта интерактивной сцены (`ORACLE`, `CRYSTAL_BALL`,
  `CANDLES_TABLE`) в bundle лежат три варианта реплик RU/EN.
- `org.fxstudy.oraclefx.audio` — публичные движки на `javafx-media`:
  `AudioClipSfxEngine` загружает короткие WAV-ресурсы через `AudioClip`,
  применяет громкость эффектов и mute, заменяет предыдущий экземпляр
  `reset` и blip-речи; ошибки загрузки и аудиоподсистемы деградируют в
  тишину. Звук `card-shuffle` проигрывается через fadeable-адаптер
  `JavaFxFadeableClip` на `MediaPlayer`, потому что `AudioClip.setVolume`
  действует только на последующие запуски и не гасит уже играющий клип:
  громкость плавно снижается кривой `ShuffleFade` вместе с анимацией и звук
  останавливается точно к её концу, без резкого обрыва и длинного хвоста.
  Изменение громкости эффектов без mute применяется к последующим запускам
  коротких `AudioClip`: уже играющий короткий клип нельзя перевести на новую
  громкость в полёте, а mute или нулевая громкость останавливают активные
  клипы сразу. При закрытии окна или приложения SFX- и музыкальный движки
  останавливают активные звуки и освобождают `MediaPlayer`/клипы.
  Музыкальный движок `JavaFxMusicEngine` играет плейлист выбранной темы по
  кругу на `MediaPlayer`, плавно появляется при старте, делает crossfade
  между треками и при смене темы (в том числе при быстрой смене темы во время
  fade-in или crossfade сохраняет текущую громкость затухающих плееров и не
  обрывает их до завершения перехода), немедленно применяет громкость и mute
  (пауза и возобновление без потери трека), освобождает плееры при
  остановке и деградирует в тишину при ошибках ресурсов/аудио.
- `org.fxstudy.oraclefx.audio.internal` — неэкспортируемый служебный слой
  аудио: общий контракт `ClipHandle` (`setVolume`, `stop`) и его наследники
  `AudioClipHandle` (`play(volume, rate)`) и `FadeableClipHandle`
  (`play(volume)`), `MusicPlayerHandle`, загрузчики `AudioClipLoader`,
  `FadeableClipLoader`, `MusicPlayerLoader`, JavaFX-адаптеры
  `JavaFxAudioClip`, `JavaFxFadeableClip`, `JavaFxMusicPlayer`, планировщики
  `FadeScheduler`, `FxFadeScheduler` и `OutgoingMusicPlayer`.
- `org.fxstudy.oraclefx.resources` — `ResourcePaths`: единый источник
  classpath-путей к FXML-разметке, CSS-стилям, фикстурам, корню H2-сида
  (`CONTENT_DIRECTORY`, `YES_NO_SEED`), шрифтам, музыке, SFX, каталогу курсоров
  (`cursors/` с `default.png`, `interactive.png` и `text.png`), PNG-лицам карт
  (`cards/card-NN.png`) и имени bundle сообщений; пакет покрывается модульным
  тестом и не исключается из JaCoCo/Sonar coverage.
- `org.fxstudy.oraclefx.controller` — `TarotController` как координатор
  UI и логики: FXML-поля и основной конструктор с record
  `TarotControllerDependencies` (фабрика дефолтов `applicationDefaults()`,
  подменяемые writer буфера обмена, выбор файла экспорта и часы), язык и
  тексты интерфейса, preferences, применение звука/музыки, скорости печати и
  режима окна (включая `F11`/полный экран), курсоры статических элементов,
  запись завершённых гаданий в историю, копирование и экспорт предсказания и
  делегирование сценарию. При смене языка контроллер обновляет `TarotService`,
  `TarotView` (язык подписей лиц и сброс кэша `CardImageCache`) и просит
  `ReadingFlowCoordinator.relocalize` пересобрать активный расклад: карты,
  колода, счётчик и вопрос сохраняются, а названия карт, предсказание, речевое
  облако Оракула и подписи позиций обновляются на новом языке с сохранением
  выбранных индексов вариантов (активные typewriter'ы при этом отменяются без
  побочных эффектов завершения, а незавершённая печать названия карты
  продолжается на новом языке). `SpeechKind`, `SpeechPart`,
  `PendingCardReveal` и `ReadingSlotMessage` вынесены в отдельные
  package-private типы пакета `controller`; ответственности вынесены в
  отдельные типы:
  `AppMenu` строит встроенную в сцену прокручиваемую панель выпадающего меню
  (пункты «Настройки», «История», «Выход», разделитель и ссылки, фокус первого
  пункта, `↑`/`↓` и `TAB`/`SHIFT+TAB` по пунктам, плавная прокрутка
  `Page Up`/`Page Down`, закрытие по выбору/`ESC`/клику вне/смене контекста;
  без магических кнопок); `SettingsWindow` строит модальное окно настроек без
  системной обёртки (`StageStyle.TRANSPARENT`) с внутренним перетаскиваемым
  заголовком и круглой кнопкой закрытия с векторным SVG-крестиком (центр
  перекрестия совмещён с центром кнопки), вкладками «Звук», «Графика»,
  «Управление», «Приложение» и крупной красной кнопкой «Выход» во всю ширину;
  вкладка «Графика» содержит секции в порядке «Окно» (пресеты режима окна,
  затем полный экран), «Анимации» (двухколоночная сетка `GridPane`: частицы,
  анимации карт, анимация Оракула, левитация магических кнопок, плавная
  прокрутка, интерактивные объекты и фоновые события), «Оракул»
  (быстрый/детальный вариант) и «Магические кнопки» (видимость и размер
  60–140%); вкладка «Приложение» содержит поле **имени пользователя** с
  валидацией 1–32 символов (ошибка показывается под полем, сохранение по
  `ENTER` и потере фокуса), выбор языка, скорость печати 10–100 мс, четыре
  строки **привязок кнопок гаданий** (для каждого слота — выпадающий список
  гаданий из `ReadingRegistry` и список только совместимых с ним колод;
  занятые пары и гадания без свободной совместимой колоды недоступны с
  локализованными RU/EN пометками и сообщением, при смене гадания
  автоматически выбирается свободная совместимая колода, а запрещённый выбор
  откатывается) и очистку истории с подтверждением; вкладки «Звук», «Графика» и «Приложение»
  прокручиваются `ScrollPane`, вкладка «Управление» сохраняет собственный
  список; окно 680×680 (минимум 600×440), обновляет подписи и применяет
  изменения через `SettingsWindowActions` и `KeyBindingsActions`;
  `HistoryWindow` показывает модальное окно истории в стиле окна настроек
  (список записей, детали выбранной, пустое состояние, закрытие по `ESC`/кнопке
  с возвратом фокуса на «Меню»); `KeyBindingsPanel` ведёт список 14 действий,
  захват клавиши, подтверждение конфликта «Заменить/Отмена», состояние «Не
  назначено», сброс и плавную прокрутку `Page Up`/`Page Down` через общий
  `SmoothScroller`; `SettingsTab`/`SettingsKeyboardContext` задают вкладки,
  порядок фокуса и иерархию `BACK` окна настроек без магических кнопок;
  общую обвязку модальных окон без системной обёртки (модальность, стили
  владельца, центрирование, перетаскиваемый заголовок) выносит
  `TransparentModalWindow`, а `SettingsWindow` наполняет списки кнопок
  гаданий одним путём обновления;
  `UserNameSetupWindow` строит обязательное модальное окно знакомства при
  первом запуске и у пользователей без сохранённого имени (поле имени, ошибка,
  кнопка продолжения; закрытие окна ОС заблокировано);
  `isModalWindowShowing()` учитывает окна настроек, истории и знакомства,
  поэтому открытое окно ввода имени блокирует ambient-события (паука) и
  интерактивные клики по сцене наравне с другими модальными окнами;
  `OracleBlipSpeaker` ведёт ритм, вариацию, включение/выключение и сброс
  blip-речи Оракула (при выключении сразу останавливает blip и не генерирует
  новые, без подмены на `oracle-voice`);
  `ReadingFlowCoordinator` получает начальную активную колоду из
  `ApplicationSettings` (по умолчанию `FULL`) и хранит её, сохраняя каждое
  изменение через `ReadingFlowActions.onActiveDeckChanged` при старте гадания и
  вопросе (вопрос выбирает `FULL`, «Сброс колоды» активную колоду не меняет);
  также он хранит текущий ход (включая опциональный `ReadingId` и
  типизированные `YesNoPosition` «Да»/«Нет»/«Рекомендация» для «Да или Нет»),
  поколение взаимодействия и независимые `Typewriter` для
  чата/карт/предсказания, запускает гадание по привязке кнопки
  (`launchReading(ReadingButtonBinding)` → `TarotService.startReading`),
  раскрывает/сбрасывает расклад, отвечает на вопрос, пропускает печать и
  отменяет устаревшие колбэки, а
  `hasActiveReading()`/`cancelActiveReading()` отменяют незавершённое гадание
  без сброса колод; `ClipboardLinkFallback` копирует URL в буфер обмена как
  fallback ссылок; `RevealCoordinator` синхронизирует завершение переворота и
  печати названия карты; взаимодействие с контроллером идёт через пакетные
  интерфейсы `ReadingFlowActions`, `AppMenuActions`, `KeyBindingsActions` и
  `SettingsWindowActions`. `TarotController` также применяет
  `GraphicsSettings` к сценам Оракула и карт (включая `OracleVariant`,
  `WindowMode`, интерактивные объекты и фоновые события), управляет
  языком/звуком/графикой/раскладкой/настройками приложения
  (`ApplicationSettings`: скорость печати, имя пользователя, привязки кнопок,
  активная колода),
  подставляет имя в `Messages`, пересобирает приветствие и текущий расклад при
  его смене, обновляет короткие подписи четырёх кнопок гаданий и перерисовывает
  магические кнопки при смене состояния, включая видимость и размер, ведёт
  `ReadingHistoryService`, копирование/экспорт предсказания со статусом,
  обрабатывает клики по интерактивным объектам/комете/пауку через
  `OracleInteractionLogic` с внедряемыми часами и `RandomGenerator`.
  Изменения настроек пишутся в INFO через `AppLog` (имя настройки и безопасное
  значение, для имени пользователя — только факт изменения), а ошибки
  истории/копирования/экспорта и пользовательских операций — redacted на
  ERROR/WARN. Пропуск, отмена, новая реплика, сброс и новый расклад
  останавливают blip-речь. `MainMagicContext` задаёт цели магических кнопок главного окна
  (четыре кнопки гаданий — слоты 0–3, сброс — 4, поле вопроса — 5 с
  размещением `ABOVE_RIGHT`, кнопка «Меню» — слот 6 с размещением `BELOW` под
  кнопкой, активные «Копировать» и «Экспорт…» — слоты 7 и 8 с размещением
  `ABOVE`), ещё не раскрытых обложек (слоты 0–2), порядок фокуса (включая
  активные «Копировать»/«Экспорт…») и иерархию `BACK` (отмена гадания →
  закрытие меню → открытие меню); в открытом меню, окне настроек и окне
  истории магических кнопок нет, используется классическая клавиатурная
  навигация.
- `org.fxstudy.oraclefx.ui` — публичные JavaFX-компоненты: `OracleView`,
  `TarotView` (интерактивная сцена карт: публичный API, фазы, таймер, подписи
  позиций и координация раздачи/раскрытия/перемешивания; рендеринг, layout,
  кэш и pointer-логика делегированы типам `ui.internal`), `OracleSpeechBubble`
  (речевое облако Оракула в верхней левой области сцены: `Region`/CSS-вариант
  для `OracleVariant.FAST` и Canvas-вариант для `OracleVariant.DETAILED`,
  typewriter-печать, плавное скрытие через 4 с после окончания печати;
  не перехватывает клики и не получает фокус) и `AppIcon`.
- `org.fxstudy.oraclefx.ui.internal` — служебные типы UI: `TarotPhase`,
  `Slot`, `SlotRevealState`, `AutoHeightTextArea`, `Typewriter`,
  `CardHitTester`, `AppCursors` (курсоры `default`/`interactive`/`text` и
  read-only политика текстовых областей), `PositionLabel`, `AppPalette`,
  `KeySymbol`, `SmoothScroller` (общая плавная постраничная прокрутка меню,
  списка управления и вкладок настроек), а также разложенная карточная сцена:
  `TarotMotion` (тайминги анимаций и отклика),
  `CardSceneLayout` и `SlotPlacement` (чистая геометрия 1–3 карт и колоды),
  `CardImageCache` (LRU-кэш лиц и обложки; ключ лица учитывает язык, а смена
  языка сбрасывает накопленные лица), `SceneMath` (чистые помощники
  ограничения прогресса и сглаживания), `CardScenePainter`,
  `ShuffleSceneRenderer` и `CardEffectRenderer` (отрисовка сцены,
  перемешивания и эффектов ауры/тени/свечения/искр), `CardPointerInteraction`
  (pointer, hover/press-отклик, hit-test и курсор по обложкам).
- `org.fxstudy.oraclefx.ui.internal.speech` — служебный слой речевого облака:
  `SpeechBubbleVisibility` (чистая логика показа по новой реплике, таймера
  скрытия 4 с и немедленного скрытия при сбросе) и
  `DetailedSpeechBubbleRenderer` (Canvas-отрисовка детального облака с
  облачными формами, орнаментом, свечением, хвостом и искрами в палитре
  детального Оракула).
- `org.fxstudy.oraclefx.ui.internal.art` — отрисовка карт: лица карт — готовые
  PNG-ассеты из `ResourcePaths.cardFace`, которые загружает и кэширует
  `CardFaceAssetCache`; фасад `TarotCardRenderer` собирает лицо из PNG и
  рантайм-подписей, а рубашку рисует процедурно через `CardBackRenderer`.
  `CardFaceLabels` рисует поверх PNG ранги, значки масти и подпись на
  выбранном языке (верхняя метка карты вычисляется из локализованного
  названия, поэтому в EN туз становится `ACE`), `CardPalette` хранит
  брендовые цвета композиционно из `AppPalette` и карточные оттенки, также
  остаются `CardFonts`, `CardGeometry`, визуальные метаданные `CardVisuals` и
  общие примитивы `CardDrawingPrimitives`. Сцена Оракула (`OracleView` и
  `ui.internal.oracle`), рубашка карты и иконка приложения (`AppIcon`)
  остаются процедурными; процедурный кластер отрисовки лиц карт удалён.
- `org.fxstudy.oraclefx.ui.internal.magic` — общий неэкспортируемый слой
  магических кнопок и клавиатуры: `MagicTarget`/`MagicTargetProvider`
  (позиционный слот 0–9, свежие границы сцены,
  `MagicPlacement` `ABOVE`/`ABOVE_RIGHT`/`BELOW`/`LEFT`, действие и
  необязательный узел фокуса), `MagicButtonLayout` (чистая геометрия с
  масштабом, ограничение сценой и хитбокс), `MagicButtonOverlay` (Canvas поверх
  корня сцены, левитация, перехват только своих кликов с активацией по
  `press`+`release`, применение видимости/размера из `GraphicsSettings`,
  тестовый доступ к центрам/символам/радиусу), `MagicButtonRenderer`,
  `MagicButtonVisual`, `MagicSlotActivator` и `KeyboardNavigationService`
  (магические клавиши с подавлением в полях ввода, `FOCUS_TRAVERSAL`,
  `CONFIRM`, `BACK` по текущей `KeyBindings` через callbacks контекста и
  отключаемый фильтр на время захвата/конфликта в окне настроек).
- `org.fxstudy.oraclefx.ui.internal.oracle` — палитра, метрики, примитивы,
  рендереры сцены Оракула (включая стратегию `OracleRenderStrategy`, детальные
  `OracleDetailedRenderer`/`OracleDetailedBackdropRenderer` и кэш статических
  слоёв `OracleStaticLayerState`) и модель анимации (`OracleAnimationState`,
  `OraclePose`).
- `org.fxstudy.oraclefx.ui.internal.interaction` — неэкспортируемый слой
  интерактивности поверх рендереров FAST/DETAILED без зависимости от
  `engine.scene`: чистая геометрия попадания `OracleHitTester` (Оракул,
  хрустальный шар, свечи/стол и преобразование локальных координат в
  логические 760×900 через `OracleMetrics`), `OracleInteractionLogic` (выбор
  варианта реплики, общий кулдаун 1,5 с, разрешение кометы, внедряемые время и
  `RandomGenerator`), `OracleReaction`, чистая модель `OracleCometAnimation`
  (случайная или заданная траектория, прогресс, затухание), процедурный
  `OracleCometRenderer` на Canvas в палитре темы, а также ambient-паук
  детального варианта: чистая логика `OracleSpiderLogic` (случайный интервал
  появления 30–90 с, не более одного паука, только DETAILED и включённые
  фоновые события, запрет в активном гадании/печати/меню/модалках, убегание по
  клику в свою область, внедряемые часы и `RandomGenerator`) и процедурный
  `OracleSpiderRenderer` на Canvas в палитре темы без растровых ассетов.
  `OracleView` содержит отдельный `Canvas` фоновых событий (комета и паук),
  методы включения интерактивных объектов и фоновых событий, внедрения
  зависимостей ambient-событий и проверки блокировки сцены; слой не тянет
  тяжёлые ресурсы детального Оракула в FAST.
- `org.fxstudy.oraclefx.utils` — устаревшие тонкие точки входа генерации
  ассетов (`CursorAssetGenerator`, `CardMockupGenerator` с прежним позиционным
  корнем и флагами mockups, `PreviewGenerator`), делегирующие в
  `engine.pipe.AssetPipelineCli`; distribution-smoke (`DistributionSmoke`
  проверяет наличие и читаемость всех 10 локализованных JSON-фикстур
  `RU`/`EN`, сида `content/yes_no_seed.json`, PNG-карт, трёх курсоров, музыки и
  SFX, непустоту/различимость вариантов, загрузку H2-репозитория и пересоздание
  базы из сида); `RecordingSoundEffects`, `RecordingMusicEngine`,
  `LinkOpenerRecorder`; тонкая точка входа `UiSmoke` (CLI-контракт, каталог
  кадров первым аргументом, exit code и мост к `PngWriter`). Пакет входит в
  модуль `org.fxstudy.oraclefx`, но не экспортируется другим модулям,
  исключён из JaCoCo/Sonar coverage и не требует `java.desktop`.
- `org.fxstudy.oraclefx.utils.smoke` — общие помощники smoke-прогонов:
  `SmokeIsolation` (изолированные `Preferences` с обёртками настроек,
  временный каталог данных с `history.json`/`content.mv.db`, подмена
  `oraclefx.history.file`/`oraclefx.content.file`/`oraclefx.log.file`,
  установка и восстановление `LoggingService`, записывающие подмены
  звука/музыки/ссылок и запросов выхода, очистка и удаление узла
  `Preferences`), `SmokeLogLocation` (лог внутри удаляемого каталога данных
  или в каталоге результатов), `SmokeFxRuntime` (подъём JavaFX, загрузка
  production-FXML, стили и курсоры, показ окна и отчёт об ошибке запуска) и
  `SmokeFxSession` (окно/сцена/контроллер). Используются одновременно
  `UiSmokeContext`/`UiSmokeRunner` и
  `FullSmokeContext`/`FullSmokeRunner`.
- `org.fxstudy.oraclefx.utils.uismoke` — harness UI-smoke: `UiSmokeRunner`
  (оркестратор, запускает сцену через `SmokeFxRuntime`), `UiSmokeContext`
  (общая изоляция `SmokeIsolation`: `Preferences`, recorder'ы
  звука/музыки/ссылок/буфера обмена/диалога экспорта, временные `history.json`,
  `content.mv.db` и `oraclefx.log` через
  `oraclefx.history.file`/`oraclefx.content.file`/`oraclefx.log.file`, единый
  `YesNoContentRepository` для `TarotService`, восстановление свойств/сервиса
  логирования и очистка), `FxDriver` (ожидания и события FX-потока,
  снимки сцены), `UiSmokeAssert`, `ClipboardWriterRecorder`,
  `ExportChooserRecorder`; группы сценариев без наследования — в
  `utils.uismoke.scenarios` (`StartupMenuSettingsScenario`, `UserNameScenario`,
  `GraphicsParticlesScenario`, `GameFlowScenario`, `TypingShuffleScenario`,
  `WindowMinimumScenario`, `MagicKeyboardScenario`, `YesNoScenario`,
  `ActiveDeckPersistenceScenario`, `ReadingButtonBindingsScenario`,
  `Stage8IntegrationScenario`, `SpeechBubbleScenario`, `EngineSceneScenario`,
  `InteractionScenario`) с общим `ScenarioSupport`/`ScenarioFixture`.
  Сценарии этапа 14 дополнительно проверяют детерминированный вариант «Да или
  Нет» из упорядоченной тройки карт (`YesNoScenario`) и блокировку
  ambient-событий открытым окном ввода имени (`InteractionScenario`).
- `org.fxstudy.oraclefx.utils.fullsmoke` — отдельный полный сквозной прогон
  `make full-smoke` (не входит в `mvn verify`/`ui-smoke`/CI): `FullSmokeRunner`
  (точка входа, CLI-каталог по умолчанию `target/full-smoke` и общая
  FX-сцена через `SmokeFxRuntime`), `FullSmokeContext` (общая изоляция
  `SmokeIsolation` с `data-*` для истории, H2-контента и экспорта, логом
  `target/full-smoke/oraclefx.log`, recorder'ами и ссылками на окно/сцену/
  контроллер), `FullApplicationScenario` (полный пользовательский цикл),
  `FullSmokeEvidence`, `FullSmokeForbiddenFragment` (метка и значение
  запрещённого к логу фрагмента) и `FullSmokeLogValidator` (грамматическая
  проверка INFO старта/настроек/завершения по production-компонентам и
  перечислениям, отсутствия WARN/ERROR/stacktrace и приватных данных).
  Актуальный лог прикладывается к PR (не коммитится); правило зафиксировано в
  `AGENTS.md` и [docs/ui-smoke.md](ui-smoke.md).
- `src/test/java` зеркалирует пакеты production-кода: модели и сервисы
  (`content`: `ReadingRegistryTest`, `YesNoContentTest` (включая проверку
  содержательной различности вариантов после префикса), `YesNoComposerTest`
  (включая проверку попарной уникальности всех `474552 × 3` композиций и
  рекомендаций хешами), `H2YesNoContentRepositoryTest`,
  `H2YesNoContentRepositoryLoggingTest` (fallback H2 на ERROR без INFO,
  неожиданная ошибка чтения redacted и не маскируется), `TarotCatalogTest`;
  `game`: `TarotServiceTest`, `YesNoReadingIntegrationTest`; `storage`:
  `ApplicationDataDirectoryTest`; `logging`: `LoggingServiceTest` (формат,
  уровни, stacktrace, redacted-ошибки, ротация 5 МБ × 3, override, отказ
  файла/каталога, потокобезопасность), `AppLogTest` (инициализация,
  подмена/восстановление, необработанные исключения); `history`:
  `ReadingHistoryServiceTest`, `ReadingHistoryLoggingTest` (ошибки записи и
  чтения истории без текста вопроса/предсказания);
  `export`: `ReadingExportWriter`, `ReadingTextFormatter`; `settings`:
  `ApplicationSettings*` (включая активную колоду по умолчанию/при повреждении
  и сохранение остальных полей), `ApplicationSettingsPreferences*` (ключ
  `application.active.deck`, откат legacy-дубликатов привязок без сброса
  остальных настроек), `GraphicsSettings*`, `KeyBindings*`, `SoundSettings*`,
  `WindowMode*`, `InterfaceLanguagePreferences*`, `MusicTheme*`,
  `ReadingButtonBindingsTest` (уникальность пар); `audio`: звуковые и
  музыкальные движки; `i18n`: `MessagesTest` (включая локализованные пометки и
  сообщения занятых пар); `ui.internal`: `KeySymbol`, `AppCursors`,
  layout/палитра; `ui.internal.magic`: `MagicButtonLayout`; `ui.internal.speech`:
  `DetailedSpeechBubbleRenderer`; `ui.internal.oracle`: `OracleAnimationState`,
  `OracleRenderStrategy`; `ui.internal.interaction`: `OracleHitTester`,
  `OracleInteractionLogic`, `OracleCometAnimation`, `OracleSpiderLogic`;
  `controller`: `TarotControllerDependenciesTest` (передача точного
  `YesNoContentRepository` в `TarotService`), `OracleBlipSpeaker`,
  `RevealCoordinator`, `ReadingFlowCoordinatorTest` (восстановление активной
  колоды, сохранение при старте гадания/вопросе, поведение при сбросе),
  `ReadingFlowCoordinatorLoggingTest` (ошибка старта гадания redacted со
  stacktrace, успешные операции без INFO);
  `launcher`: конвейер запуска, сплэш, режим окна, `StartupPreparationTest`
  (единственный прогретый H2-репозиторий переиспользуется `TarotService`),
  `TarotApplicationLoggingTest` (redacted-ошибка старта со stacktrace) и
  `UncaughtExceptionHandlersTest` (redacted-лог и stacktrace в stderr);
  `engine.pipe`: `AssetPipelineCliTest` — CLI, размеры и побайтная повторяемость
  курсоров, превью и mockup-карт, совпадение курсоров с committed-ресурсами по
  декодированным пикселям с допуском, `CursorImageComparatorTest` — границы
  допуска и инварианты `RgbaPngImage`/`CursorImageComparator`, и `PngWriterTest`
  — структура PNG и пиксели во временных каталогах;
  `engine.scene`: геометрия, точки, границы, палитра, кисти, формы, слои, кадр
  и `SceneEngine`; `engine.sdk`: неизменяемость контрактов, отсутствие
  запрещённых зависимостей и ошибки валидатора; `utils.uismoke`: структура
  harness/сценариев, `UiSmokeHarnessTest` (изоляция истории и контента);
  `utils.fullsmoke`: `FullSmokeLogValidatorTest`
  (отсутствие лога/событий, грамматика значений настроек, WARN/ERROR/
  stacktrace, запрещённые данные) и `FullSmokeContextTest` (изоляция
  `Preferences`, файлов и лога). FX-сценарии,
  не выразимые модульными тестами,
  проверяются `UiSmoke` (окно имени, привязки кнопок с занятыми парами и
  автоподбором, откат legacy-дубликатов, сохранение активной колоды между
  перезапусками, дневное гадание и «Да или Нет», меню, окно настроек, история,
  копирование/экспорт, магические кнопки, клавиатура, голос Оракула, частицы,
  настройки графики/скорости печати/варианта Оракула/режима окна, интерактивные
  объекты, комета и ambient-паук DETAILED, контрольный кадр `engine.scene`,
  минимальное окно, ошибки FX-потока).

## Правила кода

- Не тянем Lombok и DI-фреймворки.
- Каждый именованный тип (`class`, `record`, `enum`, `interface`) — в
  отдельном файле; вложенных именованных типов в production-коде нет.
- Лямбды и анонимные классы допустимы.
- Служебные типы UI — в неэкспортируемом пакете `org.fxstudy.oraclefx.ui.internal`
  и его подпакетах.
- Служебные типы аудио — в неэкспортируемом пакете
  `org.fxstudy.oraclefx.audio.internal`.
- Служебная реализация H2-репозитория контента — в неэкспортируемом пакете
  `org.fxstudy.oraclefx.logic.service.content.internal`; `module-info.java`
  требует `com.h2database` и `java.sql`, а потребители работают через
  `logic.service.content.YesNoContentRepository`.
- Границы движка: `engine.pipe` — только явная генерация ассетов (CLI,
  тесты, сборка), не рантайм и не холодный запуск; `engine.scene` — чистый
  переиспользуемый Canvas-слой без `controller`/`launcher`/`Preferences` и без
  чтения ресурсов; `engine.sdk` — контракты и валидатор без загрузки файлов и
  без зависимостей от UI/логики. Рантайм приложения пока использует
  существующие рендереры; новый код сцены и будущие фигурные предсказания
  строятся на `engine.scene`, а не на внутренних классах конкретного
  рендерера.
- Язык интерфейса и контента единый: русский или английский. Локализуются
  кнопки, меню, подписи счётчика, подсказки поля вопроса, шаблон ответа на
  вопрос, приветствие Оракула, окно знакомства и имя пользователя в шаблонах
  `{name}`, названия гаданий, короткие подписи кнопок и слотов, заголовки пяти
  секций дневного гадания, названия карт, толкования, предсказания, реплики и
  подписи позиций Оракула, реакции интерактивных объектов (по три варианта на
  объект), подписи/ранги на лицах карт и сообщения об ошибке/fallback Оракула.
  JSON-контент лежит в `fixtures/ru/` и `fixtures/en/` по единой схеме из 5
  JSON-файлов; каждая динамическая запись содержит ровно три непустых
  различимых варианта. Контент «Да или Нет» (подписи, шаблоны классов итога и
  глоссарий 78 карт) лежит отдельно в версионированном сиде
  `content/yes_no_seed.json` и загружается через `YesNoContentRepository`/H2;
  три варианта каждой позиции карты содержательно различаются (смысловая часть
  после префикса не повторяется). Языковые каталоги, текст Оракула и H2-контент
  загружаются лениво по выбранному языку; каталоги и текст Оракула возвращают
  полный локализованный fallback при ошибке или некорректном содержимом файла,
  а H2 при ошибке работает на валидированном сиде в памяти; случайный выбор
  варианта (кроме «Да или Нет») идёт через `RandomVariantSelector` с
  внедряемым `RandomGenerator`:
  дневное предсказание (пять локализованных секций, заголовки из `Messages`),
  ответ на вопрос и толкования выбираются на каждый расклад/вопрос; в раскладе
  на три карты позиции `past`, `present`, `future` выбираются независимо (27
  комбинаций на карту); в «Да или Нет» вариант один на всю тройку и задаёт
  тексты всех трёх карт и рекомендации, а его индекс детерминированно
  вычисляется из упорядоченной тройки id карт в порядке «Да»/«Нет»/
  «Рекомендация» стабильной функцией `mod 3` (явные `fixedIndices` при
  восстановлении истории и перелокализации имеют приоритет); Оракул выбирает
  новый вариант перед каждой репликой (приветствие, вступление, призыв, фраза о
  перемешивании). При смене языка активный расклад, подписи позиций, лица карт,
  кэш и контент «Да или Нет» перерисовываются, а выбранные индексы вариантов
  сохраняются (`RU-вариант N ↔ EN-вариант N`), чтобы смысл не менялся случайно;
  fallback Оракула всегда на выбранном языке.
- Между запусками сохраняются язык интерфейса, настройки звука (громкость
  музыки и эффектов, mute, музыкальная тема, речь Оракула), настройки графики
  (частицы, анимации карт, анимация Оракула, левитация магических кнопок,
  плавная прокрутка, вариант Оракула, режим окна, интерактивные объекты,
  фоновые события, видимость и размер магических кнопок), раскладка клавиш
  (14 действий, включая `F11`) и настройки приложения (скорость печати, имя
  пользователя, привязки четырёх уникальных кнопок гаданий и вид активной
  колоды; по умолчанию и при повреждении — `FULL`, а остаток карт, порядок
  колод и перемешивание между запусками не сохраняются). История гаданий
  хранится отдельно в версионированном `history.json` в пользовательской папке
  данных приложения. Сброс колоды сохраняет язык, активную колоду, имя
  пользователя, привязки кнопок, настройки звука, графики, приложения и
  раскладку, но сбрасывает обе колоды и состояние интерфейса.
- Завершённое гадание один раз добавляется в историю (последние 100 записей,
  новые сверху); отмена, сброс колоды, новый расклад и смена языка записей не
  создают. Копирование и экспорт предсказания используют общий формат
  `ReadingTextFormatter`, экспорт пишет UTF-8 через `ReadingExportWriter`;
  ошибки копирования/записи показываются статусом и не прерывают гадание.
  Запись истории на текущем языке восстанавливается через
  `TarotService.restoreReading` с fallback на сохранённый снимок (для новых
  записей — по `readingId`, включая контент «Да или Нет» из H2; старые записи
  без `readingId` открываются из снимка).
- Контент «Да или Нет» и его H2-база изолированы интерфейсом
  `YesNoContentRepository`: приложение создаёт/обновляет `content.mv.db` в
  пользовательской папке данных (общее разрешение пути —
  `ApplicationDataDirectory`) из `content/yes_no_seed.json` (схема и контент
  версионированы; при повреждении/несовпадении версии файл пересоздаётся,
  ошибка записи/БД не роняет приложение), а UI-smoke и тесты подменяют путь
  свойством `oraclefx.content.file`. В приложении используется единственный
  экземпляр `H2YesNoContentRepository` из `StartupPreparation`; неожиданные
  ошибки чтения не маскируются под отсутствие БД и логируются redacted.
  Бинарные файлы `*.mv.db` не коммитятся; будущий перенос остальных фикстур в
  БД не должен менять потребителей.
- Логирование идёт только через сервисный слой
  `org.fxstudy.oraclefx.logic.service.logging` (`LoggingService`/`AppLog`), без
  сети, удалённых сервисов, новых зависимостей и UI-переключателя. Матрица
  событий, ротация 5 МБ × 3, override `oraclefx.log.file`, отказ файла и
  приватность/анонимизация (никогда не логировать имя пользователя, вопрос,
  предсказания, карты/расклад и буфер обмена) описаны в
  [docs/logging.md](logging.md).
- Внешние ссылки открываются через `LinkOpener`: в приложении —
  `HostServicesLinkOpener` на JavaFX `HostServices.showDocument` (без AWT),
  в UI-smoke — записывающая реализация без запуска браузера. Сбой открытия
  не роняет приложение и передаёт точный URL в fallback (буфер обмена).
- Звуковой слой отделён от контроллера интерфейсом `SoundEffects`: в
  приложении работает `AudioClipSfxEngine`, в UI-smoke — no-op/записывающая
  реализация. Короткие эффекты играются через `AudioClip`, а `card-shuffle`
  — через fadeable `MediaPlayer`-адаптер, чтобы менять громкость в полёте.
  Маппинг эффектов: `ui-click` — кнопки, пункты меню и магические кнопки (не
  свободный клик), `card-drop` — каждая раздаваемая карта по шагу анимации,
  `card-pick` — клик по обложке, `card-flip`/`card-flip-2` — случайный
  вариант при раскрытии, `card-shuffle` — авто-перемешивание с плавным
  затуханием к концу анимации, `reset` — кнопка сброса, `prediction-reveal` —
  начало печати предсказания, `oracle-blip` — ритмичная blip-речь каждые 2–3
  напечатанных символа реплик Оракула в речевом облаке с небольшой вариацией
  громкости/скорости (не для названий карт и предсказания). Ошибки аудио и
  ресурсов не прерывают сценарий; `stopOracleBlip` немедленно прекращает blip
  при пропуске, отмене, новой реплике, сбросе, новом раскладе и выключении
  речи Оракула; `oracle-voice` вместо blip не подставляется. Магические кнопки
  скрываются и перестают срабатывать при `GraphicsSettings.magicButtonsVisible`
  и масштабируются по `magicButtonsSizePercent`; частицы (звёзды
  фона, моты Оракула, блёстки переворота карт) отключаются флагом
  `GraphicsSettings.particlesEnabled` без остановки ауры, свечения, теней и
  основных анимаций; флаги анимаций карт, анимации Оракула, левитации
  магических кнопок и плавной прокрутки применяются сразу, сохраняя логику
  гадания, печать и звук.
- Интерактивность сцены Оракула не зависит от `engine.scene` и включена в
  обоих вариантах FAST/DETAILED: клики по Оракулу, хрустальному шару и
  свечам/столу запускают локализованный мини-диалог (3 варианта RU/EN на
  объект) в речевом облаке с печатью, blip-речью и таймером скрытия, общий
  кулдаун реакций — 1,5 с; клик по свободному пространству запускает
  процедурную комету на отдельном Canvas фоновых событий без тяжёлых ассетов
  DETAILED. Реакции и комета заблокированы во время активного гадания, печати,
  открытого меню и модальных окон (настройки, история, подтверждение); клик по
  пустому месту во время печати по-прежнему только пропускает печать.
  «Интерактивные объекты» и «Фоновые события» — независимые флаги настроек
  графики с немедленным применением и сохранением в `Preferences`; они не
  управляются флагами частиц и анимации Оракула. Видимая реакция и подписи
  тумблеров переводятся при смене языка на лету. В DETAILED-варианте
  дополнительно работает ambient-событие «паук»: процедурный Canvas-паучок
  появляется раз в случайный интервал 30–90 с только вне активного гадания,
  печати, открытого меню и модальных окон, одновременно не более одного; при
  клике по своей области убегает, а клики вне области не перехватывает и не
  ломает фокус/печать. В FAST-варианте паука нет; паук управляется тумблером
  «Фоновые события», не зависит от `particlesEnabled`/`oracleAnimationsEnabled`
  (кроме собственной отрисовки) и получает внедряемые через контроллер
  `Clock` и `RandomGenerator` для детерминированных тестов и UI-smoke.
- Источники и лицензии аудио зафиксированы в `sfx/AUTHORS.md` (Pixabay
  Content License, авторы, дата доступа, происхождение `oracle-blip`) и
  `music/AUTHORS.md` (Suno AI, бесплатный тариф; лицензия не заявлена —
  владелец проекта обязан проверить действующие условия Suno AI до
  распространения, публикации или коммерческого релиза); при добавлении
  новых аудиоресурсов эти файлы нужно обновлять.
- Печать и анимации управляются независимо и должны безопасно отменяться;
  запоздавшие колбэки отменённых действий игнорируются по поколению.
- Шрифты бандлим в `fonts` и подключаем через CSS, не системными именами.
- Production-код не должен зависеть от `java.desktop` (AWT/ImageIO);
  изображения и превью рисуются средствами JavaFX и кодируются без AWT.
- Именование, уровни абстракции и магические числа — по
  [ADR 0004](adr/0004-mental-programming-and-naming.md).
