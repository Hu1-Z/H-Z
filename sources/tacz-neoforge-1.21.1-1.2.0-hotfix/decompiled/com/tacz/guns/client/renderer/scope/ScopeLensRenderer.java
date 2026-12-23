package com.tacz.guns.client.renderer.scope;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexSorting;
import com.mojang.blaze3d.vertex.VertexFormat.Mode;
import com.tacz.guns.GunMod;
import com.tacz.guns.client.resource.pojo.display.attachment.ScopeLensConfig;
import com.tacz.guns.client.util.FirstPersonRenderMath;
import com.tacz.guns.compat.iris.IrisCompat;
import com.tacz.guns.config.client.RenderConfig;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.FloatBuffer;
import java.nio.IntBuffer;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.client.event.RegisterShadersEvent;
import org.joml.Matrix4f;
import org.joml.Matrix4fStack;
import org.joml.Vector4f;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL30;
import org.lwjgl.system.MemoryStack;

@OnlyIn(Dist.CLIENT)
public final class ScopeLensRenderer {
   private static final int SEGMENTS = 90;
   private static final float SURFACE_Z = -90.0F;
   private static final List<ScopeLensRenderer.Capture> CAPTURES = new ArrayList<>();
   private static final List<ScopeLensRenderer.Lens> LENSES = new ArrayList<>();
   private static ShaderInstance shader;

   private ScopeLensRenderer() {
   }

   public static void registerShader(RegisterShadersEvent event) {
      beginFrame();
      ScopeThermalRenderer.registerShader(event);
      ScopeLensContour.registerShaders(event);
      shader = null;

      try {
         event.registerShader(
            new ShaderInstance(event.getResourceProvider(), ResourceLocation.fromNamespaceAndPath("tacz", "scope_lens"), DefaultVertexFormat.POSITION),
            instance -> shader = instance
         );
      } catch (IOException exception) {
         GunMod.LOGGER.error("Could not load experimental scope lens shader; using normal scopes", exception);
      }
   }

   public static void beginFrame() {
      ScopeThermalRenderer.beginFrame();

      for (ScopeLensRenderer.Lens lens : LENSES) {
         if (lens.surface != null) {
            lens.surface.close();
         }

         for (ScopeLensRenderer.Draw draw : lens.reticle) {
            if (draw.vertices != null) {
               draw.vertices.close();
            }
         }
      }

      LENSES.clear();
   }

   public static boolean capture(
      float centerX, float centerY, float radius, int stencil, ScopeLensConfig config, Consumer<VertexConsumer> ocular, Consumer<MultiBufferSource> reticle
   ) {
      if (shader != null && (Boolean)RenderConfig.EXPERIMENTAL_SCOPE_LENS.get() && !(radius <= 0.001F) && !IrisCompat.isRenderShadow()) {
         Minecraft mc = Minecraft.getInstance();
         RenderTarget main = mc.getMainRenderTarget();
         int drawFbo = GL11.glGetInteger(36006);
         if (drawFbo == 0 || main.width <= 0 || main.height <= 0) {
            return false;
         }

         if (GL30.glGetFramebufferAttachmentParameteri(36009, 36128, 36048) == 0) {
            return false;
         }

         MemoryStack stack = MemoryStack.stackPush();

         int readFbo;
         label166: {
            boolean exception;
            label167: {
               boolean projection;
               try {
                  IntBuffer viewport = stack.mallocInt(4);
                  GL11.glGetIntegerv(2978, viewport);
                  if (viewport.get(0) == 0 && viewport.get(1) == 0 && viewport.get(2) == main.width && viewport.get(3) == main.height) {
                     Matrix4f projectionx = new Matrix4f(RenderSystem.getProjectionMatrix());
                     Matrix4f modelView = new Matrix4f(RenderSystem.getModelViewMatrix());
                     ScopeLensRenderer.Bounds bounds = new ScopeLensRenderer.Bounds(new Matrix4f(projectionx).mul(modelView));
                     ocular.accept(bounds);
                     if (!bounds.isValid()) {
                        readFbo = 0;
                        break label166;
                     }

                     readFbo = GL11.glGetInteger(36010);
                     boolean scissor = GL11.glIsEnabled(3089);
                     int activeTexture = GlStateManager._getActiveTexture();
                     RenderSystem.activeTexture(33984);
                     int texture = GL11.glGetInteger(32873);

                     try {
                        RenderSystem.disableScissor();
                        ScopeLensRenderer.Capture capture = prepareCapture(main.width, main.height, viewport, stack);
                        GlStateManager._glBindFramebuffer(36008, drawFbo);
                        GlStateManager._glBindFramebuffer(36009, capture.target.frameBufferId);
                        GlStateManager._glBlitFrameBuffer(0, 0, main.width, main.height, 0, 0, main.width, main.height, 1024, 9728);

                        try {
                           reticle.accept(capture.reticle);
                        } catch (RuntimeException exceptionx) {
                           capture.reticle.discard();
                           throw exceptionx;
                        }

                        LENSES.add(
                           new ScopeLensRenderer.Lens(
                              capture,
                              stencil,
                              projectionx,
                              modelView,
                              config,
                              bounds,
                              buildSurface(capture.surface, modelView, centerX, centerY, radius),
                              capture.reticle.finish()
                           )
                        );
                        exception = true;
                        break label167;
                     } finally {
                        GlStateManager._glBindFramebuffer(36008, readFbo);
                        GlStateManager._glBindFramebuffer(36009, drawFbo);
                        RenderSystem.activeTexture(33984);
                        GlStateManager._bindTexture(texture);
                        RenderSystem.activeTexture(activeTexture);
                        if (scissor) {
                           GlStateManager._enableScissorTest();
                        } else {
                           RenderSystem.disableScissor();
                        }
                     }
                  }

                  projection = false;
               } catch (Throwable var29) {
                  if (stack != null) {
                     try {
                        stack.close();
                     } catch (Throwable var26) {
                        var29.addSuppressed(var26);
                     }
                  }

                  throw var29;
               }

               if (stack != null) {
                  stack.close();
               }

               return projection;
            }

            if (stack != null) {
               stack.close();
            }

            return exception;
         }

         if (stack != null) {
            stack.close();
         }

         return (boolean)readFbo;
      } else {
         return false;
      }
   }

