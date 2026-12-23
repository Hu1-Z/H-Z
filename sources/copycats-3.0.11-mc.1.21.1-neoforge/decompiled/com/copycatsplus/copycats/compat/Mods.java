package com.copycatsplus.copycats.compat;

import com.copycatsplus.copycats.CCLang;
import com.copycatsplus.copycats.compat.neoforge.ModsImpl;
import dev.architectury.injectables.annotations.ExpectPlatform;
import dev.architectury.injectables.annotations.ExpectPlatform.Transformed;
import java.util.Optional;
import java.util.function.Supplier;

public enum Mods {
   JEI("jei"),
   EMI("emi"),
   CREATE("create"),
   ADDITIONAL_PLACEMENTS("additionalplacements"),
   DIAGONAL_FENCES("diagonalfences"),
   DIAGONAL_WALLS("diagonalwalls"),
   DIAGONAL_WINDOWS("diagonalwindows"),
   FLYWHEEL("flywheel"),
   SODIUM("sodium"),
   RUBIDIUM("rubidium"),
   ATHENA("athena"),
   INDIUM("indium"),
   LITHIUM("lithium"),
   RADIUM("radium"),
   STARLIGHT("starlight"),
   MORE_CULLING("moreculling"),
   DOUBLE_SLABS("doubleslabs"),
   VERTICAL_SLAB_COMPAT("v_slab_compat");

   public final String id;
   public final boolean isLoaded;

   Mods() {
      this(null);
   }

   Mods(String id) {
      this.id = id;
      this.isLoaded = getLoaded(CCLang.asId(id));
   }

   public String id() {
      return this.id;
   }

   public boolean getLoaded() {
      return this.isLoaded;
   }

   @ExpectPlatform
   @Transformed
   public static boolean getLoaded(String id) {
      return ModsImpl.getLoaded(id);
   }

   public <T> Optional<T> runIfInstalled(Supplier<Supplier<T>> toRun) {
      return this.getLoaded() ? Optional.of(toRun.get().get()) : Optional.empty();
   }

   public void executeIfInstalled(Supplier<Runnable> toExecute) {
      if (this.getLoaded()) {
         toExecute.get().run();
      }
   }
}
