package org.admany.taczt.platform.v21.client.gpu;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.systems.RenderSystem.AutoStorageIndexBuffer;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexBuffer;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.blaze3d.vertex.VertexBuffer.Usage;
import com.mojang.blaze3d.vertex.VertexFormat.Mode;
import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;
import java.nio.IntBuffer;
import java.nio.charset.StandardCharsets;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.ShaderInstance;
import org.admany.taczt.platform.v21.TacztForge;
import org.admany.taczt.platform.v21.client.RenderPassProfiler;
import org.admany.taczt.platform.v21.mixin.client.GpuVertexBufferAccess;
import org.joml.Matrix4f;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL15;
import org.lwjgl.opengl.GL20;
import org.lwjgl.opengl.GL30;
import org.lwjgl.opengl.GL31;
import org.lwjgl.opengl.GL40;
import org.lwjgl.system.MemoryUtil;

public final class GunGpuBackend implements AutoCloseable {
   private static final boolean VALIDATE_STATE = Boolean.getBoolean("taczt.render.validateState");
   public static long stateChecks;
   public final PaletteRing palette;
   public final IrisGpuBridge iris;
   public final String shaderPack;
   private final int program;
   private final int feedback;
   private final int baseUniform;
   private final int countUniform;
   private final int paletteUniform;
   private final int irisIdsUniform;
   private final VertexBuffer output = new VertexBuffer(Usage.DYNAMIC);
   private int capacity;
   private DirectGunShader direct;
   private IrisDirectDraw irisDirect;
   private boolean directFailed;
   public final GpuStageTimers timers;
   public long directDraws;
   public long verticesDrawn;
   public long trianglesDrawn;
   public long draws;
   public long transforms;
   public long uploadBytes;
   public long instances;

   public GunGpuBackend(boolean persistent) throws IOException {
      RenderSystem.assertOnRenderThread();
      this.iris = IrisGpuBridge.activeBridge();
      this.shaderPack = this.iris == null ? null : this.iris.packName();

      try {
         this.program = link(this.iris != null);
      } catch (IOException | RuntimeException failure) {
         this.output.close();
         throw failure;
      }

      this.feedback = GL40.glGenTransformFeedbacks();
      this.baseUniform = GL20.glGetUniformLocation(this.program, "PaletteBase");
      this.countUniform = GL20.glGetUniformLocation(this.program, "BoneCount");
      this.paletteUniform = GL20.glGetUniformLocation(this.program, "Palette");
      this.irisIdsUniform = this.iris == null ? -1 : GL20.glGetUniformLocation(this.program, "IrisIds");

      try {
         this.palette = new PaletteRing(persistent);
      } catch (RuntimeException failure) {
         this.output.close();
         GL40.glDeleteTransformFeedbacks(this.feedback);
         GL20.glDeleteProgram(this.program);
         throw failure;
      }

      this.timers = Boolean.getBoolean("taczt.profile.gpu") ? new GpuStageTimers() : null;
      if (this.iris == null) {
         try {
            this.direct = new DirectGunShader();
         } catch (IOException | RuntimeException failure) {
            this.directFailed = true;
            TacztForge.logBenchmark("DIRECT_UNAVAILABLE " + failure);
         }
      }

      if (this.iris != null && IrisDirectSource.enabled()) {
         this.irisDirect = new IrisDirectDraw();
      }
   }

