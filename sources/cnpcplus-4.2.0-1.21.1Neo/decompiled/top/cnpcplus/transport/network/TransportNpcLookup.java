package top.cnpcplus.transport.network;

import java.util.HashSet;
import java.util.Set;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import noppes.npcs.CustomNpcsPermissions;
import noppes.npcs.NoppesUtilServer;
import noppes.npcs.controllers.data.TransportLocation;
import noppes.npcs.entity.EntityNPCInterface;
import noppes.npcs.roles.RoleTransporter;

public final class TransportNpcLookup {
   private TransportNpcLookup() {
   }

   public static boolean canEdit(ServerPlayer player, EntityNPCInterface npc) {
      return npc != null && NoppesUtilServer.getEditingNpc(player) == npc && CustomNpcsPermissions.hasPermission(player, CustomNpcsPermissions.NPC_ADVANCED);
   }

   public static EntityNPCInterface find(ServerPlayer player, int npcId) {
      if (player != null && player.level() != null) {
         if (player.level() instanceof ServerLevel sl) {
            for (Entity e : sl.getAllEntities()) {
               if (e instanceof EntityNPCInterface n && n.getId() == npcId) {
                  return n;
               }
            }
         }

         for (EntityNPCInterface e : player.level().getEntitiesOfClass(EntityNPCInterface.class, player.getBoundingBox().inflate(32.0, 32.0, 32.0))) {
            if (e.getId() == npcId) {
               return e;
            }
         }

         return null;
      } else {
         return null;
      }
   }

   public static Set<Integer> liveTransportIds(ServerPlayer player) {
      Set<Integer> ids = new HashSet<>();
      if (player != null && player.server != null) {
         for (ServerLevel lvl : player.server.getAllLevels()) {
            for (Entity e : lvl.getAllEntities()) {
               if (e instanceof EntityNPCInterface n && n.role != null && n.role.getType() == 4) {
                  RoleTransporter role = (RoleTransporter)n.role;
                  TransportLocation loc = role.getLocation();
                  if (loc != null) {
                     ids.add(loc.id);
                  }
               }
            }
         }

         return ids;
      } else {
         return ids;
      }
   }
}
