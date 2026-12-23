package traben.entity_texture_features.utils;

import net.minecraft.client.renderer.RenderType;
import org.jetbrains.annotations.Nullable;
import traben.entity_texture_features.features.texture_handlers.ETFTexture;

public interface ETFVertexConsumer {
   @Nullable
   ETFTexture etf$getETFTexture();

   @Nullable
   URenderTypeToVertexConsumer etf$getProvider();

   @Nullable
   RenderType etf$getRenderLayer();

   void etf$initETFVertexConsumer(URenderTypeToVertexConsumer var1, RenderType var2);
}
