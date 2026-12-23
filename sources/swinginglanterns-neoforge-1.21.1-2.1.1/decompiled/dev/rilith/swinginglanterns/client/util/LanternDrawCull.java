package dev.rilith.swinginglanterns.client.util;

import dev.rilith.swinginglanterns.SwingingLanterns;
import dev.rilith.swinginglanterns.mixin.client.CullFrustumAccessor;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.util.Locale;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import org.joml.FrustumIntersection;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Vector3f;

public final class LanternDrawCull {
   public static final boolean ASSERT = Boolean.getBoolean("swinginglanterns.cullAssert");
   private static final String IRIS_API_CLASS = "net.irisshaders.iris.api.v0.IrisApi";
   private static final String[] SHADER_MOD_CLASSES = new String[]{"net.irisshaders.iris.Iris", "net.coderbot.iris.Iris"};
   private static final int ON = 0;
   private static final int OFF_SHADER_PACK = 1;
   private static final int OFF_SHADER_UNKNOWN = 2;
   private static final int OFF_DEBUG_FRUSTUM = 3;
   private static final int OFF_SABLE = 4;
   private static final String[] REPORTS = new String[]{
      "on: swinging lanterns outside the view are not drawn",
      "off while a shader pack is in use",
      "off: the shader mod cannot say whether a shader pack is in use",
      "off while the debug view's frustum is captured",
      "off while Sable is loaded: its sub-levels keep their blocks in the level, far from where they are drawn"
   };
   private static volatile boolean enabled;
   private static Frustum frustum;
   private static FrustumIntersection planes;
   private static double cameraX;
   private static double cameraY;
   private static double cameraZ;
   private static int renderDistanceChunks;
   private static double viewTurn;
   private static double viewShift;
   private static Frustum freshFrustum;
   private static Frustum unconfirmedFrustum;
   private static boolean reportedTerrainMismatch;
   private static int reported = -1;
   private static boolean shaderModLookedUp;
   private static MethodHandle shaderPackInUse;
   private static boolean shaderModUnreadable;
   private static final Vector3f CORNER = new Vector3f();
   private static final long ASSERT_REPORT_MS = 10000L;
   private static final Matrix4f ASSERT_PART = new Matrix4f();
   private static long assertChecked;
   private static long assertOutside;
   private static long assertLastReportMs;
   private static long assertLastViolationLogMs;

   private LanternDrawCull() {
   }

   public static void enable() {
      enabled = true;
   }

   public static boolean isEnabled() {
      return enabled;
   }

   public static void beginPass(Frustum passFrustum, boolean debugFrustumCaptured) {
      endPass();
      if (enabled && passFrustum != null) {
         int state = debugFrustumCaptured ? 3 : (SableCompatClientHelper.isAvailable() ? 4 : shaderPackState());
         report(state);
         Minecraft client = Minecraft.getInstance();
         if (state == 0 && client != null && client.options != null) {
            CullFrustumAccessor accessor = (CullFrustumAccessor)passFrustum;
            FrustumIntersection intersection = accessor.swinginglanterns$getIntersection();
            if (intersection != null) {
               if (!(client.getCameraEntity() instanceof LivingEntity living && (living.hurtTime > 0 || living.isDeadOrDying()))) {
                  if (client.player == null || !CameraViewEffects.isWobbling(client.player)) {
                     boolean bob = (Boolean)client.options.bobView().get();
                     viewTurn = bob ? 0.014 : 0.0;
                     viewShift = bob ? 0.12 : 0.0;
                     cameraX = accessor.swinginglanterns$getX();
                     cameraY = accessor.swinginglanterns$getY();
                     cameraZ = accessor.swinginglanterns$getZ();
                     renderDistanceChunks = client.options.getEffectiveRenderDistance();
                     planes = intersection;
                     frustum = passFrustum;
                  }
               }
            }
         }
      }
   }

   public static void markFresh(Frustum madeFrustum) {
      freshFrustum = enabled ? madeFrustum : null;
   }

   public static void beginFreshPass(boolean debugFrustumCaptured) {
      Frustum made = freshFrustum;
      freshFrustum = null;
      beginPass(made, debugFrustumCaptured);
      unconfirmedFrustum = frustum;
      frustum = null;
   }

   public static void confirmTerrainFrustum(Frustum terrainFrustum) {
      Frustum candidate = unconfirmedFrustum;
      unconfirmedFrustum = null;
      if (candidate != null && terrainFrustum == candidate) {
         frustum = candidate;
      } else if (candidate != null || frustum != null && terrainFrustum != frustum) {
         endPass();
         if (!reportedTerrainMismatch) {
            reportedTerrainMismatch = true;
            SwingingLanterns.LOGGER.info("Swinging Lanterns off-screen draw cull off for a frame whose terrain is culled with another frustum");
         }
      }
   }

   public static void endPass() {
      frustum = null;
      planes = null;
      unconfirmedFrustum = null;
   }

   public static void clear() {
      endPass();
      freshFrustum = null;
   }

   public static boolean isActive() {
      return frustum != null;
   }

