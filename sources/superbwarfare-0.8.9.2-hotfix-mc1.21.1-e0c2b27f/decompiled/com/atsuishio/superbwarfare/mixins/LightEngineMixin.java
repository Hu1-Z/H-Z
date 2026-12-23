package com.atsuishio.superbwarfare.mixins;

import com.atsuishio.superbwarfare.client.lighting.LightPositionRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.lighting.BlockLightEngine;
import net.minecraft.world.level.lighting.LightEngine;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LightEngine.class)
public abstract class LightEngineMixin {
   @Inject(method = "getLightValue(Lnet/minecraft/core/BlockPos;)I", at = @At("RETURN"), cancellable = true)
   private void sbw$injectDynamicLightRead(BlockPos pos, CallbackInfoReturnable<Integer> cir) {
      if (this instanceof BlockLightEngine) {
         if (!LightPositionRegistry.isEmpty()) {
            int sparkLevel = LightPositionRegistry.getLevel(pos.asLong());
            if (sparkLevel > 0) {
               if (cir.getReturnValueI() < sparkLevel) {
                  cir.setReturnValue(sparkLevel);
               }
            }
         }
      }
   }
}
