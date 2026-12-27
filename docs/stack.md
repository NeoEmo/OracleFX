# Стек и правила проекта

## Стек

### Платформа и UI

- **Java 25 (LTS)** — `--release 25`.
- **JavaFX 25.0.5.1 (LTS)** — модули `javafx-controls`, `javafx-fxml` и
  `javafx-media`; `java.prefs` используется для сохранения языка интерфейса,
  настроек звука (включая речь Оракула), настроек графики (частицы, анимации
  карт, анимация Оракула, левитация магических кнопок, плавная прокрутка,
  видимость и размер магических кнопок, вариант Оракула, режим окна), скорости
  печати и раскладки клавиш. История гаданий хранится отдельно — в
  версионированном JSON-файле `history.json` в пользовательской папке данных
  приложения (`%APPDATA%/OracleFX` в Windows, `$XDG_DATA_HOME/oraclefx` или
  `~/.local/share/oraclefx` в Linux), а не в `Preferences`.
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
  `ui`, `launcher`, `controller` и `utils`.
- **SonarCloud** — `projectKey=NeoEmo_OracleFX`, `organization=neoemo`,
  анализ только из CI, токен в секрете `SONAR_TOKEN`; Automatic Analysis
  выключен; `sonar.coverage.exclusions` повторяет исключения JaCoCo
  (`ui`, `launcher`, `controller`, `utils`), `sonar.cpd.exclusions` исключает `ui`.
- **Dependabot** — обновления Maven-зависимостей и GitHub Actions с
  conventional-префиксами `build(deps)` и `ci(deps)`.

Сторонние библиотеки и их версии описаны в [docs/libraries.md](libraries.md).

## Раскладка ресурсов

Пути к ресурсам в Java-коде централизованы в
`org.fxstudy.oraclefx.resources.ResourcePaths`: FXML-разметка, CSS-стили,
корни фикстур, шрифтов, музыки, SFX, курсоров и PNG-карт, а также имя bundle
сообщений. Ниже — фактическая раскладка файлов.

- `src/main/resources/org/fxstudy/oraclefx/fixtures/` — симметричные
  языковые каталоги `ru/` и `en/` (по 6 JSON-файлов каждый): `cards.json`,
  `predictions/question.json`, `predictions/full-one.json`,
  `predictions/major-one.json`, `predictions/three-card.json` и
  `text/oracle.json`; старые постраничные фикстуры и общий корень без языка
  удалены. Схема: `cards.json` — `{id, name}` для 78 карт;
  `predictions/question.json` и `predictions/full-one.json` — `{id, variants:
  [3 строки]}` для 78 карт; `predictions/major-one.json` — `{id, variants:
  [{energy, action}, ...]}` для 22 старших арканов (пара «энергия дня + совет»
  выбирается целиком); `predictions/three-card.json` — `{id, past: [3],
  present: [3], future: [3]}` для 78 карт. `text/oracle.json` — массивы по 3 варианта для `welcome`,
  `intro`, `drawPrompt`, `pastPrompt`, `presentPrompt`, `futurePrompt` и
  `reshufflePhrase`; фиксированные `pastLabel`, `presentLabel`, `futureLabel`
  остаются строками. Каждая динамическая запись содержит ровно три непустых
  варианта, id полны и уникальны; загрузчик и каталог падают при нарушении
  контракта. Все 12 файлов входят в JAR, jlink-образ и упакованное приложение;
  их наличие и читаемость проверяют `DistributionSmoke` и
  `make distribution-check`.
- `src/main/resources/org/fxstudy/oraclefx/messages.properties` и
  `messages_en.properties` — пользовательские строки интерфейса для RU и EN.
  FXML не содержит зашитых переводимых подписей: кнопки, меню, счётчик и
  подсказку поля вопроса выставляет контроллер из `Messages`.
- `src/main/resources/org/fxstudy/oraclefx/styles/` — CSS.
- `src/main/resources/org/fxstudy/oraclefx/fonts/` — шрифты, подключаемые
  через CSS.
