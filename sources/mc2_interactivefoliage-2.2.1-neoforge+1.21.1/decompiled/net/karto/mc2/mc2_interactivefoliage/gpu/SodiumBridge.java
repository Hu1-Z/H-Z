package net.karto.mc2.mc2_interactivefoliage.gpu;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.lang.invoke.MethodHandles.Lookup;
import java.util.Collection;
import net.karto.mc2.mc2_interactivefoliage.ModTemplate;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;

public final class SodiumBridge {
   private static final String SODIUM = "net.caffeinemc.mods.sodium.client.";
   private static final String RENDERER = "net.caffeinemc.mods.sodium.client.render.SodiumWorldRenderer";
   private static final String MOD_ID = "sodium";
   private static final MethodHandle INSTANCE;
   private static final MethodHandle IS_BOX_VISIBLE;
   private static final MethodHandle SCHEDULE_REBUILD;
   private static final Object SPRITE_UTIL;
   private static final MethodHandle MARK_SPRITE_ACTIVE;
   private static final MethodHandle SPRITE_HAS_ANIMATION;

   private SodiumBridge() {
   }

   static boolean canSplitChunkMeshes() {
      return true;
   }

   static boolean tracksSprites() {
      return MARK_SPRITE_ACTIVE != null && SPRITE_HAS_ANIMATION != null;
   }

   static boolean animates(TextureAtlasSprite sprite) {
      try {
         return SPRITE_UTIL != null
            ? (boolean)SPRITE_HAS_ANIMATION.invokeExact((Object)SPRITE_UTIL, (TextureAtlasSprite)sprite)
            : (boolean)SPRITE_HAS_ANIMATION.invokeExact((TextureAtlasSprite)sprite);
      } catch (Throwable e) {
         return false;
      }
   }

   static void markActive(TextureAtlasSprite[] sprites) {
      try {
         for (TextureAtlasSprite sprite : sprites) {
            if (SPRITE_UTIL != null) {
               MARK_SPRITE_ACTIVE.invokeExact((Object)SPRITE_UTIL, (TextureAtlasSprite)sprite);
            } else {
               MARK_SPRITE_ACTIVE.invokeExact((TextureAtlasSprite)sprite);
            }
         }
      } catch (Throwable var5) {
      }
   }

   static boolean drawsChunks() {
      return ModTemplate.xplat().isModLoaded("sodium");
   }

   static Object renderer() {
      if (INSTANCE == null) {
         return null;
      }

      try {
         return (Object)INSTANCE.invokeExact();
      } catch (Throwable e) {
         return null;
      }
   }

   static void scheduleRebuild(int sectionX, int sectionY, int sectionZ) {
      Object renderer = renderer();
      if (renderer != null && SCHEDULE_REBUILD != null) {
         try {
            SCHEDULE_REBUILD.invokeExact((Object)renderer, (int)sectionX, (int)sectionY, (int)sectionZ, (boolean)false);
         } catch (Throwable var5) {
         }
      }
   }

   public static void onResultsUploaded(Collection<?> results) {
      if (SodiumBridge.MeshSwaps.BUILD_OUTPUT != null) {
         try {
            for (Object output : results) {
               if (SodiumBridge.MeshSwaps.BUILD_OUTPUT.isInstance(output)) {
                  Object section = (Object)SodiumBridge.MeshSwaps.SECTION.invokeExact((Object)output);
                  GpuFoliageSplit.onChunkMeshSwapped(
                     (int)SodiumBridge.MeshSwaps.CHUNK_X.invokeExact((Object)section),
                     (int)SodiumBridge.MeshSwaps.CHUNK_Y.invokeExact((Object)section),
                     (int)SodiumBridge.MeshSwaps.CHUNK_Z.invokeExact((Object)section)
                  );
               }
            }
         } catch (Throwable var4) {
         }
      }
   }

   static boolean isVisible(Object renderer, double minX, double minY, double minZ, double maxX, double maxY, double maxZ) {
      try {
         return (boolean)IS_BOX_VISIBLE.invokeExact((Object)renderer, (double)minX, (double)minY, (double)minZ, (double)maxX, (double)maxY, (double)maxZ);
      } catch (Throwable e) {
         return true;
      }
   }

