package org.admany.taczt.platform.forge.client.gpu;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import java.io.IOException;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.resources.ResourceLocation;
import org.joml.Matrix4f;

final class DirectGunShader implements AutoCloseable {
   private final ShaderInstance shader = new ShaderInstance(
      Minecraft.m_91087_().m_91098_(), new ResourceLocation("taczaccelerated", "gun_direct"), DefaultVertexFormat.f_85812_
   );

   DirectGunShader() throws IOException {
   }

   void apply(int offset, Matrix4f view, Matrix4f projection) {
      for (int i = 0; i < 3; i++) {
         this.shader.m_173350_("Sampler" + i, RenderSystem.getShaderTexture(i));
      }

      this.shader.f_173308_.m_5679_(view);
      this.shader.f_173309_.m_5679_(projection);
      this.shader.f_200956_.m_200759_(RenderSystem.getInverseViewRotationMatrix());
      this.shader.f_173312_.m_5941_(RenderSystem.getShaderColor());
      this.shader.f_173315_.m_5985_(RenderSystem.getShaderFogStart());
      this.shader.f_173316_.m_5985_(RenderSystem.getShaderFogEnd());
      this.shader.f_173317_.m_5941_(RenderSystem.getShaderFogColor());
      this.shader.f_202432_.m_142617_(RenderSystem.getShaderFogShape().m_202324_());
      this.shader.m_173356_("PaletteBase").m_142617_(offset / 16);
      RenderSystem.setupShaderLights(this.shader);
      this.shader.m_173363_();
   }

   void clear() {
      this.shader.m_173362_();
   }

   @Override
   public void close() {
      this.shader.close();
   }
}
