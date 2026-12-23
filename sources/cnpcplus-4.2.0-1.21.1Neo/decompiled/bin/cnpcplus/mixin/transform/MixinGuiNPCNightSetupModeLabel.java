package bin.cnpcplus.mixin.transform;

import bin.cnpcplus.transform.GuiOutlinedLabel;
import bin.cnpcplus.transform.TransformEditModeStore;
import noppes.npcs.client.gui.advanced.GuiNPCNightSetup;
import noppes.npcs.controllers.data.DataTransform;
import noppes.npcs.shared.client.gui.components.GuiButtonNop;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = GuiNPCNightSetup.class, remap = false)
public class MixinGuiNPCNightSetupModeLabel {
   @Shadow
   private DataTransform data;
   private static final int CNPCPLUS_LABEL_ID = 50;

   @Inject(method = "init", at = @At("TAIL"))
   private void cnpcplus$addModeTitle(CallbackInfo ci) {
      if (this.data != null && this.data.editingModus) {
         GuiNPCNightSetup self = (GuiNPCNightSetup)this;
         boolean night = TransformEditModeStore.isNight();
         String key = night ? "cnpcplus.transform.editingnight" : "cnpcplus.transform.editingday";
         self.addLabel(new GuiOutlinedLabel(50, key, self.guiLeft + 170, self.guiTop + 80, night ? 6740479 : 16766720));
      }
   }

   @Inject(method = "buttonEvent", at = @At("TAIL"))
   private void cnpcplus$trackMode(GuiButtonNop guibutton, CallbackInfo ci) {
      if (guibutton != null) {
         if (guibutton.id == 11) {
            TransformEditModeStore.setNight(false);
         } else {
            if (guibutton.id != 12) {
               return;
            }

            TransformEditModeStore.setNight(true);
         }

         ((GuiNPCNightSetup)this).init();
      }
   }
}
