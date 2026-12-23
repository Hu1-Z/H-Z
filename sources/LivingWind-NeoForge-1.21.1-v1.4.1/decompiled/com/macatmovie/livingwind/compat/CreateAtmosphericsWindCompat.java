package com.macatmovie.livingwind.compat;

import com.macatmovie.livingwind.api.WindApi;
import com.macatmovie.livingwind.client.ClientWindState;
import com.macatmovie.livingwind.config.WindConfig;
import com.macatmovie.livingwind.network.WindSyncPayload;
import com.macatmovie.livingwind.wind.WindDimensionBlacklist;
import com.macatmovie.livingwind.wind.WindMath;
import com.macatmovie.livingwind.wind.WindSnapshot;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.event.level.LevelEvent.Unload;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class CreateAtmosphericsWindCompat {
   private static final Logger LOG = LoggerFactory.getLogger("LivingWind/CreateAtmospherics");
   private static final double METRES_PER_SECOND = 12.0;
   private static final double SPEED_LIMIT = 55.0;
   private static final Map<Level, CreateAtmosphericsWindCompat.Owned> OWNED = new WeakHashMap<>();
   private static volatile boolean clientEnabled;
   private static volatile double clientMultiplier = 1.0;
   private static volatile CreateAtmosphericsWindCompat.Access access;
   private static boolean failed;

   private CreateAtmosphericsWindCompat() {
   }

   private static boolean installed() {
      return ModList.get().isLoaded("aeronauticswinds");
   }

   public static void onWindSync(WindSyncPayload payload) {
      clientEnabled = payload.createAtmosphericsWindEnabled() && !payload.windDisabled();
      clientMultiplier = payload.createAtmosphericsWindMultiplier();
   }

   public static void serverTick(ServerLevel level) {
      if (installed()) {
         boolean enabled = (Boolean)WindConfig.CREATE_ATMOSPHERICS_WIND_ENABLED.get() && !WindDimensionBlacklist.contains(level);
         if (!enabled) {
            update(level, false, 0.0, 0.0);
         } else {
            WindSnapshot wind = WindApi.get(level);
            double scale = (Double)WindConfig.CREATE_ATMOSPHERICS_WIND_MULTIPLIER.get() * 12.0;
            update(
               level, true, WindMath.windX(wind.strength(), wind.directionDegrees()) * scale, WindMath.windZ(wind.strength(), wind.directionDegrees()) * scale
            );
         }
      }
   }

   public static void clientTick(Level level) {
      if (installed()) {
         if (clientEnabled && ClientWindState.hasServerState() && !ClientWindState.dimensionWindDisabled()) {
            double scale = clientMultiplier * 12.0;
            update(level, true, ClientWindState.globalWindX() * scale, ClientWindState.globalWindZ() * scale);
         } else {
            update(level, false, 0.0, 0.0);
         }
      }
   }

   public static void onLevelUnload(Unload event) {
      if (event.getLevel() instanceof Level level && installed()) {
         update(level, false, 0.0, 0.0);
         OWNED.remove(level);
      }
   }

   private static void update(Level level, boolean enabled, double x, double z) {
      CreateAtmosphericsWindCompat.Access h = access();
      if (h != null) {
         try {
            Object simulation = h.getOrNull.invoke(null, level);
            if (simulation == null) {
               OWNED.remove(level);
               return;
            }

            Object field = h.windField.get(simulation);
            Object current = h.getOverride.invoke(field);
            CreateAtmosphericsWindCompat.Owned previous = OWNED.get(level);
            boolean ours = previous != null && previous.field == field && previous.override == current;
            if (!ours && previous != null) {
               OWNED.remove(level);
            }

            if (!enabled) {
               if (ours) {
                  h.clearOverride.invoke(simulation);
               }

               OWNED.remove(level);
               return;
            }

            if (current != null && !ours) {
               return;
            }

            if (!Double.isFinite(x) || !Double.isFinite(z)) {
               return;
            }

            double speed = Math.hypot(x, z);
            if (speed > 55.0) {
               double factor = 55.0 / speed;
               x *= factor;
               z *= factor;
            }

            h.setOverrideVec.invoke(simulation, x, 0.0, z);
            OWNED.put(level, new CreateAtmosphericsWindCompat.Owned(field, h.getOverride.invoke(field)));
         } catch (ReflectiveOperationException | LinkageError | IllegalArgumentException e) {
            fail("Failed to feed Living Wind into Create: Atmospherics; reverting to native wind.", e);
         }
      }
   }

   private static CreateAtmosphericsWindCompat.Access access() {
      if (failed || !installed()) {
         return null;
      }

      if (access != null) {
         return access;
      }

      try {
         Class<?> sim = Class.forName("com.enzonic.aeronauticswinds.WindsSim");
         Class<?> simulation = Class.forName("com.enzonic.aeronauticswinds.WindsSim$Simulation");
         Class<?> field = Class.forName("com.enzonic.aeronauticswinds.wind.WindField");
         access = new CreateAtmosphericsWindCompat.Access(
            sim.getMethod("getOrNull", Level.class),
            simulation.getField("wind"),
            field.getMethod("getOverride"),
            simulation.getMethod("setWindOverrideVec", double.class, double.class, double.class),
            simulation.getMethod("clearWindOverride")
         );
         return access;
      } catch (ReflectiveOperationException | LinkageError | SecurityException e) {
         fail("Create: Atmospherics wind API changed; optional integration disabled.", e);
         return null;
      }
   }

   private static void fail(String message, Throwable error) {
      if (!failed) {
         LOG.warn(message, error);
      }

      failed = true;
   }

   private record Access(Method getOrNull, Field windField, Method getOverride, Method setOverrideVec, Method clearOverride) {
   }

   private record Owned(Object field, Object override) {
   }
}
