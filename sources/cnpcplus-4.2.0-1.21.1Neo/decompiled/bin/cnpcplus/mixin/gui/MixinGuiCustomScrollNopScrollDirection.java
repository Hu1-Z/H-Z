package bin.cnpcplus.mixin.gui;

import noppes.npcs.shared.client.gui.components.GuiCustomScrollNop;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = GuiCustomScrollNop.class, remap = false)
public class MixinGuiCustomScrollNopScrollDirection {
   @Shadow
   private int scrollY;
   @Shadow
   private int maxScrollY;
   @Shadow
   private boolean mouseInList;

   @Inject(method = "mouseScrolled", at = @At("HEAD"), cancellable = true, require = 1)
   private void cnpcplus$useVerticalScroll(double mouseX, double mouseY, double scrollX, double scrollY, CallbackInfoReturnable<Boolean> cir) {
      if (!this.mouseInList) {
         cir.setReturnValue(false);
      } else {
         double delta = scrollY != 0.0 ? scrollY : scrollX;
         if (delta == 0.0) {
            cir.setReturnValue(false);
         } else {
            this.scrollY += delta > 0.0 ? -14 : 14;
            if (this.scrollY > this.maxScrollY) {
               this.scrollY = this.maxScrollY;
            }

            if (this.scrollY < 0) {
               this.scrollY = 0;
            }

            cir.setReturnValue(true);
         }
      }
   }
}
