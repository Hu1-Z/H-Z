package traben.entity_texture_features.utils;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;

public class URenderTypeToVertexConsumer {
   public final MultiBufferSource delegate;

   public URenderTypeToVertexConsumer(MultiBufferSource delegate) {
      this.delegate = delegate;
   }

   public VertexConsumer getBuffer(RenderType type) {
      return this.delegate.getBuffer(type);
   }
}
