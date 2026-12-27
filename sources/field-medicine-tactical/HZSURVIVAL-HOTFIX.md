# HZSurvival 2.0.1

Compatibility set: HZSurvival 2.0.1, HZUndead 1.1.0-beta.5, Blood Compat 0.1.4. No registry ID or medical data changes.

- Use the operator's two supplied icons as transparent masks for the left health footer; move the expanded health controls to the right, with matching click and tooltip bounds.
- Replace entity tickCount throttling with a monotonic state clock. Send changed values up to five times per second, plus one heartbeat per second when idle. Resync on login, respawn, dimension and mode transition. Client snapshots belong to the current player object rather than persistent NBT. Reject non-finite saved values and save after spend.
- Restrict FP backpack Curios IDs to backpack via its definition and Curios' equip-validation event. Other items remain unaffected. Existing invalid equipment should be removed before changing versions.
- Diagnostic /hzstamina shows authoritative values and active, blocked, sprint, action and rest state.

In-game regression required: repeated depletion/recovery, menu open/close, relog, death, dimension and mode transitions, manual and quick equip into Curios' back/backpack, expanded control interaction, high and low load values. If stamina freezes, compare /hzstamina with HUD and get latest.log. Original reported freeze has not been reproduced in Minecraft by CI.
