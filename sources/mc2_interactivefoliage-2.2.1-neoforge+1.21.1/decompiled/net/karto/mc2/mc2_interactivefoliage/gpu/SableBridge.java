package net.karto.mc2.mc2_interactivefoliage.gpu;

import java.lang.reflect.Method;
import java.nio.file.Files;
import java.nio.file.Path;
import net.karto.mc2.mc2_interactivefoliage.ModTemplate;
import net.minecraft.client.Minecraft;
import net.minecraft.world.level.Level;
import org.joml.Quaterniond;
import org.joml.Quaterniondc;
import org.joml.Vector3d;
import org.joml.Vector3dc;

final class SableBridge {
   static final boolean LOADED = ModTemplate.xplat().isModLoaded("sable");
   static final boolean LOG = LOADED && Files.exists(Path.of("mc2-foliage-sable"));
   private static volatile boolean failed;
   private static Method shadesByFacing;
   private static boolean shadesByFacingSought;

   private SableBridge() {
   }

   static boolean inPlot(int chunkX, int chunkZ) {
      if (LOADED && !failed) {
         Level level = Minecraft.getInstance().level;
         if (level == null) {
            return false;
         }

         try {
            return (Boolean)SableBridge.Names.IN_PLOT.invoke(SableBridge.Names.COMPANION, level, chunkX, chunkZ);
         } catch (Throwable e) {
            fail(e);
            return false;
         }
      } else {
         return false;
      }
   }

   static Object subLevelAt(int chunkX, int chunkZ) {
      if (LOADED && !failed) {
         Level level = Minecraft.getInstance().level;
         if (level == null) {
            return null;
         }

         try {
            Object subLevel = SableBridge.Names.CONTAINING.invoke(SableBridge.Names.COMPANION, level, chunkX, chunkZ);
            return SableBridge.Names.CLIENT_SUB_LEVEL.isInstance(subLevel) ? subLevel : null;
         } catch (Throwable e) {
            fail(e);
            return null;
         }
      } else {
         return null;
      }
   }

   static boolean pose(Object subLevel, Vector3d position, Quaterniond orientation, Vector3d rotationPoint) {
      if (failed) {
         return false;
      }

      try {
         Object pose = SableBridge.Names.RENDER_POSE.invoke(subLevel);
         position.set((Vector3dc)SableBridge.Names.POSITION.invoke(pose));
         orientation.set((Quaterniondc)SableBridge.Names.ORIENTATION.invoke(pose));
         rotationPoint.set((Vector3dc)SableBridge.Names.ROTATION_POINT.invoke(pose));
         return true;
      } catch (Throwable e) {
         fail(e);
         return false;
      }
   }

   static boolean shadesByFacing() {
      if (!LOADED) {
         return false;
      }

      try {
         if (!shadesByFacingSought) {
            shadesByFacingSought = true;
            shadesByFacing = Class.forName("dev.ryanhcode.sable.render.dynamic_shade.SableDynamicDirectionalShading").getMethod("isEnabled");
         }

         return shadesByFacing != null && (Boolean)shadesByFacing.invoke(null);
      } catch (Throwable e) {
         shadesByFacing = null;
         return false;
      }
   }

   private static void fail(Throwable cause) {
      if (!failed) {
         failed = true;
         ModTemplate.LOGGER
            .warn("Sable is installed, but not a version the GPU foliage renderer can follow; the foliage of its sub-levels stays in Sable's own meshes", cause);
      }
   }

   private static final class Names {
      static final Object COMPANION;
      static final Method IN_PLOT;
      static final Method CONTAINING;
      static final Class<?> CLIENT_SUB_LEVEL;
      static final Method RENDER_POSE;
      static final Method POSITION;
      static final Method ORIENTATION;
      static final Method ROTATION_POINT;

      static {
         try {
            String companion = "dev.ryanhcode.sable.companion.";
            Class<?> api = Class.forName(companion + "SableCompanion");
            COMPANION = api.getField("INSTANCE").get(null);
            IN_PLOT = api.getMethod("isInPlotGrid", Level.class, int.class, int.class);
            CONTAINING = api.getMethod("getContaining", Level.class, int.class, int.class);
            CLIENT_SUB_LEVEL = Class.forName(companion + "ClientSubLevelAccess");
            RENDER_POSE = CLIENT_SUB_LEVEL.getMethod("renderPose");
            Class<?> pose = Class.forName(companion + "math.Pose3dc");
            POSITION = pose.getMethod("position");
            ORIENTATION = pose.getMethod("orientation");
            ROTATION_POINT = pose.getMethod("rotationPoint");
         } catch (ReflectiveOperationException e) {
            throw new ExceptionInInitializerError(e);
         }
      }
   }
}
