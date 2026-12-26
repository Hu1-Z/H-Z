# H-Z Blood Compat 0.1.0

Original compatibility add-on for Minecraft 1.21.1 / NeoForge 21.1.265+ (21.1.268 tested by H-Z users).
Requires unmodified BetterBloodOverlay 3.0.1 (TailorWorks, All Rights Reserved) and FieldMedicine 1.9.0-alpha.12 (Ruslan delivery). Install the add-on on server and all clients; leave HZUndead, BloodOverlay and FieldMedicine installed. No upstream code, textures or classes are distributed. Only a small client Mixin layer and server-to-client bleed-state packet are included.

## What changes
- BloodOverlay uses the visible snow height (1/8 through 8/8 block) instead of the walking collision in droplet rays, pool/trail floor sampling, and decal/neighbor masks. The same policy also recognizes explicit SnowRealMagic optional layers; their underlying collision is preserved. Ordinary blocks, water/lava rules, player and item collision, navigation and snow itself are unchanged. Existing stains on a different block covered by newly deposited snow are not transferred to a new block.
- Only player wound splatter and repeated arterial spurts are gated by FieldMedicine's real server-side `HealthState.bleedLevel()` (I–III). With no bleeding, strong sprays are skipped. The add-on deliberately keeps ordinary drops, blood marks, pools, weapon blood and corpse effects as before. The upstream wound severity/configuration still controls the quantity of allowed sprays; the medical system is not modified. Sync goes only to self and tracking clients, on change and at bounded 40-tick refresh. Missing/unreadable state fails dry with one log entry; no guessed HP-based bleeding.
- No changes to HZUndead, population, packet protocol, medical damage or health. Exact target signatures are checked against the pinned input JARs in CI. A headless test exercises all eight snow shape heights, layered shapes and the bleeding gate without game registries. In-game geometry, rendering and multiplayer behavior must be verified.

## Test matrix (survival, both sides)
1. Hit a healthy player at low damage and confirm normal wound marks/small drops but no jets or large impact spray while FieldMedicine bleeding indicator is absent. Confirm existing sprays continue only during I–III and cease after successful treatment; repeat with a second observer and reconnect/respawn/dimension transitions.
2. Zombie/mutant splatter and weapon/corpse effects remain unchanged.
3. Blood drops, trails and pools on vanilla snow layers 1–8, ordinary floor, slabs and snow-covered grass with SnowRealMagic. Check renderer from two camera angles and after changing layers; no blocks melt or change. Verify ordinary water/lava behavior.
4. Repeat on a dedicated server, and validate no additional tick warnings.
