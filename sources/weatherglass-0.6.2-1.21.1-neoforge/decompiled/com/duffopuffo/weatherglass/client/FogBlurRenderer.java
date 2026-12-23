package com.duffopuffo.weatherglass.client;

import com.duffopuffo.weatherglass.WeatherGlass;
import com.duffopuffo.weatherglass.WeatherGlassConfig;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat.Mode;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.PostChain;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.AxisDirection;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;
import org.joml.Matrix4fStack;

public final class FogBlurRenderer {
   private static final ResourceLocation[] CHAINS = new ResourceLocation[]{
      ResourceLocation.fromNamespaceAndPath("weatherglass", "shaders/post/fog_blur_1.json"),
      ResourceLocation.fromNamespaceAndPath("weatherglass", "shaders/post/fog_blur_2.json"),
      ResourceLocation.fromNamespaceAndPath("weatherglass", "shaders/post/fog_blur_3.json")
   };
   private static final float INSET = 0.01F;
   private static final int MOST = 1024;
   private static final float[] WHOLE = new float[]{1.0F, 1.0F, 1.0F, 1.0F};
   @Nullable
   private static PostChain chain;
   private static int chainStrength;
   @Nullable
   private static ResourceManager chainResources;
   private static int chainWidth;
   private static int chainHeight;
   private static boolean chainFailed;
   private static boolean registered;
   @Nullable
   private static Method irisInstance;
   @Nullable
   private static Method irisInUse;
   private static boolean irisLooked;
   public static volatile int lastFaces;
   private static final List<FogBlurRenderer.Cached> SHAPES = new ArrayList<>();
   private static final List<FogBlurRenderer.Cached> RIMS = new ArrayList<>();
   private static final List<float[]> MASK_QUADS = new ArrayList<>();
   private static final List<FogBlurRenderer.Cached> MASK_OWNERS = new ArrayList<>();
   private static final Map<FogBlur.Face, FogBlurRenderer.Cached> CACHE = new HashMap<>();
   private static final int CACHE_TICKS = 10;
   private static long cachedAt = Long.MIN_VALUE;

   private FogBlurRenderer() {
   }

   public static void registered() {
      FogBlur.setSelfDrawn(true);
   }

   private static FogBlurRenderer.Cached cached(ClientLevel level, FogBlur.Face face) {
      return CACHE.computeIfAbsent(face, f -> new FogBlurRenderer.Cached(level, f));
   }

   public static void frame(Matrix4f modelView, @Nullable Frustum frustum, float partialTick) {
      long start = System.nanoTime();
      Matrix4fStack stack = RenderSystem.getModelViewStack();
      stack.pushMatrix();
      stack.set(modelView);
      RenderSystem.applyModelViewMatrix();

      try {
         render(frustum, partialTick);
      } finally {
         stack.popMatrix();
         RenderSystem.applyModelViewMatrix();
      }

      FogBlur.renderNanos = FogBlur.renderNanos + (System.nanoTime() - start);
      FogBlur.frame();
   }

   private static void render(@Nullable Frustum frustum, float partialTick) {
      lastFaces = 0;
      Minecraft mc = Minecraft.getInstance();
      ClientLevel level = mc.level;
      WeatherGlassConfig config = WeatherGlassConfig.get();
      if (level != null && config.snowOn() && config.inside) {
         Vec3 camera = mc.gameRenderer.getMainCamera().getPosition();
         List<FogBlur.Face> faces = FogBlur.visible(camera);
         if (!faces.isEmpty()) {
            long now = level.getGameTime();
            if (now < cachedAt || now >= cachedAt + 10L) {
               CACHE.clear();
               cachedAt = now;
            }

            float cover = FogCover.cover();
            boolean rims = FilmSprites.rimVisibility() > 0.0F;
            SHAPES.clear();
            RIMS.clear();

            for (FogBlur.Face face : faces) {
               FogBlurRenderer.Cached c = cached(level, face);
               if (c.drawn && (frustum == null || frustum.isVisible(c.box))) {
                  c.update(now, cover);
                  if (c.fogged() && SHAPES.size() < 1024) {
                     SHAPES.add(c);
                  }

                  if (rims && c.edges != 0 && c.slot < 0 && RIMS.size() < 1024) {
                     RIMS.add(c);
                  }
               }
            }

            if (!SHAPES.isEmpty() || !RIMS.isEmpty()) {
               RenderTarget main = mc.getMainRenderTarget();
               boolean shaders = shaderPack();
               float strength = FogBlur.strength();
               if (!SHAPES.isEmpty() && !shaders && config.fogBlur != 0 && strength > 0.02F) {
                  blur(mc, config, main, camera, strength, partialTick);
               }

               fog(mc, config, camera);
               lastFaces = SHAPES.size();
            }
         }
      }
   }

