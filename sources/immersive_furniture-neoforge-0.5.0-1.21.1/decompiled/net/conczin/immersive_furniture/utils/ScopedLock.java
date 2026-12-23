package net.conczin.immersive_furniture.utils;

import java.util.concurrent.locks.ReentrantLock;

public class ScopedLock extends ReentrantLock {
   public ScopedLock.Guard acquire() {
      this.lock();
      return this::unlock;
   }

   @FunctionalInterface
   public interface Guard extends AutoCloseable {
      @Override
      void close();
   }
}
