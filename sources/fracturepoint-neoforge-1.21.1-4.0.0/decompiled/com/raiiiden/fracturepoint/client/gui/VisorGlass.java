package com.raiiiden.fracturepoint.client.gui;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.platform.TextureUtil;
import com.mojang.blaze3d.shaders.Uniform;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat.Mode;
import com.raiiiden.fracturepoint.FracturePoint;
import com.raiiiden.fracturepoint.config.FPConfig;
import com.raiiiden.fracturepoint.pack.ArmorDefinition;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.util.Arrays;
import java.util.Locale;
import java.util.Random;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.minecraft.sounds.SoundEvents;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.EventBusSubscriber.Bus;
import net.neoforged.neoforge.client.event.RegisterClientReloadListenersEvent;
import net.neoforged.neoforge.client.event.RegisterShadersEvent;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL15;
import org.lwjgl.opengl.GL30;
import org.lwjgl.opengl.GL33;

@EventBusSubscriber(modid = "fracturepoint", bus = Bus.MOD, value = Dist.CLIENT)
public final class VisorGlass {
   private static final ResourceLocation SHADER = FracturePoint.id("visor_glass");
   private static final int MAX_LOD = 5;
   private static ShaderInstance shader;
   private static Uniform screenSize;
   private static Uniform glass;
   private static Uniform tint;
   private static Uniform optics;
   private static Uniform wetOld;
   private static Uniform wetNew;
   private static Uniform wipe;
   private static Uniform breath;
   private static Uniform style;
   private static Uniform crackPass;
   private static Uniform grimeOld;
   private static Uniform grimeNew;
   private static Uniform residue;
   private static Uniform[] splats;
   private static Uniform[] tints;
   private static Uniform[] crackUniforms;
   private static int sceneTexture = -1;
   private static int sceneWidth;
   private static int sceneHeight;
   private static boolean failed;
   private static float lastSeed = Float.NaN;
   private static int lastImpacts;
   public static boolean timing = Boolean.getBoolean("fracturepoint.visorTiming");
   private static final int[] queries = new int[6];
   private static final boolean[] waiting = new boolean[6];
   private static int nextQuery;
   private static long timedNanos;
   private static int timedFrames;
   private static final VisorGlass.CrackCache[] caches = new VisorGlass.CrackCache[]{new VisorGlass.CrackCache(), new VisorGlass.CrackCache()};
   private static long cacheUses;

   private VisorGlass() {
   }

   @SubscribeEvent
   public static void onRegisterReloadListeners(RegisterClientReloadListenersEvent event) {
      event.registerReloadListener((ResourceManagerReloadListener)manager -> RimField.clear());
   }

   @SubscribeEvent
   public static void onRegisterShaders(RegisterShadersEvent event) {
      try {
         event.registerShader(new ShaderInstance(event.getResourceProvider(), SHADER, DefaultVertexFormat.POSITION), VisorGlass::loaded);
      } catch (IOException | RuntimeException e) {
         shader = null;
         FracturePoint.LOGGER.error("The visor glass shader failed to load; glass overlays draw without the glass effect until resources are reloaded", e);
      }
   }

