package com.raiiiden.fracturepoint.mixin.compat;

import com.raiiiden.fracturepoint.client.vision.ThermalRender;
import net.minecraft.client.renderer.MultiBufferSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(targets = "com.atsuishio.superbwarfare.client.renderer.entity.VehicleRenderer", remap = false)
public abstract class SuperbWarfareVehicleThermalMixin {
   @Unique
   private static final float VEHICLE_HEAT_SIGNATURE = 0.75F;

   @ModifyVariable(method = "render", at = @At("HEAD"), argsOnly = true)
   private MultiBufferSource fracturepoint$thermalVehicleBuffer(MultiBufferSource source) {
      return ThermalRender.heatBuffer(source, 0.75F);
   }

   @ModifyVariable(method = "render", at = @At("HEAD"), argsOnly = true)
   private int fracturepoint$thermalVehicleLight(int packedLight) {
      return ThermalRender.fullbrightWhenRendering(packedLight);
   }
}
