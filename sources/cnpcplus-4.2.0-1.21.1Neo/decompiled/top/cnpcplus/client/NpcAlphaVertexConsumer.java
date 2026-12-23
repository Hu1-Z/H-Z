package top.cnpcplus.client;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.neoforged.neoforge.client.model.pipeline.VertexConsumerWrapper;

public final class NpcAlphaVertexConsumer extends VertexConsumerWrapper {
   public NpcAlphaVertexConsumer(VertexConsumer parent) {
      super(parent);
   }

   public VertexConsumer setColor(int r, int g, int b, int a) {
      this.parent.setColor(r, g, b, a / 2);
      return this;
   }
}
