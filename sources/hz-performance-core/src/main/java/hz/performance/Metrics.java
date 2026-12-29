package hz.performance;

import java.util.concurrent.atomic.LongAdder;
import org.slf4j.LoggerFactory;

/** Opt-in cumulative counters. Reporting runs at most once per minute. */
public enum Metrics {
    LIGHT_HIT, LIGHT_MISS, SHADE_HIT, SHADE_MISS,
    SECTIONS, SECTION_NS, VERTICES, PACK_NS, PARALLEL, MESH_HIT, MESH_MISS, EVICTIONS,
    REJECTED, STALE, VISIBILITY_SKIP, SPRITE_BATCH_SKIP, CURVE_HIT, CURVE_MISS,
    PARTICLE_SKIP, PARTICLE_LOOKUP, PARTICLE_FLIP, HEIGHT_QUERIES, HEIGHT_SKIPS,
    PROFILE_RAIN_BLOCKED, PROFILE_LEAF_REMOVED, PROFILE_SNOW_BLOCKED,
    BONE_HIT, BONE_MISS, SQUAD_HIT, SQUAD_MISS, SNOW_DUPLICATE;
    public static final boolean ON = hz.performance.profile.OptimizationSwitch.enabledAtStartup() && Boolean.getBoolean("hz.stats");
    private final LongAdder count = new LongAdder();
    private static long last = System.nanoTime();
    public void add(long n) { if (ON) count.add(n); }
    public void inc() { if (ON) count.increment(); }
    public static synchronized void report() {
        long now = System.nanoTime();
        if (now - last < 60_000_000_000L) return;
        last = now;
        StringBuilder s = new StringBuilder("H-Z 0.2.2 totals");
        for (Metrics m : values()) s.append(' ').append(m.name()).append('=').append(m.count.sum());
        LoggerFactory.getLogger("H-Z Performance").info(s.toString());
    }
}
