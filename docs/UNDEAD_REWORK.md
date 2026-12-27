# H-Z Undead Rework 1.0.0-beta.1

This candidate builds on 0.6.3-alpha.1 (branch `undead/window-climb-shelter-063`, commit `1db02cfc`). Install the mod on both sides of a **test** instance running Minecraft 1.21.1, NeoForge 21.1.x and Java 21. Keep one version of hzundead. Back up the world, including entity chunks and SavedData. Use exactly FieldMedicine 1.9.0-alpha.12 and GeckoLib 4.9.5 (remove the old FieldMedicine JAR). The release workflow only stages the JAR for Ilya. No approval of a production install or runtime performance is implied.

## Audit and implementation order

Version and API checks used the project's imported, decompiled dependency snapshots and the pinned compile JARs. No third-party source, models or audio were copied. No third-party JAR was changed.

1. Keep the existing Overworld admission, credit, sight and search gates. The population ledger now uses schema 4. Migrate each old resident once by UUID. Ordinary zombies keep weight 1. Mutants drop from 3 to 2 and the Stalker from 5 to 4. Only natural spawns receive the credit difference. Back up the world before testing. Older builds cannot read the new weights correctly.
2. Apply per-ID modifiers and targeted goal changes for MutantsZombies 1.3.1. Its stock melee goals hit without a windup. Its Spitter ranged goal used a three-block radius. Keep the Crawler navigation, leap and brute impact events. Replace the Spitter projectile goal.
3. Classify new projectile joins once. TACZ 1.2.0-hotfix exposes the ammunition ID on EntityKineticBullet and the effective silence flag on the shooter's attachment cache. Keep explosions separate. Superb Warfare 0.8.9.2-hotfix has different projectile types and no equivalent verified attachment read here.
4. Register the Stalker, its sound, placement, attributes and GeckoLib 4.9.5 client renderer. Integrate its hunt with the existing Night Threat queue. Use server time for strike intervals, cooldowns and recovery because Sped Up Mobs 1.0.0 may tick goals multiple times per game tick.
5. Test the rules, NBT persistence and packaged resources, then inspect compiled call sites. Run the in-game checklist and Spark before treating balance or compatibility as verified.

## Provisional mutant tuning

Values assume unmodified imported base attributes before time-of-day and other mods. Health uses a named persistent base multiplier and retains the current health fraction on conversion. Damage and movement use transient base multipliers. Goals replace only exact vanilla classes on the seven recognized types. The intervals separate successive hits. All seven mutants and the Stalker strike on contact with line of sight. Cosmetic arm motion runs concurrently. There is no warning phase or deliberate pause before a hit.

| MutantsZombies ID | Behaviour | HP | Melee | Speed | Interval in ticks |
| --- | --- | ---: | ---: | ---: | ---: |
| crawler | Alternating lateral bursts and close rush | 32 | 5 | .405 | 12 |
| blister_zombie | Rush, .90 knockback resistance, infection on hit | 68 | 6 | .325 | 14 |
| split_head_zombie | Lateral dash, three blows then an 18-tick gap | 72 | 8 | .29 | 11 |
| rotten_mutant | Heals 4 per scheduled update after 80 ticks without damage | 108 | 10 | .20 | 16 |
| spitter | Pressurized bile jet and pools | 84 | 4 | .235 | 16 |
| zombie_brute | Accelerating straight ram, close grab and throw | 200 | 14 | .255 | 16 |
| mutant_brute | Two vulnerable heads, blast vulnerability, interception, sweeping attack and rage | 180 | 18 | .175 | 18 |

Blister infection lasts 25 seconds, lowers attack damage by 2 and deals 1 magic damage every four seconds while health exceeds 1. The Blister favours visible uninfected players. This effect is local to H-Z. No conversion or permanent disease. No changes to weapon noise or third-party block breaking.

## Animation pass and Mutant Brute

The seven optional model hooks use MutantsZombies 1.3.1. Server entity events trigger client poses at attack time. The Blister reaches and bites, the Rotten brings both arms down, and the Split alternates independent heads. The Crawler swipes low. The Spitter contracts during the spray. The two brutes retain their original release and impact events, plus a lean into the charge, raised guard and wide sweep. The Split now moves at up to 1.08 blocks/tick for four ticks then .87. Starts are 20 ticks apart. Keep the same versions on client and server.

Outside combat, standing infected can change head direction by 5 degrees and body direction by 3 degrees per world tick. Movement allows 9 and 7 respectively. The stealth cone follows the head. Shared model hooks blend shoulder and head motion, recoil and distinct death poses. The Rotten alternates an overhead blow with a hook. The Zombie Brute tracks the lift with both hands.

The Mutant Brute ignores body hits. Two non-persistent attackable entities follow the large and small head. Direct projectile and melee impacts here receive a ×3 multiplier before mitigation. TaCZ opens only the current impact for its two damage components. Explosions hit the body once at ×1.5. Void and administrative kills still work. When the shooter is visible it can turn and move to screen a nearby infected ally. Attempts are at least 40 ticks apart and use the shared path budget. At 65% health its movement bonus gains 24 percentage points. At 30% the bonus reaches 60 points, melee gains 20 points and the hit interval drops to 12 ticks. A sweep can hit up to three other visible survival players in the front arc within 3.8 blocks for 55% of melee damage.

## Bile and Field Medicine

A 1.5-second burst sends ten widening pulses up to seven blocks. Each pulse traces solid obstacles, steers partway toward a visible target and samples the floor. Direct hits apply nausea and a six-second corrosive effect. Death produces a player-only splash and impulse within 4.5 blocks and scatters pools. The attack leaves terrain intact. Pools last 5–10 seconds, radius 1.28, maximum 48 per level. The four-frame sprite grows from 14% to full radius in 7 ticks and fades over the last 16 ticks. Contact range grows with it. The attack layers vanilla slime, honey and splash sounds. Server and client share an 8×8 support mask sampled on placement. The outer pixel edge is decorative. A pool uses a stationary, non-persistent display entity and expires if its centre loses support. They disappear on chunk unload or restart.

