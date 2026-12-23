package hz.performance.animation;

import com.tacz.guns.api.client.animation.AnimationChannelContent;
import com.tacz.guns.util.math.MathUtil;
import hz.performance.mixin.TaczIntermediateInvoker;
import hz.performance.thread.ThreadEngine;
import java.util.concurrent.atomic.LongAdder;
import org.joml.Quaternionf;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Worker inputs are owned snapshots, never animation listeners, models, world or GL. */
public final class SquadPrecompute {
    public static final boolean ENABLED = Boolean.parseBoolean(System.getProperty("hz.tacz.squadCache", "true"));
    private static final boolean PREWARM = Boolean.parseBoolean(System.getProperty("hz.tacz.prewarm", "true"));
    private static final boolean LOG_STATS = Boolean.getBoolean("hz.tacz.squadStats");
    private static final Logger LOG = LoggerFactory.getLogger("H-Z TaCZ");
    private static final ThreadEngine POOL = ThreadEngine.shared();
    private static volatile SquadCache cache = new SquadCache(8192);
    private static final LongAdder hits = new LongAdder(), misses = new LongAdder(),
        queued = new LongAdder(), completed = new LongAdder(), rejected = new LongAdder();
    private SquadPrecompute() {}
    public static SquadCache current() { return cache; }
    public static void hit() { hz.performance.Metrics.SQUAD_HIT.inc(); if (LOG_STATS) hits.increment(); }
    public static void miss() { hz.performance.Metrics.SQUAD_MISS.inc(); if (LOG_STATS) misses.increment(); }
    public static synchronized void reset() {
        if (LOG_STATS) LOG.info("SQUAD cache: entries={}, hits={}, misses={}, queued={}, completed={}, rejected={}",
            cache.size(), hits.sum(), misses.sum(), queued.sum(), completed.sum(), rejected.sum());
        SquadCache old = cache;
        cache = new SquadCache(8192);
        POOL.discard(old);
    }
    public static void schedule(AnimationChannelContent content) {
        if (!ENABLED || !PREWARM || content == null || content.values == null || content.lerpModes == null) return;
        SquadCache target = cache;
        int n = content.values.length;
        if (n < 2 || n > 256 || content.lerpModes.length != n) return;
        boolean any = false;
        for (var mode : content.lerpModes)
            if (mode == AnimationChannelContent.LerpMode.SPHERICAL_SQUAD) { any = true; break; }
        if (!any) return;
        float[][] owned = new float[n][];
        for (int i = 0; i < n; i++) {
            float[] row = content.values[i];
            if (row == null || (row.length != 3 && row.length != 4 && row.length != 6 && row.length != 8)) return;
            owned[i] = row.clone();
        }
        var modes = content.lerpModes.clone();
        if (target != cache) return;
        if (POOL.submit(target, () -> {
            try {
                for (int i = 0; i < n && target == cache && !Thread.currentThread().isInterrupted(); i++) {
                    int j = Math.min(i + 1, n - 1);
                    if (modes[i] != AnimationChannelContent.LerpMode.SPHERICAL_SQUAD &&
                        modes[j] != AnimationChannelContent.LerpMode.SPHERICAL_SQUAD) continue;
                    Quaternionf a = quat(owned[Math.max(0,i-1)],true);
                    Quaternionf b = quat(owned[i],false);
                    Quaternionf c = quat(owned[j],false);
                    Quaternionf d = quat(owned[Math.min(n-1,j+1)],false);
                    warm(target,a,b,c);
                    warm(target,b,c,d);
                }
                if (target != cache) hz.performance.Metrics.STALE.inc();
                else if (LOG_STATS) completed.increment();
            } catch (RuntimeException | LinkageError e) {
                LOG.debug("SQUAD precompute skipped; synchronous fallback remains", e);
            }
        })) { if (LOG_STATS) queued.increment(); }
        else if (LOG_STATS) rejected.increment();
    }
    private static Quaternionf quat(float[] row, boolean trailing) {
        int length = row.length == 4 || row.length == 8 ? 4 : 3;
        int offset = trailing && row.length == length*2 ? length : 0;
        if (length == 4) return new Quaternionf(row[offset],row[offset+1],row[offset+2],row[offset+3]);
        return MathUtil.toQuaternion(MathUtil.toQuaternion(row[offset],row[offset+1],row[offset+2]));
    }
    private static void warm(SquadCache target, Quaternionf a, Quaternionf b, Quaternionf c) {
        SquadCache.Key key = SquadCache.Key.of(a,b,c);
        if (!target.contains(key))
            target.put(key,TaczIntermediateInvoker.hz$intermediate(new Quaternionf(a),new Quaternionf(b),new Quaternionf(c)));
    }
}
