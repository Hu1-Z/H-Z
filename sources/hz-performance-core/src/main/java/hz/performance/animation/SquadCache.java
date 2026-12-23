package hz.performance.animation;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import org.joml.Quaternionf;

/** Exact raw-bit keys; values are private copies. No shared mutable model data. */
public final class SquadCache {
    public record Key(int ax,int ay,int az,int aw,int bx,int by,int bz,int bw,
                      int cx,int cy,int cz,int cw) {
        private static int bits(float f) { return Float.floatToRawIntBits(f); }
        public static Key of(Quaternionf a, Quaternionf b, Quaternionf c) {
            return new Key(bits(a.x),bits(a.y),bits(a.z),bits(a.w),
                           bits(b.x),bits(b.y),bits(b.z),bits(b.w),
                           bits(c.x),bits(c.y),bits(c.z),bits(c.w));
        }
    }
    private final ConcurrentHashMap<Key,float[]> values = new ConcurrentHashMap<>();
    private final AtomicInteger reserved = new AtomicInteger();
    private final int limit;
    public SquadCache(int limit) {
        if (limit < 1) throw new IllegalArgumentException();
        this.limit = limit;
    }
    public boolean contains(Key key) { return values.containsKey(key); }
    public float[] get(Key key) {
        float[] result = values.get(key);
        return result == null ? null : result.clone();
    }
    public void put(Key key, float[] value) {
        if (value == null || value.length != 4 || values.containsKey(key)) return;
        int n = reserved.incrementAndGet();
        if (n > limit) { reserved.decrementAndGet(); return; }
        if (values.putIfAbsent(key, value.clone()) != null) reserved.decrementAndGet();
    }
    public int size() { return values.size(); }
}
