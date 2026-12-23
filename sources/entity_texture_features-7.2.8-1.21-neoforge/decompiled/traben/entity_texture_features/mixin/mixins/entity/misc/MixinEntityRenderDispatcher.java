package traben.entity_texture_features.mixin.mixins.entity.misc;

import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import traben.entity_texture_features.features.state.ETFEntityRenderState;
import traben.entity_texture_features.features.state.ETFState;
import traben.entity_texture_features.utils.ETFEntity;

@Mixin(EntityRenderDispatcher.class)
public class MixinEntityRenderDispatcher {
   @Inject(method = "render", at = @At("HEAD"))
   private <E extends Entity> void etf$grabContext(
      CallbackInfo ci, @Local(argsOnly = true) E entity, @Share("state_etf") LocalRef<ETFEntityRenderState> stateRef
   ) {
      ETFEntityRenderState etf = ETFEntityRenderState.forEntity((ETFEntity)entity);
      if (etf != null) {
         ETFState.mount(etf);
      }

      stateRef.set(etf);
   }

   @Inject(method = "render", at = @At("RETURN"))
   private void etf$clearContext(CallbackInfo ci, @Share("state_etf") LocalRef<ETFEntityRenderState> stateRef) {
      if (stateRef.get() != null) {
         ETFState.stackVerify((ETFEntityRenderState)stateRef.get());
         ETFState.unMount();
      }
   }
}
