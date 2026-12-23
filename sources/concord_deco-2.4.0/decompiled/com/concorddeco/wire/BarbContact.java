package com.concorddeco.wire;

import com.concorddeco.block.BrunoSpiralBlock;
import com.concorddeco.init.ModEffects;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingEvent.LivingJumpEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent.Post;

@EventBusSubscriber(modid = "concord_deco")
public final class BarbContact {
   private static final int EVERY = 5;
   private static final double TOUCH = 0.08;

   private BarbContact() {
   }

   @SubscribeEvent
   public static void onJump(LivingJumpEvent event) {
      LivingEntity entity = event.getEntity();
      if (entity.hasEffect(ModEffects.ENTANGLED.holder())) {
         Vec3 motion = entity.getDeltaMovement();
         entity.setDeltaMovement(motion.x * 0.2, Math.min(motion.y, 0.0), motion.z * 0.2);
      }
   }

   @SubscribeEvent
   public static void onLivingTick(Post event) {
      if (event.getEntity() instanceof LivingEntity entity) {
         if (!entity.level().isClientSide && entity.tickCount % 5 == 0 && Wire.catches(entity)) {
            boolean held = entity.hasEffect(ModEffects.ENTANGLED.holder());
            double reach = held ? 0.45 : 0.08;
            AABB touch = entity.getBoundingBox().inflate(reach, 0.0, reach);
            AABB pressed = entity.getBoundingBox().inflate(0.08, 0.0, 0.08);

            for (BlockPos pos : BlockPos.betweenClosed(
               Mth.floor(touch.minX), Mth.floor(touch.minY), Mth.floor(touch.minZ), Mth.floor(touch.maxX), Mth.floor(touch.maxY), Mth.floor(touch.maxZ)
            )) {
               if (entity.level().getBlockState(pos).getBlock() instanceof BrunoSpiralBlock && touch.intersects(new AABB(pos))) {
                  Wire.entangle(entity);
                  if (pressed.intersects(new AABB(pos))) {
                     entity.hurt(Wire.damage(entity.level()), 3.0F);
                  }

                  return;
               }
            }
         }
      }
   }
}
