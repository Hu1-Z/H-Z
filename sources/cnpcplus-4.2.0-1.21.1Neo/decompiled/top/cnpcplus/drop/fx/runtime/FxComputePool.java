package top.cnpcplus.drop.fx.runtime;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;
import org.slf4j.LoggerFactory;

public final class FxComputePool {
   private static final AtomicInteger THREAD_NO = new AtomicInteger();
   private static volatile ExecutorService pool;

   private FxComputePool() {
   }

   public static ExecutorService get() {
      ExecutorService p = pool;
      if (p == null) {
         synchronized (FxComputePool.class) {
            p = pool;
            if (p == null) {
               p = pool = Executors.newSingleThreadExecutor(r -> {
                  Thread t = new Thread(r, "cnpcplus-drop-fx-" + THREAD_NO.incrementAndGet());
                  t.setDaemon(true);
                  return t;
               });
            }
         }
      }

      return p;
   }

   public static void submit(Runnable task) {
      get().execute(() -> {
         try {
            task.run();
         } catch (Throwable t) {
            LoggerFactory.getLogger("cnpcplus").error("[drop-fx] 后台采样任务异常", t);
         }
      });
   }
}
