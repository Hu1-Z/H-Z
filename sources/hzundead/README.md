# H-Z Undead Rework 0.5.0-alpha.1

This candidate builds on accepted 0.4.1 (branch `undead/night-threat-fix-041`, commit `0d22826`). Install the mod on both sides of a **test** instance running Minecraft 1.21.1, NeoForge 21.1.x and Java 21. Keep one version of hzundead. Back up the world, including entity chunks and SavedData. Keep FieldMedicine 1.8.0 and GeckoLib 4.9.5. The release workflow only stages the JAR for Ilya. No approval of a production install or runtime performance is implied.

## Audit and implementation order

Version and API checks used the project's imported, decompiled dependency snapshots and the pinned compile JARs. No third-party source, models or audio were copied. No third-party JAR was changed.

1. Keep the existing Overworld admission, credit, sight and search gates. Add weight 5 to the saved resident validator before adding a new monster. Keep the individual mutants at 3 to preserve existing saves.
2. Apply per-ID modifiers and targeted goal changes for MutantsZombies 1.3.1. Its stock melee goals hit without a windup. Its Spitter ranged goal used a three-block radius. Leave the Crawler navigation, leap, brute impact events and the native Spitter projectile intact.
3. Classify new projectile joins once. TACZ 1.2.0-hotfix exposes the ammunition ID on EntityKineticBullet and the effective silence flag on the shooter's attachment cache. Keep explosions separate. Superb Warfare 0.8.9.2-hotfix has different projectile types and no equivalent verified attachment read here.
4. Register the Stalker, its sound, placement, attributes and GeckoLib 4.9.5 client renderer. Integrate its hunt with the existing Night Threat queue. Use server time for windups, cooldowns and recovery because Sped Up Mobs 1.0.0 may tick goals multiple times per game tick.
5. Test the rules, NBT persistence and packaged resources, then inspect compiled call sites. Run the in-game checklist and Spark before treating balance or compatibility as verified.

## Provisional mutant tuning

Values assume unmodified imported base attributes before time-of-day and other mods. Health uses a named persistent base multiplier and retains the current health fraction on conversion. Damage and movement use transient base multipliers. Goals replace only exact vanilla classes on the seven recognized types. The mod keeps original mutant models and animations. A swing and particles give a warning, with range and visibility checked again on impact.

| MutantsZombies ID | Role | HP | Melee | Speed | Windup, ticks |
| --- | --- | ---: | ---: | ---: | ---: |
| crawler | Climbing flanker | 18 | 4 | .34 | 4 |
| blister_zombie | Close pressure | 40 | 6 | .28 | 6 |
| split_head_zombie | Pursuer | 46 | 8 | .245 | 7 |
| rotten_mutant | Slow blocker | 70 | 10 | .18 | 10 |
| spitter | Area denial | 64 | 4 | .22 | 6 |
| zombie_brute | Heavy melee | 125 | 14 | .195 | 12 |
| mutant_brute | Armoured heavy | 180 | 18 | .175 | 16 |

Spit uses a 12-tick warning, 4–14 block window and 50 ticks between starts. The original projectile's base damage of 3 and poison for 200 ticks are independent of the night melee bonus. Existing block-breaking options in the third-party mod remain under its own config. This release adds no siege mechanics.

## Night Stalker

`hzundead:night_stalker` is an Overworld monster. Natural spawn uses weight 4 in the biome pool with group size 1, then the normal CITY/MILITARY/OUTBREAK elite roll at 13000–22999 ticks, darkness, visibility, Hearth, combat and ledger checks. Population weight 5 is distinct from the biome draw weight. No forced spawns. Commands and eggs still count as external residents.

Base 160 HP, 14 attack, .285 movement speed. Visual acquisition and memory use Night Threat. The roar shares one existing group alert and has a 400-tick cooldown. Its reach follows the ordinary group radius. At dawn the Stalker disengages and samples up to ten nearby cover locations per attempt. No new damage from sunlight or artificial light. The original rig has 18 bones and 13 clips. The roar is an original generated effect, converted to mono Vorbis. Charge, hurt and death reuse the call.

