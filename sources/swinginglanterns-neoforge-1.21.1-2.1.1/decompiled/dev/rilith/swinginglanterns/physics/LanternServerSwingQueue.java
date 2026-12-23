package dev.rilith.swinginglanterns.physics;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Predicate;

public final class LanternServerSwingQueue {
   public static final long WINDOW_MS = 1000L;
   public static final long LOCAL_DEDUP_MS = 500L;
   public static final long HAND_HIT_DEDUP_MS = 250L;
   public static final int HELD_LEAN_INTERVAL_TICKS = 10;
   public static final int COLLIDING_EVENT = 2;
   public static final int SWING_EVENT = 1;
   private static final int CAPACITY = 16;
   private static final int MAX_CONTACTS = 512;
   private static final long STALE_CONTACT_TICKS = 200L;
   private static final int[] TOWARD_X = new int[]{0, 0, 0, 0, 1, -1};
   private static final int[] TOWARD_Z = new int[]{0, 0, 1, -1, 0, 0};
   private static final BoundedRecentEventQueue<LanternServerSwingQueue.Swing> PENDING = new BoundedRecentEventQueue<>(
      16, LanternServerSwingQueue.Swing::stampMs
   );
   private static final Map<Long, LanternServerSwingQueue.Contact> CONTACTS = new HashMap<>();

   private LanternServerSwingQueue() {
   }

   public static synchronized void onCollidingFlag(long posKey, boolean colliding, long gameTime) {
      if (!colliding) {
         CONTACTS.remove(posKey);
      } else {
         LanternServerSwingQueue.Contact contact = liveContact(posKey, gameTime);
         if (contact == null) {
            contact = startContact(posKey, gameTime);
         }

         contact.lastSeenTick = gameTime;
      }
   }

   public static synchronized void onSwingDirection(long posKey, int data3d, long nowMs, long gameTime) {
      if (data3d >= 0 && data3d < TOWARD_X.length && (TOWARD_X[data3d] != 0 || TOWARD_Z[data3d] != 0)) {
         LanternServerSwingQueue.Contact contact = liveContact(posKey, gameTime);
         LanternServerSwingQueue.Kind kind;
         if (contact == null) {
            kind = LanternServerSwingQueue.Kind.SWING;
         } else if (contact.bonkArmed) {
            contact.bonkArmed = false;
            contact.lastLeanTick = gameTime;
            kind = LanternServerSwingQueue.Kind.BONK;
         } else {
            if (gameTime - contact.lastLeanTick < 10L) {
               return;
            }

            contact.lastLeanTick = gameTime;
            kind = LanternServerSwingQueue.Kind.LEAN;
         }

         if (contact != null) {
            contact.lastSeenTick = gameTime;
         }

         LanternServerSwingQueue.Swing swing = new LanternServerSwingQueue.Swing(posKey, TOWARD_X[data3d], TOWARD_Z[data3d], kind, nowMs);
         PENDING.offerIfNotDuplicate(swing, LanternServerSwingQueue.Swing::equals);
         PENDING.prune(nowMs, 1000L);
      }
   }

   public static synchronized boolean hasPending(long posKey) {
      return !PENDING.isEmpty() && PENDING.anyMatching(sameLantern(posKey));
   }

   public static synchronized LanternServerSwingQueue.Swing take(long posKey, long nowMs) {
      if (PENDING.isEmpty()) {
         return null;
      }

      Predicate<LanternServerSwingQueue.Swing> sameLantern = sameLantern(posKey);
      LanternServerSwingQueue.Swing newest = null;

      LanternServerSwingQueue.Swing swing;
      while ((swing = PENDING.takeNewestMatching(nowMs, 1000L, sameLantern)) != null) {
         if (newest == null) {
            newest = swing;
         }
      }

      return newest;
   }

   public static boolean isRecent(long stampMs, long nowMs, long windowMs) {
      return stampMs != Long.MIN_VALUE && nowMs - stampMs < windowMs;
   }

   public static synchronized void clear() {
      PENDING.clear();
      CONTACTS.clear();
   }

   private static Predicate<LanternServerSwingQueue.Swing> sameLantern(long posKey) {
      return swing -> swing.posKey() == posKey;
   }

   private static LanternServerSwingQueue.Contact liveContact(long posKey, long gameTime) {
      LanternServerSwingQueue.Contact contact = CONTACTS.get(posKey);
      if (contact == null) {
         return null;
      }

      long age = gameTime - contact.lastSeenTick;
      if (age >= 0L && age <= 200L) {
         return contact;
      }

      CONTACTS.remove(posKey);
      return null;
   }

   private static LanternServerSwingQueue.Contact startContact(long posKey, long gameTime) {
      if (CONTACTS.size() >= 512) {
         CONTACTS.values().removeIf(contactx -> {
            long age = gameTime - contactx.lastSeenTick;
            return age < 0L || age > 200L;
         });
         if (CONTACTS.size() >= 512) {
            CONTACTS.clear();
         }
      }

      LanternServerSwingQueue.Contact contact = new LanternServerSwingQueue.Contact();
      CONTACTS.put(posKey, contact);
      return contact;
   }

   private static final class Contact {
      private boolean bonkArmed = true;
      private long lastLeanTick;
      private long lastSeenTick;
   }

   public enum Kind {
      SWING(0.6),
      BONK(0.6),
      LEAN(0.21);

      private final double impulseFraction;

      Kind(double impulseFraction) {
         this.impulseFraction = impulseFraction;
      }

      public double impulseFraction() {
         return this.impulseFraction;
      }
   }

   public record Swing(long posKey, int towardX, int towardZ, LanternServerSwingQueue.Kind kind, long stampMs) {
   }
}
