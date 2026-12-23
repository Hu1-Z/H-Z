package net.petemc.mutantszombies.config;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.EventBusSubscriber.Bus;
import net.neoforged.fml.event.config.ModConfigEvent;
import net.neoforged.neoforge.common.ModConfigSpec;
import net.neoforged.neoforge.common.ModConfigSpec.BooleanValue;
import net.neoforged.neoforge.common.ModConfigSpec.Builder;
import net.petemc.mutantszombies.MutantsZombies;

@EventBusSubscriber(modid = "mutantszombies", bus = Bus.MOD)
public class Config {
   private static final Builder BUILDER_SERVER = new Builder();
   private static final BooleanValue BLISTER_ZOMBIES_SPAWN_NATURALLY = BUILDER_SERVER.comment("If true, Blister Zombies will spawn naturally | default: true")
      .define("blisterZombiesSpawnNaturally", true);
   private static final BooleanValue CRAWLERS_SPAWN_NATURALLY = BUILDER_SERVER.comment("If true, Crawlers will spawn naturally | default: true")
      .define("crawlersSpawnNaturally", true);
   private static final BooleanValue SPITTERS_SPAWN_NATURALLY = BUILDER_SERVER.comment("If true, Spitter Zombies will spawn naturally | default: true")
      .define("spitterZombiesSpawnNaturally", true);
   private static final BooleanValue ZOMBIE_BRUTES_SPAWN_NATURALLY = BUILDER_SERVER.comment("If true, Zombie Brutes will spawn naturally | default: true")
      .define("zombieBrutesSpawnNaturally", true);
   private static final BooleanValue SPLIT_HEAD_ZOMBIES_SPAWN_NATURALLY = BUILDER_SERVER.comment(
         "If true, Split Head Zombies will spawn naturally | default: true"
      )
      .define("splitHeadZombieSpawnNaturally", true);
   private static final BooleanValue MUTANT_BRUTES_SPAWN_NATURALLY = BUILDER_SERVER.comment("If true, Mutant Brutes will spawn naturally | default: true")
      .define("mutantBrutesSpawnNaturally", true);
   private static final BooleanValue ROTTEN_MUTANTS_SPAWN_NATURALLY = BUILDER_SERVER.comment("If true, Rotten Mutants will spawn naturally | default: true")
      .define("rottenMutantSpawnNaturally", true);
   private static final BooleanValue SPITTERS_BREAK_LOGS_AND_LEAVES = BUILDER_SERVER.comment(
         "If true, Spitters will break logs and leaves in their path | default: false"
      )
      .define("spittersBreakLogsAndLeavesAroundThem", false);
   private static final BooleanValue ZOMBIE_BRUTES_BREAK_LOGS_AND_LEAVES = BUILDER_SERVER.comment(
         "If true, Zombie Brutes will break logs and leaves in their path | default: false"
      )
      .define("zombieBrutesBreakLogsAndLeavesAroundThem", false);
   private static final BooleanValue MUTANT_BRUTES_BREAK_LOGS_AND_LEAVES = BUILDER_SERVER.comment(
         "If true, Mutant Brutes will break logs and leaves in their path | default: false"
      )
      .define("mutantBrutesBreakLogsAndLeavesAroundThem", false);
   public static final ModConfigSpec SPEC_SERVER = BUILDER_SERVER.build();
   private static final Builder BUILDER_CLIENT = new Builder();
   public static final ModConfigSpec SPEC_CLIENT = BUILDER_CLIENT.build();
   private static boolean blisterZombiesSpawnNaturally = true;
   private static boolean crawlersSpawnNaturally = true;
   private static boolean spittersSpawnNaturally = true;
   private static boolean zombieBrutesSpawnNaturally = true;
   private static boolean splitHeadZombieSpawnNaturally = true;
   private static boolean mutantBrutesSpawnNaturally = true;
   private static boolean rottenMutantsSpawnNaturally = true;
   private static boolean spittersBreakLogsAndLeavesAroundThem = false;
   private static boolean zombieBrutesBreakLogsAndLeavesAroundThem = false;
   private static boolean mutantBrutesBreakLogsAndLeavesAroundThem = false;

   public static boolean getBlisterZombiesSpawnNaturally() {
      return blisterZombiesSpawnNaturally;
   }

   public static boolean getCrawlersSpawnNaturally() {
      return crawlersSpawnNaturally;
   }

   public static boolean getSpittersSpawnNaturally() {
      return spittersSpawnNaturally;
   }

   public static boolean getZombieBrutesSpawnNaturally() {
      return zombieBrutesSpawnNaturally;
   }

   public static boolean getSplitHeadZombiesSpawnNaturally() {
      return splitHeadZombieSpawnNaturally;
   }

   public static boolean getMutantBrutesSpawnNaturally() {
      return mutantBrutesSpawnNaturally;
   }

   public static boolean getRottenMutantsSpawnNaturally() {
      return rottenMutantsSpawnNaturally;
   }

   public static boolean getSpittersBreakLogsAndLeavesAroundThem() {
      return spittersBreakLogsAndLeavesAroundThem;
   }

   public static boolean getZombieBrutesBreakLogsAndLeavesAroundThem() {
      return zombieBrutesBreakLogsAndLeavesAroundThem;
   }

   public static boolean getMutantBrutesBreakLogsAndLeavesAroundThem() {
      return mutantBrutesBreakLogsAndLeavesAroundThem;
   }

   @SubscribeEvent
   static void onLoad(ModConfigEvent event) {
      if (SPEC_SERVER.isLoaded()) {
         MutantsZombies.LOGGER.info("Loading {} server config", "mutantszombies");
         blisterZombiesSpawnNaturally = (Boolean)BLISTER_ZOMBIES_SPAWN_NATURALLY.get();
         crawlersSpawnNaturally = (Boolean)CRAWLERS_SPAWN_NATURALLY.get();
         spittersSpawnNaturally = (Boolean)SPITTERS_SPAWN_NATURALLY.get();
         zombieBrutesSpawnNaturally = (Boolean)ZOMBIE_BRUTES_SPAWN_NATURALLY.get();
         splitHeadZombieSpawnNaturally = (Boolean)SPLIT_HEAD_ZOMBIES_SPAWN_NATURALLY.get();
         mutantBrutesSpawnNaturally = (Boolean)MUTANT_BRUTES_SPAWN_NATURALLY.get();
         rottenMutantsSpawnNaturally = (Boolean)ROTTEN_MUTANTS_SPAWN_NATURALLY.get();
         spittersBreakLogsAndLeavesAroundThem = (Boolean)SPITTERS_BREAK_LOGS_AND_LEAVES.get();
         zombieBrutesBreakLogsAndLeavesAroundThem = (Boolean)ZOMBIE_BRUTES_BREAK_LOGS_AND_LEAVES.get();
         mutantBrutesBreakLogsAndLeavesAroundThem = (Boolean)MUTANT_BRUTES_BREAK_LOGS_AND_LEAVES.get();
      }

      if (SPEC_CLIENT.isLoaded()) {
         MutantsZombies.LOGGER.info("Loading {} client config", "mutantszombies");
      }
   }
}
