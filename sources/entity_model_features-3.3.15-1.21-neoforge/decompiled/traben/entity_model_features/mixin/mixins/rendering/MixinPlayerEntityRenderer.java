package traben.entity_model_features.mixin.mixins.rendering;

import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import traben.entity_model_features.models.animation.state.EMFEntityRenderState;
import traben.entity_model_features.models.animation.state.EMFState;
import traben.entity_model_features.models.parts.EMFModelPartVanilla;
import traben.entity_texture_features.features.state.ETFState;

@Mixin(PlayerRenderer.class)
public abstract class MixinPlayerEntityRenderer {
   @Inject(method = "renderHand", at = @At("HEAD"))
   private void emf$setHandAnimState(CallbackInfo ci, @Local(argsOnly = true, ordinal = 0) ModelPart modelPart) {
      EMFEntityRenderState state = EMFEntityRenderState.manualPlayerState();
      state.setIsFirstPersonHand(true);
      ETFState.mount(state);
      if (modelPart instanceof EMFModelPartVanilla vanilla) {
         vanilla.isPlayerArm = true;
      }
   }

   @Inject(method = "renderHand", at = @At("RETURN"))
   private void emf$unsetHand(CallbackInfo ci) {
      EMFEntityRenderState state = EMFState.state();
      if (state != null && state.isManualPlayerState()) {
         ETFState.unMount();
      }
   }
}
