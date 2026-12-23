package org.admany.quantified.core.common.async.task;

public enum PriorityTaskType {
   FOREGROUND(true, 1.0),
   BACKGROUND(true, 0.75),
   NOISE(false, 0.5),
   BUILDING(true, 0.9),
   CACHE(true, 0.8),
   OTHER(false, 0.6);

   private final boolean requiresThreadSafe;
   private final double defaultScore;

   PriorityTaskType(boolean requiresThreadSafe, double defaultScore) {
      this.requiresThreadSafe = requiresThreadSafe;
      this.defaultScore = defaultScore;
   }

   public boolean requiresThreadSafe() {
      return this.requiresThreadSafe;
   }

   public double defaultScore() {
      return this.defaultScore;
   }

   public double sanitiseScore(double score) {
      if (!Double.isFinite(score)) {
         return this.defaultScore;
      }

      double clamped = Math.max(0.0, Math.min(10.0, score));
      return clamped == score ? score : clamped;
   }
}
