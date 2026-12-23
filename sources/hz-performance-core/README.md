# H-Z Performance Core 0.1.0-alpha.2

Experimental add-on, Minecraft 1.21.1 / NeoForge / Java 21. Requires exactly MC2 Interactive Foliage 2.2.1 and Particle Rain 4.0.4 on the client. No original mod JAR is replaced.

## First patch
The original buildNearest scans the dirty section queue, tests visibility, and selects 16 entries by a distance score. Hidden sections have a positive penalty. Once a candidate's raw distance is at least the last selected score, visibility cannot change its selection outcome. The Mixin bypasses the visibility call in that case, preserving selection order, render quality and the existing mesh budget. It does not change loading distances, OpenGL calls or world access.

The local capture is tied to MC2 2.2.1. Compilation does not prove Mixin application; verify client startup and visuals in a copied world. If incompatible, remove this add-on. For A/B testing on a compatible build, add JVM argument -Dhz.foliage.prune=false to keep the original visibility path.

## Build and test
GitHub Actions workflow H-Z Performance Core CI builds and runs Java tests. Or use Gradle 9.2.1 / JDK 21: gradle clean build. NeoForge build baseline 21.1.268 from the official MDK; the user's actual patch version still needs checking. Result in build/libs. No JAR has been manually committed.

The tests compare original and pruned top-16 selection on synthetic cases. They do not measure FPS. To measure: same seed/world snapshot, location/route, graphics, Sodium thread count and JVM flags, shaders off. Compare 3 runs with and without the add-on; record average FPS, 1% lows, frame time, chunk readiness and spark Render thread. Inspect foliage/lighting and shader compatibility. Rollback: remove add-on.

## Provenance
MC2 Interactive Foliage 2.2.1, KartO and contributors, https://github.com/Kart0/mc2-interactivefoliage, upstream mod metadata CC-BY-NC-SA-4.0. This separate compatibility code contains no copied textures, sounds or full upstream method bodies. Upstream license remains unchanged. Internal experimental build; review licensing before any public distribution.

No new worker pool or Rust code yet: target renderer uses live world state and native render resources. Parallel work must use immutable snapshots and validated handoff. No actual Minecraft or Java build validation has yet been performed when this source was created.

## Alpha.2: Particle Rain
Particle Rain 4.0.4 (PigCart, MIT, https://github.com/PigCart/particle-rain): CustomParticle.tickCollisions computes a raycast even if doCollisionAnim is true, then ignores its result. Skip that raycast only when the flag is already true. Active particles, collision animation, spawning, weather density and physics are otherwise unchanged. Assumes the raycast is a query without external side effects or reentrant mutations of the particle flag. This is a conservative compatibility patch, not a proof of identical visuals with every other mod. Disable with JVM -Dhz.particle.skipFinishedCollision=false. Accessor and Mixin injection require runtime verification. Original mods are not replaced. Remove alpha.1 before installing alpha.2; identical mod ID.
