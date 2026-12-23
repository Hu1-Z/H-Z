package top.cnpcplus.respawn;

import java.util.UUID;
import net.minecraft.nbt.CompoundTag;

public final class RespawnTimer {
   public static final String KEY = "CNPCPlusRespawn";
   private final UUID owner;
   private final RespawnClock clock;
   private final long diedAt;
   private long due;
   private boolean gameClock;

   private RespawnTimer(UUID owner, RespawnClock clock, long diedAt, long due, boolean gameClock) {
      this.owner = owner;
      this.clock = clock;
      this.diedAt = diedAt;
      this.due = due;
      this.gameClock = gameClock;
   }

   public static RespawnTimer start(UUID owner, RespawnClock clock, long remainingMillis, boolean enabled, long wallNow) {
      long now = clock.now();
      return new RespawnTimer(owner, clock, now, enabled ? add(now, toTicks(remainingMillis)) : add(wallNow, Math.max(0L, remainingMillis)), enabled);
   }

   public static RespawnTimer read(CompoundTag root, UUID owner, RespawnClock clock, boolean enabled, long wallNow) {
      if (!root.contains("CNPCPlusRespawn", 10)) {
         return null;
      }

      CompoundTag tag = root.getCompound("CNPCPlusRespawn");
      if (tag.hasUUID("Owner")
         && tag.hasUUID("ClockId")
         && tag.contains("Due", 4)
         && tag.contains("DiedAt", 4)
         && tag.contains("Checkpoint", 4)
         && tag.contains("GameClock", 1)) {
         UUID clockId = tag.getUUID("ClockId");
         long died = tag.getLong("DiedAt");
         long checkpoint = tag.getLong("Checkpoint");
         long due = tag.getLong("Due");
         boolean game = tag.getBoolean("GameClock");
         if (died >= 0L && checkpoint >= died && due >= 0L && (!game || due >= died)) {
            if (owner.equals(tag.getUUID("Owner")) && clock.id().equals(clockId)) {
               clock.restoreFloor(clockId, checkpoint);
               RespawnTimer timer = new RespawnTimer(owner, clock, died, due, game);
               timer.useMode(enabled, clock.now(), wallNow);
               return timer;
            } else {
               return start(owner, clock, game ? toMillis(remaining(due, checkpoint)) : remaining(due, wallNow), enabled, wallNow);
            }
         } else {
            return null;
         }
      } else {
         return null;
      }
   }

   public RespawnTimer rebind(UUID currentOwner, RespawnClock currentClock, boolean enabled, long wallNow) {
      if (this.owner.equals(currentOwner) && this.clock.id().equals(currentClock.id())) {
         this.useMode(enabled, currentClock.now(), wallNow);
         return this;
      } else {
         return start(
            currentOwner, currentClock, this.gameClock ? toMillis(remaining(this.due, this.clock.now())) : remaining(this.due, wallNow), enabled, wallNow
         );
      }
   }

   public void useMode(boolean enabled, long tickNow, long wallNow) {
      if (enabled != this.gameClock) {
         this.due = enabled ? add(tickNow, toTicks(remaining(this.due, wallNow))) : add(wallNow, toMillis(remaining(this.due, tickNow)));
         this.gameClock = enabled;
      }
   }

   public boolean ready(long tickNow) {
      return this.gameClock && tickNow >= this.due;
   }

   public long wallDeadline() {
      return this.due;
   }

   public void write(CompoundTag root, long tickNow) {
      CompoundTag tag = new CompoundTag();
      tag.putUUID("Owner", this.owner);
      tag.putUUID("ClockId", this.clock.id());
      tag.putLong("DiedAt", this.diedAt);
      tag.putLong("Due", this.due);
      tag.putLong("Checkpoint", tickNow);
      tag.putBoolean("GameClock", this.gameClock);
      root.put("CNPCPlusRespawn", tag);
   }

   public static long remaining(long due, long now) {
      return due <= now ? 0L : due - now;
   }

   private static long add(long a, long b) {
      return b > Long.MAX_VALUE - a ? Long.MAX_VALUE : a + b;
   }

   private static long toTicks(long millis) {
      return millis <= 0L ? 0L : millis / 50L + (millis % 50L == 0L ? 0 : 1);
   }

   private static long toMillis(long ticks) {
      return ticks > 184467440737095516L ? Long.MAX_VALUE : ticks * 50L;
   }
}
