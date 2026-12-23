package dev.rilith.swinginglanterns.mixin.client.create;

import dev.rilith.swinginglanterns.client.util.CreateCompatClientHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(
   targets = {"com.simibubi.create.content.contraptions.render.ClientContraption", "com.zurrtum.create.client.content.contraptions.render.ClientContraption"},
   remap = false
)
public class ClientContraptionMixin {
   @Inject(method = "<init>", at = @At("RETURN"), remap = false, require = 0)
   private void swinginglanterns$registerContraptionFrame(CallbackInfo ci) {
      CreateCompatClientHelper.reportContraptionConstructed(this);
      CreateCompatClientHelper.registerClientContraption(this);
      CreateCompatClientHelper.ensureContraptionLanterns(this);
   }

   @Inject(method = "setupRenderLevelAndRenderedBlockEntities", at = @At("RETURN"), remap = false, require = 0)
   private void swinginglanterns$installContraptionLanterns(CallbackInfo ci) {
      CreateCompatClientHelper.ensureContraptionLanterns(this);
   }

   @Inject(method = "getRenderedBlocks", at = @At("RETURN"), cancellable = true, remap = false, require = 0)
   private void swinginglanterns$hideStaticLanternBlocks(CallbackInfoReturnable<Object> cir) {
      cir.setReturnValue(CreateCompatClientHelper.filterRenderedBlocks(this, cir.getReturnValue()));
   }
}
