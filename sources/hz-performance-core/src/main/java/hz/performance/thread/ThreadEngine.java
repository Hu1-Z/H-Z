package hz.performance.thread;

import java.util.Objects;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

/** Bounded, lazy daemon pool. Never run rejected work on the render thread.
 * Submit only self-contained CPU tasks that own their inputs; never live world or GL objects.
 */
public final class ThreadEngine implements AutoCloseable {
    private final ThreadPoolExecutor executor;
    public ThreadEngine(int workers, int queueSize) {
        if (workers < 1 || workers > 8 || queueSize < 1 || queueSize > 256)
            throw new IllegalArgumentException("Invalid worker/queue limit");
        AtomicInteger sequence = new AtomicInteger();
        executor = new ThreadPoolExecutor(workers, workers, 15, TimeUnit.SECONDS,
            new ArrayBlockingQueue<>(queueSize), r -> {
                Thread t = new Thread(r, "H-Z worker-" + sequence.incrementAndGet());
                t.setDaemon(true);
                t.setPriority(Thread.NORM_PRIORITY - 1);
                return t;
            }, new ThreadPoolExecutor.AbortPolicy());
        executor.allowCoreThreadTimeOut(true);
    }
    public boolean submit(Runnable ownedWork) {
        Objects.requireNonNull(ownedWork);
        try {
            executor.execute(ownedWork);
            return true;
        } catch (java.util.concurrent.RejectedExecutionException ignored) {
            return false;
        }
    }
    public void clearPending(){executor.getQueue().clear();}
    public int queued() { return executor.getQueue().size(); }
    @Override public void close() { executor.shutdownNow(); }
}
