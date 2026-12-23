package net.lionarius.skinrestorer.util;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

public final class SkinExecutor {
   private static final int MAX_THREADS = 8;
   public static final ExecutorService FETCH_EXECUTOR = createExecutor();

   private SkinExecutor() {
   }

   private static ExecutorService createExecutor() {
      AtomicInteger counter = new AtomicInteger();
      ThreadPoolExecutor executor = new ThreadPoolExecutor(8, 8, 60L, TimeUnit.SECONDS, new LinkedBlockingQueue<>(), runnable -> {
         Thread thread = new Thread(runnable, "SkinRestorer-Fetch-" + counter.incrementAndGet());
         thread.setDaemon(true);
         return thread;
      });
      executor.allowCoreThreadTimeOut(true);
      return executor;
   }
}
