# H-Z Performance — first iteration

Reported user hardware: 8 physical cores / 16 threads, RTX 2060 6 GB, about 16 GB RAM. Reported FPS: normal 50–70, chunk generation 40–60 with rare drops to 30, shooting 40–50. User changed Sodium thread count from 6 to 12 in the chunk experiment. Keep settings constant for A/B.

Initial target: MC2 Interactive Foliage 2.2.1, GpuFoliageRenderer.buildNearest. Inspected source in main 6f05e8c1. The visibility checks are performed for all in-range non-plot candidates before top-16 insertion and before the rebuild timer starts. A hidden candidate adds a positive score penalty. The first patch avoids visibility queries that cannot affect selection. Original mod files remain unchanged.

Synthetic JS verification: 2,000 generated cases, identical chosen keys/scores; 940,541 baseline visibility calls vs 163,718 with pruning. This is a simulation, not an FPS result; real queues may have very different distributions. Java tests and CI workflow are included; not yet run at creation. Client/Mixin smoke tests and repeated benchmark are required before merging.

Next targets: inspect per-frame allocations and queue budgets; profile again; investigate snapshot-based parallel work only after proving dependencies. Then Particle Rain, Xaero World Map, TaCZ and chunk generation. Avoid changing all systems at once.

## Alpha.2
User reported alpha.1: normal 50–70 FPS, shooting 40–60, chunk generation 50–70, chunks may lag behind fast flight. No controlled A/B attribution yet. Alpha.1 CI succeeded. Alpha.2 retains foliage optimization and adds a Particle Rain 4.0.4 early exit when collision animation is already active. No new threads, Rust, weather density changes, or map/weapon optimizations. Unit tests cover the predicate and callback equivalence for stable state; actual Mixin application and FPS require client tests. Original mod files unchanged. Do not approve the canonical modpack before user testing.

## Alpha.3
User reports small, non-substantial alpha.2 improvements; no quantified A/B. Inspected Xaero MapWriter and MapProcessor: live world, mutable scratch state, locks and GL make whole-method offloading unsafe. Cap ordinary gameplay map writer soft budget at ~1.91 ms, retain forced-fast and UI semantics. Tradeoff: map may fill more slowly; test map after travel. Add bounded thread engine and opt-in asynchronous numeric telemetry. No parallelization of actual game mechanics yet, no Rust. Tests added; build/runtime not yet verified at commit. Source changes are in dev; modpack unchanged until explicit approval.

## Alpha.4
User reported alpha.3 almost no effect; default map budget restored. Reviewed TaCZ and accelerator 1.3.6: existing GPU/CPU paths, pose pooling, caching, render-thread state. Avoid moving live renderer off-thread. Implement actual asynchronous precomputation of TaCZ SQUAD quaternion control points on owned keyframe snapshots plus exact bounded cache and synchronous fallback. No claimed FPS gains; requires runtime validation and hit-rate/profile. Other team's Field Arena delivery currently in new mods; don't overwrite it without coordination. Separate CI artifact for this branch.

Alpha.4 CI run 51408283214: main Java compilation succeeded; compileTestJava failed because JOML was absent from the unit-test classpath. Added explicit test-only JOML dependency, no runtime/JAR behavior change. Rebuild required.

## Alpha.5
Target: flight over already generated bounded map, not new world generation. Reported latest profile after snow cleanup and snowGravity=false: foliage meshSection 26.59%, tesselate 23.43% inclusive render-thread samples; FPS unchanged. Inspected shared scratch buffers, live ClientLevel, Iris state and section publication. Whole mesh offloading is unsafe without a substantial snapshot architecture. This iteration instead scopes a bounded state/world/position-aware lighting cache to a single synchronous foliage section rebuild, preserves original callbacks on misses, discards cache in finally, and does not change rendering budgets or visual settings. Dynamic mod callbacks may invalidate the assumption that light and shade are stable during one section rebuild; check snow and shaders visually. No new parallel mesh pipeline; no FPS gain claimed. Disable with -Dhz.foliage.lightCache=false. Tests cover identities, section reset, capacity and exceptions, not game runtime. CI and runtime pending.
