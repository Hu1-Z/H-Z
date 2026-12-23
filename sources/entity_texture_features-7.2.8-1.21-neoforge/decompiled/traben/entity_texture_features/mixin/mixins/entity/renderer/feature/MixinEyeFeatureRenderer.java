package traben.entity_texture_features.mixin.mixins.entity.renderer.feature;

import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import traben.entity_texture_features.features.state.ETFState;
import traben.entity_texture_features.utils.ETFRenderLayerWithTexture;
import traben.entity_texture_features.utils.ETFUtils2;

@Mixin(EyesLayer.class)
public abstract class MixinEyeFeatureRenderer {
   @ModifyArg(
      method = "render",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/MultiBufferSource;getBuffer(Lnet/minecraft/client/renderer/RenderType;)Lcom/mojang/blaze3d/vertex/VertexConsumer;"
      ),
      index = 0
   )
   private RenderType etf$allowModifiableEyes(RenderType layer) {
      if (layer instanceof ETFRenderLayerWithTexture etf && etf.etf$getId().isPresent()) {
         ResourceLocation id = etf.etf$getId().get();
         ResourceLocation variant = ETFUtils2.getETFVariantNotNullForInjector(id);
         if (!id.equals(variant)) {
            ETFState.pushRenderLayerModifyState(false);
            RenderType layer2 = RenderType.eyes(variant);
            ETFState.popRenderLayerModifyState();
            return layer2;
         }
      }

      return layer;
   }

   @ModifyVariable(method = "render", at = @At("HEAD"), argsOnly = true, ordinal = 0)
   private int emf$markEyeLight(int i) {
      return 15728881;
   }
}