   private static ScopeLensRenderer.Capture prepareCapture(int width, int height, IntBuffer viewport, MemoryStack stack) {
      int slot = LENSES.size();
      ScopeLensRenderer.Capture capture = slot < CAPTURES.size() ? CAPTURES.get(slot) : null;
      if (capture != null && capture.target.frameBufferId >= 0 && capture.target.width == width && capture.target.height == height) {
         return capture;
      }

      boolean depthTest = GL11.glIsEnabled(2929);
      double clearDepth = GL11.glGetDouble(2931);
      FloatBuffer clearColor = stack.mallocFloat(4);
      GL11.glGetFloatv(3106, clearColor);

      try {
         if (capture == null) {
            capture = new ScopeLensRenderer.Capture(width, height);
            CAPTURES.add(capture);
         } else {
            capture.target.resize(width, height, Minecraft.ON_OSX);
         }

         capture.target.setFilterMode(9729);
         return capture;
      } finally {
         if (depthTest) {
            RenderSystem.enableDepthTest();
         } else {
            RenderSystem.disableDepthTest();
         }

         RenderSystem.viewport(viewport.get(0), viewport.get(1), viewport.get(2), viewport.get(3));
         RenderSystem.clearColor(clearColor.get(0), clearColor.get(1), clearColor.get(2), clearColor.get(3));
         RenderSystem.clearDepth(clearDepth);
      }
   }

