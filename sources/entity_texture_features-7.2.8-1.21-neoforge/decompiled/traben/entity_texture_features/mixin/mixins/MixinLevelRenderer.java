package traben.entity_texture_features.mixin.mixins;

import net.minecraft.client.renderer.LevelRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Slice;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import traben.entity_texture_features.features.state.ETFState;

@Mixin(value = LevelRenderer.class, priority = 1010)
public class MixinLevelRenderer {
   @Inject(
      method = "renderLevel",
      at = @At(value = "INVOKE", target = "Ljava/util/Iterator;next()Ljava/lang/Object;"),
      slice = @Slice(from = @At(value = "CONSTANT", args = "stringValue=entities"), to = @At(value = "CONSTANT", args = "stringValue=destroyProgress"))
   )
   private void emf$verify(CallbackInfo ci) {
      ETFState.stackVerifyEmpty();
   }

   @Inject(method = "renderLevel", at = @At(value = "CONSTANT", args = "stringValue=destroyProgress"))
   private void emf$verifyEnd(CallbackInfo ci) {
      ETFState.stackVerifyEmpty();
   }
}
