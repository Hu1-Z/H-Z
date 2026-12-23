package net.karto.mc2.mc2_interactivefoliage.gpu;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.lang.invoke.MethodHandles.Lookup;
import net.karto.mc2.mc2_interactivefoliage.ModTemplate;

public final class VulkanBridge {
   private static final String VULKAN = "net.vulkanmod.render.chunk.";
   private static final boolean LOADED = ModTemplate.xplat().isModLoaded("vulkanmod");
   private static final boolean DEVICE = false;
   private static final boolean SUPPORTED = true;
   private static final Class<?> RENDER_REGION = LOADED ? find("net.vulkanmod.render.chunk.build.RenderRegion") : null;
   private static boolean warned;

   private VulkanBridge() {
   }

   static boolean drawsChunks() {
      return LOADED;
   }

   static boolean keepsRendererOut() {
      return LOADED && VulkanLegacyDraw.failed();
   }

   static boolean drawsThroughItself() {
      return LOADED;
   }

   static boolean swapsColours() {
      if (LOADED) {
      }

      return false;
   }

   static boolean isChunkBuild(Object level) {
      return RENDER_REGION != null && RENDER_REGION.isInstance(level);
   }

   public static void onSectionUpdated(Object result) {
      if (VulkanBridge.Uploads.SECTION != null) {
         try {
            if (VulkanBridge.Uploads.FULL_UPDATE != null && !(boolean)VulkanBridge.Uploads.FULL_UPDATE.invokeExact((Object)result)) {
               return;
            }

            Object section = (Object)VulkanBridge.Uploads.SECTION.invokeExact((Object)result);
            GpuFoliageSplit.onChunkMeshSwapped(
               (int)VulkanBridge.Uploads.X.invokeExact((Object)section) >> 4,
               (int)VulkanBridge.Uploads.Y.invokeExact((Object)section) >> 4,
               (int)VulkanBridge.Uploads.Z.invokeExact((Object)section) >> 4
            );
         } catch (Throwable e) {
            if (!warned) {
               warned = true;
               ModTemplate.LOGGER
                  .warn(
                     "VulkanMod's chunk uploads can't be followed by the GPU foliage renderer; foliage may show twice or not at all for a moment as it changes hands",
                     e
                  );
            }
         }
      }
   }

   private static Class<?> find(String name) {
      try {
         return Class.forName(name, false, VulkanBridge.class.getClassLoader());
      } catch (ClassNotFoundException | LinkageError e) {
         return null;
      }
   }

   private static final class Uploads {
      static final MethodHandle SECTION;
      static final MethodHandle FULL_UPDATE;
      static final MethodHandle X;
      static final MethodHandle Y;
      static final MethodHandle Z;

      static {
         MethodHandle section = null;
         MethodHandle fullUpdate = null;
         MethodHandle x = null;
         MethodHandle y = null;
         MethodHandle z = null;

         try {
            Class<?> result = Class.forName("net.vulkanmod.render.chunk.build.task.CompileResult");
            Class<?> renderSection = Class.forName("net.vulkanmod.render.chunk.RenderSection");
            Lookup lookup = MethodHandles.publicLookup();
            section = lookup.findGetter(result, "renderSection", renderSection).asType(MethodType.methodType(Object.class, Object.class));
            MethodType offset = MethodType.methodType(int.class);
            MethodType erased = MethodType.methodType(int.class, Object.class);

            try {
               x = lookup.findVirtual(renderSection, "xOffset", offset).asType(erased);
               y = lookup.findVirtual(renderSection, "yOffset", offset).asType(erased);
               z = lookup.findVirtual(renderSection, "zOffset", offset).asType(erased);
            } catch (ReflectiveOperationException e) {
               x = lookup.findGetter(renderSection, "xOffset", int.class).asType(erased);
               y = lookup.findGetter(renderSection, "yOffset", int.class).asType(erased);
               z = lookup.findGetter(renderSection, "zOffset", int.class).asType(erased);
            }

            try {
               fullUpdate = lookup.findGetter(result, "fullUpdate", boolean.class).asType(MethodType.methodType(boolean.class, Object.class));
            } catch (ReflectiveOperationException e) {
               fullUpdate = null;
            }
         } catch (ReflectiveOperationException | LinkageError e) {
            section = null;
            ModTemplate.LOGGER.warn("VulkanMod is installed, but not a version whose chunk uploads the GPU foliage renderer can follow", e);
         }

         SECTION = section;
         FULL_UPDATE = fullUpdate;
         X = x;
         Y = y;
         Z = z;
      }
   }
}
