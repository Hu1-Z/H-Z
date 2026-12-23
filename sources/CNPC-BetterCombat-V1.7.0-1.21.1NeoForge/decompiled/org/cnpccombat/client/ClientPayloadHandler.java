package org.cnpccombat.client;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import org.cnpccombat.api.NpcAnimationAccess;
import org.cnpccombat.logic.AnimationGroupRegistry;
import org.cnpccombat.network.AnimGroupListPayload;
import org.cnpccombat.network.NpcAttackPayload;

@OnlyIn(Dist.CLIENT)
public final class ClientPayloadHandler {
   private ClientPayloadHandler() {
   }

   public static void handleNpcAttack(NpcAttackPayload payload) {
      Minecraft minecraft = Minecraft.getInstance();
      if (minecraft.level != null) {
         Entity entity = minecraft.level.getEntity(payload.entityId());
         if (entity instanceof NpcAnimationAccess animated) {
            animated.cnpc$playAttackAnimation(
               payload.animationId(), payload.offHand(), payload.twoHanded(), payload.length(), payload.animationUpswing(), payload.damageUpswing()
            );
            if (entity instanceof Mob mob) {
               NpcTrailParticles.schedule(mob, payload.offHand(), payload.animationId(), payload.length(), payload.damageUpswing());
            }
         }
      }
   }

   public static void handleAnimGroups(AnimGroupListPayload payload) {
      AnimationGroupRegistry.acceptFromServer(payload.groupIds(), payload.poses(), payload.twoHanded());
   }
}