   public static boolean isDrawnWhereItStands(BlockPos pos) {
      return AssemblyCullBox.isDrawnWhereItStands(pos.getX() + 0.5 - cameraX, pos.getZ() + 0.5 - cameraZ, renderDistanceChunks);
   }

   public static boolean isOutside(BlockPos pos, double[] box) {
      FrustumIntersection view = planes;
      if (view != null && frustum != null) {
         double x = pos.getX();
         double y = pos.getY();
         double z = pos.getZ();
         double minX = x + box[0] - cameraX;
         double minY = y + box[1] - cameraY;
         double minZ = z + box[2] - cameraZ;
         double maxX = x + box[3] - cameraX;
         double maxY = y + box[4] - cameraY;
         double maxZ = z + box[5] - cameraZ;
         if (view.testAab((float)minX, (float)minY, (float)minZ, (float)maxX, (float)maxY, (float)maxZ)) {
            return false;
         }

         double pad = AssemblyCullBox.viewPad(minX, minY, minZ, maxX, maxY, maxZ, viewTurn, viewShift);
         return pad == 0.0
            || !view.testAab((float)(minX - pad), (float)(minY - pad), (float)(minZ - pad), (float)(maxX + pad), (float)(maxY + pad), (float)(maxZ + pad));
      } else {
         return false;
      }
   }

   public static void checkDrawnPart(double[] box, Matrix4fc entryInverse, Matrix4fc partPose, float[] quadExtent, BlockPos pos, String part) {
      if (box != null && AssemblyCullBox.isUsable(quadExtent)) {
         Matrix4f toBlock = ASSERT_PART.set(entryInverse).mul(partPose);
         double worst = 0.0;

         for (int corner = 0; corner < 8; corner++) {
            toBlock.transformPosition(
               AssemblyCullBox.corner(quadExtent, corner, 0),
               AssemblyCullBox.corner(quadExtent, corner, 1),
               AssemblyCullBox.corner(quadExtent, corner, 2),
               CORNER
            );
            worst = Math.max(worst, outsideBy(box, CORNER.x, CORNER.y, CORNER.z));
         }

         assertChecked++;
         long now = Util.getMillis();
         if (worst > 0.001) {
            assertOutside++;
            if (now - assertLastViolationLogMs >= 1000L) {
               assertLastViolationLogMs = now;
               SwingingLanterns.LOGGER
                  .warn(
                     "[cull-assert] {} of the lantern at {} is drawn {} outside its box [{} {} {} .. {} {} {}]",
                     new Object[]{part, pos, String.format(Locale.ROOT, "%.4f", worst), box[0], box[1], box[2], box[3], box[4], box[5]}
                  );
            }
         }

         if (now - assertLastReportMs >= 10000L) {
            assertLastReportMs = now;
            SwingingLanterns.LOGGER.info("[cull-assert] {} drawn parts checked, {} outside their box", assertChecked, assertOutside);
         }
      }
   }

   private static double outsideBy(double[] box, double x, double y, double z) {
      double worst = 0.0;
      worst = Math.max(worst, box[0] - x);
      worst = Math.max(worst, x - box[3]);
      worst = Math.max(worst, box[1] - y);
      worst = Math.max(worst, y - box[4]);
      worst = Math.max(worst, box[2] - z);
      return Math.max(worst, z - box[5]);
   }

   private static void report(int state) {
      if (state != reported) {
         reported = state;
         SwingingLanterns.LOGGER.info("Swinging Lanterns off-screen draw cull {}", REPORTS[state]);
      }
   }

   private static int shaderPackState() {
      if (!shaderModLookedUp) {
         shaderModLookedUp = true;
         Class<?> api = loadClass("net.irisshaders.iris.api.v0.IrisApi");
         if (api != null) {
            try {
               Object instance = api.getMethod("getInstance").invoke(null);
               shaderPackInUse = MethodHandles.publicLookup().findVirtual(api, "isShaderPackInUse", MethodType.methodType(boolean.class)).bindTo(instance);
            } catch (Throwable failure) {
               shaderPackInUse = null;
               shaderModUnreadable = true;
            }
         } else {
            for (String name : SHADER_MOD_CLASSES) {
               if (loadClass(name) != null) {
                  shaderModUnreadable = true;
               }
            }
         }
      }

      if (shaderPackInUse == null) {
         return shaderModUnreadable ? 2 : 0;
      }

      try {
         return (boolean)shaderPackInUse.invokeExact() ? 1 : 0;
      } catch (Throwable failure) {
         return 2;
      }
   }

   private static Class<?> loadClass(String name) {
      ClassLoader own = LanternDrawCull.class.getClassLoader();

      try {
         return Class.forName(name, false, own);
      } catch (Throwable firstFailure) {
         ClassLoader context = Thread.currentThread().getContextClassLoader();
         if (context != null && context != own) {
            try {
               return Class.forName(name, false, context);
            } catch (Throwable secondFailure) {
               return null;
            }
         } else {
            return null;
         }
      }
   }
}
