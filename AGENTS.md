# AGENT Instructions, Human write-only

## О чём проект:

Эвристические предсказания по картам таро

## Распространение: 

JAR и минимальный runtime-образ (jlink/jpackage) для больших систем (Linux\Windows)
.apk Для малых систем (Android only) (В разработке)

## Стек:

Java + JavaFX (В дальнейшем возможно добавление kotlin оболочек) (Опять же kotlin берём в конце)

## Особенности проекта:

- `src/main/java` путь до кода
- `src/main/resources` путь до файлов JavaFX, CSS и фикстур
- `tarot-preview` путь перевью ui (Обновлять, когда происходят там добавление (изменение карт, например))
- В [`ROADMAP.md`](ROADMAP.md) Будут указаны ближайшие шаги того, что мы будем делать.
- Стек и правила: [docs/stack.md](docs/stack.md), библиотеки: [docs/libraries.md](docs/libraries.md), ADR: [docs/adr/](docs/adr/)

## Как мы работаем:

1) Я говорю задачу в режиме `Plan`, в этот момент можно искать возможные решения в интернете.
2) Обсуждаем возможные решения задачи и выбираем наиболее подходящие нам.
3) Я тебя запускаю в режиме `Build`. В этот момент ты пишешь выбранное решение задачи в ветке `WiP`(Work in Progress), в конце заполняешь [ROADMAP.md](ROADMAP.md), что было сделано в данном шаге. После завершения делаешь PR в `main`.
4) Происходит ручная проверка мной тобой проделанной работы.

После оценки возможен уход к пункту 2, если отклонён PR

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
