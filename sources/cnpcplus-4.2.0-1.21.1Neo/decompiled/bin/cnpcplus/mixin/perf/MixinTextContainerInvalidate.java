package bin.cnpcplus.mixin.perf;

import bin.cnpcplus.perf.client.HighlightVersion;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import noppes.npcs.shared.client.gui.components.TextContainer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@OnlyIn(Dist.CLIENT)
@Mixin(value = TextContainer.class, remap = false)
public abstract class MixinTextContainerInvalidate {
   @Inject(method = "formatCodeText", at = @At("RETURN"), remap = false)
   private void cnpcplus$bumpAfterFormat(CallbackInfo ci) {
      HighlightVersion.bump();
   }

   @Inject(method = "addMakeUp", at = @At("RETURN"), remap = false)
   private void cnpcplus$bumpAfterAdd(int start, int end, char c, int level, CallbackInfo ci) {
      HighlightVersion.bump();
   }
}
