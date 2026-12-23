# H-Z Undead Rework 0.3.0-alpha.1 — Safehouse

Alpha 0.2.2 accepted by operator after single-player Spark tests; no multiplayer or crash-recovery proof. This release adds a Hearth, not a second rebuilt FieldMedicine JAR. Requires the exact original FieldMedicine 1.8.0 (compile SHA-256 pinned in CI). Keep that mod and all its dependencies installed.

## Hearth
- ID hzundead:hearth (owned by H-Z Undead Rework rather than modifying FieldMedicine's registry namespace). Recipe: FieldMedicine stove surrounded by 8 iron ingots. Reuses original stove geometry/textures with copper trim; no upstream resources redistributed.
- Overworld only; one **placed** hearth per owner, whether lit or not. Rectangular 65x33x65 zone (±32 X/Z, ±16 Y); overlapping placed zones forbidden, including unloaded hearths. Owner UUID is saved in HearthData; trusted UUIDs and fuel stored in block entity.
- 9 fuel slots, vanilla one-row screen; server only allows valid furnace fuel into slots. Standard burn duration (coal 80 s at 20 TPS); fuel burns while chunk is ticking. No offline/forced chunk ticking. Protection applies when hearth block entity is loaded and lit; loaded non-ticking chunks preserve remaining burn. Info reports current and total fuel in seconds.
- Natural MONSTER spawn veto in burning zone, also checked at natural join before credits consumed. Existing zombies can enter; no PvP protection, no forced deletion, no block destruction protection. Command/egg/spawner/special mod paths remain unaffected. FieldMedicine temperature enabled: normalizes toward 36 C by 0.1 C per second (600 internal units), no overshoot, skips ordinary environmental exposure/belt consumption during comfort update. Existing medical effects/damage tick until conditions improve. No temperature changes outside zone or when temperature disabled.
- Right-click to open as owner/trusted. Look at hearth and use /hearth info, /hearth trust <online player>, /hearth untrust <online player>. Enemy crouch + right-click or /hearth capture starts 30-second capture; stay within 4 blocks, alive, non-creative, no damage; /hearth cancel cancels. Captor cannot already own a hearth. Successful capture clears trust and preserves fuel. Any player with normal block-break permissions can destroy; fuel drops, ownership removed. Other protection mods may still restrict breaking.
- Spatial chunk-key index (not block scan, no forced chunk load). Unclaimed command-placed hearths are inactive until a player claims them by interaction. Commands and placement validation server-side. SavedData and chunk NBT are separate files: abrupt crash can leave stale owner records; recovery tool not yet included.
- Population command adds current-cell actual fullness, potential infection and depletion, with zero-target handling. Fixes remote query marking only when caller is actually within observation range and splits lines to avoid CR artifacts. No changes to recovery rates.

## Next release plan — 0.4.0 (single combined modification)

The operator explicitly requested that the former 0.4.0 Hearth polish and 0.4 Night Threat be merged into one release. Do not publish a separate Hearth-only 0.4.0 build.

Part A — Hearth and FieldMedicine stove visual/UI polish:
- Fix z-fighting/texture flicker on both the new Hearth model and the original FieldMedicine stove without changing FieldMedicine's source JAR.
- Add a Hearth fuel GUI timer: current burn progress/remaining time and total fuel reserve. Update on fuel insertion/removal, burn ticks and extinguish. Server-authoritative; do not alter vanilla fuel burn durations.

Part B — Night Threat:
- Implement controlled day/night activity, sight and detection, last-known-player-position memory, search after losing a target, group alert propagation and gunshot/noise reactions.
- Zombie Awareness remains responsible for sound/scent; integrate rather than duplicate. Check TACZ and Superb Warfare compatibility.
- Bound AI update work: stagger expensive perception/search, cache where safe, never scan the world or force-load chunks, do not bypass population budgets or create reinforcements from nothing.

Single artifact target: 0.4.0-alpha.1. One CI build, one Ilya delivery replacement and one integrated test gate. If AI fails performance or compatibility tests, keep working on the same 0.4.0 branch before publishing; do not split out Hearth polish.

## Tests
1. Keep backup of alpha 0.2.2 world. Replace only H-Z Undead Rework; keep original FieldMedicine 1.8.0. Test client and dedicated server startup (mixin must apply successfully); test old region/population data.
2. Craft/place hearth, test second placement and overlapping zones (including two players, unload/reload and vertical boundaries). Test unclaimed commands. Verify owner/trust and restart.
3. Insert coal; confirm 80 seconds burning, light/smoke, protection within ±32 X/Z and ±16 Y; test outside boundaries and empty fuel. Compare natural spawn/counters; existing infected may enter, eggs/spawners allowed. No sudden refill when it goes out.
4. Cold/hot FieldMedicine players converge toward 36 C; at normal stay normal; outside zone resume original climate and belt behavior. Verify network HUD and thermal toggle. Test full fuel exhaustion and restarting fuel.
5. Capture with second account; check distance, damage, death/logout, other hearth restriction, trust cleared, old open menu closes, fuel retained; break with owner/enemy, verify no orphan zone or duplicate inventory. Test hopper behavior/other protection mods.
6. Profile same three Spark scenarios plus multiple active hearths. No chunk loads caused by spatial lookup. Pure math tests run in CI; Minecraft runtime integration is not proven by Java compilation.

Still pending: graphical map editor, NPC safe-zone ingress AI, noise hooks and elite overhaul. No independent multiplayer test yet.
