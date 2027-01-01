package hz.performance.map;

import hz.performance.thread.ThreadEngine;
import hz.performance.thread.TimingSummary;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Opt-in measurements: only numeric snapshots cross the thread boundary. */
public final class MapTiming {
    private static final Logger LOG = LoggerFactory.getLogger("H-Z Map Timing");
    private static final int SIZE = 256;
    private static final ThreadEngine WORKERS = new ThreadEngine(
        Math.max(1, Math.min(4, Integer.getInteger("hz.workers", 2))), 8);
    private static final ThreadLocal<Batch> BATCH = ThreadLocal.withInitial(Batch::new);
    private MapTiming() {}
    private static final class Batch {
        long[] samples = new long[SIZE];
        int index;
    }
    public static void record(long elapsed) {
        Batch b = BATCH.get();
        b.samples[b.index++] = Math.max(0, elapsed);
        if (b.index == SIZE) {
            long[] owned = b.samples;
            b.samples = new long[SIZE];
            b.index = 0;
            WORKERS.submit(() -> {
                TimingSummary s = TimingSummary.calculate(owned);
                LOG.info("Xaero writer {} calls: mean={} us, p95={} us, max={} us (async {})",
                    SIZE, s.meanMicros(), s.p95Micros(), s.maxMicros(), Thread.currentThread().getName());
            });
        }
    }
}
