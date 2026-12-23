package org.admany.taczt.platform.fabric.v21;

import java.lang.reflect.Method;

public final class PlatformMods {
   private static final PlatformMods INSTANCE = new PlatformMods();
   private final Object loader;
   private final Method loaded;

   private PlatformMods() {
      try {
         ClassLoader classes = PlatformMods.class.getClassLoader();

         boolean neo;
         Class<?> type;
         try {
            type = Class.forName("net.neoforged.fml.ModList", false, classes);
            neo = true;
         } catch (ClassNotFoundException ignored) {
            type = Class.forName("net.fabricmc.loader.api.FabricLoader", false, classes);
            neo = false;
         }

         this.loader = type.getMethod(neo ? "get" : "getInstance").invoke(null);
         this.loaded = type.getMethod(neo ? "isLoaded" : "isModLoaded", String.class);
      } catch (ReflectiveOperationException failure) {
         throw new ExceptionInInitializerError(failure);
      }
   }

   public static PlatformMods get() {
      return INSTANCE;
   }

   public String version() {
      return "1.3.6";
   }

   public boolean isLoaded(String id) {
      try {
         return this.loader != null && (Boolean)this.loaded.invoke(this.loader, id);
      } catch (ReflectiveOperationException failure) {
         throw new IllegalStateException("Cannot query mod " + id, failure);
      }
   }
}
