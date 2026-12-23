# H-Z Undead Rework 0.4.0-alpha.1 — Hearth Polish + Night Threat

One combined release, as explicitly requested by the operator. Hearth visual/UI polish and Night Threat are shipped together in a single JAR; no separate Hearth-only 0.4 release.

Minecraft 1.21.1 / NeoForge 21.1 / Java 21. Builds against the exact FieldMedicine 1.8.0 JAR (SHA-256 pinned in CI). FieldMedicine itself is not rebuilt or replaced.

## Part A — Hearth and FieldMedicine stove polish

- Adds a custom Hearth screen with a burn progress bar, remaining time for the current fuel item, and total queued fuel time. Values are synchronized from server ContainerData; burn durations remain vanilla furnace fuel durations. The screen refreshes through normal menu data synchronization.
- Persists current burn duration alongside remaining ticks. Legacy 0.3 saves with remaining ticks but no duration load safely with duration=remaining.
- Adds resource overrides for fieldmed:block/stove and fieldmed:block/stove_on, removing hidden coplanar internal faces from the original model geometry (body/decorative back faces, body/legs, cooktop/flue joints, door/window and drawer joints). Hearth inherits the corrected FieldMedicine stove model and copper material overrides. The FieldMedicine JAR is untouched.
- Resource override precedence must be checked in the actual modpack. If another resource pack wins the same fieldmed model path, enable the H-Z model resource pack above it or adjust pack priority.

## Part B — Night Threat

- Applies only to infected entities already tracked by the population system. No new mob types or free reinforcements are created.
- Smooth day/night perception curve: nominal sight range 16 blocks at noon to 36 blocks at midnight. Crouching reduces visual range by 25%, sprinting increases it by 15%, invisibility reduces it by 60%. Detection requires the mob's forward view cone and unobstructed line of sight.
- When line of sight is lost, the mob holds the last known player position for 4 seconds before dropping its target, then investigates the remembered position and up to four nearby search points. Memory lasts longer at night (6–15 seconds depending on time).
- Visual acquisition and gunfire create local group alerts. Nearby loaded infected remember the source location; infected that can see the player may acquire the target directly, others investigate.
- TACZ gunfire is detected from the EntityKineticBullet class in com.tacz.guns.entity. Superb Warfare projectile classes are detected using a guarded class-name heuristic for bullet/projectile/rocket/grenade/missile entities, avoiding a compile dependency. Shooter noise is throttled to one alert per 8 ticks; missing shooter metadata falls back to a local 16x16 area cooldown. Heavy projectiles use a larger alert radius.
- Zombie Awareness remains responsible for generic sound and scent sensing; H-Z does not implement a second generic sound/scent system. H-Z only adds gunfire-specific group alerts.
- Expensive AI work is staggered across four UUID buckets; each loaded tracked infected receives one perception/investigation update per 20 game ticks (once per second). Group alerts query only already-loaded entities in a bounded AABB and cap processing at 96 infected. Sight ray checks verify intersected chunks are already loaded. No forced chunk loads or global entity scans.
- AI uses existing vanilla/mod navigation and target APIs; no damage, health, attack speed, mob cap, population budget or spawn rates are changed.

## Test plan

1. Back up the 0.3 world. Replace only H-Z Undead Rework; keep FieldMedicine 1.8.0, Zombie Awareness, TACZ, Superb Warfare and MutantsZombies unchanged. Verify client and dedicated server start with no Mixin/menu registration errors and 0.3 region, population, Hearth and fuel data load.
2. Open Hearth GUI: insert coal and verify current burn time starts at 80 seconds, progress bar decreases smoothly, total fuel increases with each stack and decreases as fuel burns. Remove/insert fuel while open; let it extinguish; close/reopen; save/restart and verify timer consistency.
3. Check stove and Hearth model from all four sides, top and oblique angles with shaders/resource packs used by the pack. Confirm the FieldMedicine stove and Hearth no longer flicker. Verify item model and lit model.
4. Day/night perception: at noon, test detection around 16 blocks; at midnight, test up to 36. Test crouching, sprinting, invisibility, behind/in front, opaque walls and unloaded chunk boundaries.
5. Break line of sight after acquisition. Verify zombie keeps pursuing briefly, then moves toward last known position and searches nearby. Verify memory expires and ordinary idle behavior resumes.
6. Group alert: place several infected within 20–36 blocks. Let one see a player or fire a TACZ weapon. Verify others remember the location and those with sight acquire the player. Verify no mob is spawned by an alert.
7. Test Superb Warfare bullets, rockets and grenades. The class-name heuristic is provisional; record exact runtime entity class names if a weapon is not detected. Verify Zombie Awareness continues ambient sound/scent without duplicated repeated alerts.
8. Test two or more players and multiple infected. Verify no alert leaks across dimensions, no chunk loads, and population ledger/cell budgets remain correct.
9. Record three 5-minute Spark profiles (static, travel, combat) and compare to 0.2.2 baseline: 5.35 / 6.32 / 6.57 MSPT averages from the prior one-player profiles. These are comparison references, not hard guarantees.
10. CI compiles and runs pure math tests; only in-game tests prove rendering, menu synchronization, Mixin application, gunfire event coverage, AI feel and server performance.

## Known limitations

- The FieldMedicine resource model override depends on mod resource-pack ordering; verify it in the actual pack.
- Superb Warfare projectile integration is heuristic until tested against actual weapon entity class names.
- General environmental sound and scent remain delegated to Zombie Awareness.
- No safehouse NPC ingress AI, graphical region editor, elite rebalance or Night Stalker are included; those remain later milestones.
- This is an alpha. Do not install into the primary modpack until CI succeeds and the operator has completed runtime tests.
