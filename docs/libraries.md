# Библиотеки и инструменты

Сторонние библиотеки проекта отдельно от платформы и правил из
[docs/stack.md](stack.md).

## Runtime-библиотеки

- **Gson 2.15.0** (`com.google.code.gson:gson`) — чтение JSON-фикстур из
  симметричных языковых каталогов `fixtures/ru/` и `fixtures/en/` (`cards.json`,
  `predictions/question.json`, `predictions/full-one.json`,
  `predictions/major-one.json`, `predictions/three-card.json`,
  `text/oracle.json`) и проверка данных каталога, включая ровно три варианта
  динамических текстов. Единственная сторонняя (не JavaFX) runtime-библиотека
  приложения.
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
- **Build Helper Maven Plugin 3.9.0** — разбор версии проекта для передачи
  jpackage корректной версии приложения без суффикса `-SNAPSHOT`.
- **JavaFX Maven Plugin 0.0.8** — запуск приложения (`javafx:run`) и сборка
  минимального runtime-образа через `jlink`.
- **jpackage Maven Plugin 1.9.0** — сборка установочного образа приложения.
- **Maven Surefire Plugin 3.7.0** — запуск тестов.
- **JaCoCo 0.8.16** — измерение покрытия и проверка порогов 80/80.
- **Spotless 3.12.0** — автоматическое форматирование Java-кода.
- **Sonar Maven Plugin 5.9.0.7382** — анализ кода в SonarCloud.