Only survival-like players receive acid. Poll pools every five ticks. One effect handles all overlaps, with a three-second residue from stepping in a pool. Once per second it deals 2 base magic damage to a leg while standing in acid, otherwise 1 to a randomly chosen arm or leg. Field Medicine 1.9.0-alpha.12 processes ordinary health scaling, injury probability and sync. The body-part mixin only handles our acid source. Bile increases priority in the existing visual search. Cover and sight still apply.

## Grabs

The Zombie Brute accelerates along its original heading up to .82 blocks per tick. Its separate close grab lifts for 14 ticks, then throws with 6 base damage and 2.68 forward / 1.06 upward velocity. A reference trajectory over level ground from 1.14 blocks gives 27.44 blocks of travel versus 11.35 in 0.5.2. Additional damage uses normal landing physics, including water, ceilings and fall protection. There is no second forced hit on landing. Reuse takes nine seconds. Two distinct sneak presses or 12 damage to the holder release the player. Optional client hooks raise the arms on the MutantsZombies 1.3.1 model. A standard brute event animates release.

A Stalker pin lasts up to 40 ticks. The player lies prone and receives 6 initial damage and two 3-damage hits. Three sneak presses or 7 damage to the holder end the pin early. Both holds clear on invalidation, removal, logout and death. They use transient movement and jump modifiers, no mount or teleport. Five seconds of immunity to both holds follow release. Test alongside Field Medicine prone and incapacitation on two clients.

## Moving shelter search and doorway alignment in 0.5.9

Every batch uses the Stalker's current position for both daylight cover and wounded retreats. The 32-block limit applies when selecting destinations, checking queued candidates and following paths. Old HzOrigin data is ignored. The search revisits nearby columns as the Stalker moves and continues the outer sweep within the same 48-column budget.

During daytime flight a fast sideways pass or a stall beside a narrow opening can trigger a two-tick brake. The Stalker lines up with the centre and crosses on foot. The opening must be on the route or lead to verified cover while scouting. The correction requires a clear, supported approach and exit. It expires after 22 ticks at most, with a 20-tick retry delay. Taking damage or yielding to another goal interrupts it. Hunting, melee, low crawls and vaults use their existing goals.

In Minecraft, spawn the Stalker in a snowy village at noon and observe from creative mode. Try both sides of a one-wide, two-high doorway, a straight approach and an opening blocked during entry. Check the diagnostic for `проходит в укрытие`. Test a room with sky or block light 9, then 8. Repeat with a survival observer, at dusk and during an indoor fight. On a second run, place the only dark room beyond 32 blocks from the initial position and bring it within range of the moving Stalker.

## Active daytime search in 0.5.8

When no qualifying shelter is reachable immediately, the Stalker can begin scouting after five ticks of searching, or two ticks under pressure. Each attempt checks up to 36 loaded columns along twelve directions at distances of roughly 6, 12 and 22 blocks. It favours shade, distance from threats and continuing forward. Only reachable paths are used. Intermediate waypoints never grant rest or healing. The full cover scan keeps its progress while the Stalker moves and can replace the next waypoint with a proper hiding place. Both route types share the existing path budget.

Daytime shelter navigation uses a crouched height of 1.94 blocks, allowing passage through open two-block-high doorways. The normal height is 2.1 blocks. The Stalker only stands back up where it fits. The separate crawl still handles one-block openings. Footing accounts for the collision height of snow layers.

Test in a snowy village at noon with a bright open shed, an unobstructed two-block entrance into a dark room and another sealed room. Repeat with no valid shelter, a blocked path and survival players on different sides. Verify movement on snow, no healing at light 9 or higher, hidden rest at 8 or lower, and resumption of hunting after sunset. Check the AI diagnostic and profile crowded areas with Spark.

## Sound and daylight shelter in 0.5.7

The Spitter death splash plays one explosion through `hzundead:spitter_burst` with a localized subtitle. It uses the Minecraft explosion sound event on the client. The existing wet impact, splash damage, push and pool distribution stay the same. No explosion is created in the world.

Crawler and Blister ambient, hurt, death and footstep volume multipliers are 1.4. Their original mono detection cues were remastered with peak control. Playback volume for those two alerts rises from 1.65 to 2.5 and from 1.95 to 2.85 respectively, extending their audible range. The other five alerts and the Stalker call retain their original assets and settings.

For an in-game check, compare both mobs at 4 and 24 blocks with identical sound settings. Kill a Spitter next to glass and check for one burst, the localized subtitle and intact blocks. In a sheltered alcove, raise either sky or block light from 8 to 9 at head or foot level. Watch for the Stalker to stop resting, then restore shade and verify rest and healing.

## Regional balance and feedback in 0.5.6

The elite admission roll increased from 3% to 5% in CITY, 5% to 8% in MILITARY, and 8% to 12% in OUTBREAK. These percentages apply to eligible natural elite candidates. Biome selection, population caps, daytime checks, distance, visibility, Hearth protection and safety zones stay unchanged.

The seven new detection effects in `assets/hzundead/sounds/alert_*.ogg` are original generated creature effects made for this project, trimmed and encoded as mono Vorbis. Each mutant calls on first visual contact, then only after at least four seconds out of sight and eight seconds since the previous call. Investigating steps and scent alone stays silent. The existing Stalker call is unchanged.

Zombie Brute head angles start from the model's rest pose every frame. Pitch and yaw are bounded before recoil, attacks and grips are applied. The client lifts the acid sprite where the visible snow surface is higher than its collision plane, and shows sparse green particles. No snow blocks change. The server still owns damage and lifetime.

## Mutant senses

