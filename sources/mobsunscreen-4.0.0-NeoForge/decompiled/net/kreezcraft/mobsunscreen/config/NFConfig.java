package net.kreezcraft.mobsunscreen.config;

import java.util.List;
import net.neoforged.neoforge.common.ModConfigSpec;
import net.neoforged.neoforge.common.ModConfigSpec.Builder;
import net.neoforged.neoforge.common.ModConfigSpec.ConfigValue;

public class NFConfig {
   private static final Builder BUILDER = new Builder();
   public static final NFConfig.General GENERAL = new NFConfig.General(BUILDER);
   public static final ModConfigSpec spec = BUILDER.build();

   public static class General {
      public final ConfigValue<Boolean> printIDs;
      public final ConfigValue<Boolean> protectAllMobs;
      public final ConfigValue<List<? extends String>> mods;
      public final ConfigValue<List<? extends String>> mobs;

      public General(Builder builder) {
         builder.push("General");
         this.printIDs = builder.comment("Print all found mob IDS to the console, will cause spam").define("printIDs", false);
         this.protectAllMobs = builder.comment("Protects all mobs from fire").define("protectAllMobs", false);
         this.mods = builder.comment("Protects these mods from fire (any mobs with these namespaces)")
            .defineListAllowEmpty(List.of("mods"), () -> List.of("iceandfire"), o -> o instanceof String);
         this.mobs = builder.comment("Protects these mobs from fire (any mobs with these ids (namespace:name))")
            .defineListAllowEmpty(
               List.of("mobs"), () -> List.of("minecraft:zombie", "minecraft:drowned", "minecraft:skeleton", "minecraft:stray"), o -> o instanceof String
            );
         builder.pop();
      }
   }
}
