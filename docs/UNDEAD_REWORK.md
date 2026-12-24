# H-Z Undead Rework — утвержденная концепция

Minecraft 1.21.1 / NeoForge / Java 21. PvP — главная угроза, зараженные — контролируемая экологическая угроза. Готовая карта (например Черноруссия), не генерация новых поселений.

## Этапы

- 0.1: естественный спавн только тематических зараженных, ручные прямоугольные регионы, дефолт Лес; шесть пресетов Safe/Forest/Village/City/Military/Outbreak. Админский инструмент выделения и редактор; первый прототип использует OP-команды.
- 0.2: сохраненная региональная популяция, медленное восстановление после отсутствия игроков (72/48/48/36/24 игровых часов соответственно для зараженных пресетов), 10/15/15/20/25% дефицита за игровые сутки, учет выгрузки/миграции, без появления в видимости. Запас восстановления не должен создавать волны во время PvP. Безопасные зоны NPC не допускают зараженных; PvP защита отдельно.
- 0.3: Очаг fieldmed:hearth, отдельный блок на основе буржуйки FieldMedicine. Топливо обязательно, горизонтальный радиус 32, вертикальный +/-16, один активный на владельца, без пересечений; доверенные игроки, уничтожение и захват противником. Пока горит, блокирует естественный спавн, не вход зараженных; температура игрока постепенно стремится к 36 C (216000 внутренних единиц FieldMedicine) даже при экстремальном климате. Индекс очагов, не сканировать куб 65x33x65. Нет защиты от PvP. Alpha 0.3.0-alpha.1 принята с двумя небольшими замечаниями, перенесенными в объединенный 0.4.0.
- **0.4.0 (единый релиз): Hearth Polish + Night Threat.** Это одна модификация и одна поставка, не отдельные версии 0.4.0 и 0.4. Включает оба направления:
  1. Hearth Polish: исправить z-fighting/мерцание геометрии у нового Очага и оригинальной буржуйки FieldMedicine; добавить в GUI Очага визуальный прогресс текущей порции топлива и числовой/понятный общий запас топлива. Индикаторы обновляются при горении, вставке/изъятии топлива и погасании; сервер остается авторитетным, без изменения скорости сгорания.
  2. Night Threat: плавная дневная/ночная активность, зрение и обнаружение, память последней позиции игрока, поиск потерянной цели, коллективная тревога и реакция на шум. Zombie Awareness остается базой слуха/запаха; не дублировать её механики. Проверить взаимодействие с TACZ и Superb Warfare. AI должен работать с ограниченным бюджетом обновлений, не выполнять дорогие проверки для каждого моба каждый тик, не сканировать мир и не загружать чанки. Ночные усиления не должны порождать подкрепления из воздуха или отменять популяционные лимиты.
  3. Единая поставка 0.4.0-alpha.1 проходит сборку и общий набор тестов: визуальная проверка обеих печей, fuel GUI, FieldMedicine temperature, single-player и multiplayer AI, несколько зараженных одновременно, Spark профили статики/перемещения/боя и сравнение MSPT. Если Night Threat не проходит критерии производительности, оптимизировать его внутри той же ветки/версии до выпуска; не выносить Hearth Polish в отдельный релиз.
- 0.5: редкие элитные противники MutantsZombies, ребаланс против оружия, читаемые атаки и анимации. Новый Прыгун hzundead:night_stalker: оригинальные модель/текстуры/звуки, GeckoLib, ночная охота, движение на двух/четырех конечностях, физический прыжок с подготовкой и восстановлением, ограниченный паркур, уязвимые места, избегание солнца, редкий спавн в городе/военной зоне/очаге, не создавать подкрепления из воздуха.
- В Alpha 0.5 (или ближайшем подходящем последующем выпуске) включить баланс внутриигрового шума оружия: учитывать установленные глушители и категории калибров/боеприпасов TACZ; меньший игровой калибр дает меньшую базовую дальность привлечения зараженных, глушитель дополнительно снижает ее, но не устраняет шум полностью. Сохранять отдельную реакцию на детонацию. По возможности использовать игровые метаданные выстрела, а не названия оружия; предусмотреть безопасный игровой fallback для неизвестного оружия и проверить Superb Warfare. Согласовать влияние с Zombie Awareness, исключить дублирующие тревоги и не повышать лимиты спавна. Точные игровые коэффициенты определить при реализации и тестировании.
- 0.6: ограниченное разрушение препятствий, осада и групповой захват.
- Beta: проверка на готовой карте, PvP баланс, профилирование.

