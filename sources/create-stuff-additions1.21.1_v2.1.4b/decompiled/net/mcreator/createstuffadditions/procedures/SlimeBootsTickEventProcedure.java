package net.mcreator.createstuffadditions.procedures;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.phys.Vec3;

public class SlimeBootsTickEventProcedure {
   public static void execute(LevelAccessor world, Entity entity) {
      if (entity != null) {
         if (entity.isShiftKeyDown()) {
            entity.getPersistentData().putDouble("slimeFalling", 0.0);
         } else {
            entity.fallDistance = 0.0F;
            if (!entity.onGround()) {
               entity.getPersistentData().putDouble("slimeFalling", entity.getDeltaMovement().y() * -1.0);
            }

            if (entity.onGround() && !entity.isShiftKeyDown() && entity.getPersistentData().getDouble("slimeFalling") > 0.25) {
               entity.setDeltaMovement(
                  new Vec3(entity.getDeltaMovement().x(), entity.getPersistentData().getDouble("slimeFalling") * 0.75, entity.getDeltaMovement().z())
               );
               if (world instanceof Level _level) {
                  if (!_level.isClientSide()) {
                     _level.playSound(
                        null,
                        BlockPos.containing(entity.getX(), entity.getY(), entity.getZ()),
                        (SoundEvent)BuiltInRegistries.SOUND_EVENT.get(ResourceLocation.parse("entity.slime.jump")),
                        SoundSource.NEUTRAL,
                        0.2F,
                        4.0F
                     );
                  } else {
                     _level.playLocalSound(
                        entity.getX(),
                        entity.getY(),
                        entity.getZ(),
                        (SoundEvent)BuiltInRegistries.SOUND_EVENT.get(ResourceLocation.parse("entity.slime.jump")),
                        SoundSource.NEUTRAL,
                        0.2F,
                        4.0F,
                        false
                     );
                  }
               }

               if (entity.isSprinting()) {
                  entity.setDeltaMovement(
                     new Vec3(
                        entity.getDeltaMovement().x() + entity.getLookAngle().x * entity.getPersistentData().getDouble("slimeFalling") * 0.75,
                        entity.getDeltaMovement().y(),
                        entity.getDeltaMovement().z() + entity.getLookAngle().z * entity.getPersistentData().getDouble("slimeFalling") * 0.75
                     )
                  );
               }
            }
         }
      }
   }
}
