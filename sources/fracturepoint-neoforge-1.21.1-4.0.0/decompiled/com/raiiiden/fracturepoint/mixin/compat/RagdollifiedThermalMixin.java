package com.raiiiden.fracturepoint.mixin.compat;

import com.raiiiden.fracturepoint.client.vision.ThermalRender;
import net.minecraft.client.renderer.MultiBufferSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(targets = "com.raiiiden.ragdollified.client.ClientRagdollRenderer", remap = false)
public abstract class RagdollifiedThermalMixin {
   @Unique
   private static final float RAGDOLL_HEAT_SIGNATURE = 0.85F;

   @ModifyVariable(method = {"renderPlayerBody", "renderMobRagdoll"}, at = @At("HEAD"), argsOnly = true)
   private static MultiBufferSource fracturepoint$thermalRagdollBuffer(MultiBufferSource source) {
      return ThermalRender.heatBuffer(source, 0.85F);
   }

   @ModifyVariable(method = {"renderPlayerBody", "renderMobRagdoll"}, at = @At("HEAD"), argsOnly = true)
   private static int fracturepoint$thermalRagdollLight(int packedLight) {
      return ThermalRender.fullbrightWhenRendering(packedLight);
   }
}