   private static void loaded(ShaderInstance instance) {
      screenSize = instance.getUniform("ScreenSize");
      glass = instance.getUniform("Glass");
      VisorGlass.tint = instance.getUniform("Tint");
      optics = instance.getUniform("Optics");
      wetOld = instance.getUniform("WetOld");
      wetNew = instance.getUniform("WetNew");
      wipe = instance.getUniform("Wipe");
      breath = instance.getUniform("Breath");
      style = instance.getUniform("Style");
      crackPass = instance.getUniform("CrackPass");
      grimeOld = instance.getUniform("GrimeOld");
      grimeNew = instance.getUniform("GrimeNew");
      residue = instance.getUniform("Residue");
      crackUniforms = new Uniform[5];

      for (int i = 0; i < 5; i++) {
         crackUniforms[i] = instance.getUniform("Crack" + i);
      }

      splats = new Uniform[6];
      tints = new Uniform[6];

      for (int i = 0; i < 6; i++) {
         splats[i] = instance.getUniform("Splat" + i);
         tints[i] = instance.getUniform("SplatTint" + i);
      }

      boolean missing = screenSize == null
         || glass == null
         || VisorGlass.tint == null
         || optics == null
         || wetOld == null
         || wetNew == null
         || wipe == null
         || breath == null
         || style == null
         || crackPass == null
         || grimeOld == null
         || grimeNew == null
         || residue == null;

      for (Uniform crack : crackUniforms) {
         missing |= crack == null;
      }

      for (Uniform splat : splats) {
         missing |= splat == null;
      }

      for (Uniform tint : tints) {
         missing |= tint == null;
      }

      if (missing) {
         shader = null;
         FracturePoint.LOGGER
            .error("The visor glass shader is missing uniforms (a resource pack may have replaced it); glass overlays draw without the glass effect");
      } else {
         shader = instance;
         failed = false;
      }
   }

   public static void smooth(ResourceLocation texture) {
      AbstractTexture loaded = Minecraft.getInstance().getTextureManager().getTexture(texture);
      loaded.setFilter(false, false);
   }

   public static boolean draw(
      GuiGraphics graphics, ArmorDefinition.Overlay overlay, float wear, float[] impacts, boolean broken, float seed, boolean weather, float partialTick
   ) {
      if (shader != null && !failed) {
         try {
            graphics.flush();
            RenderTarget main = Minecraft.getInstance().getMainRenderTarget();
            int width = main.width;
            int height = main.height;
            copyScene(main, width, height);
            boolean framed = overlay.texture() != null;
            if (framed) {
               smooth(overlay.texture());
            }

            screenSize.set(width, height);
            glass.set(overlay.glass() ? wear : 0.0F, framed ? overlay.opacity() : 0.0F, seed, overlay.glass() ? 1.0F : 0.0F);
            int rgb = overlay.tint();
            tint.set((rgb >> 16 & 0xFF) / 255.0F, (rgb >> 8 & 0xFF) / 255.0F, (rgb & 0xFF) / 255.0F, overlay.tintStrength());
            boolean isGlass = overlay.glass();
            if (isGlass) {
               VisorWeather.optics(optics, wear, partialTick);
            } else {
               optics.set(0.0F, 0.0F, 0.0F, 0.0F);
            }

            VisorWeather.upload(wetOld, wetNew, wipe, breath, splats, tints, weather && isGlass, partialTick);
            VisorWeather.uploadGrime(grimeOld, grimeNew, residue, weather && isGlass, partialTick);
            boolean realistic = !FPConfig.GlassPart.CRACKS.pixel();
            style.set(FPConfig.GlassPart.pixelBits(), FPConfig.GlassPart.LENS.on() ? 1.0F : 0.0F, 0.0F, 0.0F);
            float[] at = impacts == null ? new float[20] : impacts;
            if (isGlass && wear > 0.0F && cracking(at, wear) == 0) {
               at = fallbackImpacts(wear, seed);
            }

            for (int i = 0; i < 5; i++) {
               crackUniforms[i].set(at[i * 4], at[i * 4 + 1], at[i * 4 + 2], at[i * 4 + 3]);
            }

            int cracking = isGlass ? cracking(at, wear) : 0;
            if (weather && isGlass) {
               crackSound(cracking, seed);
            }

            if (!FPConfig.GlassPart.CRACKS.on()) {
               cracking = 0;
            }

            RenderSystem.setShaderTexture(0, sceneTexture);
            if (framed) {
               RenderSystem.setShaderTexture(1, Minecraft.getInstance().getTextureManager().getTexture(overlay.texture()).getId());
               RenderSystem.setShaderTexture(2, RimField.id(overlay.texture()));
            } else {
               RenderSystem.setShaderTexture(1, RimField.noFrameId());
               RenderSystem.setShaderTexture(2, RimField.openId());
            }

            boolean depthTest = GL11.glIsEnabled(2929);
            RenderSystem.disableDepthTest();
            RenderSystem.disableBlend();
            RenderSystem.setShader(() -> shader);
            VisorGlass.CrackCache cache = null;
            if (cracking > 0) {
               float[] key = new float[24];
               key[0] = width;
               key[1] = height;
               key[2] = realistic ? 1.0F : 0.0F;
               key[3] = wear;
               System.arraycopy(at, 0, key, 4, 20);
               cache = crackCache(main, key, width, height, broken);
            }

            crackPass.set(0.0F, cache != null ? 1.0F : 0.0F, broken && isGlass ? 1.0F : 0.0F, 0.0F);
            RenderSystem.setShaderTexture(3, cache != null ? cache.textureA : sceneTexture);
            RenderSystem.setShaderTexture(4, cache != null ? cache.textureB : sceneTexture);
            boolean timed = timing && beginTiming();
            quad();
            if (timed) {
               GL15.glEndQuery(35007);
            }

            if (depthTest) {
               RenderSystem.enableDepthTest();
            }

            return true;
         } catch (RuntimeException e) {
            failed = true;
            FracturePoint.LOGGER.error("The visor glass failed and is disabled until resources are reloaded", e);
            return false;
         }
      } else {
         return false;
      }
   }

