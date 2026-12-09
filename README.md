# scan2tex

Поэтапный конвейер преобразования отсканированных книг в проект LuaLaTeX
с максимальным сохранением вёрстки оригинала: размеры страницы, поля,
количество и положение строк, кегль и начертание шрифтов, иллюстрации.

## Возможности

- **Поэтапный конвейер** с промежуточным состоянием в человекочитаемом
  JSON (`book-ir.json`): каждый этап можно запустить отдельно,
  отредактировать IR вручную между запусками и перегенерировать результат.
- **Точный IR**: bounding boxes блоков/строк/слов в пунктах, кегль,
  начертание (обычное/курсив/полужирное), геометрия страницы и полей.
- **Автоматические патчи OCR** (`patches.yaml` / `patches.json`):
  замена текста по точному совпадению или regex с привязкой к номеру
  страницы/блока и условию по шрифту — регулярные ошибки распознавания
  исправляются один раз и применяются при каждой перегенерации.
- **Генерация LuaLaTeX-проекта**: `geometry` (размер страницы и поля
  измерены из источника), `fontspec`, `polyglossia` (русский/английский),
  построчное воспроизведение кегля (`\fontsize`), вырезанные
  иллюстрации/таблицы/формулы как растровые вставки (с полями
  `texRepresentation` в модели для будущего прямого экспорта в TeX).

## Требования

- Java 21+
- Maven 3.8+
- Для OCR-этапа: Tesseract с наборами данных языков
  (`rus`, `eng`) в `TESSDATA_PREFIX` или `/usr/share/tessdata`
- Для компиляции результата: TeX Live с LuaLaTeX, `fontspec`,
  `polyglossia`, `geometry`

## Сборка

```bash
mvn package -Dmaven.repo.local=.m2/repository
```

Результат — исполняемый fat-jar: `target/scan2tex-0.1.0-SNAPSHOT.jar`.

Запуск:

```bash
java -jar target/scan2tex-0.1.0-SNAPSHOT.jar --help
```

## Обычный сценарий использования

Все команды принимают общие опции: `-w/--workdir` (рабочая директория
проекта, по умолчанию `.`) и `-c/--config` (путь к `config.yaml`).

### Шаг 0. Инициализация проекта

Создаёт шаблон `config.yaml` (шрифты, языки, DPI растеризации, режим
постраничных файлов) и `patches.yaml` (правила патчей) в рабочей
директории. Существующие файлы не перезаписываются.

```bash
java -jar scan2tex.jar -w mybook init
```

Правьте `config.yaml`: укажите системные шрифты для `fontspec`
(`mainFont`, `monoFont`, `headingFont`, переопределения гарнитур),
языки и при необходимости `rasterDpi`.

### Шаг 1. extract — извлечение страниц

Растеризует каждую страницу источника (пока PDF через Apache PDFBox;
архитектура допускает DjVu/TIFF/папку с изображениями) в **цветном**
формате (RGB — цветные заголовки и буквицы сохраняются) и создаёт
`book-ir.json` с геометрией страниц и путями к растрам `images/page-NNNN.png`.

Опция `--pages` позволяет обрабатывать только выбранные страницы
(1-based, включительно) — удобно для калибровки шрифтов и отладки:

|_spec_       | Значение                          |
|-------------|-------------------------------------|
| _(пусто)_   | все страницы                        |
| `7`         | одна страница                       |
| `5-12`      | диапазон включительно                |
| `-10`       | с первой по 10-ю                    |
| `20-`       | с 20-й до последней                 |
| `3,7,9-15`  | несколько диапазонов через запятую   |

```bash
java -jar scan2tex.jar -w mybook extract -s book.pdf [--dpi 300] [--pages 5-12]
```

### Шаг 2. analyze — распознавание (OCR)

Заполняет `book-ir.json` элементами страницы: текстовые блоки со
строками, словами, их координатами (в pt), кеглем и начертанием.
По умолчанию используется заглушка; подключите реальный OCR:

```bash
java -jar scan2tex.jar -w mybook analyze -a tesseract
```

(`-a` принимает также имя произвольного класса, реализующего
`org.scan2tex.analyzer.PageAnalyzer`.)

Между запусками этапов вы **можете вручную править `book-ir.json`** —
это штатный механизм правок (этап `patch` этого не запрещает).

### Шаг 3. patch — применение правил

Накатывает правила из `patches.yaml` (или `patches.json`) на IR:
замена текста по точному совпадению или regex, с привязкой к странице,
блоку и условию по шрифту. Делает это детерминированно при каждом
запуске — регулярные ошибки OCR правятся один раз.

```bash
java -jar scan2tex.jar -w mybook patch
```

### Шаг 4. generate — генерация LuaLaTeX-проекта

Создаёт `latex/main.tex`, постраничные `latex/tex/page-N.tex`
(или один `chapter.tex` — см. `perPageFiles` в `config.yaml`),
преамбулу с `geometry`/`fontspec`/`polyglossia` и папку `images/`.

```bash
java -jar scan2tex.jar -w mybook generate
```

### Шаг 5. Компиляция

```bash
cd mybook/latex && lualatex main.tex
```

### Альтернатива: build

Последовательный запуск всех четырёх этапов с автоматическим накатыванием
`patches.yaml`. Опцию `--pages` можно передать напрямую — она будет
использована на этапе extract:

```bash
java -jar scan2tex.jar -w mybook build -s book.pdf [--pages 5-12]
```

## Структура промежуточного представления (book-ir.json)

```jsonc
{
  "irVersion": 1,
  "title": "...", "author": "...", "languages": ["russian"],
  "geometry": { "widthPt": 595, "heightPt": 842, "innerMarginPt": 70, ... },
  "pages": [{
    "number": 1,
    "rasterPath": "images/page-0001.png",
    "elements": [
      { "type": "text", "font": { "style": "REGULAR", "fontSizePt": 10 },
        "lines": [ { "text": "...", "box": { "x": 70, "y": 100, ... } } ] },
      { "type": "image", "kind": "FIGURE", "imagePath": "...",
        "texRepresentation": null, "caption": null }
    ]
  }]
}
```

## Архитектура

| Пакет         | Назначение                                          |
|---------------|-------------------------------------------------------|
| `cli`         | picocli-команды `init/extract/analyze/patch/generate/build` |
| `model`       | IR-модель: книга, страница, строки, слова, элементы  |
| `source`      | `DocumentSource` (интерфейс), `PdfDocumentSource`    |
| `analyzer`    | `PageAnalyzer` (интерфейс), stub, Tesseract          |
| `patch`       | `PatchEngine`, правила `patches.yaml`/`json`         |
| `generator`   | `LuaLatexGenerator`                                   |
| `config`      | `ProjectConfig`, `FontConfig`, чтение/запись YAML     |

## Разработка

```bash
mvn test -Dmaven.repo.local=.m2/repository
```

## Лицензия

Apache License 2.0 — см. [LICENSE](LICENSE).