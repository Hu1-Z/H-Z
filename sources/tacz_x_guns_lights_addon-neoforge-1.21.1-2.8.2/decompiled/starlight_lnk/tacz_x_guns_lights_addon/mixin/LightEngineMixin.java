package starlight_lnk.tacz_x_guns_lights_addon.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.lighting.BlockLightEngine;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import starlight_lnk.tacz_x_guns_lights_addon.core.LightPositionRegistry;

@Mixin(BlockLightEngine.class)
public abstract class LightEngineMixin {
   @Inject(method = "getEmission(JLnet/minecraft/world/level/block/state/BlockState;)I", at = @At("HEAD"), cancellable = true)
   private void gunslights$injectEmission(long packedPos, BlockState state, CallbackInfoReturnable<Integer> cir) {
      if (Minecraft.getInstance().isSameThread()) {
         int dyn = LightPositionRegistry.getOrMinusOne(packedPos);
         if (dyn > 0) {
            cir.setReturnValue(dyn);
         }
      }
   }
}
