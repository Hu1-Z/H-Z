# H-Z Undead Rework — утвержденная концепция

Minecraft 1.21.1 / NeoForge / Java 21. PvP — главная угроза, зараженные — контролируемая экологическая угроза. Готовая карта (например Черноруссия), не генерация новых поселений.

## Этапы
- 0.1: естественный спавн только тематических зараженных, ручные прямоугольные регионы, дефолт Лес; шесть пресетов Safe/Forest/Village/City/Military/Outbreak. Админский инструмент выделения и редактор; первый прототип использует OP-команды.
- 0.2: сохраненная региональная популяция, медленное восстановление после отсутствия игроков (72/48/48/36/24 игровых часов соответственно для зараженных пресетов), 10/15/15/20/25% дефицита за игровые сутки, учет выгрузки/миграции, без появления в видимости. Запас восстановления не должен создавать волны во время PvP. Безопасные зоны NPC не допускают зараженных; PvP защита отдельно.
- 0.3: Очаг fieldmed:hearth, отдельный блок на основе буржуйки FieldMedicine. Топливо обязательно, горизонтальный радиус 32, вертикальный +/-16, один активный на владельца, без пересечений; доверенные игроки, уничтожение и захват противником. Пока горит, блокирует естественный спавн, не вход зараженных; температура игрока постепенно стремится к 36 C (216000 внутренних единиц FieldMedicine) даже при экстремальном климате. Индекс очагов, не сканировать куб 65x33x65. Нет защиты от PvP.
- 0.4: Night Threat, плавная дневная/ночная активность, память и поиск, зрение, коллективная тревога; Zombie Awareness остается базой слуха/запаха, проверить TACZ и Superb Warfare.
- 0.5: редкие элитные противники MutantsZombies, ребаланс против оружия, читаемые атаки и анимации. Новый Прыгун hzundead:night_stalker: оригинальные модель/текстуры/звуки, GeckoLib, ночная охота, движение на двух/четырех конечностях, физический прыжок с подготовкой и восстановлением, ограниченный паркур, уязвимые места, избегание солнца, редкий спавн в городе/военной зоне/очаге, не создавать подкрепления из воздуха.
- 0.6: ограниченное разрушение препятствий, осада и групповой захват.
- Beta: проверка на готовой карте, PvP баланс, профилирование.

## Инварианты
Не менять Fresh Animations/TZP; не дублировать слух/запах; не увеличивать ванильный Mob Cap, не принудительно загружать чанки, не подменять игровых тестов компиляцией. Особые зараженные редки. Не копировать ресурсы Dying Light. Поставка только после успешного CI в актуальную папку соответствующего оператора. Числа предварительны и конфигурируемы по мере реализации.

## Alpha 0.3 implementation notes
- 0.2.2 accepted by Ilya following three single-player Spark profiles; no comparative or multiplayer load test claimed.
- Hearth is implemented in hzundead as hzundead:hearth, using exact FieldMedicine 1.8.0 temperature mixin rather than rebuilding the original medical mod. One placed hearth per owner; 9 fuel slots; standard furnace burn time; 30-second proximity capture, interrupted by damage, departure or logout; trust cleared on capture. Geometry is rectangular ±32/±16 as agreed. Fuel burns on loaded ticking block entity; no forced chunk loading. Temperature step 600 units/s, toward 216000. These defaults are provisional. Current-cell infection indicator implements the approved formula.
- See sources/hzundead/README.md for test plan and limitations.
