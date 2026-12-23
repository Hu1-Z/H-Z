package traben.entity_texture_features.compat;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.RenderType;
import org.apache.logging.log4j.util.TriConsumer;
import traben.entity_texture_features.utils.URenderTypeToVertexConsumer;

public abstract class SodiumGetBufferInjector {
   private static final TriConsumer<URenderTypeToVertexConsumer, RenderType, VertexConsumer> INSTANCE = get();

   public static void inject(URenderTypeToVertexConsumer provider, RenderType renderLayer, VertexConsumer vertexConsumer) {
      if (INSTANCE != null) {
         INSTANCE.accept(provider, renderLayer, vertexConsumer);
      }
   }

   private static TriConsumer<URenderTypeToVertexConsumer, RenderType, VertexConsumer> get() {
      return null;
   }
}
