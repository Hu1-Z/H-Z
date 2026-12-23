package bincnpc.gun.compat.superb;

import java.util.Objects;
import java.util.UUID;

public final class BocekDrawState {
   public static final int FULL_DRAW_TICKS = 14;
   private final UUID target;
   private final long revision;
   private final long weaponEpoch;
   private long observedTick;
   private int ticks;
   private boolean cancelled;
   private boolean releasing;

   public BocekDrawState(long now, UUID target, long revision, long weaponEpoch) {
      this.observedTick = now;
      this.target = Objects.requireNonNull(target);
      this.revision = revision;
      this.weaponEpoch = weaponEpoch;
   }

   public boolean matches(UUID target, long revision, long weaponEpoch) {
      return !this.cancelled && this.target.equals(target) && this.revision == revision && this.weaponEpoch == weaponEpoch;
   }

   public boolean advance(long now, UUID target, long revision, long weaponEpoch, boolean allowed) {
      return this.observe(now, target, revision, weaponEpoch, allowed, true);
   }

   public boolean pause(long now, UUID target, long revision, long weaponEpoch, boolean allowed) {
      return this.observe(now, target, revision, weaponEpoch, allowed, false);
   }

   private boolean observe(long now, UUID target, long revision, long weaponEpoch, boolean allowed, boolean charging) {
      if (!this.cancelled && !this.releasing) {
         if (allowed && this.matches(target, revision, weaponEpoch) && now >= this.observedTick && now - this.observedTick <= 1L) {
            if (now != this.observedTick) {
               if (charging) {
                  this.ticks = Math.min(14, this.ticks + 1);
               }

               this.observedTick = now;
            }

            return true;
         } else {
            this.cancel();
            return false;
         }
      } else {
         return false;
      }
   }

   public boolean release(long now) {
      if (!this.cancelled && !this.releasing && this.observedTick == now && this.ticks >= 14) {
         this.releasing = true;
         return true;
      } else {
         return false;
      }
   }

   public boolean releasing() {
      return !this.cancelled && this.releasing;
   }

   public void cancel() {
      this.cancelled = true;
      this.ticks = 0;
   }
}
