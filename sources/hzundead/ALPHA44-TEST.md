# HZUndead Alpha 4.4 — raid QA
Source baseline: the approved Alpha 4.3 development commit. HZSurvival remains a source rebuild of the recovered Ruslan baseline (internal version unchanged). No modpack files are changed.

- Server raid state expires once, including defender/attacker bookkeeping; the HUD also checks the actual occupied and owned claim. Verify placement and relocation after expiration and after reconnect/restart. Ordinary ownership and construction rules stay in force.
- The can grenade follows an attached entity or stays on the outer face of a block; removing the supporting target releases it. Check detonation location on walls, ceilings, moving players and moving mobs.
- Base fortification damage: HZ can 50, LR M67/RGN 150 in exactly 2×2×2 cells, C4 200, heavy bomb existing 450 unchanged. Building-mode vulnerability remains. LR M67/RGN have a 2.75× living damage multiplier; the exact two throwable IDs are confirmed by the operator. Other throwable categories retain their prior balance.
- Heavy bomb: within 3 blocks with unobstructed line to the player, a dedicated close-range game damage type avoids local-wound-only reduction and ordinary armor; normal damage applies beyond that radius. Verify on survival armor tiers and behind a wall.
- Explosion visual packet for raid explosives and LR explosive grenades; the optional Explosion Overhaul client API plus vanilla flash, explosion and smoke fallback. Check both installations. Check red overlay on both bags and heavy bomb; charge setup keypad and countdown beep.
- Refit only uses real clothing pockets (trousers/jacket/vest), validating source, selected gun, attachment type, lock and available space on server; the ammo groups are unchanged. Test switching and replacing attachments, full clothing, and reconnect. Verify client/server item counts.
- Recovery 10/s moving and 16/s resting, existing delay and modifiers retained. Check with load, temperature and blood loss.
- Default spawn button always shown; bag selection remains with authoritative cooldown and usage. Test deaths with and without bags; check ordinary world spawn vs. custom bags.
- Rifle mounting: 90-degree rotation about the body vertical axis, increased outward offset; verify each actual gun model with armor and backpacks.
- CI tests cover pure rules and persistence; live client/multiplayer QA is still required.
