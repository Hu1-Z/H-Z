package hz.performance.foliage;

import java.util.HashMap;
import java.util.Map;
import java.util.function.IntSupplier;
import java.util.function.Supplier;

/** Only valid during one synchronous foliage section rebuild. No world data survives it. */
public final class SectionLightingCache {
    private static final int LIMIT = 4096;
    private static final ThreadLocal<SectionLightingCache> ACTIVE = new ThreadLocal<>();
    public static final boolean ENABLED = Boolean.parseBoolean(System.getProperty("hz.foliage.lightCache", "true"));
    private final Map<Key,Integer> lights = new HashMap<>();
    private final Map<Key,Float> shades = new HashMap<>();

    private record Key(Object level, Object state, long pos) {
        @Override public boolean equals(Object other) {
            return other instanceof Key k && level == k.level && state == k.state && pos == k.pos;
        }
        @Override public int hashCode() {
            return 31 * (31 * System.identityHashCode(level) + System.identityHashCode(state)) + Long.hashCode(pos);
        }
    }

    public static void during(Runnable work) {
        if (!hz.performance.RuntimeSwitch.enabled() || !ENABLED || ACTIVE.get() != null) {
            work.run();
            return;
        }
        ACTIVE.set(new SectionLightingCache());
        try { work.run(); } finally { ACTIVE.remove(); }
    }

    public static SectionLightingCache current() { return hz.performance.RuntimeSwitch.enabled()?ACTIVE.get():null; }

    public int light(Object level, Object state, long pos, IntSupplier original) {
        Key key = new Key(level,state,pos);
        Integer result = lights.get(key);
        if (result != null) return result;
        int value = original.getAsInt();
        if (lights.size() < LIMIT) lights.put(key,value);
        return value;
    }

    public float shade(Object level, Object state, long pos, Supplier<Float> original) {
        Key key = new Key(level,state,pos);
        Float result = shades.get(key);
        if (result != null) return result;
        float value = original.get();
        if (shades.size() < LIMIT) shades.put(key,value);
        return value;
    }
}
