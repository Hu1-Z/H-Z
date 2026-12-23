package net.geforcemods.securitycraft.api;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

public interface IViewActivated {
   default void checkView(Level level, BlockPos pos) {
      if (this.getViewCooldown() > 0) {
         this.setViewCooldown(this.getViewCooldown() - 1);
      } else {
         double maximumDistance = this.getMaximumDistance();

         for (LivingEntity entity : level.getEntitiesOfClass(
            LivingEntity.class,
            new AABB(pos).inflate(maximumDistance),
            e -> e.canBeSeenByAnyone() && !this.isConsideredInvisible(e) && (!this.activatedOnlyByPlayer() || e instanceof Player)
         )) {
            double eyeHeight = entity.getEyeHeight();
            Vec3 lookVec = new Vec3(
               entity.getX() + entity.getLookAngle().x * maximumDistance,
               eyeHeight + entity.getY() + entity.getLookAngle().y * maximumDistance,
               entity.getZ() + entity.getLookAngle().z * maximumDistance
            );
            BlockHitResult hitResult = level.clip(
               new ClipContext(new Vec3(entity.getX(), entity.getY() + entity.getEyeHeight(), entity.getZ()), lookVec, Block.OUTLINE, Fluid.NONE, entity)
            );
            if (hitResult != null
               && hitResult.getBlockPos().getX() == pos.getX()
               && hitResult.getBlockPos().getY() == pos.getY()
               && hitResult.getBlockPos().getZ() == pos.getZ()
               && this.onEntityViewed(entity, hitResult)) {
               this.setViewCooldown(this.getDefaultViewCooldown());
            }
         }
      }
   }

   default int getDefaultViewCooldown() {
      return 30;
   }

   int getViewCooldown();

   void setViewCooldown(int var1);

   boolean onEntityViewed(LivingEntity var1, BlockHitResult var2);

   default boolean activatedOnlyByPlayer() {
      return true;
   }

   double getMaximumDistance();

   boolean isConsideredInvisible(LivingEntity var1);
}