   static {
      MethodHandle instance = null;
      MethodHandle isBoxVisible = null;
      MethodHandle scheduleRebuild = null;
      if (ModTemplate.xplat().isModLoaded("sodium")) {
         try {
            Class<?> renderer = Class.forName("net.caffeinemc.mods.sodium.client.render.SodiumWorldRenderer");
            Lookup lookup = MethodHandles.publicLookup();
            instance = lookup.findStatic(renderer, "instanceNullable", MethodType.methodType(renderer)).asType(MethodType.methodType(Object.class));
            isBoxVisible = lookup.findVirtual(
                  renderer,
                  "isBoxVisible",
                  MethodType.methodType(boolean.class, double.class, double.class, double.class, double.class, double.class, double.class)
               )
               .asType(MethodType.methodType(boolean.class, Object.class, double.class, double.class, double.class, double.class, double.class, double.class));
            scheduleRebuild = lookup.findVirtual(
                  renderer, "scheduleRebuildForChunk", MethodType.methodType(void.class, int.class, int.class, int.class, boolean.class)
               )
               .asType(MethodType.methodType(void.class, Object.class, int.class, int.class, int.class, boolean.class));
         } catch (ReflectiveOperationException e) {
            ModTemplate.LOGGER
               .warn(
                  "Sodium is installed but could not be reached; foliage will be culled by the camera frustum only, and near foliage may keep being drawn by the chunk mesh until something else rebuilds it",
                  e
               );
            instance = null;
            isBoxVisible = null;
            scheduleRebuild = null;
         }
      }

      INSTANCE = instance;
      IS_BOX_VISIBLE = isBoxVisible;
      SCHEDULE_REBUILD = scheduleRebuild;
      instance = null;
      isBoxVisible = null;
      scheduleRebuild = null;
      if (ModTemplate.xplat().isModLoaded("sodium")) {
         Lookup lookup = MethodHandles.publicLookup();

         try {
            Class<?> api = Class.forName("net.caffeinemc.mods.sodium.api.texture.SpriteUtil");
            instance = (MethodHandle)api.getField("INSTANCE").get(null);
            isBoxVisible = lookup.findVirtual(api, "markSpriteActive", MethodType.methodType(void.class, TextureAtlasSprite.class))
               .asType(MethodType.methodType(void.class, Object.class, TextureAtlasSprite.class));
            scheduleRebuild = lookup.findVirtual(api, "hasAnimation", MethodType.methodType(boolean.class, TextureAtlasSprite.class))
               .asType(MethodType.methodType(boolean.class, Object.class, TextureAtlasSprite.class));
         } catch (ReflectiveOperationException | LinkageError e) {
            instance = null;

            try {
               Class<?> old = Class.forName("me.jellysquid.mods.sodium.client.render.texture.SpriteUtil");
               isBoxVisible = lookup.findStatic(old, "markSpriteActive", MethodType.methodType(void.class, TextureAtlasSprite.class));
               scheduleRebuild = lookup.findStatic(old, "hasAnimation", MethodType.methodType(boolean.class, TextureAtlasSprite.class));
            } catch (ReflectiveOperationException | LinkageError missing) {
               isBoxVisible = null;
               scheduleRebuild = null;
               ModTemplate.LOGGER
                  .warn(
                     "Sodium is installed, but not a version whose animated textures the GPU foliage renderer can keep moving; animated foliage textures may stand still near the player"
                  );
            }
         }
      }

      SPRITE_UTIL = instance;
      MARK_SPRITE_ACTIVE = isBoxVisible;
      SPRITE_HAS_ANIMATION = scheduleRebuild;
   }

   private static final class MeshSwaps {
      private static final String SECTION_OWNER = "net.caffeinemc.mods.sodium.client.render.chunk.compile.BuilderTaskOutput";
      private static final String SECTION_FIELD = "render";
      static final Class<?> BUILD_OUTPUT;
      static final MethodHandle SECTION;
      static final MethodHandle CHUNK_X;
      static final MethodHandle CHUNK_Y;
      static final MethodHandle CHUNK_Z;

      static {
         Class<?> buildOutput = null;
         MethodHandle section = null;
         MethodHandle chunkX = null;
         MethodHandle chunkY = null;
         MethodHandle chunkZ = null;

         try {
            Class<?> taskOutput = Class.forName("net.caffeinemc.mods.sodium.client.render.chunk.compile.BuilderTaskOutput");
            Class<?> renderSection = Class.forName("net.caffeinemc.mods.sodium.client.render.chunk.RenderSection");
            Lookup lookup = MethodHandles.publicLookup();
            section = lookup.findGetter(taskOutput, "render", renderSection).asType(MethodType.methodType(Object.class, Object.class));
            MethodType coordinate = MethodType.methodType(int.class);
            MethodType erased = MethodType.methodType(int.class, Object.class);
            chunkX = lookup.findVirtual(renderSection, "getChunkX", coordinate).asType(erased);
            chunkY = lookup.findVirtual(renderSection, "getChunkY", coordinate).asType(erased);
            chunkZ = lookup.findVirtual(renderSection, "getChunkZ", coordinate).asType(erased);
            buildOutput = Class.forName("net.caffeinemc.mods.sodium.client.render.chunk.compile.ChunkBuildOutput");
         } catch (ReflectiveOperationException e) {
            ModTemplate.LOGGER.warn("Sodium's chunk build results could not be read; foliage handed back to the chunk mesh may blink out for a moment", e);
            buildOutput = null;
         }

         BUILD_OUTPUT = buildOutput;
         SECTION = section;
         CHUNK_X = chunkX;
         CHUNK_Y = chunkY;
         CHUNK_Z = chunkZ;
      }
   }
}
