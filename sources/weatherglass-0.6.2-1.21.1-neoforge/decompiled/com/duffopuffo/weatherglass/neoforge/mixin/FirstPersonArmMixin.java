package com.duffopuffo.weatherglass.neoforge.mixin;

import com.duffopuffo.weatherglass.client.WipeSway;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.entity.HumanoidArm;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemInHandRenderer.class)
abstract class FirstPersonArmMixin {
   @Inject(method = "renderPlayerArm", at = @At("HEAD"))
   private void weatherglass$wipe(
      PoseStack poseStack, MultiBufferSource buffers, int light, float inverseArmHeight, float attackValue, HumanoidArm arm, CallbackInfo ci
   ) {
      if (arm == Minecraft.getInstance().options.mainHand().get()) {
         float[] offset = WipeSway.offset();
         if (offset != null) {
            poseStack.translate(arm == HumanoidArm.RIGHT ? offset[0] : -offset[0], offset[1], offset[2]);
         }
      }
   }
}
