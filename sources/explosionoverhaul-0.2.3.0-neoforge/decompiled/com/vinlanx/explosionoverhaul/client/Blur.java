package com.vinlanx.explosionoverhaul.client;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.shaders.Uniform;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat.Mode;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.util.Mth;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class Blur {
   private static final int FADE_IN_TICKS = 40;
   private static final int FADE_OUT_TICKS = 100;
   private static Blur.Phase phase = Blur.Phase.IDLE;
   private static int holdTicks = 0;
   private static int ticksInPhase = 0;
   private static ShaderInstance shader;
   private static RenderTarget blurTarget;
   private static int lastWidth = -1;
   private static int lastHeight = -1;
   private static float currentIntensity = 0.0F;
   private static float targetIntensity = 1.0F;
   private static float currentDesaturation = 0.0F;
   public static boolean APPLY_TO_HUD = false;
   public static boolean APPLY_TO_HAND = true;

   public static boolean isActive() {
      return phase != Blur.Phase.IDLE;
   }

   public static float getCurrentIntensity() {
      return currentIntensity;
   }

   public static void setShader(ShaderInstance instance) {
      shader = instance;
   }

   public static void setDesaturation(float v) {
      currentDesaturation = Mth.clamp(v, 0.0F, 1.0F);
   }

   public static void start(int seconds) {
      start(seconds, 1.0F);
   }

   public static void start(int seconds, float intensity) {
      int newHoldTicks = Mth.clamp(seconds, 1, 100) * 20;
      float newIntensity = Mth.clamp(intensity, 0.0F, 1.0F);
      if (phase != Blur.Phase.IDLE) {
         targetIntensity = Mth.clamp(targetIntensity + newIntensity, 0.0F, 1.0F);
         holdTicks = Math.min(2000, holdTicks + newHoldTicks);
         if (phase == Blur.Phase.FADE_OUT) {
            phase = Blur.Phase.HOLD;
            ticksInPhase = 0;
         }
      } else {
         holdTicks = newHoldTicks;
         ticksInPhase = 0;
         targetIntensity = newIntensity;
         phase = Blur.Phase.FADE_IN;
         currentIntensity = 0.0F;
      }
   }

   public static void stop() {
      phase = Blur.Phase.IDLE;
      ticksInPhase = 0;
      holdTicks = 0;
      currentIntensity = 0.0F;
      targetIntensity = 0.0F;
   }

   public static void onClientTick() {
      Minecraft mc = Minecraft.getInstance();
      if (!mc.isPaused() && phase != Blur.Phase.IDLE) {
         ticksInPhase++;
         float intensity;
         switch (phase) {
            case FADE_IN:
               float tx = Math.min(1.0F, ticksInPhase / 40.0F);
               intensity = easeOutCubic(tx) * targetIntensity;
               if (ticksInPhase >= 40) {
                  phase = Blur.Phase.HOLD;
                  ticksInPhase = 0;
               }
               break;
            case HOLD:
               intensity = targetIntensity;
               if (ticksInPhase >= holdTicks) {
                  phase = Blur.Phase.FADE_OUT;
                  ticksInPhase = 0;
               }
               break;
            case FADE_OUT:
               float t = Math.min(1.0F, ticksInPhase / 100.0F);
               intensity = targetIntensity * (1.0F - easeInCubic(t));
               if (ticksInPhase >= 100) {
                  currentIntensity = 0.0F;
                  stop();
                  return;
               }
               break;
            default:
               intensity = 0.0F;
         }

         currentIntensity = intensity;
         if (mc.player != null) {
            ConcussionAudioEffect.updateHeartbeat(mc.player, currentIntensity);
         }
      }
   }

   public static void render(Blur.RenderStage stage) {
      if (phase != Blur.Phase.IDLE && shader != null) {
         if (shouldRenderStage(stage)) {
            Minecraft mc = Minecraft.getInstance();
            if (mc != null) {
               RenderTarget mainTarget = mc.getMainRenderTarget();
               if (mainTarget != null) {
                  ensureTarget(mainTarget.width, mainTarget.height);
                  if (blurTarget != null) {
                     RenderSystem.disableDepthTest();
                     RenderSystem.depthMask(false);
                     RenderSystem.disableBlend();
                     RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
                     blurTarget.bindWrite(true);
                     RenderSystem.viewport(0, 0, blurTarget.width, blurTarget.height);
                     renderFullscreen(mainTarget.getColorTextureId(), currentIntensity, mainTarget.width, mainTarget.height);
                     mainTarget.bindWrite(true);
                     RenderSystem.viewport(0, 0, mainTarget.width, mainTarget.height);
                     renderFullscreen(blurTarget.getColorTextureId(), 0.0F, mainTarget.width, mainTarget.height);
                     RenderSystem.enableBlend();
                     RenderSystem.defaultBlendFunc();
                     RenderSystem.depthMask(true);
                     RenderSystem.enableDepthTest();
                  }
               }
            }
         }
      }
   }

   private static boolean shouldRenderStage(Blur.RenderStage stage) {
      if (APPLY_TO_HUD) {
         return stage == Blur.RenderStage.HUD;
      } else {
         return APPLY_TO_HAND && isFirstPerson() ? stage == Blur.RenderStage.HAND : stage == Blur.RenderStage.WORLD;
      }
   }

   private static boolean isFirstPerson() {
      Minecraft mc = Minecraft.getInstance();
      return mc == null ? false : mc.options.getCameraType().isFirstPerson();
   }

   private static void ensureTarget(int width, int height) {
      if (blurTarget == null || width != lastWidth || height != lastHeight) {
         if (blurTarget != null) {
            blurTarget.destroyBuffers();
         }

         blurTarget = new TextureTarget(width, height, false, Minecraft.ON_OSX);
         lastWidth = width;
         lastHeight = height;
      }
   }

   private static void renderFullscreen(int textureId, float intensity, int width, int height) {
      RenderSystem.setShader(() -> shader);
      RenderSystem.setShaderTexture(0, textureId);
      shader.setSampler("DiffuseSampler", textureId);
      float clamped = Mth.clamp(intensity, 0.0F, 1.0F);
      Uniform intensityUniform = shader.getUniform("Intensity");
      if (intensityUniform != null) {
         intensityUniform.set(clamped);
      }

      Uniform inSizeUniform = shader.getUniform("InSize");
      if (inSizeUniform != null) {
         inSizeUniform.set(width, height);
      }

      Uniform outSizeUniform = shader.getUniform("OutSize");
      if (outSizeUniform != null) {
         outSizeUniform.set(width, height);
      }

      Uniform heartbeatUniform = shader.getUniform("Heartbeat");
      if (heartbeatUniform != null) {
         heartbeatUniform.set(ConcussionAudioEffect.getCurrentHeartbeatVisual());
      }

      Uniform vignetteUniform = shader.getUniform("Vignette");
      if (vignetteUniform != null) {
         vignetteUniform.set(1.0E-5F);
      }

      Uniform desatUniform = shader.getUniform("Desaturation");
      if (desatUniform != null) {
         desatUniform.set(clamped);
      }

      BufferBuilder builder = Tesselator.getInstance().begin(Mode.QUADS, DefaultVertexFormat.POSITION_TEX);
      builder.addVertex(-1.0F, -1.0F, 0.0F).setUv(0.0F, 1.0F);
      builder.addVertex(1.0F, -1.0F, 0.0F).setUv(1.0F, 1.0F);
      builder.addVertex(1.0F, 1.0F, 0.0F).setUv(1.0F, 0.0F);
      builder.addVertex(-1.0F, 1.0F, 0.0F).setUv(0.0F, 0.0F);
      BufferUploader.drawWithShader(builder.buildOrThrow());
   }

   private static float easeOutCubic(float t) {
      float inv = 1.0F - t;
      return 1.0F - inv * inv * inv;
   }

   private static float easeInCubic(float t) {
      return t * t * t;
   }

   private enum Phase {
      IDLE,
      FADE_IN,
      HOLD,
      FADE_OUT;
   }

   public enum RenderStage {
      WORLD,
      HAND,
      HUD;
   }
}
