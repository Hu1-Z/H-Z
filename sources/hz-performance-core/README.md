# H-Z Performance Core 0.1.0-alpha.3

Experimental add-on, Minecraft 1.21.1 / NeoForge / Java 21. Requires exactly MC2 Interactive Foliage 2.2.1 Particle Rain 4.0.4 and Xaero's World Map 1.47.0 on the client. No original mod JAR is replaced.

## First patch
The original buildNearest scans the dirty section queue, tests visibility, and selects 16 entries by a distance score. Hidden sections have a positive penalty. Once a candidate's raw distance is at least the last selected score, visibility cannot change its selection outcome. The Mixin bypasses the visibility call in that case, preserving selection order, render quality and the existing mesh budget. It does not change loading distances, OpenGL calls or world access.

The local capture is tied to MC2 2.2.1. Compilation does not prove Mixin application; verify client startup and visuals in a copied world. If incompatible, remove this add-on. For A/B testing on a compatible build, add JVM argument -Dhz.foliage.prune=false to keep the original visibility path.

## Build and test
GitHub Actions workflow H-Z Performance Core CI builds and runs Java tests. Or use Gradle 9.2.1 / JDK 21: gradle clean build. NeoForge build baseline 21.1.268 from the official MDK; the user's actual patch version still needs checking. Result in build/libs. No JAR has been manually committed.

The tests compare original and pruned top-16 selection on synthetic cases. They do not measure FPS. To measure: same seed/world snapshot, location/route, graphics, Sodium thread count and JVM flags, shaders off. Compare 3 runs with and without the add-on; record average FPS, 1% lows, frame time, chunk readiness and spark Render thread. Inspect foliage/lighting and shader compatibility. Rollback: remove add-on.

## Provenance
MC2 Interactive Foliage 2.2.1, KartO and contributors, https://github.com/Kart0/mc2-interactivefoliage, upstream mod metadata CC-BY-NC-SA-4.0. This separate compatibility code contains no copied textures, sounds or full upstream method bodies. Upstream license remains unchanged. Internal experimental build; review licensing before any public distribution.

Alpha.1 did not introduce a worker pool or Rust code: target renderer uses live world state and native render resources. Parallel work must use immutable snapshots and validated handoff. No actual Minecraft or Java build validation has yet been performed when this source was created.

## Alpha.2: Particle Rain
Particle Rain 4.0.4 (PigCart, MIT, https://github.com/PigCart/particle-rain): CustomParticle.tickCollisions computes a raycast even if doCollisionAnim is true, then ignores its result. Skip that raycast only when the flag is already true. Active particles, collision animation, spawning, weather density and physics are otherwise unchanged. Assumes the raycast is a query without external side effects or reentrant mutations of the particle flag. This is a conservative compatibility patch, not a proof of identical visuals with every other mod. Disable with JVM -Dhz.particle.skipFinishedCollision=false. Accessor and Mixin injection require runtime verification. Original mods are not replaced. Remove alpha.1 before installing alpha.2; identical mod ID.

## Alpha.3: map writer budget and bounded workers
Xaero's World Map 1.47.0 (xaero96, upstream metadata All Rights Reserved): MapWriter.onRender derives a time budget from Math.min(sinceLastWrite, 50L)*86960. In ordinary gameplay only, cap that expression to approximately 2 ms (default 22*86960 = 1.91312 ms). This is a soft budget checked after each writeMap call, not a hard frame deadline. Original forced-fast-writing path ignores the budget and remains intact. Menus/map UI retain upstream budget. Map update throughput may decrease; verify new areas eventually map correctly and no persistent backlog, before accepting. Disable with -Dhz.map.budgetMicros=0, or tune up to 4348. The patch changes scheduling, not map resolution or pixel content. No upstream code or resources included in this add-on; review permission before distribution.
ThreadEngine is a lazy bounded daemon pool with rejection, idle timeout, and no caller-runs. Opt-in -Dhz.map.timing=true batches 256 numeric map writer timings and computes mean/p95/max off the render thread, logging H-Z worker name. -Dhz.workers=2 (1–4) sets the pool size. Nothing touches world state, rendering, GL, or Xaero internals on workers. This is actual background telemetry, not parallel map generation and not a claimed FPS gain. Default telemetry off. Further compute offload needs immutable snapshots and result versioning. Tests cover cap and pool semantics; client Mixin compatibility and actual performance remain unverified. Remove alpha.2 before installing alpha.3.
