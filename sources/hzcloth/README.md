# HZCloth 1.0.0 Alpha 1.1

Minecraft 1.21.1 / NeoForge 21.1.268 / Java 21. Requires PackEngine 1.3.0, Fracture Point 4.0.0 and the matching HZSurvival recovered.3 integration build. Fracture Point and PackEngine stay unmodified. Gear uses the native `packengine:hzcloth_<id>` registry naming and the shared H-Z creative tab.

## Source and build

The assets are original H-Z designs approved by the operator. Source: `HZCloth-Alpha1-models-r15.blend` (Library id `libfile_d846fe0884fc8191b1d733fe58c14733`, SHA256 `fd38b1254f50c618475e9dbde993d3491f43fb839ee8934c1ec8e3095ce3eb49`). `tools/export_r15.py` exports unposed mesh triangles with original UVs, all 27 original packed atlases and 27 transparent 96px icons. The 20 approved trouser/footwear pair models are exported as 40 separate meshes and selected by equipment pair at render time. Atlas and mesh archives are source assets, not prebuilt code. The PackEngine skeleton supplies normal humanoid animation poses; the render hook emits the exact triangles instead of trying to approximate them with Bedrock cubes.

`catalog.json` records 27 items, approved protection and pockets, and proposed doubled durability for the first playtest. New HZCloth pocket capacities affect both HZSurvival inventory and external menus. Ordinary gear from other packs retains the original 9-cell behavior. Backpacks use existing Fracture Point native 9/18-cell storage; inventory and external-storage opening delay remain unchanged (80 ticks in survival mode). No new temperature, weight modifiers, recipes or loot distributions. The shared H-Z creative catalog is supported; custom creative category UI remains a separate planned change.

Build using `gradle --no-daemon clean build`; verify via `python3 tools/verify_assets.py build/libs/hzcloth-1.0.0-alpha.1.1.jar`. Run `PocketCapacityTest.java` against HZSurvival capacity policy. CI does not replace multiplayer and client visual tests; check arms, moving/wearing shoes with pants, clothing over/under vests, inventory and storages, TaCZ ammo, item transfer and equipment break.

## Alpha 1.1 — outer skin layer clipping

The explicit hide regions on all 27 items now use PackEngine's client skin-layer rule, independent of the cube-based coverage scan (R15 uses triangle meshes). Only actually worn armor/Curios are included. Headgear masks the hat overlay; upper equipment including vest and backpack straps masks the chest/sleeves region; trousers and shoes mask the leg overlay. These are the native Minecraft overlay groups, not the underlying skin. PackEngine restores the prior visibility after each player render; nothing is written to the player's skin customization. Original meshes, atlases, icons and stats are unchanged. Test equipping/removing and looking at a second player with all external skin layers enabled, including the inventory preview.