   private static int link(boolean iris) throws IOException {
      String source;
      try (InputStream stream = GunGpuBackend.class.getResourceAsStream("/assets/taczaccelerated/shaders/gun_transform_v21.vsh")) {
         if (stream == null) {
            throw new IOException("Missing gun transform shader");
         }

         source = new String(stream.readAllBytes(), StandardCharsets.UTF_8);
      }

      int shader = GL20.glCreateShader(35633);
      int program = GL20.glCreateProgram();
      int geometry = 0;

      try {
         GL20.glShaderSource(shader, source);
         GL20.glCompileShader(shader);
         if (GL20.glGetShaderi(shader, 35713) == 0) {
            throw new IOException(GL20.glGetShaderInfoLog(shader));
         }

         GL20.glAttachShader(program, shader);
         if (iris) {
            geometry = GL20.glCreateShader(36313);

            try (InputStream stream = GunGpuBackend.class.getResourceAsStream("/assets/taczaccelerated/shaders/gun_iris.geom")) {
               if (stream == null) {
                  throw new IOException("Missing Iris geometry shader");
               }

               GL20.glShaderSource(geometry, new String(stream.readAllBytes(), StandardCharsets.UTF_8));
            }

            GL20.glCompileShader(geometry);
            if (GL20.glGetShaderi(geometry, 35713) == 0) {
               throw new IOException(GL20.glGetShaderInfoLog(geometry));
            }

            GL20.glAttachShader(program, geometry);
         }

         GL30.glTransformFeedbackVaryings(
            program,
            iris
               ? new String[]{
                  "IrisPosition",
                  "IrisColor",
                  "IrisUV",
                  "IrisOverlay",
                  "IrisLight",
                  "IrisNormal",
                  "IrisIds01",
                  "IrisId2MidU",
                  "IrisMidUV",
                  "IrisMidVTangent",
                  "IrisTangentPad"
               }
               : new String[]{"PackedPosition", "PackedColor", "PackedUV", "PackedOverlay", "PackedLight", "PackedNormal"},
            35980
         );
         GL20.glLinkProgram(program);
         if (GL20.glGetProgrami(program, 35714) == 0) {
            throw new IOException(GL20.glGetProgramInfoLog(program));
         } else {
            return program;
         }
      } catch (Throwable failure) {
         GL20.glDeleteProgram(program);
         throw failure;
      } finally {
         GL20.glDeleteShader(shader);
         if (geometry != 0) {
            GL20.glDeleteShader(geometry);
         }
      }
   }

   public GunGpuBackend.Mesh upload(GunMesh data) {
      RenderSystem.assertOnRenderThread();
      int oldVAO = GL11.glGetInteger(34229);
      int oldBuffer = GL11.glGetInteger(34964);
      int vao = GL30.glGenVertexArrays();
      int vbo = GL15.glGenBuffers();
      ByteBuffer memory = MemoryUtil.memAlloc(data.vertices.length);
      GunGpuBackend.Mesh mesh = null;

      try {
         memory.put(data.vertices).flip();
         GL30.glBindVertexArray(vao);
         GL15.glBindBuffer(34962, vbo);
         GL15.glBufferData(34962, memory, 35044);
         GL20.glEnableVertexAttribArray(0);
         GL20.glVertexAttribPointer(0, 3, 5126, false, 36, 0L);
         GL20.glEnableVertexAttribArray(1);
         GL20.glVertexAttribPointer(1, 2, 5126, false, 36, 12L);
         GL20.glEnableVertexAttribArray(2);
         GL20.glVertexAttribPointer(2, 3, 5126, false, 36, 20L);
         GL20.glEnableVertexAttribArray(3);
         GL30.glVertexAttribIPointer(3, 1, 5124, 36, 32L);
         mesh = new GunGpuBackend.Mesh(data, vao, vbo);
         mesh.uploadIndexed();
         if (this.irisDirect != null) {
            mesh.uploadIrisSource();
         }

         return mesh;
      } catch (Throwable failure) {
         if (mesh != null) {
            mesh.close();
         } else {
            GL30.glDeleteVertexArrays(vao);
            GL15.glDeleteBuffers(vbo);
         }

         throw failure;
      } finally {
         MemoryUtil.memFree(memory);
         GL30.glBindVertexArray(oldVAO);
         GL15.glBindBuffer(34962, oldBuffer);
         BufferUploader.invalidate();
      }
   }

   public void draw(GunGpuBackend.Mesh mesh, int offset, int count, RenderType type, Matrix4f view, Matrix4f projection) {
      this.draw(
         mesh,
         offset,
         count,
         type,
         view,
         projection,
         this.iris == null ? 0 : this.iris.entity(),
         this.iris == null ? 0 : this.iris.blockEntity(),
         this.iris == null ? 0 : this.iris.item()
      );
   }