   @Nullable
   private static PostChain chain(Minecraft mc, int strength, RenderTarget main) {
      ResourceManager resources = mc.getResourceManager();
      if (chain != null && (chainStrength != strength || chainResources != resources)) {
         chain.close();
         chain = null;
         chainFailed = false;
      }

      if (chain == null && !chainFailed) {
         try {
            chain = new PostChain(mc.getTextureManager(), resources, main, CHAINS[strength - 1]);
            chainStrength = strength;
            chainResources = resources;
            chainWidth = -1;
         } catch (Exception e) {
            WeatherGlass.LOG.warn("Weather Glass: the fog blur could not be made", e);
            chainFailed = true;
         }
      }

      if (chain != null && (chainWidth != main.width || chainHeight != main.height)) {
         chain.resize(main.width, main.height);
         chainWidth = main.width;
         chainHeight = main.height;
      }

      return chain;
   }

   private static void blur(Minecraft mc, WeatherGlassConfig config, RenderTarget main, Vec3 camera, float strength, float partialTick) {
      PostChain chain = chain(mc, config.fogBlur, main);
      if (chain != null) {
         int alpha = Math.round(strength * 0.95F * 255.0F);
         MASK_QUADS.clear();
         MASK_OWNERS.clear();

         for (FogBlurRenderer.Cached shape : SHAPES) {
            if (shape.slot < 0) {
               MASK_QUADS.add(new float[]{shape.u0, shape.u1, 0.0F, 1.0F, alpha});
               MASK_OWNERS.add(shape);
            } else {
               for (float[] s : shape.strips) {
                  float u0 = Math.max(s[0], shape.u0);
                  float u1 = Math.min(s[1], shape.u1);
                  if (u1 > u0) {
                     MASK_QUADS.add(new float[]{u0, u1, s[2], s[3], Math.round(alpha * s[4])});
                     MASK_OWNERS.add(shape);
                  }
               }
            }
         }

         if (!MASK_QUADS.isEmpty()) {
            RenderTarget mask = chain.getTempTarget("mask");
            mask.setClearColor(0.0F, 0.0F, 0.0F, 0.0F);
            mask.clear(Minecraft.ON_OSX);
            mask.copyDepthFrom(main);
            mask.bindWrite(false);
            RenderSystem.enableDepthTest();
            RenderSystem.depthFunc(515);
            RenderSystem.depthMask(false);
            RenderSystem.disableBlend();
            RenderSystem.disableCull();
            RenderSystem.setShader(GameRenderer::getPositionColorShader);
            BufferBuilder builder = Tesselator.getInstance().begin(Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);

            for (int i = 0; i < MASK_QUADS.size(); i++) {
               float[] q = MASK_QUADS.get(i);
               FogBlurRenderer.Cached shape = MASK_OWNERS.get(i);
               maskQuad(builder, shape.face.pos(), shape.face.side(), shape.plane, camera, (int)q[4], shape.thickness, q[0], q[1], q[2], q[3]);
            }

            BufferUploader.drawWithShader(builder.buildOrThrow());
            RenderSystem.depthMask(true);
            RenderSystem.enableCull();
            chain.process(partialTick);
            main.copyDepthFrom(mask);
            main.bindWrite(false);
            RenderSystem.enableDepthTest();
            RenderSystem.depthMask(true);
         }
      }
   }

