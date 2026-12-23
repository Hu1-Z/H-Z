package com.euphoriapatches.euphoria_patcher.logging;

import java.util.LinkedHashMap;

public class LogMessageQueue {
   private final LinkedHashMap<String, LogMessage> map;
   private final int maxSize;
   private static final long SPAM_TIME_WINDOW_MS = 300L;

   public LogMessageQueue(int maxSize) {
      this.maxSize = maxSize;
      this.map = new LinkedHashMap<>(maxSize, 0.75F, false);
   }

   public synchronized int getOccurrenceCount(LogMessage message) {
      long now = System.currentTimeMillis();
      LogMessage existing = this.map.get(message.getMessage());
      if (existing != null) {
         if (now - existing.getTimestamp() <= 300L) {
            existing.incrementOccurrenceCount();
            existing.refreshTimestamp();
            return existing.getOccurrenceCount();
         }

         this.map.remove(message.getMessage());
      }

      return -1;
   }

   public synchronized void add(LogMessage message) {
      this.evictExpired();
      if (this.map.size() >= this.maxSize) {
         this.map.remove(this.map.keySet().iterator().next());
      }

      this.map.put(message.getMessage(), message);
   }

   private void evictExpired() {
      long now = System.currentTimeMillis();
      this.map.entrySet().removeIf(entry -> now - entry.getValue().getTimestamp() > 300L);
   }
}
