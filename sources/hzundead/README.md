# H-Z Undead Rework 0.2.1-alpha.1 — Population Ledger Fix

Compatibility update for the Alpha 0.2 SavedData schema. Existing cells, credits, recovery timestamps and resident UUIDs are retained; new diagnostic counters default to zero.

## Fixes
- Correlates NeoForge 21.1 MobDespawnEvent with same-tick EntityLeaveLevelEvent(DIScarded). Only confirmed natural despawns refund the entity's population weight to cell credits (capped by current regional deficit). Kills do not refund. Dimension transfers release/refund their old-cell budget. Explicit discards do not refund.
- Clears despawn attempt markers when no same-tick removal follows, avoiding stale markers.
- Population command calls advance() before displaying, so accumulated recovery is visible immediately when queried after a long unseen interval. A survival/adventure command caller is marked as observing only after the recovery calculation; creative/spectator/console does not reset unseen.
- Shows registered entity count, weighted population, target, credits/max reserve, deficit, unseen duration, time to next recovery, spawn cooldown, natural spawn count, kills, natural despawns, recovery cycles and reconciliation count.
- Recovery handles long tick-sprints without truncating elapsed cycles after 256; supported cell budgets converge within 128 iterations.
- All existing spawn constraints remain; no forced chunk loads, custom spawner or Mob Cap changes.

## Required tests
1. Upgrade a backup of an Alpha 0.2 test world; confirm region/cell data and resident records persist.
2. Allow a managed natural zombie to despawn naturally (unobserved and beyond vanilla despawn distance). Confirm natural despawns +1, tracked weight -1, credits +1.00 (weight 1) and no kill cooldown.
3. Kill a managed zombie. Confirm kills +1, tracked weight -1, credits unchanged and local cooldown applied.
4. Force-discard a managed zombie by command/script. Confirm no natural-despawn refund.
5. Run /tick sprint 48000 while cell is unseen, then query population in creative: recovery credits should be recalculated while unseen remains unchanged. Query in survival: earned credits are applied first, then unseen resets to zero.
6. Verify long sprint, server restart, chunk unload/reload and entity migration. Profile MSPT. Check no duplicate resident records.
7. Test all cases with vanilla infected and MutantsZombies elite entities. MobDespawnEvent may be fired by other mods; confirm ordering and removal reasons.

No build or runtime test has been claimed until CI and in-game validation finish.
