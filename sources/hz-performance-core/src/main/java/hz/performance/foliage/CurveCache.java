package hz.performance.foliage;

import hz.performance.Metrics;

/** Exact memoization for MC2's pure sway calculation. No model or world references. */
public final class CurveCache {
    private static final ThreadLocal<CurveCache> LOCAL = ThreadLocal.withInitial(CurveCache::new);
    private final int[] bits = new int[512], lengths = new int[512];
    private final byte[] modes = new byte[512];
    private final float[] values = new float[512];
    public static CurveCache current() { return LOCAL.get(); }
    private static int slot(int b, int n, boolean hanging) {
        return ((b ^ (b >>> 15)) + n * 31 + (hanging ? 257 : 0)) & 511;
    }
    public float lookup(float distance, int length, boolean hanging) {
        int b = Float.floatToRawIntBits(distance), i = slot(b,length,hanging);
        if (modes[i] == (hanging ? 2 : 1) && bits[i] == b && lengths[i] == length) {
            Metrics.CURVE_HIT.inc();
            return values[i];
        }
        Metrics.CURVE_MISS.inc();
        return Float.NaN;
    }
    public void put(float distance, int length, boolean hanging, float value) {
        int b = Float.floatToRawIntBits(distance), i = slot(b,length,hanging);
        bits[i] = b;
        lengths[i] = length;
        modes[i] = (byte)(hanging ? 2 : 1);
        values[i] = value;
    }
}
