package com.corosus.zombieawareness.loader.neoforge.config;

import com.corosus.zombieawareness.ZombieAwareness;
import java.util.ArrayList;
import java.util.List;
import net.neoforged.neoforge.common.ModConfigSpec;
import net.neoforged.neoforge.common.ModConfigSpec.Builder;
import net.neoforged.neoforge.common.ModConfigSpec.ConfigValue;

public class MobListsConfig {
   public static List<String> enhancedMobsDefaults = new ArrayList<>();
   private static final Builder BUILDER = new Builder();
   public static final MobListsConfig.CategoryGeneral GENERAL = new MobListsConfig.CategoryGeneral();
   public static final ModConfigSpec CONFIG = BUILDER.build();

   static {
      String mc = "minecraft:";
      enhancedMobsDefaults.add(mc + "zombie");
      enhancedMobsDefaults.add(mc + "husk");
      enhancedMobsDefaults.add(mc + "creeper");
      enhancedMobsDefaults.add(mc + "skeleton");
      enhancedMobsDefaults.add(mc + "stray");
      enhancedMobsDefaults.add(mc + "witch");
      enhancedMobsDefaults.add(mc + "zombie_villager");
   }

   public static final class CategoryGeneral {
      public final ConfigValue<List<? extends String>> enhancedMobs;
      public final ConfigValue<List<? extends String>> enhanceableMobs;

      private CategoryGeneral() {
         MobListsConfig.BUILDER.comment("General mod settings").push("general");
         this.enhancedMobs = MobListsConfig.BUILDER
            .comment("Mobs enhanced by zombie awareness")
            .defineList("enhancedMobs", MobListsConfig.enhancedMobsDefaults, it -> it instanceof String);
         this.enhanceableMobs = MobListsConfig.BUILDER
            .comment(
               "This is a list to use as a reference for your modpack for mobs you might want to enhance, if these mobs also walk on the ground, they will probably work if you add them to enhancedMobs"
            )
            .defineList("enhanceableMobs", ZombieAwareness.enhanceableMobsList, it -> it instanceof String);
         MobListsConfig.BUILDER.pop();
      }
   }
}
