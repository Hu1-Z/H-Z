package com.tacz.guns.util;

import com.tacz.guns.compat.sable.SableCompat;
import com.tacz.guns.config.common.AmmoConfig;
import com.tacz.guns.util.block.ProjectileExplosion;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.game.ClientboundExplodePacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Explosion.BlockInteraction;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.EventHooks;

public class ExplodeUtil {
   public static void createExplosion(Entity owner, Entity exploder, float damage, float radius, boolean knockback, boolean destroy, Vec3 hitPos) {
      if (Float.isFinite(radius) && !(radius <= 0.0F)) {
         if (exploder.level() instanceof ServerLevel level) {
            Vec3 var12 = SableCompat.toWorldPosition(level, hitPos);
            BlockInteraction mode;
            if (destroy) {
               mode = BlockInteraction.DESTROY;
            } else {
               mode = BlockInteraction.KEEP;
            }

            ProjectileExplosion explosion = new ProjectileExplosion(
               level, owner, exploder, null, null, var12.x(), var12.y(), var12.z(), damage, radius, knockback, mode
            );
            if (!EventHooks.onExplosionStart(level, explosion)) {
               explosion.explode();
               explosion.finalizeExplosion(true);
               if (mode == BlockInteraction.KEEP) {
                  explosion.clearToBlow();
               }

               List<BlockPos> packetBlocks = getPacketBlocks(explosion.getToBlow(), var12);
               level.players()
                  .stream()
                  .filter(player -> Mth.sqrt((float)player.distanceToSqr(var12)) < ((Integer)AmmoConfig.EXPLOSIVE_AMMO_VISIBLE_DISTANCE.get()).intValue())
                  .forEach(
                     player -> {
                        ClientboundExplodePacket packet = new ClientboundExplodePacket(
                           var12.x(),
                           var12.y(),
                           var12.z(),
                           radius,
                           packetBlocks,
                           (Vec3)explosion.getHitPlayers().get(player),
                           mode,
                           explosion.getSmallExplosionParticles(),
                           explosion.getLargeExplosionParticles(),
                           explosion.getExplosionSound()
                        );
                        player.connection.send(packet);
                     }
                  );
            }
         }
      }
   }

   static List<BlockPos> getPacketBlocks(List<BlockPos> blocks, Vec3 position) {
      BlockPos origin = BlockPos.containing(position);
      return blocks.stream().filter(pos -> {
         long dx = (long)pos.getX() - origin.getX();
         long dy = (long)pos.getY() - origin.getY();
         long dz = (long)pos.getZ() - origin.getZ();
         return dx >= -128L && dx <= 127L && dy >= -128L && dy <= 127L && dz >= -128L && dz <= 127L;
      }).toList();
   }
}
