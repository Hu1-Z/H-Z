package starlight_lnk.tacz_x_guns_lights_addon.api;

import java.util.function.Predicate;
import org.jetbrains.annotations.Nullable;
import starlight_lnk.tacz_x_guns_lights_addon.api.builder.LightSourceBuilder;
import starlight_lnk.tacz_x_guns_lights_addon.api.light.ILightSource;
import starlight_lnk.tacz_x_guns_lights_addon.api.light.LightHandle;
import starlight_lnk.tacz_x_guns_lights_addon.api.light.LightSourceType;
import starlight_lnk.tacz_x_guns_lights_addon.internal.LightManager;

public final class GunsLightsAPI {
   @Nullable
   private static LightManager manager;

   private GunsLightsAPI() {
   }

   public static void bootstrap(LightManager mgr) {
      if (manager != null) {
         throw new IllegalStateException("GunsLightsAPI is already initialized");
      }

      manager = mgr;
   }

   public static boolean isReady() {
      return manager != null;
   }

   public static LightSourceBuilder builder() {
      return new LightSourceBuilder();
   }

   public static LightHandle spawn(ILightSource source) {
      return requireManager().register(source);
   }

   public static void removeAll(LightSourceType type) {
      if (manager != null) {
         manager.removeAll(s -> s.getType() == type);
      }
   }

   public static void removeAll(Predicate<ILightSource> predicate) {
      if (manager != null) {
         manager.removeAll(predicate);
      }
   }

   public static void clear() {
      if (manager != null) {
         manager.clear();
      }
   }

   public static int getActiveCount() {
      return manager == null ? 0 : manager.size();
   }

   public static int getActiveCount(LightSourceType type) {
      return manager == null ? 0 : manager.count(s -> s.getType() == type);
   }

   private static LightManager requireManager() {
      if (manager == null) {
         throw new IllegalStateException("GunsLightsAPI is not initialized yet. Did you call LightApiBootstrap.init() in client setup?");
      } else {
         return manager;
      }
   }
}