   private static int cracking(float[] impacts, float wear) {
      int count = 0;

      for (int i = 0; i < 5; i++) {
         if (wear > impacts[i * 4 + 2]) {
            count++;
         }
      }

      return count;
   }

   private static float[] fallbackImpacts(float wear, float seed) {
      float[] out = new float[20];
      Random random = new Random(Float.floatToIntBits(seed) * 31L + 7L);

      for (int i = 0; i < 5; i++) {
         float angle = random.nextFloat() * (float) (Math.PI * 2);
         float dist = 0.5F + 0.4F * (float)Math.sqrt(random.nextFloat());
         out[i * 4] = (float)Math.cos(angle) * dist;
         out[i * 4 + 1] = (float)Math.sin(angle) * dist;
         out[i * 4 + 2] = i * 0.19F - 1.0E-4F;
         out[i * 4 + 3] = seed + i * 17.31F;
      }

      return out;
   }

   private static VisorGlass.CrackCache crackCache(RenderTarget main, float[] key, int width, int height, boolean broken) {
      cacheUses++;

      for (VisorGlass.CrackCache cache : caches) {
         if (cache.key != null && Arrays.equals(cache.key, key)) {
            cache.used = cacheUses;
            return cache;
         }
      }

      VisorGlass.CrackCache cache = caches[0].used <= caches[1].used ? caches[0] : caches[1];
      if (cache.textureA == -1 || cache.width != width || cache.height != height) {
         if (cache.textureA == -1) {
            cache.textureA = TextureUtil.generateTextureId();
            cache.textureB = TextureUtil.generateTextureId();
            cache.framebufferA = GL30.glGenFramebuffers();
            cache.framebufferB = GL30.glGenFramebuffers();
         }

         target(cache.textureA, cache.framebufferA, width, height);
         target(cache.textureB, cache.framebufferB, width, height);
         cache.width = width;
         cache.height = height;
      }

      RenderSystem.setShaderTexture(3, sceneTexture);
      RenderSystem.setShaderTexture(4, sceneTexture);
      GL30.glBindFramebuffer(36160, cache.framebufferA);
      crackPass.set(1.0F, 0.0F, broken ? 1.0F : 0.0F, 0.0F);
      quad();
      GL30.glBindFramebuffer(36160, cache.framebufferB);
      crackPass.set(2.0F, 0.0F, broken ? 1.0F : 0.0F, 0.0F);
      quad();
      main.bindWrite(true);
      cache.key = key;
      cache.used = cacheUses;
      return cache;
   }

