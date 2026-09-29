## Что сделано

<!-- Пара предложений своими словами: что появилось в проекте и почему так. -->

## Требования MR2

Параметры из трёх источников с приоритетом: **CLI → JSON-конфиг → дефолты**.

```text
mood-cover --seed 32 --iterations 5000 --functions swirl:1.0,horseshoe:0.8 --threads 1 --output result.png
mood-cover --config config.json
```

- [ ] CLI-параметры: `--width`, `--height`, `--iterations`, `--output`,
      `--threads`, `--seed`, `--functions`, `--affine-params`, `--config`,
      `--preset`, `--palette`
- [ ] **Пресеты настроения**: `chill`, `energy`, `focus`, `party` —
      задают набор трансформаций, палитру, итерации, размеры
- [ ] **Палитры**: `warm`, `cold`, `neon`, `pastel`, `mono`
- [ ] Расширенная валидация с понятными ошибками
      (`Error: unknown transformation: spiral`)
- [ ] Логирование прогресса в адекватном количестве —
      без попытки залогировать каждую точку

Дефолты: `1920x1080`, `iterations = 2500`, `threads = 1`, `seed = 5`,
`preset = chill`, `palette = warm`, `output = result.png`.

## Обязательные тесты

С реализованных тестов снят `@Disabled`:

- [ ] `mandatory/mr2/ConfigTest` — валидация, чтение JSON, дефолты,
      приоритет CLI над конфигом

## Общий чеклист

- [ ] Реализованы требования MR
- [ ] Добавлены тесты
- [ ] Обновлён README: список поддерживаемых трансформаций и пресетов
- [ ] Запускается локально, результат воспроизводим по seed
- [ ] `./gradlew check` проходит локально
- [ ] Нет секретов, локальных путей и IDE-файлов

## Бонусы

- [ ] —
