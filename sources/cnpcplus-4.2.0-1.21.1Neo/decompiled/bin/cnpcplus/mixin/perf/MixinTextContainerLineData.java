package bin.cnpcplus.mixin.perf;

import bin.cnpcplus.perf.client.HighlightVersion;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@OnlyIn(Dist.CLIENT)
@Mixin(targets = "noppes.npcs.shared.client.gui.components.TextContainer$LineData", remap = false)
public abstract class MixinTextContainerLineData {
   @Unique
   private String cnpcplus$cached;
   @Unique
   private int cnpcplus$cachedVersion = Integer.MIN_VALUE;

   @Inject(method = "getFormattedString", at = @At("HEAD"), cancellable = true, remap = false)
   private void cnpcplus$memoized(CallbackInfoReturnable<String> cir) {
      if (this.cnpcplus$cached != null && this.cnpcplus$cachedVersion == HighlightVersion.current()) {
         cir.setReturnValue(this.cnpcplus$cached);
      }
   }

   @Inject(method = "getFormattedString", at = @At("RETURN"), remap = false)
   private void cnpcplus$remember(CallbackInfoReturnable<String> cir) {
      this.cnpcplus$cached = (String)cir.getReturnValue();
      this.cnpcplus$cachedVersion = HighlightVersion.current();
   }
}
