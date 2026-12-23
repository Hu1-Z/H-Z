package com.tacz.guns.compat.ar;

import com.github.argon4w.acceleratedrendering.core.buffers.accelerated.builders.IAcceleratedVertexConsumer;
import com.github.argon4w.acceleratedrendering.core.buffers.accelerated.builders.VertexConsumerExtension;
import com.github.argon4w.acceleratedrendering.core.buffers.accelerated.renderers.IAcceleratedRenderer;
import com.mojang.blaze3d.vertex.VertexConsumer;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

public class AcceleratedBeamRenderer implements IAcceleratedRenderer<BeamRenderContext> {
   public static final AcceleratedBeamRenderer INSTANCE = new AcceleratedBeamRenderer();

   public void render(VertexConsumer vertexConsumer, BeamRenderContext context, Matrix4f transform, Matrix3f normal, int light, int overlay, int color) {
      float halfWidth = context.width() / 2.0F;
      float z = context.z();
      int endColor = (context.fadeOut() ? 0 : 255) << 24 | color & 16777215;
      IAcceleratedVertexConsumer extension = VertexConsumerExtension.getAccelerated(vertexConsumer);
      extension.beginTransform(transform, normal);
      vertexConsumer.addVertex(-halfWidth, -halfWidth, 0.0F).setColor(color).setUv(0.0F, 0.0F).setLight(light).setOverlay(overlay).setNormal(-1.0F, 0.0F, 0.0F);
      vertexConsumer.addVertex(-halfWidth, halfWidth, 0.0F).setColor(color).setUv(0.0F, 1.0F).setLight(light).setOverlay(overlay).setNormal(-1.0F, 0.0F, 0.0F);
      vertexConsumer.addVertex(-halfWidth, halfWidth, z).setColor(endColor).setUv(1.0F, 1.0F).setLight(light).setOverlay(overlay).setNormal(-1.0F, 0.0F, 0.0F);
      vertexConsumer.addVertex(-halfWidth, -halfWidth, z).setColor(endColor).setUv(1.0F, 0.0F).setLight(light).setOverlay(overlay).setNormal(-1.0F, 0.0F, 0.0F);
      extension.beginTransform(transform, normal);
      vertexConsumer.addVertex(-halfWidth, halfWidth, 0.0F).setColor(color).setUv(0.0F, 0.0F).setLight(light).setOverlay(overlay).setNormal(0.0F, 1.0F, 0.0F);
      vertexConsumer.addVertex(halfWidth, halfWidth, 0.0F).setColor(color).setUv(0.0F, 1.0F).setLight(light).setOverlay(overlay).setNormal(0.0F, 1.0F, 0.0F);
      vertexConsumer.addVertex(halfWidth, halfWidth, z).setColor(endColor).setUv(1.0F, 1.0F).setLight(light).setOverlay(overlay).setNormal(0.0F, 1.0F, 0.0F);
      vertexConsumer.addVertex(-halfWidth, halfWidth, z).setColor(endColor).setUv(1.0F, 0.0F).setLight(light).setOverlay(overlay).setNormal(0.0F, 1.0F, 0.0F);
      extension.beginTransform(transform, normal);
      vertexConsumer.addVertex(halfWidth, halfWidth, 0.0F).setColor(color).setUv(0.0F, 0.0F).setLight(light).setOverlay(overlay).setNormal(1.0F, 0.0F, 0.0F);
      vertexConsumer.addVertex(halfWidth, -halfWidth, 0.0F).setColor(color).setUv(0.0F, 1.0F).setLight(light).setOverlay(overlay).setNormal(1.0F, 0.0F, 0.0F);
      vertexConsumer.addVertex(halfWidth, -halfWidth, z).setColor(endColor).setUv(1.0F, 1.0F).setLight(light).setOverlay(overlay).setNormal(1.0F, 0.0F, 0.0F);
      vertexConsumer.addVertex(halfWidth, halfWidth, z).setColor(endColor).setUv(1.0F, 0.0F).setLight(light).setOverlay(overlay).setNormal(1.0F, 0.0F, 0.0F);
      extension.beginTransform(transform, normal);
      vertexConsumer.addVertex(halfWidth, -halfWidth, 0.0F).setColor(color).setUv(0.0F, 1.0F).setLight(light).setOverlay(overlay).setNormal(0.0F, -1.0F, 0.0F);
      vertexConsumer.addVertex(-halfWidth, -halfWidth, 0.0F).setColor(color).setUv(0.0F, 1.0F).setLight(light).setOverlay(overlay).setNormal(0.0F, -1.0F, 0.0F);
      vertexConsumer.addVertex(-halfWidth, -halfWidth, z).setColor(endColor).setUv(1.0F, 1.0F).setLight(light).setOverlay(overlay).setNormal(0.0F, -1.0F, 0.0F);
      vertexConsumer.addVertex(halfWidth, -halfWidth, z).setColor(endColor).setUv(1.0F, 0.0F).setLight(light).setOverlay(overlay).setNormal(0.0F, -1.0F, 0.0F);
      extension.endTransform();
   }
}
