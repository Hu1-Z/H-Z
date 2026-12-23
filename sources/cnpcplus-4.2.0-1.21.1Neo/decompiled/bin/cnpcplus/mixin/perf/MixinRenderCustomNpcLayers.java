package bin.cnpcplus.mixin.perf;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import noppes.npcs.client.layer.LayerGlow;
import noppes.npcs.client.renderer.RenderCustomNpc;
import noppes.npcs.mixin.LivingRenderer2Mixin;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@OnlyIn(Dist.CLIENT)
@Mixin(value = RenderCustomNpc.class, remap = false)
public abstract class MixinRenderCustomNpcLayers {
   @Unique
   private LayerGlow cnpcplus$sharedGlow;

   @Inject(method = "<init>", at = @At("RETURN"), require = 1)
   private void cnpcplus$rememberNativeLayers(CallbackInfo ci) {
      RenderCustomNpc self = (RenderCustomNpc)this;
      self.npclayers.addAll(((LivingRenderer2Mixin)self).layers());
   }

   @Redirect(
      method = "render(Lnoppes/npcs/entity/EntityCustomNpc;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V",
      at = @At(value = "NEW", target = "(Lnoppes/npcs/client/renderer/RenderCustomNpc;)Lnoppes/npcs/client/layer/LayerGlow;"),
      remap = false
   )
   private LayerGlow cnpcplus$reuseGlowLayer(RenderCustomNpc renderer) {
      if (this.cnpcplus$sharedGlow == null) {
         this.cnpcplus$sharedGlow = new LayerGlow(renderer);
      }

      return this.cnpcplus$sharedGlow;
   }
}
