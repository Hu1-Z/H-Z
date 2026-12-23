package com.tryken.trydeas_meleez.config;

import java.util.List;
import net.neoforged.neoforge.common.ModConfigSpec;
import net.neoforged.neoforge.common.ModConfigSpec.Builder;
import net.neoforged.neoforge.common.ModConfigSpec.ConfigValue;

public class ModConfig {
   public static final Builder BUILDER = new Builder();
   public static final ModConfigSpec SPEC = BUILDER.build();
   public static final ConfigValue<List<? extends String>> BLEED_IMMUNE_ENTITIES = BUILDER.comment(
         new String[]{"Lista de entidades inmunes al efecto de sangrado.", "Usa el ID del mob, por ejemplo: 'minecraft:skeleton'"}
      )
      .defineListAllowEmpty(
         "bleed_immune_entities",
         List.of(
            "minecraft:skeleton", "minecraft:wither_skeleton", "minecraft:iron_golem", "minecraft:snow_golem", "minecraft:skeleton_horse", "minecraft:wither"
         ),
         entry -> entry instanceof String
      );

   static {
      BUILDER.push("bleeding");
      BUILDER.pop();
   }
}
