package top.cnpcplus.shader.client;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.shaders.BlendMode;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferUploader;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.client.renderer.EffectInstance;
import org.joml.Matrix4f;
import org.lwjgl.opengl.GL33C;
import top.cnpcplus.mixin.ShaderBlendModeAccess;

final class PostRenderState implements AutoCloseable {
   private final RenderTarget main;
   private final int draw = GL33C.glGetInteger(36006);
   private final int read = GL33C.glGetInteger(36010);
   private final int program = GL33C.glGetInteger(35725);
   private final int activeTexture = GL33C.glGetInteger(34016);
   private final int vao = GL33C.glGetInteger(34229);
   private final int arrayBuffer = GL33C.glGetInteger(34964);
   private final int elementBuffer = GL33C.glGetInteger(34965);
   private final int[] viewport = new int[4];
   private final int[] scissorBox = new int[4];
   private final int[] colorMask = new int[4];
   private final float[] clearColor = new float[4];
   private final double clearDepth = GL33C.glGetDouble(2931);
   private final boolean scissor = GL33C.glIsEnabled(3089);
   private final boolean blend = GL33C.glIsEnabled(3042);
   private final boolean depthTest = GL33C.glIsEnabled(2929);
   private final boolean depthClamp = GL33C.glIsEnabled(34383);
   private final boolean cull = GL33C.glIsEnabled(2884);
   private final boolean stencil = GL33C.glIsEnabled(2960);
   private final boolean depthMask = GL33C.glGetBoolean(2930);
   private final int depthFunc = GL33C.glGetInteger(2932);
   private final int srcRgb = GL33C.glGetInteger(32969);
   private final int dstRgb = GL33C.glGetInteger(32968);
   private final int srcAlpha = GL33C.glGetInteger(32971);
   private final int dstAlpha = GL33C.glGetInteger(32970);
   private final int equationRgb = GL33C.glGetInteger(32777);
   private final int equationAlpha = GL33C.glGetInteger(34877);
   private final BlendMode blendMode = ShaderBlendModeAccess.cnpcplus$lastApplied();
   private final Matrix4f textureMatrix = new Matrix4f(RenderSystem.getTextureMatrix());
   private final Map<Integer, Integer> textures = new LinkedHashMap<>();
   private final Map<Integer, Integer> samplers = new LinkedHashMap<>();
   private final int[] shaderTextures = new int[12];
   private EffectInstance effect;

   PostRenderState(RenderTarget main) {
      this.main = main;
      GL33C.glGetIntegerv(2978, this.viewport);
      GL33C.glGetIntegerv(3088, this.scissorBox);
      GL33C.glGetIntegerv(3107, this.colorMask);
      GL33C.glGetFloatv(3106, this.clearColor);

      for (int i = 0; i < this.shaderTextures.length; i++) {
         this.shaderTextures[i] = RenderSystem.getShaderTexture(i);
      }

      activeTexture(this.activeTexture);
      this.textures.put(this.activeTexture, GL33C.glGetInteger(32873));
      RenderSystem.bindTexture(this.textures.get(this.activeTexture));
      this.captureTextures(1);
      activeTexture(33984);
      RenderSystem.disableScissor();
      GL33C.glDisable(3089);
      RenderSystem.colorMask(true, true, true, true);
      GL33C.glColorMask(true, true, true, true);
      RenderSystem.disableBlend();
      GL33C.glDisable(3042);
      RenderSystem.disableDepthTest();
      GL33C.glDisable(2929);
      RenderSystem.disableCull();
      GL33C.glDisable(2884);
      GL33C.glDisable(2960);
      GL33C.glEnable(34383);
      RenderSystem.resetTextureMatrix();
      ShaderBlendModeAccess.cnpcplus$lastApplied(null);
   }

   void captureTextures(int count) {
      if (count > this.samplers.size()) {
         int active = GlStateManager._getActiveTexture();

         for (int i = 0; i < count; i++) {
            int unit = 33984 + i;
            if (!this.textures.containsKey(unit)) {
               activeTexture(unit);
               int texture = GL33C.glGetInteger(32873);
               this.textures.put(unit, texture);
               RenderSystem.bindTexture(texture);
            }

            if (!this.samplers.containsKey(i)) {
               activeTexture(unit);
               this.samplers.put(i, GL33C.glGetInteger(35097));
               GL33C.glBindSampler(i, 0);
            }
         }

         activeTexture(active);
      }
   }

