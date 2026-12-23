package bin.cnpcplus.mixin.gui;

import noppes.npcs.shared.client.gui.components.GuiTextArea;
import noppes.npcs.shared.client.gui.components.TextContainer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = GuiTextArea.class, remap = false)
public class MixinGuiTextAreaScrollDirection {
   @Shadow
   private int scrolledLine;
   @Shadow
   private TextContainer container;
   @Shadow
   public int height;

   @Inject(method = "mouseScrolled", at = @At("HEAD"), cancellable = true, require = 1)
   private void cnpcplus$useVerticalScroll(double mouseX, double mouseY, double scrollX, double scrollY, CallbackInfoReturnable<Boolean> cir) {
      double delta = scrollY != 0.0 ? scrollY : scrollX;
      if (delta != 0.0 && this.container != null && this.container.lineHeight > 0) {
         this.scrolledLine += delta > 0.0 ? -1 : 1;
         this.scrolledLine = Math.max(Math.min(this.scrolledLine, this.container.linesCount - this.height / this.container.lineHeight), 0);
         cir.setReturnValue(true);
      } else {
         cir.setReturnValue(true);
      }
   }
}