   void draw(GunGpuBackend.Mesh mesh, int offset, int count, RenderType type, Matrix4f view, Matrix4f projection, int entity, int blockEntity, int item) {
      RenderSystem.assertOnRenderThread();
      long framebuffers = this.iris == null && !VALIDATE_STATE ? 0L : FramebufferBindings.capture();
      ShaderInstance previousShader = RenderSystem.getShader();
      int oldVAO = GL11.glGetInteger(34229);
      int oldArray = GL11.glGetInteger(34964);
      int oldProgram = GL11.glGetInteger(35725);
      int oldFeedback = GL11.glGetInteger(36389);
      int oldTarget = GL11.glGetInteger(35983);
      int oldActive = GL11.glGetInteger(34016);
      boolean discard = GL11.glIsEnabled(35977);
      GlStateManager._activeTexture(33995);
      int oldTexture = GL11.glGetInteger(35884);

      try {
         int vertices = Math.multiplyExact(mesh.data.vertexCount, count);
         this.ensureOutput(vertices);
         this.palette.upload(offset, mesh.data.paletteBones * 160 * count);
         if (!this.palette.persistent) {
            this.uploadBytes = this.uploadBytes + mesh.data.paletteBones * 160L * count;
         }

         GL11.glBindTexture(35882, this.palette.texture);
         GlStateManager._glUseProgram(this.program);
         GL20.glUniform1i(this.paletteUniform, 11);
         GL20.glUniform1i(this.baseUniform, offset / 16);
         GL20.glUniform1i(this.countUniform, mesh.data.paletteBones);
         if (this.iris != null) {
            GL20.glUniform3i(this.irisIdsUniform, entity, blockEntity, item);
         }

         GL30.glBindVertexArray(mesh.vao);
         GL40.glBindTransformFeedback(36386, this.feedback);
         GL30.glBindBufferBase(35982, 0, ((GpuVertexBufferAccess)this.output).taczt$bufferId());
         GL11.glEnable(35977);
         int transformQuery = this.timers == null ? -1 : this.timers.begin(GpuStageTimers.Stage.TRANSFORM);
         int pass = RenderPassProfiler.ENABLED ? RenderPassProfiler.begin("tacz/" + GpuGunRenderer.drawLabel() + "/transform") : -1;
         GL30.glBeginTransformFeedback(0);

         try {
            GL31.glDrawArraysInstanced(this.iris == null ? 0 : 10, 0, mesh.data.vertexCount, count);
         } finally {
            GL30.glEndTransformFeedback();
            if (this.timers != null) {
               this.timers.end(transformQuery);
            }

            RenderPassProfiler.end(pass);
         }

         this.transforms++;
         this.instances += count;
         if (!discard) {
            GL11.glDisable(35977);
         }

         GL40.glBindTransformFeedback(36386, oldFeedback);
         GL15.glBindBuffer(35982, oldTarget);
         GlStateManager._glUseProgram(oldProgram);
         GL11.glBindTexture(35882, oldTexture);
         GlStateManager._activeTexture(oldActive);
         type.setupRenderState();

         try {
            this.output.bind();
            AutoStorageIndexBuffer indices = RenderSystem.getSequentialBuffer(Mode.QUADS);
            indices.bind(vertices / 4 * 6);
            GpuVertexBufferAccess access = (GpuVertexBufferAccess)this.output;
            access.taczt$indices(indices);
            access.taczt$count(vertices / 4 * 6);
            int drawQuery = this.timers == null ? -1 : this.timers.begin(GpuStageTimers.Stage.DRAW);
            pass = RenderPassProfiler.ENABLED
               ? RenderPassProfiler.begin("tacz/" + GpuGunRenderer.drawLabel() + "/feedback/" + RenderSystem.getShader().getName())
               : -1;

            try {
               this.output.drawWithShader(view, projection, RenderSystem.getShader());
            } finally {
               if (this.timers != null) {
                  this.timers.end(drawQuery);
               }

               RenderPassProfiler.end(pass);
            }

            this.draws++;
            this.verticesDrawn += vertices;
            this.trianglesDrawn += vertices / 2;
         } finally {
            type.clearRenderState();
         }
      } finally {
         if (discard) {
            GL11.glEnable(35977);
         } else {
            GL11.glDisable(35977);
         }

         GL40.glBindTransformFeedback(36386, oldFeedback);
         GL15.glBindBuffer(35982, oldTarget);
         GlStateManager._activeTexture(33995);
         GL11.glBindTexture(35882, oldTexture);
         GlStateManager._activeTexture(oldActive);
         GlStateManager._glUseProgram(oldProgram);
         GlStateManager._glBindVertexArray(oldVAO);
         GlStateManager._glBindBuffer(34962, oldArray);
         RenderSystem.setShader(() -> previousShader);
         if (this.iris != null || VALIDATE_STATE) {
            FramebufferBindings.restore(framebuffers);
         }

         BufferUploader.invalidate();
         validateState(framebuffers);
      }
   }