   public static void render() {
      if (!LENSES.isEmpty()) {
         RenderTarget main = Minecraft.getInstance().getMainRenderTarget();
         MemoryStack stack = MemoryStack.stackPush();

         try (ScopeLensRenderer.RenderState state = new ScopeLensRenderer.RenderState(stack)) {
            Matrix4fStack modelView = RenderSystem.getModelViewStack();
            modelView.pushMatrix();

            try {
               RenderSystem.disableScissor();

               for (ScopeLensRenderer.Lens lens : LENSES) {
                  TextureTarget target = lens.capture.target;
                  if (target.width == main.width && target.height == main.height && main.getColorTextureId() >= 0) {
                     ScopeLensContour.Lookup contour = shader != null && RenderConfig.EXPERIMENTAL_SCOPE_LENS.get() && lens.config.hasEdgeEffects()
                        ? ScopeLensContour.prepare(
                           target,
                           lens.stencil,
                           main.width,
                           main.height,
                           lens.centerU - lens.radiusU,
                           lens.centerV - lens.radiusV,
                           lens.centerU + lens.radiusU,
                           lens.centerV + lens.radiusV
                        )
                        : null;
                     target.bindWrite(false);
                     GlStateManager._glFramebufferTexture2D(36160, 36064, 3553, main.getColorTextureId(), 0);

                     try {
                        RenderSystem.viewport(0, 0, main.width, main.height);
                        RenderSystem.setProjectionMatrix(lens.projection, VertexSorting.DISTANCE_TO_ORIGIN);
                        modelView.identity();
                        modelView.mul(lens.modelView);
                        RenderSystem.applyModelViewMatrix();
                        GL11.glEnable(2960);
                        RenderSystem.stencilFunc(514, lens.stencil, 255);
                        RenderSystem.stencilOp(7680, 7680, 7680);
                        RenderSystem.colorMask(true, true, true, true);
                        if (shader != null && (Boolean)RenderConfig.EXPERIMENTAL_SCOPE_LENS.get()) {
                           drawLens(lens, main.width, main.height, contour);
                        }

                        for (ScopeLensRenderer.Draw draw : lens.reticle) {
                           draw.type.setupRenderState();

                           try {
                              target.bindWrite(false);
                              RenderSystem.disableDepthTest();
                              RenderSystem.depthMask(false);
                              MeshData vertices = draw.vertices;
                              draw.vertices = null;
                              BufferUploader.drawWithShader(vertices);
                           } finally {
                              draw.type.clearRenderState();
                           }
                        }
                     } finally {
                        target.bindWrite(false);
                        GlStateManager._glFramebufferTexture2D(36160, 36064, 3553, target.getColorTextureId(), 0);
                     }
                  }
               }
            } finally {
               beginFrame();
               modelView.popMatrix();
               RenderSystem.applyModelViewMatrix();
            }
         } catch (Throwable var41) {
            if (stack != null) {
               try {
                  stack.close();
               } catch (Throwable var35) {
                  var41.addSuppressed(var35);
               }
            }

            throw var41;
         }

         if (stack != null) {
            stack.close();
         }
      }
   }

   private static void drawLens(ScopeLensRenderer.Lens lens, int width, int height, ScopeLensContour.Lookup contour) {
      RenderSystem.activeTexture(33984);
      int screenTexture = lens.capture.target.getColorTextureId();
      GlStateManager._bindTexture(screenTexture);
      GlStateManager._glCopyTexSubImage2D(3553, 0, 0, 0, 0, 0, width, height);
      RenderSystem.setShaderTexture(0, screenTexture);
      RenderSystem.setShaderTexture(1, ScopeThermalRenderer.textureOr(screenTexture, width, height));
      RenderSystem.setShaderTexture(2, contour != null ? contour.texture() : screenTexture);
      RenderSystem.setShader(() -> shader);
      shader.safeGetUniform("ScreenSize").set(width, height);
      shader.safeGetUniform("LensCenter").set(lens.centerU, lens.centerV);
      shader.safeGetUniform("LensRadius").set(lens.radiusU, lens.radiusV);
      shader.safeGetUniform("ContourReady").set(contour != null ? 1 : 0);
      if (contour != null) {
         shader.safeGetUniform("ContourRect").set(contour.x(), contour.y(), contour.width(), contour.height());
         shader.safeGetUniform("ContourSize").set(contour.mapWidth(), contour.mapHeight());
      }

      ScopeLensConfig config = lens.config;
      shader.safeGetUniform("Distortion").set(config.getDistortion());
      shader.safeGetUniform("Aberration").set(config.getAberration());
      shader.safeGetUniform("EdgeWidth").set(config.getEdgeWidth());
      shader.safeGetUniform("VignetteStrength").set(config.getVignetteStrength());
      shader.safeGetUniform("VignetteWidth").set(config.getVignetteWidth());
      int tint = config.getTint();
      float strength = config.getTintStrength();
      shader.safeGetUniform("LensTint")
         .set(
            1.0F + ((tint >> 16 & 0xFF) / 255.0F - 1.0F) * strength,
            1.0F + ((tint >> 8 & 0xFF) / 255.0F - 1.0F) * strength,
            1.0F + ((tint & 0xFF) / 255.0F - 1.0F) * strength
         );
      ScopeVisionMode mode = config.getVisionMode();
      if (mode.isThermal() && !(Boolean)RenderConfig.SCOPE_THERMAL_ENABLE.get()) {
         mode = ScopeVisionMode.NORMAL;
      }

      shader.safeGetUniform("VisionMode").set(mode.ordinal());
      shader.safeGetUniform("VisionGain").set(config.getVisionGain());
      shader.safeGetUniform("VisionNoise").set(config.getVisionNoise());
      shader.safeGetUniform("SensorTime").set((float)(Util.getMillis() % 60000L) / 1000.0F);
      shader.safeGetUniform("ThermalReady").set(ScopeThermalRenderer.isReady(width, height) ? 1 : 0);
      RenderSystem.disableDepthTest();
      RenderSystem.depthMask(false);
      RenderSystem.disableCull();
      RenderSystem.disableBlend();
      MeshData surface = lens.surface;
      lens.surface = null;
      BufferUploader.drawWithShader(surface);
   }

