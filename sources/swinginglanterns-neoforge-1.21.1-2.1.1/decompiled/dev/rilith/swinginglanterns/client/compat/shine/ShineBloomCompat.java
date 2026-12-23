package dev.rilith.swinginglanterns.client.compat.shine;

import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.PoseStack;
import dev.rilith.swinginglanterns.SwingingLanterns;
import dev.rilith.swinginglanterns.client.util.ClientLanternRenderHelper;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Map.Entry;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.client.renderer.MultiBufferSource.BufferSource;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;
import org.lwjgl.opengl.GL20;
import org.lwjgl.opengl.GL30;

public final class ShineBloomCompat {
   private static final String IRIS_API_CLASS = "net.irisshaders.iris.api.v0.IrisApi";
   private static final int[] BLOOM_BUFFERS = new int[]{36064, 36065};
   private static final int[] BLOOM_AND_RIM_BUFFERS = new int[]{36064, 36065, 36066};
   private static final RandomSource RANDOM = RandomSource.create();
   private static final Map<RenderType, ByteBufferBuilder> ALLOCATORS = new HashMap<>();
   private static final Map<RenderType, BufferBuilder> PENDING = new LinkedHashMap<>();
   private static boolean resolved;
   private static boolean usable;
   private static boolean loggedActive;
   private static boolean loggedNoMainBuffer;
   private static ShaderInstance checkedCutout;
   private static ShaderInstance checkedCutoutMipped;
   private static boolean terrainShadersPatched;
   private static Method getBlockSourceStrength;
   private static Method isRimLightIncluded;
   private static Method pushBlockStrength;
   private static Method popBlockStrength;
   private static Method pushRimLightIncluded;
   private static Method popRimLightIncluded;
   private static Method enterTerrainPass;
   private static Method exitTerrainPass;
   private static Method bloomCaptureEnabled;
   private static Method rimCaptureEnabled;
   private static boolean irisLookedUp;
   private static Object irisApi;
   private static Method irisShaderPackInUse;

   private ShineBloomCompat() {
   }

   public static boolean tessellate(
      BlockRenderDispatcher blocks, BlockState state, BlockPos pos, BlockAndTintGetter world, PoseStack matrices, BufferSource immediate, int overlay
   ) {
      if (world == null || !isAvailable()) {
         return false;
      }

      if (immediate == null) {
         if (!loggedNoMainBuffer) {
            loggedNoMainBuffer = true;
            SwingingLanterns.LOGGER
               .info("Shine is active but the main pass buffer is not available here; swinging lanterns use their ordinary rendering in this pass");
         }

         return false;
      } else {
         if (!terrainShadersPatched()) {
            return false;
         }

         if (!loggedActive) {
            loggedActive = true;
            SwingingLanterns.LOGGER
               .info("Shine detected: swinging lanterns and chains are drawn through its terrain path for bloom, rim light and coloured light");
         }

         RenderType layer = ItemBlockRenderTypes.getMovingBlockRenderType(state);
         if (layer == RenderType.translucentMovingBlock()) {
            return false;
         }

         double previousStrength;
         boolean previousRim;
         try {
            previousStrength = (Double)pushBlockStrength.invoke(null, (Double)getBlockSourceStrength.invoke(null, state));
            previousRim = (Boolean)pushRimLightIncluded.invoke(null, (Boolean)isRimLightIncluded.invoke(null, state));
         } catch (ReflectiveOperationException | RuntimeException | LinkageError failure) {
            disable(failure);
            return false;
         }

         BufferBuilder builder = PENDING.computeIfAbsent(
            layer, key -> new BufferBuilder(ALLOCATORS.computeIfAbsent(key, size -> new ByteBufferBuilder(size.bufferSize())), key.mode(), key.format())
         );

         try {
            ClientLanternRenderHelper.withFullSizeLanternRender(
               () -> blocks.getModelRenderer()
                  .tesselateBlock(world, blocks.getBlockModel(state), state, pos, matrices, builder, false, RANDOM, state.getSeed(pos), overlay)
            );
         } finally {
            try {
               popRimLightIncluded.invoke(null, previousRim);
               popBlockStrength.invoke(null, previousStrength);
            } catch (ReflectiveOperationException | RuntimeException | LinkageError failure) {
               disable(failure);
            }
         }

         return true;
      }
   }

   public static void flush() {
      if (!PENDING.isEmpty()) {
         boolean bloom = usable && captureEnabled(bloomCaptureEnabled);
         boolean rim = usable && captureEnabled(rimCaptureEnabled);
         boolean entered = false;

         try {
            if (usable) {
               enterTerrainPass.invoke(null);
               entered = true;
               if (rim) {
                  GL20.glDrawBuffers(BLOOM_AND_RIM_BUFFERS);
               } else if (bloom) {
                  GL20.glDrawBuffers(BLOOM_BUFFERS);
               }
            }
         } catch (ReflectiveOperationException | RuntimeException | LinkageError failure) {
            disable(failure);
         }

         try {
            for (Entry<RenderType, BufferBuilder> entry : PENDING.entrySet()) {
               MeshData built = entry.getValue().build();
               if (built != null) {
                  entry.getKey().draw(built);
               }
            }
         } finally {
            PENDING.clear();
            if (bloom || rim) {
               GL20.glDrawBuffers(36064);
            }

            if (entered) {
               try {
                  exitTerrainPass.invoke(null);
               } catch (ReflectiveOperationException | RuntimeException | LinkageError failure) {
                  disable(failure);
               }
            }
         }
      }
   }

