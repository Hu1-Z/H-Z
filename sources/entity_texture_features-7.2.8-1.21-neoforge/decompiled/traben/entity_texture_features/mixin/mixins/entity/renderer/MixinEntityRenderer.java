package traben.entity_texture_features.mixin.mixins.entity.renderer;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import traben.entity_texture_features.ETF;
import traben.entity_texture_features.features.state.ETFState;

@Mixin(EntityRenderer.class)
public abstract class MixinEntityRenderer<T extends Entity> {
   private static final String RENDER = "render";

   @ModifyReturnValue(method = "getPackedLightCoords", at = @At("RETURN"))
   private int etf$vanillaLightOverrideCancel(int light, @Local(argsOnly = true) T entity, @Local(argsOnly = true) float tickDelta) {
      return ETF.config().getConfig().getLightOverride(entity, tickDelta, light);
   }

   @Inject(method = "render", at = @At("HEAD"))
   private void etf$protectPostRenderersLikeNametag(CallbackInfo ci) {
      ETFState.pushRenderLayerModifyState(false);
   }

   @Inject(method = "render", at = @At("TAIL"))
   private void etf$revertForRenderersThatCallSuperFirst(CallbackInfo ci) {
      ETFState.popRenderLayerModifyState();
   }
}