## Инварианты

Не менять Fresh Animations/TZP; не дублировать слух/запах; не увеличивать ванильный Mob Cap, не принудительно загружать чанки, не подменять игровых тестов компиляцией. Особые зараженные редки. Не копировать ресурсы Dying Light. Поставка только после успешного CI в актуальную папку соответствующего оператора. Числа предварительны и конфигурируемы по мере реализации.

## Alpha 0.3 implementation notes

- 0.2.2 accepted by Ilya following three single-player Spark profiles; no comparative or multiplayer load test claimed.
- Hearth is implemented in hzundead as hzundead:hearth, using exact FieldMedicine 1.8.0 temperature mixin rather than rebuilding the original medical mod. One placed hearth per owner; 9 fuel slots; standard furnace burn time; 30-second proximity capture, interrupted by damage, departure or logout; trust cleared on capture. Geometry is rectangular +/-32 X/Z and +/-16 Y. Fuel burns on loaded ticking block entity; no forced chunk loading. Temperature step 600 units/s, toward 216000. Current-cell infection indicator implements the approved formula.
- Operator accepted 0.3.0-alpha.1; reported only two non-blocking issues: visual texture flicker on the Hearth and FieldMedicine stove, and missing fuel timer UI. Both are explicitly assigned to the single combined 0.4.0 release.
- See sources/hzundead/README.md for the 0.3 test plan and limitations.


## Alpha 0.4.0 implementation notes
- Operator started the unified 0.4.0 milestone: Hearth Polish and Night Threat are explicitly one JAR and one delivery.
- Hearth GUI uses a custom menu/screen with server-synced remaining burn ticks, current fuel duration, total queued fuel and progress bar. Legacy 0.3 saves migrate by using remaining ticks as duration if the old duration field is absent.
- FieldMedicine stove and Hearth model flicker fix uses H-Z resource overrides that remove hidden coplanar internal faces; FieldMedicine source JAR is unchanged. Actual resource-pack priority must be checked in game.
- Night Threat processes loaded infected in four staggered UUID buckets (one update per mob per 20 ticks), with time-of-day perception, crouch/sprint/invisibility modifiers, LOS, last-known-position search, local group alerts, and firearm entity-join hooks. Zombie Awareness remains responsible for general sound/scent. TACZ uses the known EntityKineticBullet class; Superb Warfare integration is a guarded class-name heuristic pending runtime confirmation.
- No CI or runtime result should be claimed until the 0.4.0 workflow finishes and game tests pass.

## Alpha 0.4.1 — Night Threat Fix & Balance
- 0.4.0 rejected after runtime feedback. Exact published 5e3d520 had no NightThreat calls in Undead; independent class compiled but was inert. Added explicit join/leave/tick/target/damage/projectile/detonation/command/stop hooks and a compiled-bytecode CI gate.
- Operator confirmed Axiom 6.2.1 works; no compatibility addon or third-party jar changes.
- Revised search goal, distinct angular waypoints and bounded path budget; target acquisition filter adds crouch/vegetation/stillness while leaving ordinary light/scent movement to Zombie Awareness when not actively searching; no invisible live coordinate refresh. Night speed +35% and attribute damage +15%, local search budget 15–40 s, radii 8–16. Actual detonation alert uses NeoForge event, TACZ imported source invokes it. Parameters provisional pending in-game tests.
- See sources/hzundead/README.md for exact limits, commands and test gate.
- Operator accepted published 0.4.1-alpha.1 (CI run 51466359981, source 9aceaa219792f71694bf1b4a1013f3aba3c42139) with the report that everything works well. Requested suppressor/ammunition-class noise tuning for a subsequent alpha, not a hotfix to 0.4.1. No independent runtime or multiplayer test coverage inferred; no modpack installation authorized.