Ordinary zombies retain the previous vision rules. At noon and midnight, sight of a walking player in the open is 28 and 42 blocks for the seven mutant profiles. For the Stalker it reaches 52 blocks at midnight. Sprinting can raise those ranges to 48 and 56 respectively. The wider view still has a rear blind spot outside immediate proximity. Stillness, crouching, foliage and invisibility reduce detection. All sight checks require line of sight. Mutants sample every 10 ticks and the Stalker every 5 when the shared schedule permits.

One bounded history per active level records footstep locations and scent traces. A walking player can be heard up to 11 blocks away by mutants and 16 by the Stalker. Sprinting raises those distances to 20 and 28. A wall reduces them to 45%. Dry crouched steps are silent. Scent starts after ten ticks and fades over 8 seconds for mutants or 14 for the Stalker. It requires an unobstructed line to a past footprint. Swimming leaves no scent. Clues supply a block location, expire and never assign a target. Look for `STEP`, `SCENT` or `SIGHT` using the AI command. The weapon noise system is unchanged.

## Night Stalker

`hzundead:night_stalker` is an Overworld monster. Natural spawn uses weight 4 in the biome pool with group size 1, then the normal CITY/MILITARY/OUTBREAK elite roll at 13000–22999 ticks, darkness, visibility, Hearth, combat and ledger checks. Population weight 4 is accounted for separately from the biome draw weight. No forced spawns. Commands and eggs still count as external residents.

Base 160 HP, 14 attack, .285 movement speed. Visual acquisition and memory use Night Threat. The roar shares one existing group alert and has a 400-tick cooldown. Its reach follows the ordinary group radius. At dawn it breaks holds and looks for an interior. Daytime cover selection, rest and healing require sky and block light ≤8 at both feet and head. Require cover overhead and in the four neighbouring columns. Indoor combat allows sky light up to 11 and block light up to 8 so the Stalker can defend all valid resting places. During daylight a player looking at the Stalker or attacking it within 16 blocks can provoke melee under cover. At four blocks or closer a visible player also counts as discovery. Retreat at intermediate health still takes priority. The Stalker can strike across a threshold within claw reach and disengages when the player moves out into sunlight. It rests with a looping folded posture and breathing. A new wound restarts the quiet period. No new damage from sunlight or artificial light. The original rig has 18 bones and 16 clips. The roar is an original generated effect, converted to mono Vorbis. Hurt and death reuse the call.

At ≤80/160 HP the Stalker searches for cover within 32 blocks of its current position. The local scan checks up to 48 loaded columns per search tick, then broadens and fills gaps. Each reserved path search considers up to eight alternatives. The Stalker keeps a reachable path across hits and brief collisions. After 18 ticks without progress it avoids that spot for 80 ticks. During the day it keeps searching on the move if a full route is unavailable. At night it can take a short route away from danger while looking for cover. The crawl goal can check an opening independently of standing navigation.

The escape factor is again 1.78 without the 0.5.4 cap. A shelter must be at least 16 horizontal blocks from nearby survival players. The head, torso and feet must all be screened by opaque blocks from their eyes. A temporary route away from an attacker does not qualify as a resting place. The Stalker checks its destination again as observers move, and wakes if exposed. Client stride timing follows smoothed horizontal displacement. Only locomotion uses the variable clock. A nearby attacker can receive a defensive swipe and knockback when the Stalker has no route or is blocked, including in daylight. Swipes require line of sight and melee range and have a 14-tick cooldown. They never start pursuit.

After 240 ticks without damage, it heals 5 HP every 20 ticks. At ≥120 HP during the night it returns to the last seen position and searches while continuing to heal. At ≤32 HP rage changes base movement to .40 and melee to 16 before global bonuses. Rage cancels health-based retreat even mid-route. It reacquires a visible attacker or investigates the last sighting. Sunlight restrictions still apply. Retreat, damage and healing times, last sight and threat positions persist in NBT.

Melee recurs every ten ticks. Claws reach across a horizontal gap of 1.56 blocks between the bodies, with .18 extra if the target is moving away. A second contact check after travel shares the same cooldown. Sprint continues into melee range. At night the Stalker tries to leap immediately from 2.25–10 blocks away with a rise of at most 3 or drop of 2. It checks the floor below a jumping target, tries a bounded lead then the present position, and tries a low arc if needed. The body sweep checks blocks, liquids, loaded chunks and world border. Ballistic movement can miss. Contact on descent can pin a grounded player. Recovery takes four ticks, leap reuse 80–120 ticks. Incoming damage increases by 25% during recovery and pinning. Leap and roar cooldowns persist. A nearby wall towards a visible or last seen ledge allows a climb at .38 blocks/tick for up to ten blocks. Overhangs stop the ascent.

The model uses a new mesh with 1,764 quads attached directly to the GeckoLib rig. The geo JSON now supplies pivots and hierarchy. StalkerMesh bakes the tapered body, bone plates, ribs and talons once. A model viewer that only reads the rig JSON will not show the mesh. The mono call has been amplified and peak-limited. Its playback volume is 3.6. Pursuit uses a 1.43 path speed factor (previously 1.18). A straight supported low passage can trigger a .78 × .89 crawl at .43 blocks per tick. The planner probes up to 4.48 blocks including exit clearance and can vault a one-block step under an open ceiling. A blocked exit prevents standing up. A successful crawl caches both ends for 60 seconds. On losing sight, it can line up with the opening and recheck clearance for the return. Low mobs probe nearby supported exits if the passage changes. No changes to the leap solver or the wall-climb velocity.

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

Test two Zombie Brutes sharing a model during idle, turns, lifting, and damage. Compare all seven first-contact sounds, loss of sight, and reacquisition. Check acid on mixed bare ground, slabs and 1–8 layers of snow with Snow Real Magic. Compare an exposed eave and a dark room, then move toward the exit. Hit a retreating Stalker at 33 HP and then 32 HP. Verify re-engagement, including after reload. Measure several pools and mobs with Spark.

