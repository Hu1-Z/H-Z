package ru.liko.warbornrenewed.config;

import net.neoforged.neoforge.common.ModConfigSpec;
import net.neoforged.neoforge.common.ModConfigSpec.BooleanValue;
import net.neoforged.neoforge.common.ModConfigSpec.Builder;

public class WarbornConfig {
   public static final ModConfigSpec SPEC;
   public static final WarbornConfig.Common COMMON;

   static {
      Builder builder = new Builder();
      COMMON = new WarbornConfig.Common(builder);
      SPEC = builder.build();
   }

   public static class Common {
      public final BooleanValue armorIsDamageable;

      public Common(Builder builder) {
         builder.comment("Warborn Renewed Configuration").push("general");
         this.armorIsDamageable = builder.comment(
               new String[]{
                  "Should armor take damage and break? If false, armor will have infinite durability.",
                  "Должна ли броня получать урон и ломаться? Если false, броня будет иметь бесконечную прочность."
               }
            )
            .translation("config.warbornrenewed.armor_is_damageable")
            .define("armorIsDamageable", true);
         builder.pop();
      }
   }
}
