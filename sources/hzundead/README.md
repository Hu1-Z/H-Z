# H-Z Undead Rework 0.2.2-alpha.1 — Population Optimization

Builds on 0.2.1-alpha.1 and preserves the SavedData schema while extending it compatibly (schema 3).

## Changes
- Track all infected entities in the Overworld, not only natural spawns. Natural spawns consume credits; spawner, egg, command and mod-created infected are counted as external residents and reduce free cell capacity without consuming credits. This lets the cell ledger replace a large AABB entity scan on every natural spawn attempt.
- Remove the per-candidate 128x128x128 entity query. The 128x128 cell ledger is the authoritative population budget. External mobs loaded before/after upgrade are adopted on join; existing natural residents from 0.2.1 remain natural.
- Throttle expensive natural-spawn candidate validation to one candidate per 10 game ticks per cell; the existing 5-second accepted-spawn cooldown remains.
- Prevent random/normal despawn of tracked infected while an active survival/adventure player is within 128 blocks and the cell is not over its target. When no eligible player is within 128 blocks, vanilla despawn rules remain in force. This reduces short-lived 32–128 block spawn/despawn churn without forcing chunk loads or making mobs permanently persistent.
- Distinguish natural vs external spawns/removals in diagnostics. Add migration and prevented-despawn counters.
- Natural migration returns budget to source cell; destination cell count is updated. Existing natural despawn refunds only the natural entity's weight. Kills still never refund.
- Compatibility: older residents with no natural flag are treated as natural, preserving 0.2.1 records.

## Important behavior
- Tracked infected within 128 blocks of an active player may remain alive longer than vanilla's random despawn timer. They still use vanilla AI/ticking and still despawn under vanilla rules once no eligible player is within 128 blocks. Cell caps and vanilla global Monster Mob Cap remain active.
- This is not a custom spawner and does not increase Mob Cap.
- The cell ledger counts command/spawner/mod-created infected, but only natural entities consume respawn credits. Admin-created mobs can temporarily fill a cell and suppress natural spawns.
- Spawn validation is throttled per cell. Dense multi-player scenarios must be tested to ensure this does not starve replenishment.
- 128x128 cell boundaries remain the population budget boundaries; there is no per-city aggregate cap yet.

## Required tests
1. Upgrade a copy of the 0.2.1 world; verify existing region definitions, cells, credits and resident UUIDs load. Existing natural entities retain natural status.
2. Summon a zombie and spawn one from a spawner/egg. Check externalSpawns increments, cell population rises, natural credits are not spent, and natural spawn attempts respect the cell cap.
3. Observe a natural infected beyond 32 but within 128 blocks for 3+ minutes. It should not random-despawn while an eligible player is nearby. Move all eligible players beyond 128 and confirm vanilla despawn can occur and natural credit is refunded exactly once.
4. Kill a tracked natural zombie: population decreases, kill counter increases, credits unchanged. Repeat with external zombie: externalKills increases, credits unchanged.
5. Move a natural infected across a 128-block cell boundary: source migrationOut increments and source budget is refunded; destination migrationIn increments and its population rises. Check no duplicate resident UUID.
6. Test two or more players, creative/spectator exclusions, safe zone, cell full/over-cap, MutantsZombies elites and third-party despawn listeners.
7. Test /gamerule doMobSpawning false: natural spawn counter must stop increasing; external spawn counter identifies spawner/egg/command/mod sources. If natural counter still rises, inspect the originating mod/event.
8. Profile MSPT and entity count with Spark during a stationary 10-minute session and a travel session. Compare to 0.2.1. No forced chunk loads.
9. Abrupt shutdown and restart: compare resident UUID ledger with entities loaded from chunks; cross-file atomicity is not guaranteed.

Do not deploy to production until CI and these runtime tests pass.