Check rage at 32 HP, retreat at 80 HP and return to last sight at 120 HP. Move behind a wall after breaking sight. Record the 12-second quiet period with and without a further hit. Repeat across reload, at dawn during a pin, and beside an NPC. Test shade, a closed house, a tree, and open ground without cover. Observe idle head and body turns from behind a second mob during a stealth approach.

For 0.5.5, run away on level ground and across a corner during leap cooldown. Check that the Stalker strikes at contact without double damage. Compare a visible awning at 8 blocks to a screened room 18 blocks away. Have a second survival player expose the room. Check all seven mutants against ordinary zombies in front, behind, crouching, walking and running. Break sight after leaving footprints. Confirm investigation without attacks through walls. Check with Zombie Awareness enabled.

For 0.5.9, compare open snow, a tree canopy, a sealed room next to a reachable roof, and a one-door cabin. Fire repeatedly as the Stalker crosses 80 HP. Watch its legs from the side, check the destination with the AI command, then obstruct the path. Corner it in melee in daylight and at night, back off and verify disengagement. Repeat through a wall and in creative. Remove the roof while resting. Check healing after 12 seconds and test several mobs under Spark.

Check 0.5.9 on flat terrain and in an actual building. Record side and three-quarter views from both clients. Verify head and arm reset between two mobs sharing a model, camera-facing yaw and hit timing, solid ground and water landings, pool clipping at slabs and walls, removal on expiry, and crawling through a one-block-high doorway with full-height space beyond. Repeat with a solid wall and a blocked exit. Compare shots into both heads from the front and side, body hits from every angle and one TNT blast on the Mutant Brute, then test a three-player sweep, the two health thresholds and an ally behind it. Check client frame times and server MSPT with multiple pools. Keep the existing checks below.

1. Join both a single-player world and a dedicated server with matching JARs. Reload resources. Check for renderer errors, missing texture/audio, and verify two clients see the same action. Inspect a pre-existing Hearth, temperature and region ledger.
2. In survival use `/time set midnight` and have an operator run `/summon hzundead:night_stalker ~ ~ ~7 {Rotation:[180f,0f]}`. Inspect `/hzundead ai info @e[type=hzundead:night_stalker,sort=nearest,limit=1]`. Test stationary targets, sidestepping in flight, jumping targets, pins, escape, four-block and nine-block climbs, interrupted sight, stairs, low ceilings, a wall, water, a cliff and sunrise. Check that roar count advances without extra spawns. Verify both stance changes and the recovery damage window.
3. Use `/hzundead region population` before and after spawning, crossing a cell boundary, unloading and restarting. Verify delta 4 for one Stalker, 2 per mutant. A summon bypasses natural spawn conditions. Check natural restrictions separately with marked regions, a fueled Hearth, and players out of sight.
4. Summon each mutant separately and test immediate strikes, dodge, pursuit and daytime vs midnight values. Test grabs under low ceilings, death, disconnect, escape and re-grab. Check a wall between a splash and a bystander, overlapping pools, limb damage and zombie immunity. Confirm wound interruption of Rotten healing. Save with an injured brute and verify it stays injured on reload.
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

## 0.5.3-alpha.1 — отступление, укрытия и уязвимые зоны

Основа — 0.5.2-alpha.1, коммит `3461ed0`. Изменения в `sources/hzundead/` и проверках `.github/workflows/build-undead.yml`.

- Прыгун отступает при 80 из 160 HP, ищет укрытие в радиусе 32 блоков и запоминает проходы высотой в блок. Через 12 секунд без урона восстанавливает 5 HP в секунду. Ночью при 120 HP возвращается к последнему месту встречи и ищет цель. При 32 HP ярость даёт базовые 0,40 скорости и 16 урона. Днём прерывает бой и отдыхает в тени.
- У Мутанта-зверя две отдельные зоны попадания по головам с множителем ×3. Взрывы наносят ×1,5 по телу. Прочий боевой урон в корпус заблокирован.
- Начальный импульс броска Зверозомби вырос вдвое. Расчётная дальность на ровной площадке выросла в 2,42 раза. Урон при посадке рассчитывает игра.
- Лужа Плевателя растёт 7 тиков и плавно исчезает за последние 16 тиков. Струя сопровождается наложенными штатными звуками. Настройки шума оружия сохранены.
- Вне боя ограничена скорость разворота головы и корпуса заражённых. Добавлены реакции на попадания, движение плеч, позы смерти, вариации атак и синхронизация захвата.
- Правила, ресурсы и интеграция проверяются автоматическими тестами. Проверка в игре с TaCZ, Field Medicine, двумя клиентами и замеры Spark остаются в плане испытаний.


## 0.5.4-alpha.1 — поведение Прыгуна

Основа — коммит `ccbeabf` версии 0.5.3-alpha.1. В `sources/hzundead/` изменены только логика и анимационный контроллер Прыгуна, сопутствующие тесты и версия. В `.github/workflows/build-undead.yml` обновлено имя проверяемого JAR.

- Днём Прыгун выбирает достижимое место под крышей или листвой. Урон и краткие столкновения сохраняют рабочий маршрут. После 18 тиков без продвижения цель исключается на 80 тиков.
- Частота шагов зависит от фактического перемещения на клиенте. При отступлении ограничено суммарное ускорение от спринта, ночи и ярости.
- Зажатый Прыгун может ударить и оттолкнуть видимого нападающего в ближнем бою даже днём и без ярости. Перерыв между ответными ударами составляет 14 тиков. Отступление сохраняется.
- В игре проверить повторные выстрелы у дерева, смену пути при перекрытии двери, движение на снегу и защиту в углу дома. Проверки на двух клиентах и замеры Spark остаются открытыми.


