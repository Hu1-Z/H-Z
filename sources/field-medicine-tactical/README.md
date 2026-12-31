# HZSurvival 2.1.1

## Hotfix 2.1.1

- Tactical ammunition uses real jacket and chest pocket components (no pants/backpack); native TaCZ inventory-first behavior preserved. The FP ammunition bridge supplies matching counts and server-authoritative extraction, including ammo boxes. Inventory-fed gun availability also checks these pockets.
- Manual selection uses physical collision shapes, so grass cannot obstruct picking up a dropped item; solid blocks still block the four-block ray.
- Body inventory and clothing: 1.3% per full-stack equivalent, capped at 45%. Backpack: 0.5% per full-stack equivalent, capped at nine equivalents (4.5%) regardless of position or tier. Armor and weapon ratings unchanged.
- Replaced pain with one short sample; replaced head ringing (4.2 seconds) and heartbeat. All effects have stronger gain; severe blood-loss heartbeat has an independent channel and stops on recovery. Original generated audio, not copied from references.
- Dependent mods must be updated together; game tests pending.

## Survival balance and feedback

- FracturePoint medium chest 7/2, light chest 6/1, medium helmet 2/2, light helmet 2/1. Heavy original values preserved; Insurgency Commander chest and helmet are heavy. Armor definition accessors feed PackEngine material and FracturePoint Curios.
- TaCZ slots 0–2 add class weight: pistol 3, SMG 7, shotgun 9, rifle 10, sniper/DMR 13, MG/launcher 16 percent; fallback class 10. Cargo weight remains normalized by full stacks; equipped guns in these slots are not counted twice.
- Load >80% applies separate −15% movement speed; >90% also blocks sprint; ≥100% applies −30% movement. Existing leg effects remain intact. At exactly zero energy before an accepted melee swing, direct player melee damage is 75% of normal.
- HUD silhouette uses the medical snapshot for six parts. Local prioritized audio includes head ringing, chest strain/gasp, two pain samples, breathing, exhaustion and heartbeat. Original generated SFX are trimmed and mono Vorbis encoded. Audio thresholds use actual synced grades and energy.
- All clients and servers must update together; mod ID remains fieldmed. In-game testing is required.

## Tactical UI overlay

Client-focused redesign of the operator-owned Field Medicine 1.8.0 JAR for Minecraft 1.21.1 / NeoForge 21.1.268. The repository has decompiled source only, not the original build project. This overlay compiles selected replacement classes against the exact original JAR and preserves all other classes, assets, mod ID and networking. Original JAR is pinned by SHA-256. Install on both client and server because the menu adds fixed accessory slots. Do not install alongside 1.8.0.

Normal item cells are 18 GUI units, 16-unit icons, never upscale the screen above 1x; smaller windows fit down uniformly. Existing container IDs and pocket indices are preserved. No new inventory or medical state is invented. Native hotbar functionality uses resource-only replacement sprites. Curios slots only activate when backed by actual registered handlers. See docs/FIELD-MEDICINE-UI.md for limitations and testing requirements.




## 2.1.2
Revised user-supplied head ring (5 s maximum) and limb pain (0.888 s), permitted by user; see tools/sfx/RAID_AUDIO_PROVENANCE.md. Existing heartbeat, stamina and other symptoms unchanged. Requires matching HZUndead Alpha 3.1 and Blood Compat 0.1.7.