The leap locks a visible player's position, warns for 14 ticks and rechecks line of sight, headroom, support and the full body corridor. Flat ground range 5–8, raised landings up to 3 blocks, drops up to 2. Ballistic velocity is applied once, with no homing or teleport. Real collision, terrain, movement effects and knockback can change the landing. The target can dodge. Recovery lasts 16 ticks, cooldown 160–240 ticks from windup. Incoming damage is increased by 25% while charging or recovering. Both cooldowns persist. Normal pursuit steps up one block. There is no wall climbing.

## Weapon alerts

| Gameplay profile | Examples of ammo paths | Normal radius | Suppressed radius |
| --- | --- | ---: | ---: |
| Small | 22wmr, 22lr | 32 | 16 |
| Sidearm | 9mm, 45acp | 48 | 24 |
| Rifle | 556x45, 762x39, 12g | 72 | 36 |
| Heavy | 50bmg, 338, 40mm | 96 | 48 |
| Unknown | Custom or missing ammo | 80 | 40 |

These are game balance values in blocks. A missing attachment cache defaults to unsuppressed. Superb Warfare uses a guarded projectile class fallback for bullets and heavy shells, guns firing grenades, rockets and missiles. Hand grenades and medical kits do not trigger shot alerts. No claim of full weapon or suppressor coverage for Superb Warfare. Detonations retain the 112/128/144 block tiers when they fire the NeoForge event.

The cooldown groups pellets by source chunk and radius for 8 ticks so quiet shots do not mask loud ones. No raw sound listener is added. Zombie Awareness 1.13.2 retains its own hearing and scent. Its default sound profiles include generic explosions, so test overlapping reactions. H-Z does not issue a second alert based on explosion sound. The AI caps remain 32 scheduled entries, eight search/shelter path reservations and one alert per level tick, with 32 queued alerts and up to 96 recipients per dispatch.

## Acceptance checks on a copy of the pack

1. Join both a single-player world and a dedicated server with matching JARs. Reload resources. Check for renderer errors, missing texture/audio, and verify two clients see the same action. Inspect a pre-existing Hearth, temperature and region ledger.
2. In survival use `/time set midnight` and have an operator run `/summon hzundead:night_stalker ~ ~ ~7`. Inspect `/hzundead ai info @e[type=hzundead:night_stalker,sort=nearest,limit=1]`. Test stationary targets, sidestepping the telegraph, interrupted sight, stairs, low ceilings, a wall, water, a cliff and sunrise. Check that roar count advances without extra spawns. Verify both stance changes and the recovery damage window.
3. Use `/hzundead region population` before and after spawning, crossing a cell boundary, unloading and restarting. Verify delta 5 for one Stalker, 3 per mutant. A summon bypasses natural spawn conditions. Check natural restrictions separately with marked regions, a fueled Hearth, and players out of sight.
4. Summon each mutant separately and test warning, dodge, pursuit and daytime vs midnight values. Check climbing and poison. Save with an injured brute and verify it stays injured on reload.
5. Compare `/hzundead ai stats` before and after individual shots spaced at least eight ticks apart. Verify last class, radius, suppressed counter, shotgun pellet grouping, rockets and detonation center. Test unknown packs, Superb Warfare and repeated alerts with Zombie Awareness active. Check dropped alerts and MSPT.
6. Repeat the 0.4.1 tests below. Record separate 300-second Spark runs at rest, in travel, combat, repeated alerts and group hunts, with matching player counts and settings. Compare to the same 0.4.1 setup. Do not use old 0.2.2 timings as this build's baseline.

## Historical 0.4.1 baseline and regression checklist

The fixed shot radius and earlier weapon limitations below describe 0.4.1. See the current profile table above for 0.5.

## H-Z Undead Rework 0.4.1-alpha.1 — Night Threat Fix & Balance

Replaces 0.4.0-alpha.1. Operator confirmed Axiom 6.2.1 resolved the previous client crash; no Axiom/Create/FieldMedicine modifications. 0.4.0 is not accepted: audit of exact published commit 5e3d520 proved NightThreat was not connected to Undead. This patch explicitly wires events and ledger hooks and adds a CI bytecode call-site check, plus math tests. Successful CI is not evidence of in-game behavior.

