package dev.rilith.swinginglanterns.physics;

public final class LanternHandHitQueue {
   public static final long WINDOW_MS = 250L;
   private static final int CAPACITY = 8;
   private static final BoundedRecentEventQueue<LanternHandHitQueue.PendingHandHit> PENDING = new BoundedRecentEventQueue<>(
      8, LanternHandHitQueue.PendingHandHit::stampMs
   );
   private static volatile boolean pending;

   private LanternHandHitQueue() {
   }

   public static boolean mayHavePending() {
      return pending;
   }

   public static void offer(
      int posX, int posY, int posZ, double hitX, double hitY, double hitZ, double sourceX, double sourceEyeY, double sourceZ, int knockbackLevel, long nowMs
   ) {
      offer(posX, posY, posZ, hitX, hitY, hitZ, sourceX, sourceEyeY, sourceZ, knockbackLevel, nowMs, false);
   }

   public static synchronized void offer(
      int posX,
      int posY,
      int posZ,
      double hitX,
      double hitY,
      double hitZ,
      double sourceX,
      double sourceEyeY,
      double sourceZ,
      int knockbackLevel,
      long nowMs,
      boolean local
   ) {
      LanternHandHitQueue.PendingHandHit hit = new LanternHandHitQueue.PendingHandHit(
         posX, posY, posZ, hitX, hitY, hitZ, sourceX, sourceEyeY, sourceZ, knockbackLevel, nowMs, local
      );
      PENDING.offerIfNotDuplicate(
         hit,
         (existing, candidate) -> existing.stampMs() == candidate.stampMs()
            && existing.posX() == candidate.posX()
            && existing.posY() == candidate.posY()
            && existing.posZ() == candidate.posZ()
            && existing.sourceX() == candidate.sourceX()
            && existing.sourceEyeY() == candidate.sourceEyeY()
            && existing.sourceZ() == candidate.sourceZ()
      );
      PENDING.prune(nowMs, 250L);
      pending = !PENDING.isEmpty();
   }

   public static synchronized LanternHandHitQueue.PendingHandHit take(int posX, int posY, int posZ, int chainCount, long nowMs) {
      LanternHandHitQueue.PendingHandHit hit = PENDING.isEmpty()
         ? null
         : PENDING.takeNewestMatching(
            nowMs,
            250L,
            candidate -> candidate.posX() == posX
               && candidate.posZ() == posZ
               && LanternAssemblyMapping.linkForTargetBlockY(posY, chainCount, candidate.posY()) != Integer.MIN_VALUE
         );
      pending = !PENDING.isEmpty();
      return hit;
   }

   public static synchronized void clear() {
      PENDING.clear();
      pending = false;
   }

   public record PendingHandHit(
      int posX,
      int posY,
      int posZ,
      double hitX,
      double hitY,
      double hitZ,
      double sourceX,
      double sourceEyeY,
      double sourceZ,
      int knockbackLevel,
      long stampMs,
      boolean local
   ) {
   }
}
