package com.railwayteam.railways.compat;

import com.railwayteam.railways.compat.neoforge.ModsImpl;
import java.util.Optional;
import java.util.function.Supplier;
import net.createmod.catnip.lang.Lang;
import org.jetbrains.annotations.Nullable;

public enum Mods {
   BIOMESOPLENTY("biomesoplenty"),
   BLUE_SKIES("blue_skies"),
   BYG("biomeswevegone"),
   HEXCASTING("hexcasting", true),
   TWILIGHTFOREST("twilightforest"),
   SODIUM("sodium"),
   VOICECHAT("voicechat"),
   FIGURA("figura"),
   NATURES_SPIRIT("natures_spirit"),
   CREATE_DD("create_dd"),
   QUARK("quark"),
   TFC("tfc"),
   MALILIB("malilib"),
   TWEAKEROO("tweakeroo"),
   EXTENDEDFLYWHEELS("extendedflywheels");

   public final boolean isLoaded;
   public final boolean requiredForDataGen;
   @Nullable
   public final String fabricId;

   Mods(@Nullable String fabricId) {
      this(fabricId, false);
   }

   Mods(@Nullable String fabricId, boolean requiredForDataGen) {
      this.fabricId = fabricId;
      this.isLoaded = isModLoaded(this.asId(), fabricId);
      this.requiredForDataGen = requiredForDataGen;
   }

   public String asId() {
      return Lang.asId(this.name());
   }

   public String asFabricId() {
      return this.fabricId != null ? this.fabricId : this.asId();
   }

   public <T> Optional<T> runIfInstalled(Supplier<Supplier<T>> toRun) {
      return this.isLoaded ? Optional.of(toRun.get().get()) : Optional.empty();
   }

   public void executeIfInstalled(Supplier<Runnable> toExecute) {
      if (this.isLoaded) {
         toExecute.get().run();
      }
   }

   public void assertForDataGen() {
      assert !this.requiredForDataGen || this.isLoaded;
   }

   public static boolean isModLoaded(String id) {
      return isModLoaded(id, null);
   }

   public static boolean isModLoaded(String id, @Nullable String fabricId) {
      return ModsImpl.isModLoaded(id, fabricId);
   }
}
