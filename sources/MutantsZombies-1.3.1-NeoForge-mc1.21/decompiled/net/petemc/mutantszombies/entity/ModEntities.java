package net.petemc.mutantszombies.entity;

import java.util.function.Supplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.EntityType.Builder;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModEntities {
   public static final DeferredRegister<EntityType<?>> ENTITY_TYPES = DeferredRegister.create(Registries.ENTITY_TYPE, "mutantszombies");
   public static final Supplier<EntityType<BlisterZombieEntity>> BLISTER_ZOMBIE = ENTITY_TYPES.register(
      "blister_zombie",
      () -> Builder.of(BlisterZombieEntity::new, MobCategory.MONSTER)
         .setShouldReceiveVelocityUpdates(true)
         .setTrackingRange(50)
         .setUpdateInterval(3)
         .sized(0.9F, 2.3F)
         .build("blister_zombie")
   );
   public static final Supplier<EntityType<CrawlerEntity>> CRAWLER = ENTITY_TYPES.register(
      "crawler",
      () -> Builder.of(CrawlerEntity::new, MobCategory.MONSTER)
         .setShouldReceiveVelocityUpdates(true)
         .setTrackingRange(15)
         .setUpdateInterval(3)
         .sized(1.1F, 0.9F)
         .build("crawler")
   );
   public static final Supplier<EntityType<SpitterEntity>> SPITTER = ENTITY_TYPES.register(
      "spitter",
      () -> Builder.of(SpitterEntity::new, MobCategory.MONSTER)
         .setShouldReceiveVelocityUpdates(true)
         .setTrackingRange(55)
         .setUpdateInterval(3)
         .sized(1.8F, 2.7F)
         .build("spitter")
   );
   public static final Supplier<EntityType<SpitterEntityProjectile>> SPITTER_PROJECTILE = ENTITY_TYPES.register(
      "spitter_projectile",
      () -> Builder.of(SpitterEntityProjectile::new, MobCategory.MISC)
         .setShouldReceiveVelocityUpdates(true)
         .setTrackingRange(64)
         .setUpdateInterval(1)
         .sized(0.5F, 0.5F)
         .build("spitter_projectile")
   );
   public static final Supplier<EntityType<ZombieBruteEntity>> ZOMBIE_BRUTE = ENTITY_TYPES.register(
      "zombie_brute",
      () -> Builder.of(ZombieBruteEntity::new, MobCategory.MONSTER)
         .setShouldReceiveVelocityUpdates(true)
         .setTrackingRange(35)
         .setUpdateInterval(3)
         .sized(2.0F, 2.7F)
         .build("zombie_brute")
   );
   public static final Supplier<EntityType<SplitHeadZombieEntity>> SPLIT_HEAD_ZOMBIE = ENTITY_TYPES.register(
      "split_head_zombie",
      () -> Builder.of(SplitHeadZombieEntity::new, MobCategory.MONSTER)
         .setShouldReceiveVelocityUpdates(true)
         .setTrackingRange(50)
         .setUpdateInterval(3)
         .sized(0.9F, 2.5F)
         .build("split_head_zombie")
   );
   public static final Supplier<EntityType<MutantBruteEntity>> MUTANT_BRUTE = ENTITY_TYPES.register(
      "mutant_brute",
      () -> Builder.of(MutantBruteEntity::new, MobCategory.MONSTER)
         .setShouldReceiveVelocityUpdates(true)
         .setTrackingRange(35)
         .setUpdateInterval(3)
         .sized(3.4F, 3.5F)
         .build("mutant_brute")
   );
   public static final Supplier<EntityType<RottenMutantEntity>> ROTTEN_MUTANT = ENTITY_TYPES.register(
      "rotten_mutant",
      () -> Builder.of(RottenMutantEntity::new, MobCategory.MONSTER)
         .setShouldReceiveVelocityUpdates(true)
         .setTrackingRange(50)
         .setUpdateInterval(3)
         .sized(0.9F, 2.7F)
         .build("rotten_mutant")
   );

   public static void register(IEventBus eventBus) {
      ENTITY_TYPES.register(eventBus);
   }
}
