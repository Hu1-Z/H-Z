package org.admany.taczt.platform.v21.client.gpu;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import java.io.IOException;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.resources.ResourceLocation;
import org.joml.Matrix4f;

final class DirectGunShader implements AutoCloseable {
   private final ShaderInstance shader = new ShaderInstance(
      Minecraft.getInstance().getResourceManager(), ResourceLocation.fromNamespaceAndPath("taczaccelerated", "gun_direct_v21"), DefaultVertexFormat.NEW_ENTITY
   );

   DirectGunShader() throws IOException {
   }

   void apply(int offset, Matrix4f view, Matrix4f projection) {
      for (int i = 0; i < 3; i++) {
         this.shader.setSampler("Sampler" + i, RenderSystem.getShaderTexture(i));
      }

      this.shader.MODEL_VIEW_MATRIX.set(view);
      this.shader.PROJECTION_MATRIX.set(projection);
      this.shader.COLOR_MODULATOR.set(RenderSystem.getShaderColor());
      this.shader.FOG_START.set(RenderSystem.getShaderFogStart());
      this.shader.FOG_END.set(RenderSystem.getShaderFogEnd());
      this.shader.FOG_COLOR.set(RenderSystem.getShaderFogColor());
      this.shader.FOG_SHAPE.set(RenderSystem.getShaderFogShape().getIndex());
      this.shader.safeGetUniform("PaletteBase").set(offset / 16);
      RenderSystem.setupShaderLights(this.shader);
      this.shader.apply();
   }

   void clear() {
      this.shader.clear();
   }

   @Override
   public void close() {
      this.shader.close();
   }
}
