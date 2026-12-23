package com.railwayteam.railways.multiloader;

import com.railwayteam.railways.multiloader.neoforge.EnvImpl;
import java.util.function.Supplier;
import org.jetbrains.annotations.ApiStatus.Internal;

public enum Env {
   CLIENT,
   SERVER;

   public static final Env CURRENT = getCurrent();

   public boolean isCurrent() {
      return this == CURRENT;
   }

   public void runIfCurrent(Supplier<Runnable> run) {
      if (this.isCurrent()) {
         run.get().run();
      }
   }

   public static <T> T unsafeRunForDist(Supplier<Supplier<T>> clientTarget, Supplier<Supplier<T>> serverTarget) {
      return (T)(switch (CURRENT) {
         case CLIENT -> (Object)clientTarget.get().get();
         case SERVER -> (Object)serverTarget.get().get();
      });
   }

   @Internal
   private static Env getCurrent() {
      return EnvImpl.getCurrent();
   }
}
