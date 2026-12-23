package traben.entity_texture_features.mixin.mixins.vertexconsumers;

import com.mojang.blaze3d.vertex.SheetedDecalTextureGenerator;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.RenderType;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import traben.entity_texture_features.features.texture_handlers.ETFTexture;
import traben.entity_texture_features.utils.ETFVertexConsumer;
import traben.entity_texture_features.utils.URenderTypeToVertexConsumer;

@Mixin(SheetedDecalTextureGenerator.class)
public class MixinSheetedDecalTextureGen implements ETFVertexConsumer {
   @Shadow
   @Final
   private VertexConsumer delegate;

   @Unique
   @Nullable
   private ETFVertexConsumer etfDelegate() {
      return this.delegate instanceof ETFVertexConsumer etfDelegate ? etfDelegate : null;
   }

   @Override
   public ETFTexture etf$getETFTexture() {
      ETFVertexConsumer etf = this.etfDelegate();
      return etf != null ? etf.etf$getETFTexture() : null;
   }

   @Override
   public URenderTypeToVertexConsumer etf$getProvider() {
      ETFVertexConsumer etf = this.etfDelegate();
      return etf != null ? etf.etf$getProvider() : null;
   }

   @Override
   public RenderType etf$getRenderLayer() {
      ETFVertexConsumer etf = this.etfDelegate();
      return etf != null ? etf.etf$getRenderLayer() : null;
   }

   @Override
   public void etf$initETFVertexConsumer(URenderTypeToVertexConsumer provider, RenderType renderLayer) {
      ETFVertexConsumer etf = this.etfDelegate();
      if (etf != null) {
         etf.etf$initETFVertexConsumer(provider, renderLayer);
      }
   }
}