   void beforePass(EffectInstance effect, int samplerCount) {
      this.captureTextures(samplerCount);
      this.effect = effect;
      RenderSystem.disableDepthTest();
      GL33C.glDisable(2929);
      BufferUploader.invalidate();
   }

   void beforeDraw() {
      BufferUploader.invalidate();
      RenderSystem.disableDepthTest();
      GL33C.glDisable(2929);
      RenderSystem.disableCull();
      GL33C.glDisable(2884);
      GL33C.glDisable(2960);
   }

   static void activeTexture(int unit) {
      boolean cached = GlStateManager._getActiveTexture() == unit;
      RenderSystem.activeTexture(unit);
      if (cached) {
         GL33C.glActiveTexture(unit);
      }
   }

   @Override
   public void close() {
      if (this.effect != null) {
         this.effect.clear();
      }

      this.textures.forEach((unit, texture) -> {
         activeTexture(unit);
         RenderSystem.bindTexture(texture);
         GL33C.glBindTexture(3553, texture);
      });
      this.samplers.forEach((unit, sampler) -> GL33C.glBindSampler(unit, sampler));

      for (int i = 0; i < this.shaderTextures.length; i++) {
         RenderSystem.setShaderTexture(i, this.shaderTextures[i]);
      }

      activeTexture(this.activeTexture);
      GlStateManager._glUseProgram(this.program);
      RenderSystem.blendFuncSeparate(this.srcRgb, this.dstRgb, this.srcAlpha, this.dstAlpha);
      GL33C.glBlendFuncSeparate(this.srcRgb, this.dstRgb, this.srcAlpha, this.dstAlpha);
      GL33C.glBlendEquationSeparate(this.equationRgb, this.equationAlpha);
      if (this.blend) {
         RenderSystem.enableBlend();
      } else {
         RenderSystem.disableBlend();
      }

      if (this.blend) {
         GL33C.glEnable(3042);
      } else {
         GL33C.glDisable(3042);
      }

      ShaderBlendModeAccess.cnpcplus$lastApplied(this.blendMode);
      RenderSystem.depthFunc(this.depthFunc);
      GL33C.glDepthFunc(this.depthFunc);
      RenderSystem.depthMask(this.depthMask);
      GL33C.glDepthMask(this.depthMask);
      if (this.depthTest) {
         RenderSystem.enableDepthTest();
      } else {
         RenderSystem.disableDepthTest();
      }

      if (this.depthTest) {
         GL33C.glEnable(2929);
      } else {
         GL33C.glDisable(2929);
      }

      if (this.cull) {
         RenderSystem.enableCull();
      } else {
         RenderSystem.disableCull();
      }

      if (this.cull) {
         GL33C.glEnable(2884);
      } else {
         GL33C.glDisable(2884);
      }

      if (this.stencil) {
         GL33C.glEnable(2960);
      } else {
         GL33C.glDisable(2960);
      }

      if (this.depthClamp) {
         GL33C.glEnable(34383);
      } else {
         GL33C.glDisable(34383);
      }

      RenderSystem.colorMask(this.colorMask[0] != 0, this.colorMask[1] != 0, this.colorMask[2] != 0, this.colorMask[3] != 0);
      GL33C.glColorMask(this.colorMask[0] != 0, this.colorMask[1] != 0, this.colorMask[2] != 0, this.colorMask[3] != 0);
      if (this.scissor) {
         RenderSystem.enableScissor(this.scissorBox[0], this.scissorBox[1], this.scissorBox[2], this.scissorBox[3]);
      } else {
         RenderSystem.disableScissor();
      }

      if (this.scissor) {
         GL33C.glEnable(3089);
      } else {
         GL33C.glDisable(3089);
      }

      RenderSystem.clearColor(this.clearColor[0], this.clearColor[1], this.clearColor[2], this.clearColor[3]);
      GlStateManager._clearDepth(this.clearDepth);
      RenderSystem.setTextureMatrix(this.textureMatrix);
      BufferUploader.invalidate();
      GlStateManager._glBindVertexArray(this.vao);
      GlStateManager._glBindBuffer(34962, this.arrayBuffer);
      if (this.vao != 0) {
         GlStateManager._glBindBuffer(34963, this.elementBuffer);
      }

      if (this.draw == this.main.frameBufferId) {
         this.main.bindWrite(false);
      }

      GlStateManager._glBindFramebuffer(36009, this.draw);
      GlStateManager._glBindFramebuffer(36008, this.read);
      RenderSystem.viewport(this.viewport[0], this.viewport[1], this.viewport[2], this.viewport[3]);
   }
}