## Alpha 0.5.0-alpha.1 — Elite Infected & Weapon Noise Balance

- База разработки `undead/night-threat-fix-041` на коммите `0d22826`. Версия предназначена для испытаний. Установка в основную сборку проходит отдельно.
- Для семи типов MutantsZombies добавлены профили и предупреждения перед атакой. Вес 3 сохранён. Плевок использует штатный снаряд с ядом. Ночное усиление обычной атаки не умножает яд.
- Прыгун весит 5. У него отдельные регистрация, оригинальная модель, анимации GeckoLib и звук, физический прыжок, ограниченное преодоление препятствий, групповая тревога и поиск укрытия на рассвете. На этапе подготовки и восстановления он получает на 25% больше урона. Параметры предварительные.
- Радиусы шума TACZ по игровым категориям составляют 32, 48, 72 и 96 блоков. Неизвестный патрон даёт 80. Активный признак глушителя уменьшает радиус вдвое. Для Superb Warfare используется ограниченный набор классов снарядов. Взрывы учитываются отдельно.
- Подробный аудит, таблицы параметров, ограничения и порядок игровых проверок находятся в `sources/hzundead/README.md`. Публикация относится только к папке Ильи. Тесты в игре и профилирование Spark ещё нужны.

## Alpha 0.5.1-alpha.1 — бой с мутантами

- По результатам первой проверки убраны предупреждения и остановки перед атаками. Интервалы после контакта отсчитываются по серверному времени. Профили оружия, глушители и логика звуковых тревог сохранены.
- Ползун чередует стороны захода. Волдырь прорывается к видимым незаражённым целям и накладывает временную инфекцию. Расколотый делает рывок и серию ударов. Гнилой восстанавливает здоровье после четырёх секунд без урона.
- Плеватель извергает желчь до семи блоков, при гибели разбрасывает кислоту на 4,5 блока. Лужи живут 5–10 секунд. Только игроки получают периодический урон с выбором конечности в Field Medicine. Вероятность ранения и масштабирование задаёт медицинский мод.
- Зверозомби разгоняется по прямой, вблизи поднимает и бросает игрока. Сброс захвата требует двух нажатий приседания или 12 урона по нему. Специальный приём Мутанта-зверя пока на обсуждении.
- Прыгун прыгает с 2,25–10 блоков и может прижать цель на две секунды. Для освобождения нужны три нажатия приседания или 7 урона по Прыгуну. После любого захвата игрок защищён от обоих видов захвата пять секунд. У Прыгуна обновлены модель и палитра, есть лазание по стене и отдельные анимации.
- Перед приёмкой нужны одиночные и сетевые испытания на сборке, проверка захватов с Field Medicine, проверка геометрии прыжка и замеры Spark. Подробные условия и команды в `sources/hzundead/README.md`.

## Alpha 0.5.2-alpha.1 — анимации, кислотные лужи и преследование

- По результатам проверки 0.5.1 сохранены поведение Ползуна, расчёт прыжка и скорость лазания. Шум оружия без изменений.
- Клиентские позы для семи типов MutantsZombies привязаны к событиям с сервера. Для Расколотого использованы обе головы. Начальная скорость рывка выросла с 0,68 до 1,08 блока за тик. Зверозомби подбрасывает игрока выше, урон после приземления рассчитывает игра.
- У Плевателя появился четырёхкадровый спрайт лужи. Границы, опора и урон рассчитываются на сервере. Срок жизни 5–10 секунд сохранён.
- Мутант-зверь прикрывает заражённых, снижает урон обычных снарядов спереди на 55%, ускоряется при 65% здоровья и входит в ярость при 30%. Широкий удар задевает до трёх дополнительных игроков в секторе перед ним.
- Новая модель Прыгуна использует поперечные сечения переменного радиуса и прежний скелет. Громкость рыка и скорость преследования увеличены. Добавлены низкий проход с проверкой свободного выхода и преодоление невысокой стенки.
- Нужны проверка в игре с реальными моделями, запись броска и низкого прохода с двух сторон, многопользовательский бой и замеры Spark. Порядок испытаний указан в `sources/hzundead/README.md`.
