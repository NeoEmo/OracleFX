# AGENT Instructions, Human write-only

## О чём проект:

Эвристические предсказания по картам таро

## Распространение: 

- В данном проекте Релизятся portable app-image архивы zip/tar.gz + SHA256SUMS.txt, а thin JAR — промежуточный артефакт. В дальнейшем возможно распространение через установщики.
- Во втором проекте (который не начат, но будет зеркальный этому) будет распространение через .apk для телефонов на базе Android.

## Стек:

Java + JavaFX (В дальнейшем возможно добавление kotlin оболочек) (Опять же kotlin берём в конце)

## Особенности проекта:

- `src/main/java` путь до кода:
  - `launcher` - точка входа, сборка окна/сцены, ручная сборка зависимостей (без DI-фреймворка), жизненный цикл аудио;
  - `controller` - FXML-контроллер и координация сценария/меню/настроек/истории/экспорта; не рисует и не загружает контент сам;
  - `ui` - визуальные компоненты и Canvas-рендеринг; служебные типы — в `ui.internal`; не читает `Preferences`/ресурсы напрямую;
  - `logic.model` - чистая доменная модель;
  - `logic.service` - контент, гадание, настройки, локализация, ссылки, история гаданий и экспорт; не зависит от `ui`/`controller`/`launcher`;
  - `engine` - `engine.pipe` (пайплайн/CLI генерации ассетов, не рантайм), `engine.scene` (переиспользуемый Canvas-слой) и `engine.sdk` (контракты описаний колод и гаданий); `engine.scene`/`engine.sdk` экспортируются и не зависят от `controller`/`Preferences`;
  - `audio` - движки за интерфейсами `SoundEffects`/`MusicEngine`, внутренние адаптеры — в `audio.internal`;
  - `resources` - единый `ResourcePaths`;
  - `utils` - инструменты, UI-smoke, устаревшие точки входа генераторов (не production-слой, может использовать нижние уровни напрямую).
- `src/main/resources` путь до файлов JavaFX, CSS, фикстур контента и H2-сида «Да или Нет»
- `src/test/java` путь до тестов и зеркальны `src/main/java`
- `.github/workflows` — CI-workflow; настройки Dependabot — в `.github/dependabot.yml`
- `scripts` содержит скрипты `.github/workflows/distribution.yml`
- `tarot-preview` путь перевью ui (Обновлять, когда происходят там добавление (изменение карт, например))
- В [`ROADMAP.md`](ROADMAP.md) Будут указаны ближайшие шаги того, что мы будем делать.
- Стек и правила: [docs/stack.md](docs/stack.md), библиотеки: [docs/libraries.md](docs/libraries.md), ADR: [docs/adr/](docs/adr/)
- Границы слоёв. Доступ к данным и изменения делай через существующие слои production-кода (контроллер/сценарий → сервис → загрузчик/Preferences/ResourcePaths/аудио-интерфейсы), а не в обход них — прямым чтением файлов/ресурсов/Preferences из UI, сырыми обходами или одноразовыми скриптами. Если нужного прохода в слое ещё нет — сначала добавь его в слой и покрой тестом.

## Как мы работаем:

1) Я говорю задачу в режиме `Plan`, в этот момент можно искать возможные решения в интернете.
2) Обсуждаем возможные решения задачи и выбираем наиболее подходящие нам.
3) Я тебя запускаю в режиме `Build`. В этот момент ты пишешь выбранное решение задачи в ветке `WiP`(Work in Progress), в конце заполняешь [ROADMAP.md](ROADMAP.md), что было сделано в данном шаге. После завершения делаешь PR в `main`.
4) Происходит ручная проверка мной тобой проделанной работы.

После оценки возможен уход к пункту 2, если отклонён PR

Каждый PR прикладывает актуальный лог полного прогона `make full-smoke`
(`target/full-smoke/oraclefx.log`) в описание или комментарий PR; сам файл
лога в репозиторий не коммитится.

## Правила коммитов

- Коммиты должны быть структурированы логически: не надо запихивать весь код в один коммит.
- Должны теперь соответствовать конвенции https://www.conventionalcommits.org/en/v1.0.0/
- Коммит реализации ссылается на закрываемый тикет: `feat: ... (#123)`.

## Agent skills

### Issue tracker

Issues live in GitHub Issues (NeoEmo/OracleFX). See `docs/agents/issue-tracker.md`.

### Triage labels

Default labels: needs-triage, needs-info, ready-for-agent, ready-for-human, wontfix. See `docs/agents/triage-labels.md`.

### Domain docs

Single-context: `GLOSSARY.md` and `docs/adr/`. See `docs/agents/domain.md`.
