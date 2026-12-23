package traben.entity_texture_features.mixin.mixins.vertexconsumers;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.MultiBufferSource.BufferSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import traben.entity_texture_features.compat.SodiumGetBufferInjector;
import traben.entity_texture_features.features.state.ETFState;
import traben.entity_texture_features.utils.URenderTypeToVertexConsumer;

@Mixin(value = BufferSource.class, priority = 800)
public class MixinVertexConsumerProvider$Immediate {
   @ModifyVariable(method = "getBuffer", at = @At("HEAD"), index = 1, argsOnly = true)
   private RenderType etf$modifyRenderLayer(RenderType value) {
      return ETFState.modifyRenderLayerIfRequired(value);
   }

   @Inject(method = "getBuffer", at = @At("RETURN"))
   private void etf$injectIntoGetBufferReturn(RenderType renderLayer, CallbackInfoReturnable<VertexConsumer> cir) {
      VertexConsumer returned = (VertexConsumer)cir.getReturnValue();
      ETFState.insertETFDataIntoVertexConsumer(new URenderTypeToVertexConsumer((MultiBufferSource)this), renderLayer, returned);
      SodiumGetBufferInjector.inject(new URenderTypeToVertexConsumer((MultiBufferSource)this), renderLayer, returned);
   }
}
