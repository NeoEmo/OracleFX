# Карты и сцена рисуются кодом на Canvas, без PNG-ассетов

Дизайнера в проекте нет, а ассеты генерируются AI и плохо поддаются правкам,
поэтому колода, фон шатра, оракул, иконка приложения и превью рисуются
процедурно: карты — через `TarotCardRenderer` (`CardFaceRenderer`,
`CardBackRenderer`, `CardDrawingPrimitives` и иллюстрации в
`ui.internal.art.major` / `ui.internal.art.minor`), сцена — через `OracleView`
и рендереры в `ui.internal.oracle`, иконка — через `AppIcon`, превью — через
`PreviewGenerator` и `PngWriter` на JavaFX Canvas. Взамен растровых ассетов
получаем масштабируемость без потерь, малый размер дистрибутива и отсутствие
зависимости от внешних файлов; цена — сложный графический код и необходимость
разбираться в нём при изменениях.

## Consequences

- Внешний вид карт и сцены меняется правками Java-кода.
- `make preview` перегенерирует `tarot-preview/contact-*.png` и `back.png`
  через JavaFX Canvas и встроенный PNG-кодировщик без AWT.
- `make ui-smoke` сохраняет контрольные кадры в `target/ui-smoke/`; ручной
  чек-лист отображения ведётся в [docs/ui-smoke.md](../ui-smoke.md).
