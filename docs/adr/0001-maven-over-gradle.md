# Maven остаётся сборкой, JavaFX 25 LTS — UI-платформой

JavaFX кажется устаревшим, а Gradle привычнее, но `jlink`/`jpackage` в Maven
зрелее (две обвязки вместо ручных тасков и сторонних плагинов), а Spotless,
JaCoCo и SonarScanner доступны в обеих системах. JavaFX остаётся, потому что
он живой (релизы раз в полгода, LTS 17/21/25) и лучше подходит для
процедурной Canvas-графики, чем Compose Multiplatform, требующий переписать
весь интерфейс.

## Considered Options

- Gradle + `org.openjfx.javafxplugin` — привычнее автору, но `jlink`/`jpackage`
  требуют ручных тасков.
- Compose Multiplatform — современный UI, но переписывание всего интерфейса
  и потеря процедурной Canvas-графики.

## Consequences

Сборка идёт через Maven-обёртку (`mvnw`/`mvnw.cmd`); Java и JavaFX фиксируются
на LTS-линии 25.
