package top.cnpcplus.shader.client;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import org.lwjgl.opengl.GL33C;

final class PostCopyState implements AutoCloseable {
   private final RenderTarget main;
   private final int draw = GL33C.glGetInteger(36006);
   private final int read = GL33C.glGetInteger(36010);
   private final boolean scissor = GL33C.glIsEnabled(3089);
   private final int active = GL33C.glGetInteger(34016);
   private final int texture;

   PostCopyState(RenderTarget main) {
      this.main = main;
      PostRenderState.activeTexture(33984);
      this.texture = GL33C.glGetInteger(32873);
      RenderSystem.bindTexture(this.texture);
      RenderSystem.disableScissor();
      GL33C.glDisable(3089);
   }

   @Override
   public void close() {
      PostRenderState.activeTexture(33984);
      RenderSystem.bindTexture(this.texture);
      GL33C.glBindTexture(3553, this.texture);
      PostRenderState.activeTexture(this.active);
      if (this.scissor) {
         GlStateManager._enableScissorTest();
         GL33C.glEnable(3089);
      } else {
         RenderSystem.disableScissor();
         GL33C.glDisable(3089);
      }

      if (this.draw == this.main.frameBufferId) {
         this.main.bindWrite(false);
      }

      GlStateManager._glBindFramebuffer(36009, this.draw);
      GlStateManager._glBindFramebuffer(36008, this.read);
   }
}