### Changes
- Track each accepted loaded infected by UUID in its server-level context; attach MOVE/LOOK search goal with priority 1, active only without combat target and with valid investigation memory. Remove on leave/rejected join; ephemeral AI state resets on unload/restart. No change to natural spawn, population ledger, Hearth or other mods.
- Rotating perception queue: up to 32 entries checked per tick; nominal per-infected update interval 20 ticks, may increase at high load. Up to 8 new search path budget reservations per tick across this level and one queued local alert per tick; max 96 candidate recipients per alert, max 32 queued alerts. No explicit chunk loading. Search checks already-loaded corridor; vanilla navigation and other mods still require profiling.
- Remember last visible position; do not refresh it with an unseen player's live coordinates. Lose target after up to 4 s of last sight at normal update frequency; respect recent retaliation. Search last location or vicinity if unreachable, then individual angular search waypoints (8–16 block search radius, up to 8 attempts); 15–40 s local search budget after arrival, up to 60 s approach. Noise memories search 20/30 s. Actual pathability and third-party goal conflicts need runtime tests.
- New target event checks player line of sight, facing cone, crouching (50%), sprint (125%), invisibility (40%), nearby vegetation (50%) and stillness (75%). Base visual range noon/midnight 16/36 blocks, minimum 2.5 blocks. Cover is a data tag of common vanilla vegetation plus leaves; modded plants can be added in a datapack. Gate affects vanilla and third-party direct player target acquisition; light/scent navigation remains delegated to Zombie Awareness when not actively investigating. Recent retaliation exempt. ZA omniscient targeting is deliberately not allowed to bypass this gate; existing non-player targets untouched.
- Night bonuses smoothly vary from 0 to +35% movement speed and +15% attack damage using named transient attribute modifiers, not replacing base stats or other mods' modifiers. Special attacks using fixed damage values may not inherit the damage bonus.
- Gunfire: known TACZ bullet class and guarded Superb Warfare projectile class heuristic queue an 80-block alert; no shooter required. Raw bullet hook does not distinguish silencers. Explosions: NeoForge ExplosionEvent.Detonate at the detonation center, 112/128/144 block range selected by actual explosion radius, no source-player targeting through walls. TACZ ProjectileExplosion invokes EventHooks.onExplosionDetonate in the imported 1.2.0-hotfix code. Mod explosions not firing this event remain unverified. Separate per-cell cooldown for group/shot/explosion; no additional mobs created.
- OP commands: /hzundead ai stats, /hzundead ai info @e[type=minecraft:zombie,sort=nearest,limit=1]. Stats are runtime counters for accepted queued alerts, recipient updates, path-budget reservations, denied target events and processed perception; not persistent and not proof of effective behavior.

### Test gate
1. Backup the world. Replace only hzundead. Confirm startup and old hearths/regions/population. Run ai stats twice with infected loaded: mobs > 0 and updates must increase. Verify 0.4.0 GUI and models remain as before.
2. On clear flat ground test a normal zombie in survival at noon and midnight, then crouch, stand still, use tall grass, opaque walls. Use ai info on the same infected to compare CHASE / INVESTIGATE / SEARCH / IDLE, speed/damage bonuses. Keep light/scent/noise as controlled as possible; noisy hiding can still attract ZA. Test close range and direct retaliation.
3. Break sight around a corner, then hide behind cover. Watch movement toward last known location, then different search points for a group. Verify unseen live player coordinates are not repeatedly copied. Check return to idle and reaction to ZA light/sound when no search is active.
4. Fire ordinary TACZ shots and explosive ammo, throw grenades, test RPG and Superb Warfare. Compare ai stats shots and explosions before/after; explosions must increment when an event is fired and nearby infected should investigate the actual detonation location. Test no nearby player, no shooter, repeated blasts; report any specific weapon failing to emit an event.
5. Multiplayer and MutantsZombies: check no unintended targeting, no fixed special-attack stat claims, no forced spawns. Spark profiles at static/travel/combat and multi-infected search/explosion. Check MSPT and goal conflicts with Zombie Awareness and Sped Up Mobs.
6. CI verifies pure formulas and compiled hook call sites; actual goal scheduling, rendering, detection, modifiers, event coverage and performance require game tests. No production installation until accepted.