- `src/main/resources/org/fxstudy/oraclefx/cursors/` — PNG-курсоры 32×32 RGBA
  с прозрачным фоном: `default.png` (спокойный магический указатель),
  `interactive.png` (более яркий вариант с дополнительным свечением, искрами
  и бирюзовым акцентом) и `text.png` (магический курсор выделения для поля
  вопроса). Hotspot `default`/`interactive` — (4, 4), `text` — (16, 16).
  Runtime только загружает PNG; воспроизводимая генерация —
  `utils/CursorAssetGenerator` через JavaFX Canvas и `PngWriter`, без AWT. Все
  три PNG входят в JAR, jlink-образ и упакованное приложение; их наличие
  проверяют `DistributionSmoke` и `make distribution-check`.
- `src/main/resources/org/fxstudy/oraclefx/cards/` — 78 PNG-ассетов лиц карт
  `card-00.png … card-77.png` (900×1560): рамка, декор, иллюстрация,
  скруглённое внутреннее окно, виньетка и золотой кант без текста; подписи,
  ранги и значки масти дорисовываются в рантайме через `CardFaceLabels`.
  Рядом лежит `README.md` с таблицей `card-NN → id → название → источник`.
  Ассеты собраны `utils/CardMockupGenerator` из сгенерированных иллюстраций
  (Muse Image 2 по мотивам Rider–Waite–Smith 1909, public domain); их наличие
  проверяют `DistributionSmoke` и `make distribution-check`.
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
- `tarot-preview/` обновляется командой `make preview`; UI-сценарии
  проверяются `make ui-smoke`, дистрибутив — `make distribution-check`.

## Контракт палитры

- Брендовые цвета Java-кода объявлены один раз в
  `org.fxstudy.oraclefx.ui.internal.AppPalette`: `GOLD`, `TEAL`, `PALE_CREAM`,
  `SOFT_GOLD`, `VIOLET` и `TEXT_GOLD`; прозрачность задаётся
  `AppPalette.withAlpha(color, alpha)` с ограничением диапазона 0..1.
- `CardPalette` не наследует `AppPalette`, а композиционно использует её как
  источник брендовых цветов: алиасы и операции `goldColor`/`withAlpha`
  делегируют в `AppPalette`, а в `CardPalette` остаются только карточные
  оттенки и смешивание цветов.
- В CSS темы `Theme.css` корневой блок `.root` объявляет looked-up colors
  `-app-gold`, `-app-teal`, `-app-cream`, `-app-text-gold`, `-app-violet` и
  семантические alpha-токены для повторяющихся брендовых `rgba`; правила
  ссылаются на эти токены вместо повторения hex-литералов.
- Иллюстративные градиенты и уникальные локальные оттенки могут оставаться в
  своих рендерерах по [ADR 0004](adr/0004-mental-programming-and-naming.md);
  общие брендовые цвета берутся из `AppPalette`/`CardPalette` и корневых
  CSS-токенов.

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
  `WindowMode` к главному окну.
- `org.fxstudy.oraclefx.logic.model.card` — модель карт.
- `org.fxstudy.oraclefx.logic.model.deck` — виды колод и `TarotDeck`.
- `org.fxstudy.oraclefx.logic.model.prediction` — модели предсказаний:
  `TextPrediction`, `MajorPrediction` (список пар `MajorPredictionVariant` с
  `energy`/`action`), `ThreeCardPrediction`,
  `Reading`, `VariantIndices`, `OracleTextVariants`,
  `QuestionText`, `SpreadPosition`, `SpreadSize`.
- `org.fxstudy.oraclefx.logic.model.spread` — доменный ход расклада
  `SpreadSession` (вытягивание по одной карте на клик, позиции по порядку
  кликов, сборка итогового предсказания) и `ReadingComposer`.
- `org.fxstudy.oraclefx.logic.service` — корневой пакет без production-классов;
  сервисы разложены по подпакетам ниже.
- `org.fxstudy.oraclefx.logic.service.content` — загрузка и выбор контента:
  каталог `TarotCatalog` (стандартный каталог загружается лениво и кэшируется
  отдельно для `RU` и `EN`), загрузчик `TarotContentLoader` (читает `fixtures/<code>/` и
  валидирует id, дубли, непустые значения и ровно три варианта), JSON-форма
  `OracleTextJson`, `RandomVariantSelector` (выбор индекса/элемента через
  внедряемый `RandomGenerator`) и сервис текста Оракула `OracleTextService`
  (выбирает вариант перед каждой репликой и возвращает полный локализованный
  fallback выбранного языка при ошибке загрузки).