## 0.5.5-alpha.1 — преследование и обнаружение игрока

Основа — `82134b5` версии 0.5.4. Изменены `sources/hzundead/` и версия JAR в `.github/workflows/build-undead.yml`.

- Прыгун бьёт по фактическому расстоянию между телами. Проверки до и после движения используют общий интервал в 10 тиков. Возвращён коэффициент отступления 1,78 без ограничения из 0.5.4.
- Для отдыха нужно укрыться от глаз ближайших игроков на расстоянии от 16 блоков. Днём также нужна тень. Видимая крыша и прозрачная стена не подходят.
- Мутанты чаще проверяют видимость и исследуют места шагов и следы запаха. Шаги в приседе на суше бесшумны. Стена приглушает звук и перекрывает доступ к запаху. Обычные зомби и оповещения о выстрелах не изменены.
- Проверить в игре попадания вдогонку, выбор укрытия при двух наблюдателях, обход стены по следу, совместимость с Zombie Awareness и нагрузку через Spark.


## 0.5.6-alpha.1 — ярость, обнаружение и население

Основа — `67a97f4`. Изменены `sources/hzundead/` и версия проверяемого JAR в `.github/workflows/build-undead.yml`.

- Голова Зверозомби получает исходную позу перед каждым кадром. Семь мутантов из MutantsZombies получили разные звуки обнаружения игрока с русскими и английскими субтитрами.
- На снежных слоях спрайт лужи поднимается до видимой поверхности. Добавлены небольшие частицы. Снег и серверная область урона сохраняются.
- При 32 HP из 160 ярость прерывает бегство от ранений. Днём Прыгун может сражаться в тёмном помещении. При выборе укрытия проверяются свет у ног и головы, а также соседние колонки под крышей.
- Шанс прохождения проверки элитного спавна в городе вырос до 5%, на базе до 8%, в очаге до 12%. Вес Прыгуна в лимите уменьшен с 5 до 4, остальных мутантов с 3 до 2. При переходе на схему 4 старые записи пересчитываются однократно. Для отката нужна резервная копия мира.
- Остались испытания на двух клиентах, проверка со Snow Real Magic и замеры Spark.

## 0.5.7-alpha.1 — звуки мутантов и дневные укрытия

- В момент гибели Плевателя вместе со всплеском желчи слышен один взрыв. Урон, отбрасывание и лужи сохранены. Звук не разрушает блоки.
- Днём Прыгун выбирает укрытие, отдыхает и лечится при освещённости до 8 включительно. У ног и головы проверяется свет от неба и блоков. В таком укрытии он может обороняться.
- У Ползуна и Волдыря усилены сигналы обнаружения, фоновые звуки, шаги, звуки ранения и смерти. Остальные мутанты сохраняют прежнюю громкость.

## 0.5.8-alpha.1 — дневной поиск укрытия

- Если до тёмного укрытия пока нет маршрута, Прыгун проверяет промежуточные точки и продолжает поиск в движении. Старается идти в тень и удаляться от угрозы. Поиск продолжается в радиусе 32 блоков.
- Для отдыха и лечения по-прежнему нужны крыша, укрытие от наблюдателей и освещённость не выше 8 у ног и головы.
- Днём при поиске укрытия Прыгун пригибается до 1,94 блока, чтобы пройти в открытый двухблочный проём. Он выпрямляется там, где хватает места. При выборе маршрута учтена высота слоёв снега.

## 0.5.9-alpha.1 — подход к укрытию

- Радиус поиска 32 блока перемещается вместе с Прыгуном. Старая точка начала отступления из сохранения больше не ограничивает выбор.
- Если днём Прыгун проскакивает открытый вход боком или упирается в косяк, он может на два тика погасить скорость, выровняться и войти. Проверяются путь, опора и свободное место за порогом.
- Манёвр ограничен по времени и прерывается при получении урона. Обычная погоня, бой, лазание и проходы высотой в блок работают отдельно. Дневной отдых по-прежнему требует укрытия от наблюдателей и света не выше 8.

## 0.6.0-alpha.1 — Siege & Combat

- Разрушение только обычного, окрашенного, тонированного стекла и стеклянных панелей Minecraft, а также закрытых деревянных дверей. Открытые двери, железные двери, стены, люки, заборы и произвольные блоки не разрушаются новой AI. Дверь считается одним препятствием (нижняя половина), учитываются запреты NeoForge и gamerule mobGriefing. Не выбрасывается лут из разрушенных дверей/стёкол.
- Приоритет нормального достижимого маршрута, локальная проверка препятствия в направлении видимой/недавно замеченной цели, общие стадии трещин и постепенное восстановление через 5 секунд без ударов. Обычный зомби наносит 1 очко, Расколотый/Гнилой/Прыгун 2, Зверозомби 3, Мутант зверь 4; стекло 4, дверь 12. Плеватель сохраняет кислотную атаку и не растворяет другие блоки. Не более 64 активных препятствий, 8 поисковых проверок, 12 ударов и 2 разрушений за серверный тик; до двух новых проверок перелезания/высокого прыжка на тик. Только загруженные чанки.
- По умолчанию размеченные зоны защищены от осад. В тестовой зоне включить `/hzundead region siege <id> true`, отключить `false`. SAFE всегда защищён; граница на всей высоте, исключение появления, преследования, входа, заражённых атак. Уже оказавшиеся внутри после смены зоны/загрузки старого мира без безопасной предыдущей позиции удаляются без добычи. Очаг остаётся защитой от появления, а не от входа.
- Вне размеченных зон действует разрешённая осада; `#hzundead:siege_protected` позволяет дополнительно исключить любые блоки через datapack. Администратору необходимо разметить участки ценной карты до тестирования. Нативное разрушение брёвен/листвы тремя мутантами MutantsZombies 1.3.1 отключено, чтобы не обойти белый список. Механики других модов регулируются отдельно.
- Ползун получает ограниченное подъёмом до трёх блоков перелезание при наличии физически доступной вершины и места завершения, без прохода через стену. Неконтролируемое нативное карабканье отключается только у управляемых Ползунов.
- Прыгун сохраняет обычный прыжок, поиск укрытий и отступление. В ночной охоте при высокой цели и стене отдельная баллистическая проверка допускает отступление на несколько блоков для разгона и прыжок на выступающую площадку высотой до 5 блоков. Траектория проверяется по хитбоксу, высота апекса ограничена уровнем площадки +3.25 блока; позиция разгона уточняется до запуска. Не использует телепортацию; при невозможности остаётся обычное поведение.
- Проверить в игре в двух клиентах: закрытая деревянная дверь, открытая соседняя дверь, стекло с разрывом линии обзора после отхода, прочная стена, железная дверь, запрет mobGriefing, защищённый тег, совместная атака, уход цели; после этого SAFE с узкой границей и старым сохранением, заборы 1/2/3/4 блока, стена с выступом на высоте 3–4 блока, невыполнимый прыжок, дневная погоня и поиск укрытия. Отдельный аддон управляемого охотника не входит в 0.6.

