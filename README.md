![Version](https://img.shields.io/badge/dynamic/xml?url=https%3A%2F%2Fraw.githubusercontent.com%2FNeoEmo%2FOracleFX%2Fmain%2Fpom.xml&query=%28%2F%2F*%5Blocal-name%28%29%3D%27version%27%5D%29%5B1%5D&label=Version&color=brightgreen)
[![Quality gate status](https://sonarcloud.io/api/project_badges/measure?project=NeoEmo_OracleFX&metric=alert_status)](https://sonarcloud.io/summary/new_code?id=NeoEmo_OracleFX)
[![Coverage](https://sonarcloud.io/api/project_badges/measure?project=NeoEmo_OracleFX&metric=coverage)](https://sonarcloud.io/summary/new_code?id=NeoEmo_OracleFX)
[![Reliability Rating](https://sonarcloud.io/api/project_badges/measure?project=NeoEmo_OracleFX&metric=reliability_rating)](https://sonarcloud.io/summary/new_code?id=NeoEmo_OracleFX)
[![Security Rating](https://sonarcloud.io/api/project_badges/measure?project=NeoEmo_OracleFX&metric=security_rating)](https://sonarcloud.io/summary/new_code?id=NeoEmo_OracleFX)
[![Maintainability Rating](https://sonarcloud.io/api/project_badges/measure?project=NeoEmo_OracleFX&metric=sqale_rating)](https://sonarcloud.io/summary/new_code?id=NeoEmo_OracleFX)



# Масштабное переделывание CLI решения Tarot-prediction в OracleFX 2.0

## О чём проект?

Эвристическое гадание на картах таро. На данный момент сделано три вариации гадания. В будущем возможны добавление новых, которые доступны "с коробки" и добавление возможности создавать свои версии гаданий (Некий SDK kit)

## Что уже сделано?

На данный момент это вторая итерация на фреймворке JFX. Первая была больше как мои эксперименты с фреймворком, которые закончились ближе к Апрелю 2026. Сейчас после обучения, когда я нахожусь на этапе изучения агентного программирования я вернулся к проекту и решил вдохнуть в проект вторую жизнь. Вот краткая сводка, что уже было сделано в первой итерации (некий скелет):

1. Была перенесена логика с Tarot-prediction
2. Новые уникальные методы (уникальный вопрос, гадание по трём картам)
3. Кнопки, на основе которых происходит генерация карт
4. Единый .css файл окна
5. Иконка приложения
6. Попытка создать .exe файл

Что было сделано во второй итерации проекта:

1. Созданы начальные анимации сцены и гадалки(ранний этап второй итерации, который потом пришлось исправлять)
2. Внедрение агентного программирования, создания [AGENTS.md](AGENTS.md), где указана цепочка действий и указатели где что находится. В [ROADMAP.md](ROADMAP.md) указаны этапы того, что будет делаться и какие будущие идеи можно реализовать. Создан [GLOSSARY.md](GLOSSARY.md) с терминами проекта. А так же папка docs и ADR
3. Введено понятие "Ментального программирования" для более лучшего чтения кода
4. Сделан тотальный рефакторинг старой структуры, теперь за карты не отвечает рандом, а колода, которая перемешана и в случае если карт для гадания не хватает, происходит создание и перемешивание колоды. Т.е. уже не карта основная модель, а колода и их отношение многие к одной (карта N : 1 колода).
5. Переработаны анимации из первого этапа.
6. Сделан элемент игры с картами, теперь ты сам нажимаешь на них. Т.е. при выборе гадания по трём картам ты сам "вслепую" выбираешь, какая из них описывает твоё прошлое, настоящее и будущее
7. Сделан примитивный курсор мыши
8. Сделана заготовка под английскую раскладку
9. Сделан счётчик сколько в колоде осталось карт
10. Сделана кнопка сброса ("Сброс колоды") которая сбрасывает все анимации (в случае если что-то пошло не так) и саму колоду
