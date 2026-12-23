package dev.fieldmed.client;

import java.util.HashSet;
import java.util.Set;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.npc.Villager;
import net.neoforged.neoforge.client.event.RenderLivingEvent.Post;
import net.neoforged.neoforge.client.event.RenderLivingEvent.Pre;

final class HealingVillagerPose {
   private static final Set<LivingEntity> CROUCHING = new HashSet<>();

   private HealingVillagerPose() {
   }

   static void before(Pre<?, ?> var0) {
      LivingEntity var1 = var0.getEntity();
      if (var1 instanceof Villager
         && var1.getPose() == Pose.CROUCHING
         && var1.hasCustomName()
         && "fieldmed_healing_actor".equals(var1.getCustomName().getString())
         && CROUCHING.add(var1)) {
         var0.getPoseStack().pushPose();
         var0.getPoseStack().scale(1.0F, 0.83F, 1.0F);
      }
   }

   static void after(Post<?, ?> var0) {
      if (CROUCHING.remove(var0.getEntity())) {
         var0.getPoseStack().popPose();
      }
   }
}
