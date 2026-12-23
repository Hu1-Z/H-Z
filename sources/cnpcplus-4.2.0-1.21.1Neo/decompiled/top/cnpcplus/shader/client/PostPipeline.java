package top.cnpcplus.shader.client;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import java.nio.IntBuffer;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import org.lwjgl.opengl.GL33C;

final class PostPipeline implements AutoCloseable {
   private TextureTarget scene;
   private TextureTarget target;
   private final Map<UUID, TextureTarget[]> histories = new HashMap<>();
   private boolean depthReady;
   private int depthFormat;
   private int[] drawBuffers;

   boolean isAllocated() {
      return this.target != null;
   }

   boolean isScriptTarget(RenderTarget destination) {
      return destination == this.target;
   }

   void beginFrame() {
      this.depthReady = false;
   }

   RenderTarget target(int width, int height) {
      if (this.target == null) {
         this.scene = new TextureTarget(width, height, true, false);
         this.target = new TextureTarget(width, height, true, false);
         this.depthFormat = 0;
      } else if (this.target.width != width || this.target.height != height) {
         this.scene.resize(width, height, false);
         this.target.resize(width, height, false);
         this.depthFormat = 0;
         this.depthReady = false;
      }

      return this.target;
   }

   void captureDepth(RenderTarget source) {
      if (this.target == null || this.target.width != source.width || this.target.height != source.height) {
         try (PostRenderState state = new PostRenderState(source)) {
            this.target(source.width, source.height);
         }
      }

      try (PostCopyState state = new PostCopyState(source)) {
         this.copyDepth(source);
      }
   }

   private void copyDepth(RenderTarget source) {
      GlStateManager._glBindFramebuffer(36008, source.frameBufferId);
      if (GL33C.glCheckFramebufferStatus(36008) != 36053) {
         throw new IllegalStateException("Incomplete world depth source framebuffer: " + source.frameBufferId);
      }

      int type = GL33C.glGetFramebufferAttachmentParameteri(36008, 36096, 36048);
      if (type != 5890) {
         throw new IllegalStateException("World depth attachment is not a texture: " + type);
      }

      int texture = GL33C.glGetFramebufferAttachmentParameteri(36008, 36096, 36049);
      RenderSystem.activeTexture(33984);
      RenderSystem.bindTexture(texture);
      int format = GL33C.glGetTexLevelParameteri(3553, 0, 4099);
      if (format != this.depthFormat) {
         RenderSystem.bindTexture(this.scene.getDepthTextureId());
         boolean packed = format == 35056 || format == 36013;
         int dataType = format == 36013 ? 36269 : (packed ? 34042 : 5126);
         GlStateManager._texImage2D(3553, 0, format, this.scene.width, this.scene.height, 0, packed ? 34041 : 6402, dataType, (IntBuffer)null);
         GlStateManager._glBindFramebuffer(36009, this.scene.frameBufferId);
         if (GL33C.glCheckFramebufferStatus(36009) != 36053) {
            throw new IllegalStateException("Incomplete private depth snapshot framebuffer");
         }

         this.depthFormat = format;
      }

      blit(source, this.scene, 256);
      this.depthReady = true;
   }

   void captureScene(RenderTarget source) {
      this.target(source.width, source.height);
      if (!this.depthReady) {
         this.captureDepth(source);
      }

      GlStateManager._glBindFramebuffer(36008, source.frameBufferId);
      if (GL33C.glCheckFramebufferStatus(36008) != 36053) {
         throw new IllegalStateException("Incomplete scene source framebuffer: " + source.frameBufferId);
      }

      int readBuffer = GL33C.glGetInteger(3074);
      GL33C.glReadBuffer(36064);

      try {
         blit(source, this.target, 16384);
      } finally {
         GlStateManager._glBindFramebuffer(36008, source.frameBufferId);
         GL33C.glReadBuffer(readBuffer);
      }
   }

   void beginEffect(UUID token, boolean history) {
      blit(this.target, this.scene, 16384);
      if (history) {
         TextureTarget[] frames = this.histories.get(token);
         if (frames != null && (frames[0].width != this.target.width || frames[0].height != this.target.height)) {
            for (TextureTarget frame : frames) {
               frame.destroyBuffers();
            }

            this.histories.remove(token);
            frames = null;
         }

         if (frames == null) {
            frames = new TextureTarget[3];
            this.histories.put(token, frames);

            for (int i = 0; i < frames.length; i++) {
               frames[i] = new TextureTarget(this.target.width, this.target.height, false, false);
               blit(this.scene, frames[i], 16384);
            }
         }
      }
   }

   void finishEffect(UUID token, boolean advanceHistory) {
      TextureTarget[] frames = this.histories.get(token);
      if (frames != null && advanceHistory) {
         TextureTarget oldest = frames[2];
         frames[2] = frames[1];
         frames[1] = frames[0];
         frames[0] = oldest;
         blit(this.target, oldest, 16384);
      }
   }

   void rollbackEffect() {
      blit(this.scene, this.target, 16384);
   }

   int sceneColor() {
      return this.scene.getColorTextureId();
   }

   int sceneDepth() {
      return this.scene.getDepthTextureId();
   }

   int history(UUID token, int index) {
      return this.histories.get(token)[index].getColorTextureId();
   }

   int readTexture(int texture) {
      return texture == this.target.getDepthTextureId() ? this.sceneDepth() : texture;
   }

   void present(RenderTarget destination) {
      GlStateManager._glBindFramebuffer(36009, destination.frameBufferId);
      if (GL33C.glCheckFramebufferStatus(36009) != 36053) {
         throw new IllegalStateException("Incomplete scene destination framebuffer: " + destination.frameBufferId);
      }

      if (this.drawBuffers == null) {
         this.drawBuffers = new int[GL33C.glGetInteger(34852)];
      }

      for (int i = 0; i < this.drawBuffers.length; i++) {
         this.drawBuffers[i] = GL33C.glGetInteger(34853 + i);
      }

      GL33C.glDrawBuffer(36064);

      try {
         blit(this.target, destination, 16384);
      } finally {
         GL33C.glDrawBuffers(this.drawBuffers);
      }
   }

   void retainHistories(Set<UUID> tokens) {
      this.histories.entrySet().removeIf(entry -> {
         if (tokens.contains(entry.getKey())) {
            return false;
         }

         for (TextureTarget frame : entry.getValue()) {
            if (frame != null) {
               frame.destroyBuffers();
            }
         }

         return true;
      });
   }

   private static void blit(RenderTarget source, RenderTarget destination, int mask) {
      GlStateManager._glBindFramebuffer(36008, source.frameBufferId);
      GlStateManager._glBindFramebuffer(36009, destination.frameBufferId);
      GlStateManager._glBlitFrameBuffer(0, 0, source.width, source.height, 0, 0, destination.width, destination.height, mask, 9728);
   }

   @Override
   public void close() {
      this.retainHistories(Set.of());
      if (this.target != null) {
         this.target.destroyBuffers();
         this.target = null;
      }

      if (this.scene != null) {
         this.scene.destroyBuffers();
         this.scene = null;
      }

      this.depthReady = false;
      this.depthFormat = 0;
   }
}