Моделируемая физика в `tools/verify_traversal.py`: исполняются исходники целей перелезания и высокого прыжка в упрощённой среде коллизий и гравитации. Проверены барьеры 1/1.5/2/3 и отказ от 4 блоков, выступы 3/4/5 и отказ от 6 блоков, незагруженная область. Это регрессия модели, не игровой тест.


## 0.6.1-alpha.1 — roof pursuit, low entrances and common infected

- Прыгун: отдельная от боевого наскока проверка маршрута через козырёк, отступление для разгона, последовательные приземления на доступных ступенях крыши. Возможная высота одного этапа до 7 блоков; старт и траектория проверяются по хитбоксу, без телепортации. Повторный запуск после короткой паузы, вместо ожидания основного боевого кулдауна. При упоре в козырёк лазание передаёт управление прыжку. Используются последняя видимая позиция и ограниченные следы/звуки, а не скрытые текущие координаты игрока. Для Прыгуна допустим вертикальный перепад следа до 10 блоков (остальные сохраняют 6). Не более одной новой тяжёлой проверки крыши на уровень за тик.
- Волдырь, Гнилой и Расколотый: при прохождении двухблочного проёма синхронизированная поза пригибания с физической высотой 1,78 блока, плавное визуальное уменьшение высоты и наклон корпуса. Выравнивание по центру прохода; возвращение к исходной высоте только там, где помещается исходный хитбокс. Проёмы высотой один блок для них по-прежнему недоступны.
- Ползун, Волдырь, Гнилой и Расколотый теперь стоят одну единицу популяции каждый, не расходуют отдельный лимит элитных мутантов. Базовые относительные веса общего пула обычных зомби и этих форм в подходящих биомах Overworld: 100:80:55:35:20; сумма существующих весов этого пула сохраняется с целочисленным округлением. Это веса выбора, не гарантированные фактические частоты; штатные ограничения спавна остаются. Веса, лимиты и правила остальных мутантов не меняются. Записи ранее загруженных сущностей пересчитываются при сверке, незагруженные — при последующей загрузке.
- Громкость пространственного сигнала обнаружения Плевателя повышена с 1,65 до 2,85; остальные звуки сохранены.
- Регрессия геометрии: ступенчатая крыша, отдельный кулдаун прыжка, выступы 3–6 блоков, пригибание трёх высот к двухблочному проходу со смещённым подходом, отказ от одноблочного проёма; тесты распределения весов и пересчёта учёта. Это симуляция, не проверка в запущенном Minecraft. Повторить игровые проверки на снежной деревенской крыше, козырьке, дверных проёмах и проверить профиль Spark.


## 0.6.2-alpha.1 — alternative entrances for Night Stalker

- Локальный поиск низкого прохода в радиусе 6 блоков с независимой проверкой четырёх направлений, выравниванием по центру и фактическим ползанием. Для укрытия проверяется доступное тёмное, скрытое место за проходом, включая соседние точки в комнате; проход сам по себе не даёт отдых или лечение. Освещённость, дистанция до угрозы, дневное отступление и прежние правила укрытия сохранены.
- Высота ползания 0,82 блока (было 0,89), чтобы пройти свободный остаток одноблочного проёма с тонким слоем снега. Ширина 0,78 неизменна. Проверяются опора и фактические коллизии на каждом шаге. В помещении с потолком в два блока допустимо временно остаться в позе пригибания после ползания.
- Во время ночной охоты, когда обычный путь заблокирован, Прыгун проверяет реальные проломы в крыше в пределах 4 блоков от последнего видимого положения/следа/шума. Соседняя опорная площадка передаётся существующему планировщику прыжка, даже если цель ниже крыши. Затем Прыгун центрируется и падает через свободную шахту под гравитацией. Максимальный проверяемый спуск 7 блоков, только физически свободный хитбокс и опора внизу; закрытая крыша, провалы без пола и SAFE не дают нового прохода. При неудаче попытка ограничена по времени и временно исключается, альтернативы пересматриваются; новые тяжёлые поиски не более одного за тик на уровень.
- Регрессия: боковой вход, тонкий снег, отказ от слишком низкого/незагруженного/SAFE прохода и укрытия без подтверждения, реальный подъём на крышу к цели ниже, спуск через 1×1 и отказ от запечатанного пролома; прежние проверки подъёма на козырёк, ползания и укрытий. Никаких изменений спавна, остальных мутантов, разрушения или звуков. Проверить в Minecraft повторно оба видеосценария и Spark.

## 0.6.3-alpha.1 — wall-to-window access and deep daylight cover

