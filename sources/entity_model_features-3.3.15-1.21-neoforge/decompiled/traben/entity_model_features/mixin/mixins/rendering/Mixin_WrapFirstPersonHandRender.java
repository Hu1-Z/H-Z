package traben.entity_model_features.mixin.mixins.rendering;

import net.minecraft.client.renderer.ItemInHandRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import traben.entity_model_features.EMFManager;
import traben.entity_model_features.models.animation.state.EMFEntityRenderState;
import traben.entity_model_features.models.animation.state.EMFState;
import traben.entity_texture_features.features.state.ETFState;

@Mixin(ItemInHandRenderer.class)
public class Mixin_WrapFirstPersonHandRender {
   private static final String RENDER = "renderHandsWithItems";

   @Inject(method = "renderHandsWithItems", at = @At("HEAD"))
   private void preRenderHandsWithItems(CallbackInfo ci) {
      pre();
   }

   @Inject(method = "renderHandsWithItems", at = @At("RETURN"))
   private void postRenderHandsWithItems(CallbackInfo ci) {
      post();
   }

   @Unique
   private static void pre() {
      EMFManager.getInstance().entityRenderCount++;
      EMFState.isInHand = true;
      EMFEntityRenderState state = EMFEntityRenderState.manualPlayerState();
      if (state != null) {
         ETFState.mount(state);
      }
   }

   @Unique
   private static void post() {
      EMFEntityRenderState state = EMFState.state();
      if (state != null && state.isManualPlayerState()) {
         ETFState.unMount();
      }

      EMFState.isInHand = false;
   }
}
