package com.copycatsplus.copycats.utility;

import com.copycatsplus.copycats.utility.neoforge.PlatformEnvironmentImpl;
import com.copycatsplus.copycats.utility.neoforge.PlatformImpl;
import dev.architectury.injectables.annotations.ExpectPlatform;
import dev.architectury.injectables.annotations.ExpectPlatform.Transformed;
import java.util.function.Supplier;
import org.jetbrains.annotations.ApiStatus.Internal;

public enum Platform {
   NEOFORGE,
   FABRIC;

   public static final Platform CURRENT = getCurrent();

   public boolean isCurrent() {
      return this == CURRENT;
   }

   public void runIfCurrent(Supplier<Runnable> run) {
      if (this.isCurrent()) {
         run.get().run();
      }
   }

   @Internal
   @ExpectPlatform
   @Transformed
   public static Platform getCurrent() {
      return PlatformImpl.getCurrent();
   }

   public enum Environment {
      CLIENT,
      SERVER;

      public static final Platform.Environment CURRENT = getCurrent();

      public boolean isCurrent() {
         return this == CURRENT;
      }

      public void runIfCurrent(Supplier<Runnable> run) {
         if (this.isCurrent()) {
            run.get().run();
         }
      }

      public <T> T getIfCurrent(Supplier<T> supplier) {
         return this.isCurrent() ? supplier.get() : null;
      }

      public <T> T getIfCurrent(Supplier<T> supplier, T defaultValue) {
         return this.isCurrent() ? supplier.get() : defaultValue;
      }

      @Internal
      @ExpectPlatform
      @Transformed
      public static Platform.Environment getCurrent() {
         return PlatformEnvironmentImpl.getCurrent();
      }
   }
}