   private static MeshData buildSurface(ByteBufferBuilder storage, Matrix4f modelView, float x, float y, float radius) {
      Matrix4f viewToRender = FirstPersonRenderMath.viewToRender(modelView);
      BufferBuilder builder = new BufferBuilder(storage, Mode.TRIANGLE_FAN, DefaultVertexFormat.POSITION);
      builder.addVertex(viewToRender, x, y, -90.0F);

      for (int i = 0; i <= 90; i++) {
         double angle = i * Math.PI * 2.0 / 90.0;
         float cos = (float)Math.cos(angle);
         float sin = (float)Math.sin(angle);
         builder.addVertex(viewToRender, x + cos * radius, y + sin * radius, -90.0F);
      }

      return builder.buildOrThrow();
   }

   public static void close() {
      if (!RenderSystem.isOnRenderThread()) {
         RenderSystem.recordRenderCall(ScopeLensRenderer::close);
      } else {
         beginFrame();
         ScopeThermalRenderer.close();
         ScopeLensContour.close();

         for (ScopeLensRenderer.Capture capture : CAPTURES) {
            capture.target.destroyBuffers();
            capture.surface.close();
            capture.reticle.close();
         }

         CAPTURES.clear();
      }
   }

   private static final class Bounds implements VertexConsumer {
      final Matrix4f projection;
      final Vector4f point = new Vector4f();
      float minU = Float.POSITIVE_INFINITY;
      float minV = Float.POSITIVE_INFINITY;
      float maxU = Float.NEGATIVE_INFINITY;
      float maxV = Float.NEGATIVE_INFINITY;
      boolean behindCamera;

      Bounds(Matrix4f projection) {
         this.projection = projection;
      }

      boolean isValid() {
         return !this.behindCamera
            && Float.isFinite(this.minU)
            && Float.isFinite(this.minV)
            && Float.isFinite(this.maxU)
            && Float.isFinite(this.maxV)
            && this.maxU - this.minU > 1.0E-5F
            && this.maxV - this.minV > 1.0E-5F;
      }

      public VertexConsumer addVertex(float x, float y, float z) {
         this.point.set(x, y, z, 1.0F).mul(this.projection);
         if (!(this.point.w <= 1.0E-4F) && Float.isFinite(this.point.w)) {
            float u = this.point.x / this.point.w * 0.5F + 0.5F;
            float v = this.point.y / this.point.w * 0.5F + 0.5F;
            this.minU = Math.min(this.minU, u);
            this.maxU = Math.max(this.maxU, u);
            this.minV = Math.min(this.minV, v);
            this.maxV = Math.max(this.maxV, v);
            return this;
         } else {
            this.behindCamera = true;
            return this;
         }
      }

      public VertexConsumer setColor(int r, int g, int b, int a) {
         return this;
      }

      public VertexConsumer setUv(float u, float v) {
         return this;
      }

      public VertexConsumer setUv1(int u, int v) {
         return this;
      }

      public VertexConsumer setUv2(int u, int v) {
         return this;
      }

      public VertexConsumer setNormal(float x, float y, float z) {
         return this;
      }
   }

   private static final class Capture {
      final TextureTarget target;
      final ByteBufferBuilder surface = new ByteBufferBuilder(4096);
      final ScopeLensRenderer.ReticleBuffers reticle = new ScopeLensRenderer.ReticleBuffers();

      Capture(int width, int height) {
         this.target = new TextureTarget(width, height, true, Minecraft.ON_OSX);
         this.target.enableStencil();
      }
   }