- `org.fxstudy.oraclefx.logic.service.game` — `TarotService`: гадание на двух
  колодах, ходы расклада, ответы на вопросы, случайный выбор вариантов на
  каждый расклад/вопрос и пересборка активного расклада при смене языка с
  сохранением выбранных индексов вариантов.
- `org.fxstudy.oraclefx.logic.service.settings` — хранение настроек в
  `Preferences` на одном корневом узле без взаимной перезаписи ключей
  (`PreferenceValues`): `InterfaceLanguagePreferences` (язык интерфейса; по
  умолчанию и при повреждённом значении — русский),
  `SoundSettings`/`SoundSettingsPreferences` (громкость музыки 35%, эффектов
  60%, mute off, тема «Ночной ритуал» и флаг речи Оракула on по умолчанию),
  `GraphicsSettings`/`GraphicsSettingsPreferences` (частицы, анимации карт,
  анимация Оракула, левитация магических кнопок и плавная прокрутка включены по
  умолчанию; магические кнопки видимы и 100% по умолчанию, диапазон размера
  60–140%; вариант Оракула `OracleVariant` — `FAST` или `DETAILED`, по
  умолчанию `FAST`; режим окна `WindowMode` — максимизировано по умолчанию,
  пресеты `1280×720`/`1600×900`/`1920×1080` и полный экран),
  `ApplicationSettings`/`ApplicationSettingsPreferences` (скорость печати
  10–100 мс, по умолчанию 50 мс), `KeyBindings`/`KeyBindingsPreferences`
  (14 действий: 10 магических слотов 1–0, `TAB`, `ESC`, `ENTER` и `F11` для
  полного экрана; конфликты, замена, отвязка, сброс, явное «не назначено»;
  повреждённые значения откатываются к дефолтам, коллизия — к дефолтной
  раскладке), `MusicTheme`, `OracleVariant`, `WindowMode`, `KeyBindingAction`
  и `PreferenceValues`.
- `org.fxstudy.oraclefx.logic.service.history` — история последних 100
  завершённых гаданий: `ReadingHistoryEntry`, `ReadingHistoryView`,
  `ReadingKind`, версионированное JSON-хранилище `ReadingHistoryStore`
  (`history.json`, атомарная запись через временный файл; повреждённый файл или
  неизвестная версия дают пустую историю) и сервис `ReadingHistoryService`
  (добавление записи один раз на гадание, вытеснение старых записей сверх
  лимита, очистка, восстановление предсказания на текущем языке через
  `TarotService.restoreReading` с fallback на снимок из записи). Путь по
  умолчанию — пользовательская папка данных приложения; для UI-smoke путь
  подменяется системным свойством `oraclefx.history.file`. Ошибка записи файла
  не прерывает гадание.
- `org.fxstudy.oraclefx.logic.service.export` — копирование и экспорт
  предсказания: `ReadingTextFormatter` формирует `.txt`-текст с заголовком,
  датой, необязательным вопросом, картами и предсказанием на текущем языке, а
  `ReadingExportWriter` безопасно пишет UTF-8-файл через временный файл с
  атомарным перемещением и именем по умолчанию
  `oraclefx-reading-<дата>.txt`.
- `org.fxstudy.oraclefx.logic.service.audio` — звуковой и музыкальный слой:
  `SoundEffect`, `SoundEffects`, `SilentSoundEffects`, `MusicEngine`,
  `SilentMusicEngine`, плейлист `MusicPlaylist`, кривые затухания `ShuffleFade`
  и появления/crossfade `MusicFade`, ритм и вариация blip-речи Оракула
  `OracleBlipRhythm`, `OracleBlipVariation`.
- `org.fxstudy.oraclefx.logic.service.link` — внешние ссылки `ExternalLink`,
  `LinkOpener` и `ResilientLinkOpener`.
