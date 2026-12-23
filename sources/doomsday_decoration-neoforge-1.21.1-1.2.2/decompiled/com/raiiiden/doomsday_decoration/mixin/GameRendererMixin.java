package com.raiiiden.doomsday_decoration.mixin;

import com.raiiiden.doomsday_decoration.client.WholeBlockPick;
import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GameRenderer.class)
public class GameRendererMixin {
   @Inject(method = "pick(F)V", at = @At("TAIL"))
   private void doomsday$wholeBlock(float partial, CallbackInfo ci) {
      WholeBlockPick.pick(partial);
   }
}
