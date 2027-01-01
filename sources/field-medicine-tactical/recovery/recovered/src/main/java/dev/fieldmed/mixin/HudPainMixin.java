package dev.fieldmed.mixin;

import dev.fieldmed.client.FieldMedicineClient;
import net.minecraft.client.gui.GuiGraphics;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import tailorworks.betterbloodoverlay_1_20_1.HudBloodOverlay;

@Mixin(
   value = {HudBloodOverlay.class},
   remap = false
)
abstract class HudPainMixin {
   @Inject(
      method = {"vignette"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void fieldmed$hidePain(GuiGraphics var0, int var1, int var2, int var3, float var4, float var5, int var6, CallbackInfo var7) {
      // BBO 3.0.1 uses 0x080808 for shock and 0x6a0000 for the wound/pain edge.
      // Keep the splats and all world blood; suppress only these edge overlays.
      if ((var6 == 526344 || var6 == 6946816) && FieldMedicineClient.painSuppressed()) {
         var7.cancel();
      }
   }
}