- Alternate access has priority over ordinary ledge/pounce/vault goals. Raised openings with real sills are approached at their centre, climbed with continuous wall contact, crossed in the narrow pose and exited by gravity. The swept collision box, loaded chunks, safe-zone boundaries and liquid checks remain mandatory. No block or entity teleportation.
- Prefer a continuous free wall climb when there is no ceiling obstruction; retain the ballistic eave traversal when a real overhang prevents normal climbing. Raise openings 0.65–3.5 blocks above the outside floor are considered nearby; blocked and too-small windows are rejected.
- Daytime cover access scans the current 32-block radius progressively without resetting its distant cursor during scouting, revisits nearby apertures, and searches near temporarily remembered inaccessible dark destinations. It checks interior floor for up to 16 blocks forward and 4 blocks to either side, retaining the validated dark location after entering. The actual rest check still requires light at most 8 and concealment from observers. No global light/stealth nerf.
- Existing roof descent, claw and leap parameters, mutant spawning, destruction rules and other mutant behavior are unchanged. Headless regression fixtures exercise raised apertures (including 2-block sills), blocked windows, deep and distant covered rooms, and preservation of the old roof and low-entry cases. Actual Minecraft/NeoForge playtesting and Spark profiling remain necessary.

## 1.0.0-beta.1 — Stability & Optimization

### Двойные двери

- Проверять реально открытые створки DoorBlock, включая два соседних блока с общей осью. Выбирать середину пары, а не центр одной створки, учитывать ступени/тонкий снег и реальные коллизии на каждой части маршрута. Волдырь, Гнилой и Расколотый используют прежнее пригибание 1,78; Ползун сохраняет исходный хитбокс. Другие мутанты могут воспользоваться проходом только если реально помещаются без уменьшения тела. Закрывшаяся створка прерывает манёвр; физически непроходимый проём не превращается в телепорт. Закрытые деревянные двери/стекло по-прежнему разрушаются только по старым правилам осады, SAFE не изменён.
- Неподходящий дверной маршрут не меняет остальной AI, а локальный повторный поиск ограничен 16 тиками либо перемещением более 2 блоков. Общий лимит тяжёлых проверок двери/пригибания/забора — 2 на уровень за тик. Проверка модели воспроизводит смещённый подход, пару створок толщиной 3/16, ступени, снег, закрытие на ходу, слишком широкий корпус и старые маршруты Прыгуна.

### Относительные веса природного спавна

| Тип | OutBreak | Military | City | Village | Forest |
|---|---:|---:|---:|---:|---:|
| Зомби | 100 | 100 | 100 | 100 | 100 |
| Ползун | 80 | 40 | 20 | 5 | 0 |
| Волдырь | 55 | 27,5 | 13,75 | 0 | 0 |
| Гнилой | 35 | 17,5 | 8,75 | 0 | 0 |
| Расколотый | 20 | 10 | 5 | 0 | 0 |
| Плеватель | 10 | 5 | 2,5 | 0 | 0 |
| Зверозомби | 5 | 2,5 | 1,25 | 0 | 0 |

- Это номинальные относительные веса, не проценты появления за тик. Общая масса существующего биомного пула семи видов сохраняется с целочисленным округлением. Перед дорогими проверками естественного спавна дополнительный региональный коэффициент допуска 1, 1/2, 1/4, 1/16 только для ползуна в Village или запрет. Физические условия, нативные настройки биома, лимиты популяции, видимость и дневной штраф продолжают влиять на фактическую частоту. В SAFE естественного спавна нет.
- Плеватель и Зверозомби теперь стоят одну единицу популяции и не проходят отдельный elite-roll. Сохранённые резиденты пересчитываются по UUID при загрузке/сверке. Мутант зверь и Прыгун сохраняют прежние веса и elite-roll для City/Military/OutBreak; в Village/Forest их естественный спавн запрещён. Прыгун по-прежнему естественно спавнится только в тёмные часы. Ручной призыв/яйца и старые сущности не удаляются ради новых правил.

### Field Medicine и оптимизация

- CI компилирует с точным JAR FieldMedicine 1.9.0-alpha.12 из уже опубликованной поставки Руслана (read-only checkout коммита main `307bed9d128aace07d19323282dd28992e65bdb3`, SHA-256 `738f50da9642028d4ba61b7ae187ec6297f80a87a4ef80eed815bc199fbc45e6`). Проверяет версию, сигнатуры выбора конечности, температурного mixin и массивов рук/ног. Не изменяется поставка Руслана, не включается FieldMedicine в JAR HZUndead, не допускается одновременно установка 1.8.0 и 1.9.0-alpha.12.
- Региональные запросы используют LRU-кэш до 4096 чанков без загрузки чанков; точная проверка координат сохраняется на границах, кэш очищается при смене региона/плотности/типа. NBT без изменения формата. Дешёвые фильтры спавна выполняются до проверок видимости и учёта. /hzundead ai stats показывает отказ по лимиту путей, проверок доступов и дверей/заборов; это счётчики, а не измерения времени тика.
- Регрессия лимитов на 50, 100, 200 запросах за тик: пути <=8, альтернативный доступ Прыгуна <=1, двери/заборы <=2, проверка крыши <=1. Это тест бюджета, не замер TPS реального Minecraft.
- Перед серверной эксплуатацией: два клиента с точными версиями модов, кислота и травмы конечностей, костёр и температура, открытые/закрытые двери, регионы и SAFE, TaCZ/Superb Warfare/NPC, загрузка старого мира. Замеры Spark при 50/100/200 заражённых остаются задачей очного игрового теста. Полноценное разрушение остальных блоков и аддон Охотника вне scope.


## 1.0.0-beta.2 — Test items and region editor

