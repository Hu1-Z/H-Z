package com.atsuishio.superbwarfare.tools

public class MillisTimer {
   public final var startTime: Long
      internal set

   private final var started: Boolean

   public fun start() {
      if (!this.started) {
         this.started = true
         this.startTime = System.currentTimeMillis()
      }
   }

   public fun started(): Boolean {
      return this.started
   }

   public fun stop() {
      this.started = false
   }

   public final var progress: Long
      public final get() {
         return if (!this.started) 0L else System.currentTimeMillis() - this.startTime
      }

      public final set(progress) {
         this.startTime = System.currentTimeMillis() - progress
      }

}