   public boolean drawDirect(GunGpuBackend.Mesh mesh, int offset, RenderType type, Matrix4f view, Matrix4f projection) {
      return this.drawDirect(
         mesh,
         offset,
         type,
         view,
         projection,
         this.iris == null ? 0 : this.iris.entity(),
         this.iris == null ? 0 : this.iris.blockEntity(),
         this.iris == null ? 0 : this.iris.item()
      );
   }

   boolean drawDirect(GunGpuBackend.Mesh mesh, int offset, RenderType type, Matrix4f view, Matrix4f projection, int entity, int blockEntity, int item) {
      if (this.iris == null) {
         if (!this.directFailed && this.direct != null) {
            int program = GL11.glGetInteger(35725);
            int vao = GL11.glGetInteger(34229);
            int array = GL11.glGetInteger(34964);
            int active = GL11.glGetInteger(34016);
            ShaderInstance previousShader = RenderSystem.getShader();
            GlStateManager._activeTexture(33995);
            int texture = GL11.glGetInteger(35884);
            GlStateManager._activeTexture(active);
            boolean applied = false;

            try {
               type.setupRenderState();
               if (RenderSystem.getShader() != GameRenderer.getRendertypeEntityCutoutShader()) {
                  return false;
               }

               if (RenderSystem.getShader().getClass() != ShaderInstance.class) {
                  return false;
               }

               this.palette.upload(offset, mesh.data.paletteBones * 160);
               this.direct.apply(offset, view, projection);
               applied = true;
               GlStateManager._activeTexture(33995);
               GL11.glBindTexture(35882, this.palette.texture);
               GlStateManager._activeTexture(active);
               if (!mesh.ensureIndexed()) {
                  return false;
               }

               GL30.glBindVertexArray(mesh.directVao);
               int query = this.timers == null ? -1 : this.timers.begin(GpuStageTimers.Stage.DRAW);
               int pass = RenderPassProfiler.ENABLED ? RenderPassProfiler.begin("tacz/" + GpuGunRenderer.drawLabel() + "/direct/vanilla") : -1;

               try {
                  GL11.glDrawElements(4, mesh.data.vertexCount / 4 * 6, 5125, 0L);
               } finally {
                  if (this.timers != null) {
                     this.timers.end(query);
                  }

                  RenderPassProfiler.end(pass);
               }

               this.directDraws++;
               this.draws++;
               this.instances++;
               this.verticesDrawn = this.verticesDrawn + mesh.data.vertexCount;
               this.trianglesDrawn = this.trianglesDrawn + mesh.data.vertexCount / 2;
               if (!this.palette.persistent) {
                  this.uploadBytes = this.uploadBytes + mesh.data.paletteBones * 160L;
               }

               return true;
            } finally {
               if (applied) {
                  this.direct.clear();
               }

               type.clearRenderState();
               GlStateManager._activeTexture(33995);
               GL11.glBindTexture(35882, texture);
               GlStateManager._activeTexture(active);
               GlStateManager._glBindVertexArray(vao);
               GlStateManager._glBindBuffer(34962, array);
               GlStateManager._glUseProgram(program);
               RenderSystem.setShader(() -> previousShader);
               BufferUploader.invalidate();
            }
         } else {
            return false;
         }
      } else {
         if (this.irisDirect == null) {
            return false;
         }

         long framebuffers = FramebufferBindings.capture();
         ShaderInstance previousShader = RenderSystem.getShader();
         int previousProgram = GL11.glGetInteger(35725);

         try {
            type.setupRenderState();
            if (this.irisDirect.draw(mesh, this.palette, offset, RenderSystem.getShader(), view, projection, entity, blockEntity, item, this.timers)) {
               this.directDraws++;
               this.draws++;
               this.instances++;
               this.verticesDrawn = this.verticesDrawn + mesh.data.vertexCount;
               this.trianglesDrawn = this.trianglesDrawn + mesh.data.vertexCount / 2;
               if (!this.palette.persistent) {
                  this.uploadBytes = this.uploadBytes + mesh.data.paletteBones * 160L;
               }

               return true;
            }
         } finally {
            try {
               type.clearRenderState();
            } finally {
               RenderSystem.setShader(() -> previousShader);
               GlStateManager._glUseProgram(previousProgram);
               FramebufferBindings.restore(framebuffers);
               validateState(framebuffers);
            }
         }

         return false;
      }
   }