   private static boolean terrainShadersPatched() {
      ShaderInstance cutout = GameRenderer.getRendertypeCutoutShader();
      ShaderInstance cutoutMipped = GameRenderer.getRendertypeCutoutMippedShader();
      if (cutout != null && cutoutMipped != null) {
         if (cutout != checkedCutout || cutoutMipped != checkedCutoutMipped) {
            checkedCutout = cutout;
            checkedCutoutMipped = cutoutMipped;
            boolean cutoutPatched = hasShineOutputs(cutout);
            boolean mippedPatched = hasShineOutputs(cutoutMipped);
            terrainShadersPatched = cutoutPatched && mippedPatched;
            if (!terrainShadersPatched) {
               SwingingLanterns.LOGGER
                  .info(
                     "Shine is active but the vanilla terrain shaders do not carry its outputs (cutout {}, cutout_mipped {}); swinging lanterns keep their ordinary rendering",
                     cutoutPatched,
                     mippedPatched
                  );
            }
         }

         return terrainShadersPatched;
      } else {
         return false;
      }
   }

   private static boolean hasShineOutputs(ShaderInstance program) {
      int id = program.getId();
      return GL30.glGetFragDataLocation(id, "bloomColor") >= 0 && GL20.glGetUniformLocation(id, "u_ShineColoredLightCount") >= 0;
   }

   private static boolean captureEnabled(Method probe) {
      try {
         return (Boolean)probe.invoke(null);
      } catch (ReflectiveOperationException | RuntimeException | LinkageError failure) {
         return false;
      }
   }

   private static boolean isAvailable() {
      if (!resolved) {
         resolved = true;
         usable = resolve();
      }

      return usable && !isShaderPackInUse();
   }

   private static boolean resolve() {
      Class<?> selection = loadClass("com.bloom.client.selection.BloomSelection");
      Class<?> selectionState = loadClass("com.bloom.client.selection.BloomSelectionState");
      Class<?> rimSelection = loadClass("com.bloom.client.rimlight.RimLightSelection");
      Class<?> terrainContext = loadClass("com.bloom.client.render.TerrainRenderContext");
      Class<?> postProcessor = loadClass("com.bloom.client.render.BloomPostProcessor");
      Class<?> rimRenderer = loadClass("com.bloom.client.rimlight.render.RimLightRenderer");
      if (selection != null && selectionState != null && rimSelection != null && terrainContext != null && postProcessor != null && rimRenderer != null) {
         try {
            getBlockSourceStrength = selection.getMethod("getBlockSourceStrength", BlockState.class);
            isRimLightIncluded = rimSelection.getMethod("isBlockIncluded", BlockState.class);
            pushBlockStrength = selectionState.getMethod("pushBlockStrength", double.class);
            popBlockStrength = selectionState.getMethod("popBlockStrength", double.class);
            pushRimLightIncluded = selectionState.getMethod("pushRimLightIncluded", boolean.class);
            popRimLightIncluded = selectionState.getMethod("popRimLightIncluded", boolean.class);
            enterTerrainPass = terrainContext.getMethod("enterTerrainPass");
            exitTerrainPass = terrainContext.getMethod("exitTerrainPass");
            bloomCaptureEnabled = postProcessor.getMethod("isCaptureEnabledThisFrame");
            rimCaptureEnabled = rimRenderer.getMethod("isMaskCaptureEnabledThisFrame");
            return true;
         } catch (ReflectiveOperationException | RuntimeException | LinkageError failure) {
            SwingingLanterns.LOGGER
               .info("Shine is present but not the 2.x layout this mod knows; swinging lanterns keep their ordinary rendering ({})", failure.toString());
            return false;
         }
      } else {
         return false;
      }
   }

   private static void disable(Throwable failure) {
      if (usable) {
         SwingingLanterns.LOGGER.warn("Shine's terrain path stopped working; swinging lanterns fall back to their ordinary rendering", failure);
      }

      usable = false;
   }

   private static boolean isShaderPackInUse() {
      if (!irisLookedUp) {
         irisLookedUp = true;

         try {
            Class<?> api = loadClass("net.irisshaders.iris.api.v0.IrisApi");
            if (api != null) {
               irisApi = api.getMethod("getInstance").invoke(null);
               irisShaderPackInUse = api.getMethod("isShaderPackInUse");
            }
         } catch (ReflectiveOperationException | RuntimeException | LinkageError ignored) {
            irisApi = null;
            irisShaderPackInUse = null;
         }
      }

      if (irisShaderPackInUse == null) {
         return false;
      }

      try {
         return Boolean.TRUE.equals(irisShaderPackInUse.invoke(irisApi));
      } catch (ReflectiveOperationException | RuntimeException ignored) {
         return true;
      }
   }

   private static Class<?> loadClass(String name) {
      ClassLoader contextLoader = Thread.currentThread().getContextClassLoader();
      ClassLoader fallbackLoader = ShineBloomCompat.class.getClassLoader();

      try {
         return Class.forName(name, false, contextLoader == null ? fallbackLoader : contextLoader);
      } catch (Throwable firstFailure) {
         if (fallbackLoader != null && fallbackLoader != contextLoader) {
            try {
               return Class.forName(name, false, fallbackLoader);
            } catch (Throwable var5) {
            }
         }

         return null;
      }
   }
}