   private static void fog(Minecraft mc, WeatherGlassConfig config, Vec3 camera) {
      int drawn = 0;

      for (FogBlurRenderer.Cached shape : SHAPES) {
         if (config.condensationOn() || shape.slot >= 0) {
            drawn++;
         }
      }

      int count = drawn + RIMS.size();
      if (count != 0) {
         TextureAtlas atlas = mc.getModelManager().getAtlas(TextureAtlas.LOCATION_BLOCKS);
         int pixels = FilmSprites.PIXELS[FilmSprites.res(config.snowPixels)];
         RenderType type = RenderType.entityTranslucent(TextureAtlas.LOCATION_BLOCKS, false);
         BufferBuilder builder = Tesselator.getInstance().begin(Mode.QUADS, type.format());

         for (FogBlurRenderer.Cached shape : SHAPES) {
            if (config.condensationOn() || shape.slot >= 0) {
               ResourceLocation id = shape.slot >= 0
                  ? FilmSprites.fogRunId(pixels, shape.slot)
                  : FilmSprites.insideFrostId(pixels, shape.edges + 16 * shape.variant);
               fogQuad(
                  builder,
                  shape.face.pos(),
                  shape.face.side(),
                  shape.plane,
                  camera,
                  atlas.getSprite(id),
                  shape.light,
                  shape.thickness,
                  shape.u0,
                  shape.u1,
                  0.005F
               );
            }
         }

         for (FogBlurRenderer.Cached rim : RIMS) {
            ResourceLocation id = FilmSprites.rimId(pixels, rim.edges + 16 * rim.variant);
            fogQuad(builder, rim.face.pos(), rim.face.side(), rim.plane, camera, atlas.getSprite(id), rim.light, WHOLE, rim.u0, rim.u1, 0.003F);
         }

         type.draw(builder.buildOrThrow());
      }
   }

   private static void fogQuad(
      BufferBuilder builder,
      BlockPos pos,
      Direction side,
      float plane,
      Vec3 camera,
      TextureAtlasSprite sprite,
      int[] light,
      float[] thickness,
      float u0,
      float u1,
      float inner
   ) {
      float x0 = (float)(pos.getX() - camera.x);
      float y0 = (float)(pos.getY() - camera.y);
      float z0 = (float)(pos.getZ() - camera.z);
      float depth = plane - (side.getAxisDirection() == AxisDirection.POSITIVE ? inner : -inner);

      for (int corner = 0; corner < 4; corner++) {
         float u = corner < 2 ? u0 : u1;
         float v = corner != 1 && corner != 2 ? 0.0F : 1.0F;
         float x;
         float z;
         switch (side) {
            case SOUTH:
               x = x0 + u;
               z = z0 + depth;
               break;
            case NORTH:
               x = x0 + 1.0F - u;
               z = z0 + depth;
               break;
            case EAST:
               x = x0 + depth;
               z = z0 + 1.0F - u;
               break;
            default:
               x = x0 + depth;
               z = z0 + u;
         }

         float along = FilmLight.along(side, x - x0, z - z0);
         int lit = FilmLight.at(light, 0, along, 1.0F - v);
         int alpha = Math.round(FogCover.at(thickness, along, 1.0F - v) * 255.0F);
         builder.addVertex(
            x,
            y0 + 1.0F - v,
            z,
            alpha << 24 | 16777215,
            sprite.getU0() + (sprite.getU1() - sprite.getU0()) * u,
            sprite.getV0() + (sprite.getV1() - sprite.getV0()) * v,
            OverlayTexture.NO_OVERLAY,
            lit,
            side.getStepX(),
            0.0F,
            side.getStepZ()
         );
      }
   }

   private static void strips(List<float[]> out, float[] density, int size) {
      for (int x = 0; x < size; x++) {
         int y = 0;

         while (y < size) {
            float c = density[y * size + x];
            if (c < 0.04F) {
               y++;
            } else {
               int level = Math.round(c * 8.0F);
               int end = y + 1;

               while (end < size && Math.round(density[end * size + x] * 8.0F) == level) {
                  end++;
               }

               out.add(new float[]{(float)x / size, (float)(x + 1) / size, (float)y / size, (float)end / size, level / 8.0F});
               y = end;
            }
         }
      }
   }