- `org.fxstudy.oraclefx.logic.service.i18n` — локализация `Messages` и
  `InterfaceLanguage`: коды `ru`/`en` выбирают `messages*.properties` и
  языковой каталог контента `fixtures/ru`/`fixtures/en`.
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
  classpath-путей к FXML-разметке, CSS-стилям, фикстурам, шрифтам, музыке,
  SFX, каталогу курсоров (`cursors/` с `default.png`, `interactive.png` и
  `text.png`), PNG-лицам карт (`cards/card-NN.png`) и имени bundle сообщений;
  пакет покрывается модульным тестом и не исключается из JaCoCo/Sonar
  coverage.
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
  колода, счётчик и вопрос сохраняются, а названия карт, предсказание,
  речевое облако Оракула и подписи позиций обновляются на новом языке с
  сохранением выбранных индексов вариантов (активные typewriter'ы при этом
  отменяются без побочных эффектов завершения, а незавершённая печать названия
  карты продолжается на новом языке).
  `SpeechKind`, `SpeechPart` и `PendingCardReveal` вынесены в отдельные
  package-private типы пакета `controller`; ответственности вынесены
  в отдельные типы: `AppMenu` строит встроенную в сцену прокручиваемую панель
  выпадающего меню (пункты «Настройки», «История», «Выход», разделитель и
  ссылки, фокус первого пункта, `↑`/`↓` и `TAB`/`SHIFT+TAB` по пунктам,
  плавная прокрутка `Page Up`/`Page Down`, закрытие по выбору/`ESC`/клику
  вне/смене контекста; без магических кнопок); `SettingsWindow` строит
  модальное окно настроек без системной обёртки (`StageStyle.TRANSPARENT`) с
  внутренним перетаскиваемым заголовком и круглой кнопкой закрытия с векторным
  SVG-крестиком (центр перекрестия совмещён с центром кнопки), вкладками
  «Звук», «Графика», «Управление», «Приложение» и крупной красной кнопкой
  «Выход» во всю ширину; вкладка «Графика» содержит секции в порядке «Окно»
  (пресеты режима окна, затем полный экран), «Анимации» (частицы, анимации
  карт, анимация Оракула, левитация магических кнопок, плавная прокрутка),
  «Оракул» (быстрый/детальный вариант) и «Магические кнопки» (видимость и
  размер 60–140%); вкладка «Приложение» содержит язык, скорость печати
  10–100 мс и очистку истории с подтверждением; вкладки «Звук», «Графика» и
  «Приложение» прокручиваются `ScrollPane` с `Page Up`/`Page Down` и
  автоскроллом к фокусу, окно 680×680 (минимум 600×440); окно обновляет
  подписи и применяет изменения через `SettingsWindowActions` и
  `KeyBindingsActions`; `HistoryWindow` показывает модальное окно истории в
  стиле окна настроек (список записей, детали выбранной, пустое состояние,
  закрытие по `ESC`/кнопке с возвратом фокуса на «Меню»); `KeyBindingsPanel`
  ведёт список 14 действий, захват клавиши, подтверждение конфликта
  «Заменить/Отмена», состояние «Не назначено», сброс и плавную прокрутку
  `Page Up`/`Page Down` через общий `SmoothScroller`;
  `SettingsTab`/`SettingsKeyboardContext` задают вкладки, порядок фокуса и
  иерархию `BACK` окна настроек без магических кнопок; `OracleBlipSpeaker` ведёт
  ритм, вариацию, включение/выключение и сброс blip-речи Оракула (при
  выключении сразу останавливает blip и не генерирует новые, без подмены на
  `oracle-voice`); `ReadingFlowCoordinator` хранит активную колоду, текущий ход,
  поколение взаимодействия и независимые `Typewriter` для речевого
  облака/карт/предсказания, запускает/раскрывает/сбрасывает расклад, отвечает
  на вопрос, пропускает печать и отменяет устаревшие колбэки, а
  `hasActiveReading()`/`cancelActiveReading()` отменяют незавершённое гадание
  без сброса колод; `ClipboardLinkFallback` копирует URL в буфер обмена как
  fallback ссылок; `RevealCoordinator` синхронизирует завершение переворота и
  печати названия карты; взаимодействие с контроллером идёт через пакетные
  интерфейсы `ReadingFlowActions`, `AppMenuActions`, `KeyBindingsActions` и
  `SettingsWindowActions`. `TarotController` также применяет `GraphicsSettings`
  (включая `OracleVariant` и `WindowMode` через `WindowModeApplier`) к сценам
  Оракула и карт, управляет языком/звуком/графикой/раскладкой и скоростью
  печати, ведёт `ReadingHistoryService`, копирование/экспорт предсказания со
  статусом и обновляет магические кнопки при смене состояния, включая
  видимость и размер. Пропуск, отмена, новая реплика, сброс и новый расклад
  останавливают blip-речь. `MainMagicContext` задаёт цели магических кнопок
  главного окна (действия и поле вопроса — слоты 0–5, поле вопроса — с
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
- `org.fxstudy.oraclefx.ui.internal.art` — отрисовка карт: фасад
  `TarotCardRenderer` (PNG-ассет лица из `ResourcePaths.cardFace` + рантайм
  подписи), `CardFaceLabels` (ранги, значки масти и подпись поверх PNG на
  выбранном языке; верхняя метка карты вычисляется из локализованного
  названия, поэтому в EN туз становится `ACE`), `CardBackRenderer`
  (процедурная рубашка), палитра `CardPalette` (брендовые цвета
  композиционно из `AppPalette` и карточные оттенки), шрифты `CardFonts`,
  геометрия `CardGeometry`, визуальные метаданные `CardVisuals` и примитивы
  `CardDrawingPrimitives`. Старые процедурные `CardFaceRenderer`,
  `art.major.*` и `art.minor.*` помечены `@Deprecated(forRemoval = true)` и в
  рантайме не используются.
- `org.fxstudy.oraclefx.ui.internal.magic` — общий неэкспортируемый слой
  магических кнопок и клавиатуры: `MagicTarget`/`MagicTargetProvider`
  (позиционный слот 0–9, свежие границы сцены,
  `MagicPlacement` `ABOVE`/`ABOVE_RIGHT`/`BELOW`/`LEFT`, действие и
  необязательный узел фокуса), `MagicButtonLayout` (чистая геометрия с масштабом, ограничение
  сценой и хитбокс), `MagicButtonOverlay` (Canvas поверх корня сцены,
  левитация, перехват только своих кликов с активацией по `press`+`release`,
  применение видимости/размера из `GraphicsSettings`, тестовый доступ к
  центрам/символам/радиусу), `MagicButtonRenderer`, `MagicButtonVisual`,
  `MagicSlotActivator` и `KeyboardNavigationService` (магические клавиши с
  подавлением в полях ввода, `FOCUS_TRAVERSAL`, `CONFIRM`, `BACK` по текущей
  `KeyBindings` через callbacks контекста и отключаемый фильтр на время
  захвата/конфликта в окне настроек).
- `org.fxstudy.oraclefx.ui.internal.oracle` — палитра, метрики, примитивы,
  рендереры сцены Оракула (включая стратегию `OracleRenderStrategy`, детальные
  `OracleDetailedRenderer`/`OracleDetailedBackdropRenderer` и кэш статических
  слоёв `OracleStaticLayerState`) и модель анимации (`OracleAnimationState`,
  `OraclePose`).
- `org.fxstudy.oraclefx.utils` — генерация превью, PNG-курсоров
  (`CursorAssetGenerator`), mockup/рантайм-карт (`CardMockupGenerator`,
  режимы с подписями и `--textless`), distribution-smoke (`DistributionSmoke`
  проверяет наличие и читаемость всех 12 локализованных JSON-фикстур `RU`/`EN`,
  PNG-карт, трёх курсоров, музыки и SFX); входит в модуль
  `org.fxstudy.oraclefx`, но не экспортируется другим модулям, исключён из
  JaCoCo/Sonar coverage и не требует `java.desktop`. UI-smoke разложен на
  тонкую точку входа `UiSmoke` (CLI-контракт, каталог кадров первым
  аргументом, exit code) и пакет `utils.uismoke`: `UiSmokeRunner`
  (оркестратор), `UiSmokeContext` (изолированные `Preferences`, recorder'ы
  звука/музыки/ссылок/буфера обмена/диалога экспорта, временный файл истории),
  `FxDriver` (ожидания и события FX-потока, снимки сцены), `UiSmokeAssert`,
  `ClipboardWriterRecorder`, `ExportChooserRecorder`; `RecordingSoundEffects`,
  `RecordingMusicEngine` и `LinkOpenerRecorder` лежат в корне `utils`, а
  группы сценариев — в `utils.uismoke.scenarios` (`StartupMenuSettingsScenario`,
  `GraphicsParticlesScenario`, `GameFlowScenario`, `TypingShuffleScenario`,
  `WindowMinimumScenario`, `MagicKeyboardScenario`,
  `Stage8IntegrationScenario`, `SpeechBubbleScenario`) с общим
  `ScenarioSupport`/`ScenarioFixture`.
- `src/test/java` зеркалирует пакеты production-кода: модели и сервисы
  (`settings`: `ApplicationSettings*`, `GraphicsSettings*`, `KeyBindings*`,
  `SoundSettings*`, `WindowMode*`, `InterfaceLanguagePreferences*`,
  `MusicTheme*`; `history`: `ReadingHistoryService`; `export`:
  `ReadingExportWriter`, `ReadingTextFormatter`; `audio`: звуковые и
  музыкальные движки; `i18n`: `Messages`; `ui.internal`: `KeySymbol`,
  `AppCursors`, layout/палитра; `ui.internal.magic`: `MagicButtonLayout`;
  `ui.internal.speech`: `DetailedSpeechBubbleRenderer`; `ui.internal.oracle`:
  `OracleAnimationState`, `OracleRenderStrategy`; `utils.uismoke`: структура
  harness/сценариев; `launcher`: конвейер запуска, сплэш и режим окна;
  `controller`: `TarotControllerDependencies`, `OracleBlipSpeaker`,
  `RevealCoordinator`). FX-сценарии, не выразимые модульными тестами,
  проверяются `UiSmoke` (меню, окно настроек, история, копирование/экспорт,
  магические кнопки, клавиатура, речевое облако Оракула, частицы, настройки
  графики/скорости печати/варианта Оракула/режима окна, минимальное окно,
  ошибки FX-потока).

## Правила кода

- Не тянем Lombok и DI-фреймворки.
- Каждый именованный тип (`class`, `record`, `enum`, `interface`) — в
  отдельном файле; вложенных именованных типов в production-коде нет.
- Лямбды и анонимные классы допустимы.
- Служебные типы UI — в неэкспортируемом пакете `org.fxstudy.oraclefx.ui.internal`
  и его подпакетах.
- Служебные типы аудио — в неэкспортируемом пакете
  `org.fxstudy.oraclefx.audio.internal`.
- Язык интерфейса и контента единый: русский или английский. Локализуются
  кнопки, меню, подписи счётчика, подсказки поля вопроса, шаблон ответа на
  вопрос, названия карт, толкования, предсказания, реплики и подписи позиций
  Оракула, подписи/ранги на лицах карт и сообщения об ошибке/fallback Оракула.
  Контент лежит в `fixtures/ru/` и `fixtures/en/` по единой схеме из 6
  JSON-файлов; каждая динамическая запись содержит ровно три непустых
  варианта. Языковые каталоги и текст Оракула загружаются лениво по
  выбранному языку и возвращают полный локализованный fallback при ошибке
  или некорректном содержимом файла; выбор случайного варианта идёт через
  `RandomVariantSelector` с
  внедряемым `RandomGenerator`: предсказание и ответ на вопрос выбираются на
  каждый расклад/вопрос; в раскладе на три карты позиции `past`, `present`,
  `future` выбираются независимо (27 комбинаций на карту); в `major-one`
  выбирается целая согласованная пара `{energy, action}`; Оракул выбирает
  новый вариант перед каждой репликой (приветствие, вступление, призыв,
  фраза о перемешивании). При смене языка активный расклад, подписи позиций,
  лица карт и кэш перерисовываются, а выбранные индексы вариантов
  сохраняются (`RU-вариант N ↔ EN-вариант N`), чтобы смысл не менялся
  случайно; fallback Оракула всегда на выбранном языке.
- Между запусками сохраняются язык интерфейса, настройки звука (громкость
  музыки и эффектов, mute, музыкальная тема, речь Оракула), настройки графики
  (частицы, анимации карт, анимация Оракула, левитация магических кнопок,
  плавная прокрутка, видимость и размер магических кнопок, вариант Оракула,
  режим окна), скорость печати и раскладка клавиш (14 действий, включая `F11`).
  История гаданий хранится отдельно в версионированном `history.json` в
  пользовательской папке данных приложения. Сброс колоды сохраняет язык,
  активную колоду, настройки звука, графики, приложения и раскладку, но
  сбрасывает обе колоды и состояние интерфейса.
- Завершённое гадание один раз добавляется в историю (последние 100 записей,
  новые сверху); отмена, сброс колоды, новый расклад и смена языка записей не
  создают. Копирование и экспорт предсказания используют общий формат
  `ReadingTextFormatter`, экспорт пишет UTF-8 через `ReadingExportWriter`;
  ошибки копирования/записи показываются статусом и не прерывают гадание.
  Запись истории на текущем языке восстанавливается через
  `TarotService.restoreReading` с fallback на сохранённый снимок.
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
