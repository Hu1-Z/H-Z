# H-Z Performance Core 0.2.2

Клиентский мод для Minecraft 1.21.1 на NeoForge 21.1.x и Java 21. Сборка использует NeoForge 21.1.268. Тестирование в игре ещё требуется.

## 0.2.1 — профили в меню графики Sodium

Откройте настройки графики → H-Z Performance Core → «Графика H-Z» → «Профиль H-Z». После выбора нажмите Apply. Значение хранится только в локальном файле `config/hz-performance-visual.txt` и восстанавливается после перезапуска. При первом запуске выбран «Баланс». Параметр JVM `-Dhz.visualProfiles=false` выключает новые вмешательства, а «Качество» возвращает стандартное поведение декоративных эффектов при сохранении фиксов 0.2.0.

| Профиль | Лимит бюджета Particle Rain | Радиус погодных частиц | Множитель бурь | Листья Living Wind | Линии ветра | Дополнительные частицы Primal Winter |
|---|---:|---:|---:|---|---|---|
| Качество | Исходный | Исходный | Исходный | Исходные | Исходные | 100% |
| Баланс | 750 | 12 | 1,0 | Выкл. | Исходные | 25% |
| Производительность | 250 | 8 | 0,6 | Выкл. | Выкл. | 0% |

Используются меньшие из выбранных ограничений и исходных настроек Particle Rain. Бюджет отслеживаемых погодных частиц не является строгим глобальным лимитом всех частиц. Радиус поверхностных эффектов WORLD_SURFACE не меняется. Уже существующие погодные частицы исчезают обычным образом; декоративные листья удаляются на следующем тике. Отдельно ограничивается только провайдер дополнительных снежных частиц Primal Winter, основной снегопад и физика оставшихся частиц сохраняются. Настройки других модов не переписываются, частицы выстрелов, попаданий и взрывов напрямую не ограничиваются.

Для сборки нужен также оригинальный JAR Sodium 0.8.13+mc1.21.1; Gradle извлекает вложенный JAR только для компиляции. Particle Rain, Living Wind и Primal Winter проверяются по SHA-256 и сигнатурам. Sodium предоставляет собственный Config API. Игровое применение Mixin, меню и реальный FPS должны быть проверены в клиенте.


## Установка

1. Сохраните копию профиля. Уберите прежний JAR H-Z Performance Core из папки `mods`.
2. Оставьте Interactive Foliage 2.2.1, Particle Rain 4.0.4, TaCZ 1.2.0-hotfix и Xaero’s World Map 1.47.0. Для них версии проверяются при загрузке.
3. Поместите `hz-performance-core-0.2.1.jar` в `mods`. В журнале должна появиться строка `H-Z Performance 0.2.1 loaded`.
4. Для замеров добавьте `-Dhz.stats=true` в параметры JVM. После минуты работы карты ищите в latest.log строку `H-Z 0.2.1 totals`. Показатели накопительные. Для сравнения двух интервалов вычитайте предыдущие значения.

Параметр `-Dhz.enabled=false` выключает все вмешательства при следующем запуске. Зависимости по-прежнему проверяются. Для полного отката замените этот JAR старой версией. Не ставьте две версии одновременно.

## Параметры JVM

Каждый ключ задаётся отдельно. Например, `-Dhz.foliage.parallel=false -Dhz.stats=true`. Меняйте один параметр за прогон.

| Ключ | По умолчанию | Назначение |
|---|---|---|
| hz.workers | 2 | Общий пул от 1 до 8 потоков, очередь на 32 задачи |
| hz.foliage.pack | true | Объединение вершин и весов с сохранением исходного формата |
| hz.foliage.parallel | true | Один помощник для второй половины крупного буфера |
| hz.foliage.minVertices | 32768 | Минимальное число вершин для разделения работы |
| hz.foliage.cacheMiB | 16 | Лимит данных упакованных мешей на потоке рендеринга, от 0 до 128 МиБ. Ноль отключает кеш |
| hz.foliage.curve | true | Повторное использование весов колебания |
| hz.foliage.lightCache | true | Освещение и затенение в пределах одной перестройки секции |
| hz.foliage.prune | true | Пропуск проверок видимости, не влияющих на отбор секций |
| hz.sodium.sprites | true | Пропуск повторных групп уже отмеченных спрайтов в одном проходе Interactive Foliage |
| hz.particle.skipFinishedCollision | true | Пропуск неиспользуемого луча после начала анимации столкновения |
| hz.particle.state / hz.particle.flip | true | Повторное использование состояния блока и временных объектов поворота |
| hz.tacz.squadCache / hz.tacz.prewarm | true | Кеш контрольных точек SQUAD и его фоновое заполнение |
| hz.superb.bones | true | Кеш разбора имён креплений оружия Superb Warfare |
| hz.superb.drone | false | Экспериментальное повторное использование слоя свечения дрона. Проверить с шейдерами |
| hz.snow.guard | true | Отсечение повторного добавления того же объекта падающего снега на клиенте |
| hz.snow.warn | 256 | Порог предупреждения о числе добавлений снега за окно в 100 тиков |
| hz.map.topDown | true | Поиск верхней непустой секции сверху вниз |
| hz.map.budgetMicros | 0 | Дополнительное ограничение времени записи карты. Ноль сохраняет исходный бюджет |
| hz.stats / hz.map.timing / hz.tacz.squadStats | false | Итоги по модулям, время записи карты, статистика SQUAD при перезагрузке |

