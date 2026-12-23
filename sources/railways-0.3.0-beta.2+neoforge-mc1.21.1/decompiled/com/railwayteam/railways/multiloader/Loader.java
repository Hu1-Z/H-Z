package com.railwayteam.railways.multiloader;

import com.railwayteam.railways.compat.Mods;
import com.railwayteam.railways.multiloader.neoforge.LoaderImpl;
import com.railwayteam.railways.util.TextUtils;
import java.util.Locale;
import java.util.function.Supplier;
import org.jetbrains.annotations.ApiStatus.Internal;

public enum Loader {
   FORGE,
   NEOFORGE,
   FABRIC,
   QUILT;

   public static final Loader CURRENT = getCurrent();

   public boolean isCurrent() {
      return this == CURRENT;
   }

   public void runIfCurrent(Supplier<Runnable> run) {
      if (this.isCurrent()) {
         run.get().run();
      }
   }

   public static String getFormatted() {
      return TextUtils.titleCaseConversion(getActual().name().toLowerCase(Locale.ROOT));
   }

   public static Loader getActual() {
      return FABRIC.isCurrent() && Mods.isModLoaded("quilt_loader") ? QUILT : CURRENT;
   }

   @Internal
   private static Loader getCurrent() {
      return LoaderImpl.getCurrent();
   }
}
