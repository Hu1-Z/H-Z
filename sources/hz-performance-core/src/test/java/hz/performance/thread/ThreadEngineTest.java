package hz.performance.thread;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

final class ThreadEngineTest {
    @Test void runsOffCallerAndRejectsWhenFull() throws Exception {
        try (ThreadEngine engine = new ThreadEngine(1, 1)) {
            CountDownLatch started = new CountDownLatch(1);
            CountDownLatch release = new CountDownLatch(1);
            AtomicReference<Thread> worker = new AtomicReference<>();
            try {
                assertTrue(engine.submit(() -> {
                    worker.set(Thread.currentThread());
                    started.countDown();
                    try { release.await(); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
                }));
                assertTrue(started.await(5, TimeUnit.SECONDS));
                assertNotSame(Thread.currentThread(), worker.get());
                assertTrue(engine.submit(() -> {}));
                assertFalse(engine.submit(() -> { throw new AssertionError("Rejected task ran"); }));
            } finally { release.countDown(); }
        }
    }
    @Test void closedPoolRejectsWithoutRunning() {
        ThreadEngine engine = new ThreadEngine(1, 1);
        engine.close();
        assertFalse(engine.submit(() -> { throw new AssertionError(); }));
    }
    @Test void ownedTimingSnapshot() {
        TimingSummary s = TimingSummary.calculate(new long[]{4000, 1000, 3000, 2000});
        assertEquals(2.5, s.meanMicros());
        assertEquals(4.0, s.p95Micros());
        assertEquals(4.0, s.maxMicros());
    }
}
