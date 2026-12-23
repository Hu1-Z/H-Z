package net.petemc.mutantszombies.event;

import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.level.levelgen.Heightmap.Types;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.EventBusSubscriber.Bus;
import net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent;
import net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent.Operation;
import net.petemc.mutantszombies.entity.BlisterZombieEntity;
import net.petemc.mutantszombies.entity.CrawlerEntity;
import net.petemc.mutantszombies.entity.ModEntities;
import net.petemc.mutantszombies.entity.MutantBruteEntity;
import net.petemc.mutantszombies.entity.RottenMutantEntity;
import net.petemc.mutantszombies.entity.SpitterEntity;
import net.petemc.mutantszombies.entity.SplitHeadZombieEntity;
import net.petemc.mutantszombies.entity.ZombieBruteEntity;

public class ModEvents {
   @EventBusSubscriber(modid = "mutantszombies", bus = Bus.MOD)
   public static class ForgeEvents {
      @SubscribeEvent
      public static void spawnPlacementEvent(RegisterSpawnPlacementsEvent event) {
         event.register(
            ModEntities.BLISTER_ZOMBIE.get(),
            SpawnPlacementTypes.ON_GROUND,
            Types.MOTION_BLOCKING_NO_LEAVES,
            BlisterZombieEntity::checkBlisterZombieSpawnRules,
            Operation.OR
         );
         event.register(
            ModEntities.CRAWLER.get(), SpawnPlacementTypes.ON_GROUND, Types.MOTION_BLOCKING_NO_LEAVES, CrawlerEntity::checkCrawlerSpawnRules, Operation.OR
         );
         event.register(
            ModEntities.SPITTER.get(), SpawnPlacementTypes.ON_GROUND, Types.MOTION_BLOCKING_NO_LEAVES, SpitterEntity::checkSpitterSpawnRules, Operation.OR
         );
         event.register(
            ModEntities.ZOMBIE_BRUTE.get(),
            SpawnPlacementTypes.ON_GROUND,
            Types.MOTION_BLOCKING_NO_LEAVES,
            ZombieBruteEntity::checkZombieBruteSpawnRules,
            Operation.OR
         );
         event.register(
            ModEntities.SPLIT_HEAD_ZOMBIE.get(),
            SpawnPlacementTypes.ON_GROUND,
            Types.MOTION_BLOCKING_NO_LEAVES,
            SplitHeadZombieEntity::checkSplitHeadZombieSpawnRules,
            Operation.OR
         );
         event.register(
            ModEntities.MUTANT_BRUTE.get(),
            SpawnPlacementTypes.ON_GROUND,
            Types.MOTION_BLOCKING_NO_LEAVES,
            MutantBruteEntity::checkMutantBruteSpawnRules,
            Operation.OR
         );
         event.register(
            ModEntities.ROTTEN_MUTANT.get(),
            SpawnPlacementTypes.ON_GROUND,
            Types.MOTION_BLOCKING_NO_LEAVES,
            RottenMutantEntity::checkRottenMutantSpawnRules,
            Operation.OR
         );
      }
   }
}