   private static void maskQuad(
      BufferBuilder builder, BlockPos pos, Direction side, float plane, Vec3 camera, int alpha, float[] thickness, float u0, float u1, float v0, float v1
   ) {
      float x0 = (float)(pos.getX() - camera.x);
      float y0 = (float)(pos.getY() - camera.y);
      float z0 = (float)(pos.getZ() - camera.z);
      float top = y0 + 1.0F - v0;
      float bottom = y0 + 1.0F - v1;
      float depth = plane - (side.getAxisDirection() == AxisDirection.POSITIVE ? 0.01F : -0.01F);

      float a0 = switch (side) {
         case SOUTH, WEST -> u0;
         default -> 1.0F - u1;
      };

      float a1 = switch (side) {
         case SOUTH, WEST -> u1;
         default -> 1.0F - u0;
      };
      int lowA0 = Math.round(alpha * FogCover.at(thickness, a0, 1.0F - v1));
      int lowA1 = Math.round(alpha * FogCover.at(thickness, a1, 1.0F - v1));
      int highA1 = Math.round(alpha * FogCover.at(thickness, a1, 1.0F - v0));
      int highA0 = Math.round(alpha * FogCover.at(thickness, a0, 1.0F - v0));
      switch (side) {
         case SOUTH:
         case NORTH:
            float z = z0 + depth;
            vertex(builder, x0 + a0, bottom, z, lowA0);
            vertex(builder, x0 + a1, bottom, z, lowA1);
            vertex(builder, x0 + a1, top, z, highA1);
            vertex(builder, x0 + a0, top, z, highA0);
            break;
         default:
            float x = x0 + depth;
            vertex(builder, x, bottom, z0 + a0, lowA0);
            vertex(builder, x, bottom, z0 + a1, lowA1);
            vertex(builder, x, top, z0 + a1, highA1);
            vertex(builder, x, top, z0 + a0, highA0);
      }
   }

   private static void vertex(BufferBuilder builder, float x, float y, float z, int alpha) {
      builder.addVertex(x, y, z).setColor(255, 255, 255, alpha);
   }

   static boolean shaderPack() {
      if (!irisLooked) {
         irisLooked = true;

         try {
            Class<?> api = Class.forName("net.irisshaders.iris.api.v0.IrisApi");
            irisInstance = api.getMethod("getInstance");
            irisInUse = api.getMethod("isShaderPackInUse");
         } catch (ClassNotFoundException var2) {
         } catch (ReflectiveOperationException e) {
            WeatherGlass.LOG.warn("Iris found but not its API: the fog blur stays on", e);
         }
      }

      if (irisInstance != null && irisInUse != null) {
         try {
            return (Boolean)irisInUse.invoke(irisInstance.invoke(null));
         } catch (ReflectiveOperationException e) {
            return false;
         }
      } else {
         return false;
      }
   }

   private static final class Cached {
      final FogBlur.Face face;
      final boolean drawn;
      final float plane;
      final float u0;
      final float u1;
      final int[] light;
      final float[] distances;
      final int edges;
      final int variant;
      final AABB box;
      long tick = Long.MIN_VALUE;
      float[] thickness = FogBlurRenderer.WHOLE;
      int slot = -1;
      final List<float[]> strips = new ArrayList<>();

      Cached(ClientLevel level, FogBlur.Face face) {
         this.face = face;
         BlockPos pos = face.pos();
         Direction side = face.side();
         float[] span = FilmLayout.span(level.getBlockState(pos), side);
         this.drawn = span != null;
         this.plane = span == null ? 0.0F : span[0];
         boolean flipped = side == Direction.NORTH || side == Direction.EAST;
         this.u0 = span == null ? 0.0F : (flipped ? 1.0F - span[2] : span[1]);
         this.u1 = span == null ? 0.0F : (flipped ? 1.0F - span[1] : span[2]);
         this.light = FilmLight.corners(level, pos, side);
         this.distances = FogCover.distances(level, pos, side);
         this.edges = RainExposure.windowEdges(level, pos, side);
         this.variant = FrostPattern.rimVariant(pos, side);
         this.box = new AABB(pos);
      }

      void update(long now, float cover) {
         if (this.tick != now) {
            this.tick = now;
            this.slot = FogRuns.slot(this.face.pos(), this.face.side());
            float[] density = this.slot >= 0 ? FogRuns.density(this.face.pos(), this.face.side()) : null;
            this.strips.clear();
            if (density != null) {
               this.thickness = FogBlurRenderer.WHOLE;
               FogBlurRenderer.strips(this.strips, density, FogRuns.size());
            } else {
               this.thickness = FogCover.factors(this.distances, cover);
               this.slot = -1;
            }
         }
      }

      boolean fogged() {
         return this.slot >= 0 || Math.max(Math.max(this.thickness[0], this.thickness[1]), Math.max(this.thickness[2], this.thickness[3])) > 0.0F;
      }
   }
}