   private static final class Draw {
      final RenderType type;
      MeshData vertices;

      Draw(RenderType type, MeshData vertices) {
         this.type = type;
         this.vertices = vertices;
      }
   }

   private static final class Lens {
      final ScopeLensRenderer.Capture capture;
      final ScopeLensConfig config;
      final int stencil;
      final Matrix4f projection;
      final Matrix4f modelView;
      final float centerU;
      final float centerV;
      final float radiusU;
      final float radiusV;
      MeshData surface;
      final List<ScopeLensRenderer.Draw> reticle;

      Lens(
         ScopeLensRenderer.Capture capture,
         int stencil,
         Matrix4f projection,
         Matrix4f modelView,
         ScopeLensConfig config,
         ScopeLensRenderer.Bounds bounds,
         MeshData surface,
         List<ScopeLensRenderer.Draw> reticle
      ) {
         this.capture = capture;
         this.config = config;
         this.stencil = stencil;
         this.projection = projection;
         this.modelView = modelView;
         this.centerU = (bounds.minU + bounds.maxU) * 0.5F;
         this.centerV = (bounds.minV + bounds.maxV) * 0.5F;
         this.radiusU = (bounds.maxU - bounds.minU) * 0.5F;
         this.radiusV = (bounds.maxV - bounds.minV) * 0.5F;
         this.surface = surface;
         this.reticle = reticle;
      }
   }

   static final class RenderState implements AutoCloseable {
      final int drawFbo = GL11.glGetInteger(36006);
      final int readFbo = GL11.glGetInteger(36010);
      final int vao = GL11.glGetInteger(34229);
      final int arrayBuffer = GL11.glGetInteger(34964);
      final IntBuffer viewport;
      final IntBuffer scissorBox;
      final ByteBuffer colorMask;
      final Matrix4f projection = new Matrix4f(RenderSystem.getProjectionMatrix());
      final VertexSorting sorting = RenderSystem.getVertexSorting();
      final ShaderInstance previousShader = RenderSystem.getShader();
      final int activeTexture = GlStateManager._getActiveTexture();
      final int[] textures = new int[3];
      final int[] shaderTextures = new int[12];
      final boolean depthTest = GL11.glIsEnabled(2929);
      final boolean depthMask = GL11.glGetBoolean(2930);
      final int depthFunc = GL11.glGetInteger(2932);
      final boolean polygonOffset = GL11.glIsEnabled(32823);
      final float polygonOffsetFactor = GL11.glGetFloat(32824);
      final float polygonOffsetUnits = GL11.glGetFloat(10752);
      final double clearDepth = GL11.glGetDouble(2931);
      final FloatBuffer clearColor;
      final boolean blend = GL11.glIsEnabled(3042);
      final boolean cull = GL11.glIsEnabled(2884);
      final boolean dither = GL11.glIsEnabled(3024);
      final boolean scissor = GL11.glIsEnabled(3089);
      final boolean stencil = GL11.glIsEnabled(2960);
      final int blendSrc = GL11.glGetInteger(32969);
      final int blendDst = GL11.glGetInteger(32968);
      final int blendSrcAlpha = GL11.glGetInteger(32971);
      final int blendDstAlpha = GL11.glGetInteger(32970);
      final int stencilFunc = GL11.glGetInteger(2962);
      final int stencilRef = GL11.glGetInteger(2967);
      final int stencilValueMask = GL11.glGetInteger(2963);
      final int stencilFail = GL11.glGetInteger(2964);
      final int stencilDepthFail = GL11.glGetInteger(2965);
      final int stencilPass = GL11.glGetInteger(2966);

      RenderState(MemoryStack stack) {
         this.viewport = stack.mallocInt(4);
         this.scissorBox = stack.mallocInt(4);
         this.colorMask = stack.malloc(4);
         this.clearColor = stack.mallocFloat(4);
         GL11.glGetIntegerv(2978, this.viewport);
         GL11.glGetIntegerv(3088, this.scissorBox);
         GL11.glGetBooleanv(3107, this.colorMask);
         GL11.glGetFloatv(3106, this.clearColor);

         for (int i = 0; i < this.shaderTextures.length; i++) {
            this.shaderTextures[i] = RenderSystem.getShaderTexture(i);
         }

         for (int i = 0; i < this.textures.length; i++) {
            RenderSystem.activeTexture(33984 + i);
            this.textures[i] = GL11.glGetInteger(32873);
         }

         RenderSystem.activeTexture(this.activeTexture);
      }

