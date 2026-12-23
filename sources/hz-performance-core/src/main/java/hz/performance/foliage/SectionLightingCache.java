package hz.performance.foliage;

import hz.performance.Metrics;
import java.util.function.IntSupplier;
import java.util.function.Supplier;

/** A single synchronous section scope. Reuse storage, release every borrowed reference. */
public final class SectionLightingCache {
    private static final int LIMIT = 4096;
    private static final ThreadLocal<SectionLightingCache> ACTIVE = new ThreadLocal<>();
    private static final ThreadLocal<SectionLightingCache> STORAGE =
        ThreadLocal.withInitial(SectionLightingCache::new);
    public static final boolean ENABLED = Boolean.parseBoolean(System.getProperty("hz.foliage.lightCache", "true"));

    // Half-full at capacity. No deletion until scope end, so lookup stops at the first gap.
    private static final class Table {
        private static final int MASK = 2 * LIMIT - 1;
        private final Object[] worlds = new Object[MASK+1], states = new Object[MASK+1];
        private final long[] positions = new long[MASK+1];
        private final int[] data = new int[MASK+1], touched = new int[LIMIT];
        private int size;

        int locate(Object world, Object state, long pos) {
            long mixed = (pos ^ (long)System.identityHashCode(state)) * 0x9E3779B97F4A7C15L;
            int slot = (int)(mixed >>> 51);
            while (worlds[slot] != null) {
                if (positions[slot] == pos && states[slot] == state && worlds[slot] == world) return slot;
                slot = (slot+1) & MASK;
            }
            return ~slot;
        }
        void insert(Object world, Object state, long pos, int value) {
            if (size >= LIMIT || world == null) return;
            // Callback may have re-entered the cache. Resolve the free slot again.
            int slot = locate(world,state,pos);
            if (slot >= 0) return;
            slot = ~slot;
            touched[size++] = slot;
            worlds[slot] = world;
            states[slot] = state;
            positions[slot] = pos;
            data[slot] = value;
        }
        void clear() {
            while (size > 0) {
                int slot = touched[--size];
                worlds[slot] = states[slot] = null;
            }
        }
    }

    private int nested;
    private final Table lights = new Table(), shades = new Table();
    public static void during(Runnable work) {
        if (!ENABLED) { work.run(); return; }
        SectionLightingCache outer = ACTIVE.get();
        if (outer != null) {
            outer.nested++;
            try { work.run(); } finally { outer.nested--; }
            return;
        }
        SectionLightingCache cache = STORAGE.get();
        ACTIVE.set(cache);
        try { work.run(); } finally {
            ACTIVE.remove();
            cache.lights.clear();
            cache.shades.clear();
        }
    }
    public static SectionLightingCache current() {
        SectionLightingCache c = ACTIVE.get();
        return c == null || c.nested != 0 ? null : c;
    }
    public int light(Object level, Object state, long pos, IntSupplier original) {
        int slot = lights.locate(level,state,pos);
        if (slot >= 0) { Metrics.LIGHT_HIT.inc(); return lights.data[slot]; }
        Metrics.LIGHT_MISS.inc();
        int value = original.getAsInt();
        lights.insert(level,state,pos,value);
        return value;
    }
    public float shade(Object level, Object state, long pos, Supplier<Float> original) {
        int slot = shades.locate(level,state,pos);
        if (slot >= 0) { Metrics.SHADE_HIT.inc(); return Float.intBitsToFloat(shades.data[slot]); }
        Metrics.SHADE_MISS.inc();
        float value = original.get();
        shades.insert(level,state,pos,Float.floatToRawIntBits(value));
        return value;
    }
}
