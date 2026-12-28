# Библиотеки и инструменты

Сторонние библиотеки проекта отдельно от платформы и правил из
[docs/stack.md](stack.md).

## Runtime-библиотеки

- **Gson 2.15.0** (`com.google.code.gson:gson`) — чтение JSON-фикстур из
  симметричных языковых каталогов `fixtures/ru/` и `fixtures/en/` (`cards.json`,
  `predictions/daily.json`, `predictions/question.json`,
  `predictions/three-card.json`, `text/oracle.json`), чтение версионированного
  сида `content/yes_no_seed.json` и проверка данных каталога, включая ровно три
  различимых варианта динамических текстов.
- **H2 Database 2.4.240** (`com.h2database:h2`) — встроенная локальная
  файловая база для контента «Да или Нет»: файл `content.mv.db` в
  пользовательской папке данных (рядом с `history.json`, переопределяется
  свойством `oraclefx.content.file`), создаётся/обновляется из
  версионированного сида `content/yes_no_seed.json` и пересоздаётся при
  повреждении или смене версии схемы/контента; при ошибке записи приложение
  использует валидированный сид в памяти. Требует `java.sql` и модуль
  `com.h2database`, который Moditect собирает из H2 JAR; модуль и сид входят в
  JAR, jlink-образ и упакованное приложение и проверяются
  `make distribution-check`. Бинарный `*.mv.db` в репозитории не хранится.
- **JavaFX Media 25.0.5.1** (`org.openjfx:javafx-media`) — медиамодуль
  платформы JavaFX: `MediaPlayer` для фоновой музыки, crossfade и плавного
  затухания `card-shuffle`, `AudioClip` для коротких SFX. Требует
  `requires javafx.media` в `module-info.java`; модуль и аудиоресурсы входят
  в JAR, jlink-образ и упакованное приложение и проверяются
  `make distribution-check`.

JavaFX Controls и FXML (`javafx-controls`, `javafx-fxml`) также относятся к
платформе и описаны в [docs/stack.md](stack.md).

## Библиотеки тестирования

- **JUnit Jupiter 6.1.3** (`junit-jupiter-api`, `junit-jupiter-engine`) —
  модульные тесты в `src/test/java`.

## Сборочные плагины и анализаторы

- **Maven Compiler Plugin 3.16.0** — компиляция с `--release 25`.
- **Moditect Maven Plugin 1.3.0.Final** — добавляет `module-info` модулю
  `com.h2database` (`requires java.logging`, `requires java.sql`, экспорт
  `org.h2`/`org.h2.api`, провайдер `java.sql.Driver`) на фазе
  `generate-resources` и собирает jlink-образ `target/OracleFX` на фазе
  `package` из модуля приложения, H2 и остальных runtime-зависимостей.
- **Maven Dependency Plugin 3.11.0** — копирует runtime-зависимости для
  jlink-образа в `target/jlink-deps` на фазе `prepare-package`, исключая
  `com.h2database` (H2 берётся из модульного пути Moditect).
- **Build Helper Maven Plugin 3.9.0** — разбор версии проекта для передачи
  jpackage корректной версии приложения без суффикса `-SNAPSHOT`.
- **JavaFX Maven Plugin 0.0.8** — запуск приложения (`javafx:run`) и сборка
  минимального runtime-образа через `jlink`.
- **jpackage Maven Plugin 1.9.0** — сборка установочного образа приложения.
- **Maven Surefire Plugin 3.7.0** — запуск тестов.
- **JaCoCo 0.8.16** — измерение покрытия и проверка порогов 80/80.
- **Spotless 3.12.0** — автоматическое форматирование Java-кода.
- **Sonar Maven Plugin 5.9.0.7382** — анализ кода в SonarCloud.