## Границы оптимизации

Вычисления моделей и доступ к миру, Iris и OpenGL остаются у исходного рендерера. Параллельно упаковываются уже полученные вершины. Перед публикацией секции обе части должны завершиться. Фоновые задачи TaCZ работают с копиями. При смене ресурсов старая очередь TaCZ очищается.

При первом проходе кеш мешей записывает только краткую сигнатуру. Полная запись создаётся после повторного обращения. Перед повторным использованием сравниваются все байты вершин и весов. Это сохраняет изменения света, снега и блоков, но тесселяция всё равно выполняется. При динамическом свете сравните изображение с `-Dhz.foliage.lightCache=false`.

Отдельные падающие сущности остаются в мире. При массовом появлении снега нужно проверить причину на сервере. Настройки гравитации, дальность прорисовки и количество частиц мод не меняет.

## Проверка

CI сверяет SHA-256 пяти JAR и сигнатуры методов, компилирует мод и запускает JUnit. Для локальной сборки нужны JDK 21, Gradle 9.2.1 и файлы Git LFS из списка в workflow. Запустите `python3 check-targets.py` и `gradle clean build` из этой папки. JAR появится в `build/libs`.

Для сравнения выполните по три одинаковых пролёта с alpha.5 и 0.2.0 после прогрева. Сохраните настройки Sodium, погоду, маршрут, камеру и дальность. Сравните средний FPS, 1% low и время кадра. Повторите с Iris и без шейдеров. Проверьте анимацию листвы, замену блоков и источников света, снег, стрельбу, дождь, карту, F3+T и повторный вход в мир. Проверьте журнал на ошибки Mixin. CI не подтверждает работу клиента и выигрыш в FPS.

Счётчики SECTION_NS и PACK_NS показывают суммарное время в наносекундах. PACK_NS входит в SECTION_NS. MESH_HIT и MESH_MISS учитывают обращения подходящего размера. PARALLEL учитывает принятые задачи, часть которых при занятой очереди может завершить основной поток.

## История alpha-версий


Experimental add-on, Minecraft 1.21.1 / NeoForge / Java 21. Requires exactly MC2 Interactive Foliage 2.2.1 Particle Rain 4.0.4 and Xaero's World Map 1.47.0 on the client. No original mod JAR is replaced.

## First patch
The original buildNearest scans the dirty section queue, tests visibility, and selects 16 entries by a distance score. Hidden sections have a positive penalty. Once a candidate's raw distance is at least the last selected score, visibility cannot change its selection outcome. The Mixin bypasses the visibility call in that case, preserving selection order, render quality and the existing mesh budget. It does not change loading distances, OpenGL calls or world access.

The local capture is tied to MC2 2.2.1. Compilation does not prove Mixin application; verify client startup and visuals in a copied world. If incompatible, remove this add-on. For A/B testing on a compatible build, add JVM argument -Dhz.foliage.prune=false to keep the original visibility path.

## Build and test
GitHub Actions workflow H-Z Performance Core CI builds and runs Java tests. Or use Gradle 9.2.1 / JDK 21: gradle clean build. NeoForge build baseline 21.1.268 from the official MDK; the user's actual patch version still needs checking. Result in build/libs. No JAR has been manually committed.

The tests compare original and pruned top-16 selection on synthetic cases. They do not measure FPS. To measure: same seed/world snapshot, location/route, graphics, Sodium thread count and JVM flags, shaders off. Compare 3 runs with and without the add-on; record average FPS, 1% lows, frame time, chunk readiness and spark Render thread. Inspect foliage/lighting and shader compatibility. Rollback: remove add-on.

