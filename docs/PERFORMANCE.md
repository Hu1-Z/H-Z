# H-Z Performance — first iteration

Reported user hardware: 8 physical cores / 16 threads, RTX 2060 6 GB, about 16 GB RAM. Reported FPS: normal 50–70, chunk generation 40–60 with rare drops to 30, shooting 40–50. User changed Sodium thread count from 6 to 12 in the chunk experiment. Keep settings constant for A/B.

Initial target: MC2 Interactive Foliage 2.2.1, GpuFoliageRenderer.buildNearest. Inspected source in main 6f05e8c1. The visibility checks are performed for all in-range non-plot candidates before top-16 insertion and before the rebuild timer starts. A hidden candidate adds a positive score penalty. The first patch avoids visibility queries that cannot affect selection. Original mod files remain unchanged.

Synthetic JS verification: 2,000 generated cases, identical chosen keys/scores; 940,541 baseline visibility calls vs 163,718 with pruning. This is a simulation, not an FPS result; real queues may have very different distributions. Java tests and CI workflow are included; not yet run at creation. Client/Mixin smoke tests and repeated benchmark are required before merging.

Next targets: inspect per-frame allocations and queue budgets; profile again; investigate snapshot-based parallel work only after proving dependencies. Then Particle Rain, Xaero World Map, TaCZ and chunk generation. Avoid changing all systems at once.

## Alpha.2
User reported alpha.1: normal 50–70 FPS, shooting 40–60, chunk generation 50–70, chunks may lag behind fast flight. No controlled A/B attribution yet. Alpha.1 CI succeeded. Alpha.2 retains foliage optimization and adds a Particle Rain 4.0.4 early exit when collision animation is already active. No new threads, Rust, weather density changes, or map/weapon optimizations. Unit tests cover the predicate and callback equivalence for stable state; actual Mixin application and FPS require client tests. Original mod files unchanged. Do not approve the canonical modpack before user testing.