      @Override
      public void close() {
         GlStateManager._glBindFramebuffer(36008, this.readFbo);
         GlStateManager._glBindFramebuffer(36009, this.drawFbo);
         BufferUploader.invalidate();
         GlStateManager._glBindVertexArray(this.vao);
         GlStateManager._glBindBuffer(34962, this.arrayBuffer);
         RenderSystem.viewport(this.viewport.get(0), this.viewport.get(1), this.viewport.get(2), this.viewport.get(3));
         RenderSystem.setProjectionMatrix(this.projection, this.sorting);
         RenderSystem.setShader(() -> this.previousShader);

         for (int i = 0; i < this.shaderTextures.length; i++) {
            RenderSystem.setShaderTexture(i, this.shaderTextures[i]);
         }

         for (int i = 0; i < this.textures.length; i++) {
            RenderSystem.activeTexture(33984 + i);
            GlStateManager._bindTexture(this.textures[i]);
         }

         RenderSystem.activeTexture(this.activeTexture);
         if (this.depthTest) {
            RenderSystem.enableDepthTest();
         } else {
            RenderSystem.disableDepthTest();
         }

         RenderSystem.depthMask(this.depthMask);
         RenderSystem.depthFunc(this.depthFunc);
         RenderSystem.polygonOffset(this.polygonOffsetFactor, this.polygonOffsetUnits);
         if (this.polygonOffset) {
            RenderSystem.enablePolygonOffset();
         } else {
            RenderSystem.disablePolygonOffset();
         }

         RenderSystem.clearDepth(this.clearDepth);
         RenderSystem.clearColor(this.clearColor.get(0), this.clearColor.get(1), this.clearColor.get(2), this.clearColor.get(3));
         RenderSystem.colorMask(this.colorMask.get(0) != 0, this.colorMask.get(1) != 0, this.colorMask.get(2) != 0, this.colorMask.get(3) != 0);
         if (this.blend) {
            RenderSystem.enableBlend();
         } else {
            RenderSystem.disableBlend();
         }

         RenderSystem.blendFuncSeparate(this.blendSrc, this.blendDst, this.blendSrcAlpha, this.blendDstAlpha);
         if (this.cull) {
            RenderSystem.enableCull();
         } else {
            RenderSystem.disableCull();
         }

         if (this.dither) {
            GL11.glEnable(3024);
         } else {
            GL11.glDisable(3024);
         }

         RenderSystem.enableScissor(this.scissorBox.get(0), this.scissorBox.get(1), this.scissorBox.get(2), this.scissorBox.get(3));
         if (!this.scissor) {
            RenderSystem.disableScissor();
         }

         RenderSystem.stencilFunc(this.stencilFunc, this.stencilRef, this.stencilValueMask);
         RenderSystem.stencilOp(this.stencilFail, this.stencilDepthFail, this.stencilPass);
         if (this.stencil) {
            GL11.glEnable(2960);
         } else {
            GL11.glDisable(2960);
         }
      }
   }

   private static final class ReticleBuffers implements MultiBufferSource {
      final Map<RenderType, ByteBufferBuilder> builders = new LinkedHashMap<>();
      final Map<RenderType, BufferBuilder> active = new LinkedHashMap<>();

      public VertexConsumer getBuffer(RenderType type) {
         return (VertexConsumer)this.active
            .computeIfAbsent(
               type, key -> new BufferBuilder(this.builders.computeIfAbsent(key, value -> new ByteBufferBuilder(value.bufferSize())), key.mode(), key.format())
            );
      }

      List<ScopeLensRenderer.Draw> finish() {
         List<ScopeLensRenderer.Draw> draws = new ArrayList<>();
         this.active.forEach((type, builder) -> {
            MeshData vertices = builder.build();
            if (vertices != null) {
               draws.add(new ScopeLensRenderer.Draw(type, vertices));
            }
         });
         this.active.clear();
         return draws;
      }

      void discard() {
         for (BufferBuilder builder : this.active.values()) {
            MeshData vertices = builder.build();
            if (vertices != null) {
               vertices.close();
            }
         }

         this.active.clear();
      }

      void close() {
         this.discard();
         this.builders.values().forEach(ByteBufferBuilder::close);
         this.builders.clear();
      }
   }
}