   private static void validateState(long framebuffers) {
      if (VALIDATE_STATE) {
         if (FramebufferBindings.capture() != framebuffers) {
            throw new IllegalStateException("Gun draw changed the caller's framebuffer");
         }

         int error = GL11.glGetError();
         if (error != 0) {
            throw new IllegalStateException("OpenGL error after gun draw: 0x" + Integer.toHexString(error));
         }

         stateChecks++;
      }
   }

   private void ensureOutput(int vertices) {
      this.output.bind();
      GpuVertexBufferAccess access = (GpuVertexBufferAccess)this.output;
      GlStateManager._glBindBuffer(34962, access.taczt$bufferId());
      VertexFormat format = this.iris == null ? DefaultVertexFormat.NEW_ENTITY : this.iris.transformFeedbackFormat;
      int bytes = Math.multiplyExact(vertices, format.getVertexSize());
      if (bytes > this.capacity) {
         this.capacity = Math.max(bytes, this.capacity * 2);
         GL15.glBufferData(34962, this.capacity, 35048);
         format.setupBufferState();
         access.taczt$format(format);
         access.taczt$mode(Mode.QUADS);
      }
   }

   public ByteBuffer readback(int vertices) {
      int previous = GL11.glGetInteger(34964);
      ByteBuffer bytes = MemoryUtil.memAlloc(vertices * (this.iris == null ? 36 : this.iris.transformFeedbackFormat.getVertexSize()))
         .order(ByteOrder.nativeOrder());

      try {
         GL15.glBindBuffer(34962, ((GpuVertexBufferAccess)this.output).taczt$bufferId());
         GL15.glGetBufferSubData(34962, 0L, bytes);
         return bytes;
      } catch (Throwable failure) {
         MemoryUtil.memFree(bytes);
         throw failure;
      } finally {
         GL15.glBindBuffer(34962, previous);
      }
   }

   @Override
   public void close() {
      if (this.timers != null) {
         this.timers.close();
      }

      if (this.direct != null) {
         this.direct.close();
      }

      this.palette.close();
      this.output.close();
      GL40.glDeleteTransformFeedbacks(this.feedback);
      GL20.glDeleteProgram(this.program);
   }

   public static final class Mesh implements AutoCloseable {
      public final GunMesh data;
      private final int vao;
      private final int vbo;
      private int directVao;
      private int directVbo;
      private int directEbo;
      int irisVao;
      int irisTexture;
      private int irisBuffer;
      private int irisEbo;

      Mesh(GunMesh data, int vao, int vbo) {
         this.data = data;
         this.vao = vao;
         this.vbo = vbo;
      }

      boolean ensureIndexed() {
         return this.directVao != 0;
      }

