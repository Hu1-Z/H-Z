package bin.cnpcplus.bard;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;
import noppes.npcs.client.controllers.MusicController;
import noppes.npcs.entity.EntityNPCInterface;
import noppes.npcs.roles.JobBard;

public final class BardRangeGuard {
   private static volatile String loopSong = "";
   private static volatile boolean loopStreamer = true;
   private static volatile boolean loopEnabled = false;
   private static volatile int loopMaxRange = 64;
   private static volatile double loopX = 0.0;
   private static volatile double loopY = 0.0;
   private static volatile double loopZ = 0.0;

   private BardRangeGuard() {
   }

   public static void remember(JobBard bard, String song) {
      if (bard != null && song != null && !song.isEmpty()) {
         EntityNPCInterface npc = bard.npc;
         loopSong = song;
         loopStreamer = bard.isStreamer;
         loopEnabled = bard.isLooping;
         loopMaxRange = bard.maxRange;
         if (npc != null) {
            loopX = npc.getX();
            loopY = npc.getY();
            loopZ = npc.getZ();
         }
      } else {
         forget();
      }
   }

   public static void forget() {
      loopSong = "";
      loopEnabled = false;
   }

   private static JobBard bardOf(MusicController c) {
      if (c != null && c.playing != null) {
         if (c.playingEntity instanceof EntityNPCInterface npc) {
            return npc.job instanceof JobBard bard ? bard : null;
         } else {
            return null;
         }
      } else {
         return null;
      }
   }

   private static boolean playerInRange(JobBard bard) {
      EntityNPCInterface npc = bard.npc;
      if (npc == null) {
         return false;
      }

      Player player = Minecraft.getInstance().player;
      return player == null
         ? false
         : npc.level().getEntitiesOfClass(Player.class, npc.getBoundingBox().inflate(bard.maxRange, bard.maxRange / 2.0, bard.maxRange)).contains(player);
   }

   private static boolean playerInRememberedRange() {
      Player player = Minecraft.getInstance().player;
      if (player == null) {
         return false;
      }

      double dx = Math.abs(player.getX() - loopX);
      double dy = Math.abs(player.getY() - loopY);
      double dz = Math.abs(player.getZ() - loopZ);
      return dx <= loopMaxRange && dz <= loopMaxRange && dy <= loopMaxRange / 2.0;
   }

   public static boolean shouldStop(MusicController c) {
      JobBard bard = bardOf(c);
      if (bard == null) {
         return false;
      } else if (bard.npc.isDeadOrDying() || bard.npc.isKilled()) {
         return true;
      } else if (!bard.hasOffRange) {
         return false;
      } else {
         return bard.isLooping ? false : !playerInRange(bard);
      }
   }

   public static String shouldRestart(boolean active) {
      if (active) {
         return null;
      } else if (!loopEnabled) {
         return null;
      } else {
         String song = loopSong;
         if (song.isEmpty()) {
            return null;
         } else {
            return playerInRememberedRange() ? null : song;
         }
      }
   }

   public static boolean isRestartStreamer() {
      return loopStreamer;
   }
}
