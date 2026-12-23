package com.cookiecraftmods.mdm.mixin;

import com.cookiecraftmods.mdm.placement.PrecisePlacement;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
public abstract class PlacedBedPositionModernMixin {
   @Inject(method = "setPosToBed(Lnet/minecraft/core/BlockPos;)Z", at = @At("RETURN"), remap = false)
   private void mdm$placedBedPosition(BlockPos pos, CallbackInfoReturnable<Boolean> callback) {
      if ((Boolean)callback.getReturnValue()) {
         LivingEntity sleeper = (LivingEntity)this;
         Vec3 offset = PrecisePlacement.offset(sleeper.level(), pos);
         sleeper.setPos(sleeper.getX() + offset.x, sleeper.getY() + offset.y, sleeper.getZ() + offset.z);
      }
   }
}