## Provenance
MC2 Interactive Foliage 2.2.1, KartO and contributors, https://github.com/Kart0/mc2-interactivefoliage, upstream mod metadata CC-BY-NC-SA-4.0. This separate compatibility code contains no copied textures, sounds or full upstream method bodies. Upstream license remains unchanged. Internal experimental build; review licensing before any public distribution.

Alpha.1 did not introduce a worker pool or Rust code: target renderer uses live world state and native render resources. Parallel work must use immutable snapshots and validated handoff. No actual Minecraft or Java build validation has yet been performed when this source was created.

## Alpha.2: Particle Rain
Particle Rain 4.0.4 (PigCart, MIT, https://github.com/PigCart/particle-rain): CustomParticle.tickCollisions computes a raycast even if doCollisionAnim is true, then ignores its result. Skip that raycast only when the flag is already true. Active particles, collision animation, spawning, weather density and physics are otherwise unchanged. Assumes the raycast is a query without external side effects or reentrant mutations of the particle flag. This is a conservative compatibility patch, not a proof of identical visuals with every other mod. Disable with JVM -Dhz.particle.skipFinishedCollision=false. Accessor and Mixin injection require runtime verification. Original mods are not replaced. Remove alpha.1 before installing alpha.2; identical mod ID.

## Alpha.3: map writer budget and bounded workers
Xaero's World Map 1.47.0 (xaero96, upstream metadata All Rights Reserved): MapWriter.onRender derives a time budget from Math.min(sinceLastWrite, 50L)*86960. In ordinary gameplay only, cap that expression to approximately 2 ms (default 22*86960 = 1.91312 ms). This is a soft budget checked after each writeMap call, not a hard frame deadline. Original forced-fast-writing path ignores the budget and remains intact. Menus/map UI retain upstream budget. Map update throughput may decrease; verify new areas eventually map correctly and no persistent backlog, before accepting. Disable with -Dhz.map.budgetMicros=0, or tune up to 4348. The patch changes scheduling, not map resolution or pixel content. No upstream code or resources included in this add-on; review permission before distribution.
ThreadEngine is a lazy bounded daemon pool with rejection, idle timeout, and no caller-runs. Opt-in -Dhz.map.timing=true batches 256 numeric map writer timings and computes mean/p95/max off the render thread, logging H-Z worker name. -Dhz.workers=2 (1–4) sets the pool size. Nothing touches world state, rendering, GL, or Xaero internals on workers. This is actual background telemetry, not parallel map generation and not a claimed FPS gain. Default telemetry off. Further compute offload needs immutable snapshots and result versioning. Tests cover cap and pool semantics; client Mixin compatibility and actual performance remain unverified. Remove alpha.2 before installing alpha.3.

## Alpha.4 — asynchronous animation control-point precomputation
Default Xaero cap disabled (set hz.map.budgetMicros explicitly to opt in); earlier foliage and particles preserved. TaCZ 1.2.0-hotfix metadata GPL3 / CC BY-NC-ND 4.0, compile-only original JAR fetched from Git LFS, not redistributed inside add-on. The existing CustomInterpolator.squad calculates two quaternion control points from fixed keyframe triples. On compile, bounded workers precompute candidate control points using the original private math through a Mixin invoker on fresh quaternion instances. Owned snapshot arrays only, no live animation/model state or listeners. Exact float-bit keys; synchronous fallback on miss, no waiting for workers; cache bounded and reset during resource reload. Some animations do not use SQUAD, so expected benefit is workload-dependent; cache lookup and allocation can outweigh savings. This does not parallelize vertex submission, game mechanics or OpenGL. Disable via -Dhz.tacz.squadCache=false. Optional stats on reload via -Dhz.tacz.squadStats=true. Tests cover cache behavior and worker publication; not proof of actual transformed bytecode or FPS. Original mod files unchanged. Remove alpha.3 before installation.

## 0.2.2 — Полностью отключить оптимизацию
В Sodium → Графика H-Z → Полностью отключить оптимизацию выберите Да, нажмите Apply и полностью перезапустите Minecraft. Это отдельный переключатель, не визуальный профиль: при старте PatchSelector не применяет ни один Mixin H-Z, включая декоративные профили, а счётчики отключаются. Нет + Apply + перезапуск восстанавливает все модули с их прежними индивидуальными параметрами. Состояние хранится в config/hz-performance-disabled.txt, настройки других модов не переписываются. JVM -Dhz.enabled=false имеет приоритет. Перезапуск необходим: уже применённые Mixin нельзя безопасно выгрузить из запущенной JVM. Сам JAR и его проверки зависимостей остаются. CI проверяет компиляцию/чтение и сохранение переключателя; фактическое меню и запуск клиента требуют игровой проверки.