   private static void target(int texture, int framebuffer, int width, int height) {
      GlStateManager._bindTexture(texture);
      GL11.glTexImage2D(3553, 0, 32856, width, height, 0, 6408, 5121, (ByteBuffer)null);
      GL11.glTexParameteri(3553, 10241, 9728);
      GL11.glTexParameteri(3553, 10240, 9728);
      GL11.glTexParameteri(3553, 10242, 33071);
      GL11.glTexParameteri(3553, 10243, 33071);
      GL30.glBindFramebuffer(36160, framebuffer);
      GL30.glFramebufferTexture2D(36160, 36064, 3553, texture, 0);
   }

   private static void quad() {
      BufferBuilder builder = Tesselator.getInstance().begin(Mode.QUADS, DefaultVertexFormat.POSITION);
      builder.addVertex(0.0F, 0.0F, 0.0F);
      builder.addVertex(1.0F, 0.0F, 0.0F);
      builder.addVertex(1.0F, 1.0F, 0.0F);
      builder.addVertex(0.0F, 1.0F, 0.0F);
      BufferUploader.drawWithShader(builder.buildOrThrow());
   }

   private static void crackSound(int impacts, float seed) {
      if (seed == lastSeed && impacts > lastImpacts) {
         Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.GLASS_BREAK, 1.6F + impacts * 0.05F, 0.4F));
      }

      lastSeed = seed;
      lastImpacts = impacts;
   }

   private static boolean beginTiming() {
      for (int i = 0; i < queries.length; i++) {
         if (waiting[i] && GL15.glGetQueryObjecti(queries[i], 34919) != 0) {
            timedNanos = timedNanos + GL33.glGetQueryObjecti64(queries[i], 34918);
            timedFrames++;
            waiting[i] = false;
         }
      }

      int i = nextQuery;
      if (waiting[i]) {
         return false;
      }

      if (queries[i] == 0) {
         queries[i] = GL15.glGenQueries();
      }

      GL15.glBeginQuery(35007, queries[i]);
      waiting[i] = true;
      nextQuery = (i + 1) % queries.length;
      return true;
   }

   public static String timingReport() {
      String report = timedFrames == 0
         ? "no frames timed"
         : String.format(Locale.ROOT, "%.3f ms over %d frames", timedNanos / 1000000.0 / timedFrames, timedFrames);
      timedNanos = 0L;
      timedFrames = 0;
      return report;
   }

   private static void copyScene(RenderTarget main, int width, int height) {
      RenderSystem.activeTexture(33984);
      if (sceneTexture == -1 || sceneWidth != width || sceneHeight != height) {
         if (sceneTexture == -1) {
            sceneTexture = TextureUtil.generateTextureId();
         }

         GlStateManager._bindTexture(sceneTexture);
         GL11.glTexImage2D(3553, 0, 32856, width, height, 0, 6408, 5121, (ByteBuffer)null);
         GL11.glTexParameteri(3553, 10241, 9987);
         GL11.glTexParameteri(3553, 10240, 9729);
         GL11.glTexParameteri(3553, 10242, 33071);
         GL11.glTexParameteri(3553, 10243, 33071);
         GL11.glTexParameteri(3553, 33085, 5);
         sceneWidth = width;
         sceneHeight = height;
      }

      GlStateManager._bindTexture(sceneTexture);
      GL30.glBindFramebuffer(36008, main.frameBufferId);
      GL11.glCopyTexSubImage2D(3553, 0, 0, 0, 0, 0, width, height);
      GL30.glGenerateMipmap(3553);
   }

   private static final class CrackCache {
      int textureA = -1;
      int textureB = -1;
      int framebufferA;
      int framebufferB;
      int width;
      int height;
      float[] key;
      long used;
   }
}
