package snownee.kiwi.mixin.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.LoadingOverlay;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import snownee.kiwi.KiwiClientConfig;

@Mixin(LoadingOverlay.class)
public class LoadingOverlayMixin {
   @Shadow
   private long fadeOutStart;

   @Inject(method = "render", at = @At("TAIL"))
   private void kiwi$render(GuiGraphics guiGraphics, int i, int j, float f, CallbackInfo ci) {
      if (KiwiClientConfig.loadingOverlayNoFade && this.fadeOutStart > 0L) {
         this.fadeOutStart = 0L;
      }
   }
}