      void uploadIndexed() {
         IndexedGunGeometry indexed = new IndexedGunGeometry(this.data.vertices);
         this.directVao = GL30.glGenVertexArrays();
         this.directVbo = GL15.glGenBuffers();
         this.directEbo = GL15.glGenBuffers();
         ByteBuffer bytes = MemoryUtil.memAlloc(indexed.vertices.length);
         IntBuffer indices = MemoryUtil.memAllocInt(indexed.indices.length);

         try {
            bytes.put(indexed.vertices).flip();
            indices.put(indexed.indices).flip();
            GL30.glBindVertexArray(this.directVao);
            GL15.glBindBuffer(34962, this.directVbo);
            GL15.glBufferData(34962, bytes, 35044);
            GL15.glBindBuffer(34963, this.directEbo);
            GL15.glBufferData(34963, indices, 35044);
            GL20.glEnableVertexAttribArray(0);
            GL20.glVertexAttribPointer(0, 3, 5126, false, 36, 0L);
            GL20.glEnableVertexAttribArray(1);
            GL20.glVertexAttribPointer(1, 2, 5126, false, 36, 12L);
            GL20.glEnableVertexAttribArray(2);
            GL20.glVertexAttribPointer(2, 3, 5126, false, 36, 20L);
            GL20.glEnableVertexAttribArray(3);
            GL30.glVertexAttribIPointer(3, 1, 5124, 36, 32L);
         } catch (RuntimeException failure) {
            GL30.glDeleteVertexArrays(this.directVao);
            GL15.glDeleteBuffers(this.directVbo);
            GL15.glDeleteBuffers(this.directEbo);
            this.directVao = this.directVbo = this.directEbo = 0;
            throw failure;
         } finally {
            MemoryUtil.memFree(bytes);
            MemoryUtil.memFree(indices);
         }
      }

      void uploadIrisSource() {
         this.irisVao = GL30.glGenVertexArrays();
         this.irisBuffer = GL15.glGenBuffers();
         this.irisTexture = GL11.glGenTextures();
         this.irisEbo = GL15.glGenBuffers();
         int binding = GL11.glGetInteger(35884);
         int bufferBinding = GL11.glGetInteger(35882);
         ByteBuffer source = ByteBuffer.wrap(this.data.vertices).order(ByteOrder.nativeOrder());
         FloatBuffer vertices = MemoryUtil.memAllocFloat(this.data.vertexCount * 8);
         IntBuffer indices = MemoryUtil.memAllocInt(this.data.vertexCount / 4 * 6);

         try {
            for (int i = 0; i < this.data.vertexCount; i++) {
               int p = i * 36;
               vertices.put(source.getFloat(p)).put(source.getFloat(p + 4)).put(source.getFloat(p + 8)).put(source.getInt(p + 32));
               vertices.put(source.getFloat(p + 12)).put(source.getFloat(p + 16)).put(0.0F).put(0.0F);
            }

            for (int i = 0; i < this.data.vertexCount; i += 4) {
               indices.put(i).put(i + 1).put(i + 2).put(i + 2).put(i + 3).put(i);
            }

            vertices.flip();
            indices.flip();
            GL15.glBindBuffer(35882, this.irisBuffer);
            GL15.glBufferData(35882, vertices, 35044);
            GL11.glBindTexture(35882, this.irisTexture);
            GL31.glTexBuffer(35882, 34836, this.irisBuffer);
            GL30.glBindVertexArray(this.irisVao);
            GL15.glBindBuffer(34963, this.irisEbo);
            GL15.glBufferData(34963, indices, 35044);
         } finally {
            GL11.glBindTexture(35882, binding);
            GL15.glBindBuffer(35882, bufferBinding);
            MemoryUtil.memFree(vertices);
            MemoryUtil.memFree(indices);
         }
      }

      @Override
      public void close() {
         if (this.irisVao != 0) {
            GL30.glDeleteVertexArrays(this.irisVao);
         }

         if (this.irisBuffer != 0) {
            GL15.glDeleteBuffers(this.irisBuffer);
         }

         if (this.irisEbo != 0) {
            GL15.glDeleteBuffers(this.irisEbo);
         }

         if (this.irisTexture != 0) {
            GL11.glDeleteTextures(this.irisTexture);
         }

         if (this.directVao != 0) {
            GL30.glDeleteVertexArrays(this.directVao);
         }

         if (this.directVbo != 0) {
            GL15.glDeleteBuffers(this.directVbo);
         }

         if (this.directEbo != 0) {
            GL15.glDeleteBuffers(this.directEbo);
         }

         GL30.glDeleteVertexArrays(this.vao);
         GL15.glDeleteBuffers(this.vbo);
      }
   }
}
