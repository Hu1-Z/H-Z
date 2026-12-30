# H-Z Blood Compat 0.1.2

Original compatibility add-on for Minecraft 1.21.1 / NeoForge 21.1.265+ (21.1.268 tested by H-Z users).
Requires unmodified BetterBloodOverlay 3.0.1 (TailorWorks, All Rights Reserved) and FieldMedicine 1.9.0-alpha.12 (Ruslan delivery). Install the add-on on server and all clients; leave HZUndead, BloodOverlay and FieldMedicine installed. No upstream code, textures or classes are distributed. Only a small client Mixin layer and server-to-client bleed-state packet are included.

## What changes
- BloodOverlay uses the visible snow height (1/8 through 8/8 block) instead of the walking collision in droplet rays, pool/trail floor sampling, and decal/neighbor masks. The same policy also recognizes explicit SnowRealMagic optional layers; their underlying collision is preserved. Ordinary blocks, water/lava rules, player and item collision, navigation and snow itself are unchanged. Existing stains on a different block covered by newly deposited snow are not transferred to a new block.
- Only player wound splatter and repeated arterial spurts are gated by FieldMedicine's real server-side `HealthState.bleedLevel()` (I–III). With no bleeding, strong sprays are skipped. The add-on deliberately keeps ordinary drops, blood marks, pools, weapon blood and corpse effects as before. The upstream wound severity/configuration still controls the quantity of allowed sprays; the medical system is not modified. Sync goes only to self and tracking clients, on change and at bounded 40-tick refresh. Missing/unreadable state fails dry with one log entry; no guessed HP-based bleeding.
- No changes to HZUndead, population, packet protocol, medical damage or health. Exact target signatures are checked against the pinned input JARs in CI. A headless test exercises all eight snow shape heights, layered shapes and the bleeding gate without game registries. In-game geometry, rendering and multiplayer behavior must be verified.

## 0.1.1 — FieldMedicine's own medical drips
- The original HealthNetwork.drip server ray now samples visible snow before sending the impact coordinates. Its original fluid policy, collision context, 6-block reach and client ground-pool setting remain in effect. BloodOverlay's already tested client-side hooks are unchanged.
- Repeat the original FieldMedicine visual emitter once/twice/three times for bleeding I/II/III, zero for no bleeding. Each emission chooses independently randomized original positions and keeps the original per-level intensity; therefore both dust particle count and number of stain impacts scale by 1/2/3 (original counts 4/5/6 per event become 4/10/18 total). No changes to the configured interval, HP, blood loss, medical state, healing, or strong-spray gates. There are up to three original nearby-client impact packets per interval, so dense real-player bleeding scenes should be profiled.
- CI additionally checks the exact pinned HealthEffects/HealthNetwork bytecode callsites, original client impact call, and callback count/intensity for all bleeding levels. Game-side verification is still required.

## 0.1.2 — Snow Real Magic 12.2.8 snow-covered slabs and stairs
- Operator screenshots confirmed ordinary snow layers already render blood; SRM's special slab and stair blocks have no "layers" property and their walking collision remains bare. Instead sample their exact outline, which includes the visible cap (slab 10/16; stair 10/16 and 18/16 at the two treads). The existing BloodOverlay masks, flight rays and FieldMedicine server rays all use this same surface. Do not shift ordinary bare slabs/stairs or change world physics.
- The upper snow-covered step extends into the block above. Route valid upper-face pixels back to the underlying SRM stair's face key only if the upper block is not occupied by a real collision and the local X/Z column actually reaches the elevated snow top. Preserve lower and upper masks for straight/inner/outer stairs. Match floor liquid/color lookup as well as blood deposition.
- SRM remains an optional mod; CI pins exact 12.2.8 and checks its bytecode to validate the special shapes. Headless checks model the two step planes, corners and ownership at negative world coordinates. Tests do not launch the game or apply Snow Real Magic's renderer; operator visual verification on all orientations, slopes and layer transitions remains pending.

## Test matrix (survival, both sides)
1. Hit a healthy player at low damage and confirm normal wound marks/small drops but no jets or large impact spray while FieldMedicine bleeding indicator is absent. Confirm existing sprays continue only during I–III and cease after successful treatment; repeat with a second observer and reconnect/respawn/dimension transitions.
2. Zombie/mutant splatter and weapon/corpse effects remain unchanged.
3. Blood drops, trails and pools on vanilla snow layers 1–8, ordinary floor, slabs and snow-covered grass with SnowRealMagic. Check renderer from two camera angles and after changing layers; no blocks melt or change. Verify ordinary water/lava behavior.
4. With only FieldMedicine medical bleeding, watch from another client: level I remains unchanged, levels II and III cause 2/3 independent original drip bursts per interval. Verify every snow layer, dry floor, moving player, standing still, no bleeding and treatment. Keep default config (25-tick interval) for the comparison.
5. Stand on a Snow Real Magic snow-coated lower slab and each tread of straight/inner/outer stairs; check drips and wounds/projectile splatter, rotated shapes, adjacent full blocks and bare slabs/stairs. Confirm upper-tread ownership, no floating blood in air, and no movement/collision change. 
6. Repeat on a dedicated server, and validate no additional tick warnings.


## 0.1.7
Synchronization only: exact HZSurvival 2.1.2 dependency; no blood gameplay changes.
