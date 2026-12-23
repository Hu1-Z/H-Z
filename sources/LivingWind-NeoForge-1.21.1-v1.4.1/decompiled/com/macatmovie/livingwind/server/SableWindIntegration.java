package com.macatmovie.livingwind.server;

import com.mojang.logging.LogUtils;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModList;
import org.slf4j.Logger;

public final class SableWindIntegration {
   private static final Logger LOG = LogUtils.getLogger();

   private SableWindIntegration() {
   }

   public static void start(IEventBus modBus) {
      if (ModList.get().isLoaded("sable")) {
         if (ModList.get().isLoaded("aeronautics_utility_objects")) {
            try {
               Class<?> drive = Class.forName("com.macatmovie.livingwind.server.AeronauticsKineticBearingWind");
               drive.getMethod("start").invoke(null);
               LOG.info("Living Wind: Transmission & Linkage rotor wind drive enabled.");
            } catch (ReflectiveOperationException | LinkageError e) {
               LOG.error("Living Wind: could not initialize optional kinetic conversion bearing wind drive", e);
            }
         }

         if (ModList.get().isLoaded("aeroweather")) {
            LOG.info("Living Wind: AeroWeather detected; leaving Sable contraption forces to AeroWeather.");
         } else {
            try {
               Class<?> handler = Class.forName("com.macatmovie.livingwind.server.SableWindForceHandler");
               handler.getMethod("start", IEventBus.class).invoke(null, modBus);
               LOG.info("Living Wind: Sable wind physics integration enabled (wind-catching contraptions only).");
            } catch (ReflectiveOperationException | LinkageError e) {
               LOG.error("Living Wind: could not initialize optional Sable wind physics integration", e);
            }
         }
      }
   }
}
