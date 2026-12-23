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
    private static final class Holder {
        static final ThreadEngine INSTANCE = new ThreadEngine(
            Math.clamp(Integer.getInteger("hz.workers", 2), 1, 8), 32);
    }
    public static ThreadEngine shared() { return Holder.INSTANCE; }
    public boolean busy() { return !executor.getQueue().isEmpty(); }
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
            hz.performance.Metrics.REJECTED.inc();
            return false;
        }
    }
    private record Owned(Object generation, Runnable work) implements Runnable {
        public void run() { work.run(); }
    }
    public boolean submit(Object generation, Runnable work) {
        return submit(new Owned(Objects.requireNonNull(generation), Objects.requireNonNull(work)));
    }
    /** Remove queued snapshots of this generation only. Running jobs check their own epoch. */
    public void discard(Object generation) {
        executor.getQueue().removeIf(t -> t instanceof Owned job && job.generation == generation);
    }
    public int queued() { return executor.getQueue().size(); }
    @Override public void close() { executor.shutdownNow(); }
}
