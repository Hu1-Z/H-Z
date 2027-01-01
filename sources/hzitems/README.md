# HZItems 1.0.0

Original standalone H-Z inventory materials for Minecraft 1.21.1 / NeoForge 21.1 / Java 21.
38 registered items (5 building, 6 household, 3 mechanical, 5 electronic, 4 valuable,
9 trophies, 6 currency). All artwork is from the operator-approved original HZItems
concepts, converted to 128×128 RGBA sprites; no outside game assets copied.
English and Russian localization, category item tags for future LootZone.
No new recipes, weights, trade/economy mechanics, or region loot distributions yet.

Shared hz:all creative tab uses registry discovery. Host priority: HZItems,
HZUndead, then HZSurvival (legacy fieldmed ID). Each host is independent of
the other hosts' Java classes; absent modules contribute no items. Existing vanilla
tab assignments are retained.

HZUndead Alpha 5.3 uses the five new resources when HZItems is installed; otherwise
the historical resource path remains compatible. Original block IDs, HP,
raid rules and damage states remain intact. Demolition refunds the materials
actually paid since this version, including mixed pre-upgrade structures. Legacy
structures with no provenance data refund historical resources; old creative
placements cannot be distinguished from historic paid ones. New creative builds
never grant resource refunds. Removed HZItems cannot refund its missing items.

Trophies are one item at most from an actual player kill (game rule doMobLoot).
Chance: 20% infected/crawler, 30% blister/rotten, 40% split/spitter, 50% beast zombie,
mutant brute and Night Stalker. Ordinary zombies have no new drop.
No trophies from environmental or mob-only deaths; no Looting multiplier.

CI compiles the three current modules and standalone HZItems and checks the
archive, registrations, item models/localization and both exact repeating wall edges.
In-game inventory rendering, block placement, drops, and module combinations
require operator testing.