Added seven original items. Creative Spawn Eggs: `hzundead:night_stalker_spawn_egg` and `hzundead:horde_1_spawn_egg` through `hzundead:horde_5_spawn_egg`; Tools & Utilities: `hzundead:region_tool`. No survival crafting recipes. Right-click a supported ground surface, with up to 7 blocks of nearby visible space for group placement (no scattering across walls or roofs). Groups are fixed: 5, 7, 10, 12, 14 members. No natural-spawn rolls; external infected still count in the population ledger. SAFE is respected. Missing registered entities or inadequate loaded space abort without consuming the item; partial insertion is rolled back on rejection. Group zombies are adults without random spawn equipment/jockeys. Creative use retains the egg. These custom ground-use summon eggs are not dispenser/spawner-conversion items.

Region scanner (operator permission 2 and item in hand): normal right-click a block = first X/Z point; crouch + right-click = second point; right-click air = editor. Select current region, filter/paginate all 256 IDs, inspect exact bounds and rules, create using points or current position, cycle through all presets, apply density 0–32, toggle siege, confirm deletion and read current-cell population diagnostics with refresh/scroll. Command and tool share per-player, dimension-specific selections and the same RegionData validation. SAFE restrictions, overlap and ID checks remain server-side. Both sides require Beta.2. No changes to AI behavior, natural region balance, FieldMedicine pin or production modpack. Game UI, placement, and multiplayer permissions require runtime testing.


### Beta.2 UI hotfix (same version)
The region editor used to draw labels before `super.render`, whose background pass could blur the already-drawn panel while leaving buttons sharp. The whole opaque panel now renders inside the overridden `renderBackground`, after the single vanilla background pass; inherited `Screen.render` draws controls afterward. Package verification checks the actual compiled method ordering. No region data, networking, gameplay, item ID or dependency changes. Replace the old same-version JAR on both client and server; in-game visual verification remains pending.

## 1.1.0-beta.1 — давление толпы и захваты

- Реальная зона контакта, цель именно этот игрок, проверка перепада высоты, загруженных чанков, коллизии стены/двери/стекла и SAFE. Один локальный запрос на игрока каждые 5 тиков со сдвигом; максимум 16 трассировок за выборку. Учитываются восемь направлений и возможность отступления. Вес мутантов отдельно от весов популяции; открытое направление существенно снижает штраф. Скорость до −60% от окружения и максимум −80% с захватами.
- Обычные зомби, Ползун, Волдырь, Гнилой заменяют один штатный готовый удар на захват; Расколотый без рук остаётся в обычной атаке, Плеватель и элитные способности не меняются. Остальные зомби вокруг продолжают обычные удары. До трёх удерживающих, максимум 60 тиков на захват и 80 на группу; 60 тиков иммунитета после освобождения, 100 тиков отката для удерживавшего. Захват не наносит дополнительного урона; освобождение при отрыве, препятствии, гибели, смене цели/мира/режима, выходе или получении удерживающим 4 HP урона. Таран, бросок и наброс сохраняют отдельную механику и приоритет.
- Сопротивление G (переназначается) или повторными нажатиями приседания, не чаще одного на 5 тиков. Состояние рук и ног читается из FieldMedicine 1.9.0-alpha.12, без изменений здоровья, без выносливости/равновесия. Нет принудительного положения тела, телепорта, неизбежного падения, полного запрета управления. Захват корпуса снижает скорость обычных ближних атак, захват ног силу прыжка, спринт прерывается. Нет изменений TaCZ/других систем оружия.
- Плавная анимация захвата спереди, сзади, за ноги и групповой позы жертвы. Отдельная анимация активного сопротивления и отпускания; периодическое событие для поздно подключившихся наблюдателей, автоматическое прекращение при утрате обновления. Поза третьего лица не изменяет коллизию. Проверка двух клиентов, анимаций сторонних оружия/брони, стен/разных этажей, прыжка, смены мира, SAFE и Spark обязательна до интеграции в основной модпак.

## 1.1.0-beta.2 — grapple runtime fix (test)

- Removed the extra 1.15-block start restriction; actual melee reach and collision/SAFE/target checks remain. Retention uses the same direct-contact geometry with 0.25-block hysteresis, not a smaller radius than initiation. No teleportation, hard input lock, pressure changes, or extra damage.
- Direct vanilla mob damage event fallback covers replaced attack paths; per-mob attempt cooldown prevents double rolls. Group attempts are more frequent and the third valid attempt after two misses succeeds with at least three contacts. Solo grabs remain probabilistic. Existing holder/time/recovery limits and elite precedence unchanged.
- Victim feedback and self event delivery, G no longer dependent on receipt of a render event. Operator commands `/hzundead crowd status` (contacts, starts, rejection/release reasons) and `/hzundead crowd force` (nearest valid direct melee attacker, skips chance only and test cooldown/recovery). Test in survival, outside SAFE.
- Actual animation, combat and multiplayer performance must be confirmed in Minecraft; no in-game result is claimed.

## 1.1.0-beta.3 — paired grapple animations (test)

- Server-only holder/victim pairing packets refresh every 10 ticks, with elapsed hold age and release. Clients aim each hand at separate points on the actual victim (upper body front/back or lower legs for Crawler). Vanilla humanoid math uses interpolated body yaw and arm pivots; Blister/Rotten/Crawler use model-specific offsets. Victim arms push toward assigned holders, with alternating resistance pulses, torso/head reaction and leg struggle. Initial reach and release blend back into normal poses; shared vanilla model parts are restored after rendering.
- Holding infected gently approach a collision-checked, width-dependent contact distance using bounded normal velocity and face the victim; no player teleportation, forced pose, new path searches, extra damage or changes to grapple odds, timeouts, resistance or pressure weights. Other infected continue attacks; elite special abilities remain separate.
- Pure geometry tests cover projection, forward/back/side aim, extension bounds and approach/separation. Exact hand contact with custom model meshes, armor/weapon overlays, first-person appearance and multiplayer still need in-game verification.
