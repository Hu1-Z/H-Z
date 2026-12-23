package com.raiiiden.fracturepoint.mixin.client;

import com.raiiiden.fracturepoint.client.vision.ThermalRender;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(PlayerRenderer.class)
public abstract class PlayerRendererMixin {
   @Unique
   private static final float PLAYER_HEAT_SIGNATURE = 0.85F;

   @ModifyVariable(method = {"renderRightHand", "renderLeftHand"}, at = @At("HEAD"), argsOnly = true)
   private MultiBufferSource fracturepoint$thermalFirstPersonArm(MultiBufferSource source) {
      return ThermalRender.heatBuffer(source, 0.85F);
   }
}
