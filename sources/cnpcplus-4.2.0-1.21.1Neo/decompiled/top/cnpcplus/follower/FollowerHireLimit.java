package top.cnpcplus.follower;

import bin.cnpcplus.config.CnpcPlusConfig;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import noppes.npcs.entity.EntityNPCInterface;
import noppes.npcs.roles.RoleFollower;
import top.cnpcplus.accessor.RoleFollowerOwnerAccess;
import top.cnpcplus.config.ServerConfigAccess;

public final class FollowerHireLimit {
   private static final int DEFAULT_MAX_HIRED = 30;

   private FollowerHireLimit() {
   }

   public static boolean blockIfAtLimit(RoleFollower role, ServerPlayer player) {
      if (role == null || player == null || player.server == null) {
         return false;
      }

      if (role.hasOwner()) {
         return false;
      }

      int max = ServerConfigAccess.integer(CnpcPlusConfig.MAX_HIRED_NPCS, 30);
      if (max <= 0) {
         return false;
      }

      if (countOwned(player) < max) {
         return false;
      }

      FollowerMessages.say(role, player, FollowerMessages.get(role).limit());
      return true;
   }

   private static int countOwned(ServerPlayer player) {
      int count = 0;
      String owner = player.getStringUUID();

      for (ServerLevel level : player.server.getAllLevels()) {
         for (Entity entity : level.getAllEntities()) {
            if (entity instanceof EntityNPCInterface npc
               && npc.role instanceof RoleFollower follower
               && follower.hasOwner()
               && follower instanceof RoleFollowerOwnerAccess access
               && owner.equals(access.cnpcplus$getOwnerUUID())) {
               count++;
            }
         }
      }

      return count;
   }
}
