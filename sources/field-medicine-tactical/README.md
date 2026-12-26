# Field Medicine Tactical UI (1.9.0-alpha.10)

Client-focused redesign of the operator-owned Field Medicine 1.8.0 JAR for Minecraft 1.21.1 / NeoForge 21.1.268. The repository has decompiled source only, not the original build project. This overlay compiles selected replacement classes against the exact original JAR and preserves all other classes, assets, mod ID and networking. Original JAR is pinned by SHA-256. Install on both client and server because the menu adds fixed accessory slots. Do not install alongside 1.8.0.

Normal item cells are 18 GUI units, 16-unit icons, never upscale the screen above 1x; smaller windows fit down uniformly. Existing container IDs and pocket indices are preserved. No new inventory or medical state is invented. Native hotbar functionality uses resource-only replacement sprites. Curios slots only activate when backed by actual registered handlers. See docs/FIELD-MEDICINE-UI.md for limitations and testing requirements.
