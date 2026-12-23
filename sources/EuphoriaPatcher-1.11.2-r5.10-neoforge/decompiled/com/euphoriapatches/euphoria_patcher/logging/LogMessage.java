package com.euphoriapatches.euphoria_patcher.logging;

public class LogMessage {
   private final String message;
   private long timestamp;
   private int occurrenceCount;

   public LogMessage(String message) {
      this.message = message;
      this.timestamp = System.currentTimeMillis();
      this.occurrenceCount = 1;
   }

   public String getMessage() {
      return this.message;
   }

   public long getTimestamp() {
      return this.timestamp;
   }

   public int getOccurrenceCount() {
      return this.occurrenceCount;
   }

   public void incrementOccurrenceCount() {
      this.occurrenceCount++;
   }

   public void refreshTimestamp() {
      this.timestamp = System.currentTimeMillis();
   }

   @Override
   public boolean equals(Object o) {
      if (this == o) {
         return true;
      } else {
         return o != null && this.getClass() == o.getClass() ? this.message.equals(((LogMessage)o).message) : false;
      }
   }

   @Override
   public int hashCode() {
      return this.message.hashCode();
   }
}
