package com.concorddeco.compat.mixin;

import com.concorddeco.client.handheld.HandheldPose;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HumanoidModel.class)
public abstract class HumanoidModelMixin {
   @Inject(method = "setupAttackAnimation", at = @At("HEAD"), cancellable = true)
   private void concordDeco$poseHandheld(LivingEntity entity, float ageInTicks, CallbackInfo callback) {
      if (HandheldPose.afterArms((HumanoidModel<?>)this, entity)) {
         callback.cancel();
      }
   }
}
