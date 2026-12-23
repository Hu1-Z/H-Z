package dev.rilith.swinginglanterns.physics;

public final class LanternRemoteSwingCooldown {
   public static final long COOLDOWN_MS = 250L;
   private static final int CAPACITY = 16;
   private static final int[] ENTITY_IDS = new int[16];
   private static final int[] POS_X = new int[16];
   private static final int[] POS_Y = new int[16];
   private static final int[] POS_Z = new int[16];
   private static final long[] STAMPS = new long[16];
   private static int nextSlot;

   private LanternRemoteSwingCooldown() {
   }

   public static synchronized boolean allow(int entityId, int posX, int posY, int posZ, long nowMs) {
      for (int slot = 0; slot < 16; slot++) {
         if (STAMPS[slot] != Long.MIN_VALUE && ENTITY_IDS[slot] == entityId && POS_X[slot] == posX && POS_Y[slot] == posY && POS_Z[slot] == posZ) {
            long age = nowMs - STAMPS[slot];
            if (age >= 0L && age < 250L) {
               return false;
            }

            STAMPS[slot] = nowMs;
            return true;
         }
      }

      record(entityId, posX, posY, posZ, nowMs);
      return true;
   }

   public static synchronized void clear() {
      for (int slot = 0; slot < 16; slot++) {
         STAMPS[slot] = Long.MIN_VALUE;
         ENTITY_IDS[slot] = 0;
         POS_X[slot] = 0;
         POS_Y[slot] = 0;
         POS_Z[slot] = 0;
      }

      nextSlot = 0;
   }

   private static void record(int entityId, int posX, int posY, int posZ, long nowMs) {
      int slot = nextSlot;
      nextSlot = (nextSlot + 1) % 16;
      ENTITY_IDS[slot] = entityId;
      POS_X[slot] = posX;
      POS_Y[slot] = posY;
      POS_Z[slot] = posZ;
      STAMPS[slot] = nowMs;
   }

   static {
      clear();
   }
}
