package com.mrcrayfish.furniture.refurbished.data;

import com.mrcrayfish.framework.Registration;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import net.minecraft.core.WritableRegistry;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.data.loot.BlockLootSubProvider;
import net.minecraft.data.loot.EntityLootSubProvider;
import net.minecraft.data.loot.LootTableProvider;
import net.minecraft.data.loot.LootTableProvider.SubProviderEntry;
import net.minecraft.util.ProblemReporter.Collector;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.ValidationContext;
import net.minecraft.world.level.storage.loot.LootPool.Builder;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;

public class FurnitureLootTableProvider extends LootTableProvider {
   public FurnitureLootTableProvider(PackOutput output, CompletableFuture<Provider> completableFuture) {
      super(
         output,
         Set.of(),
         List.of(
            new SubProviderEntry(FurnitureLootTableProvider.Block::new, LootContextParamSets.BLOCK),
            new SubProviderEntry(FurnitureLootTableProvider.Entity::new, LootContextParamSets.ENTITY)
         ),
         completableFuture
      );
   }

   protected void validate(WritableRegistry<LootTable> registry, ValidationContext context, Collector reporter) {
   }

   public static class Block extends BlockLootSubProvider {
      protected Block(Provider provider) {
         super(Collections.emptySet(), FeatureFlags.REGISTRY.allFlags(), provider);
      }

      protected void generate() {
         CommonLootTableProvider.Block.accept(
            new PlatformLootBuilder.Block(
               x$0 -> this.dropSelf(x$0),
               (block, builder) -> this.add(block, LootTable.lootTable().withPool((Builder)this.applyExplosionCondition(block, builder)))
            )
         );
      }

      protected Iterable<net.minecraft.world.level.block.Block> getKnownBlocks() {
         return Registration.get(Registries.BLOCK)
            .stream()
            .filter(entry -> entry.getId().getNamespace().equals("refurbished_furniture"))
            .map(entry -> (net.minecraft.world.level.block.Block)entry.get())
            .collect(Collectors.toList());
      }
   }

   public static class Entity extends EntityLootSubProvider {
      protected Entity(Provider provider) {
         super(FeatureFlags.REGISTRY.allFlags(), provider);
      }

      public void generate() {
         CommonLootTableProvider.Entity.accept(new PlatformLootBuilder.Entity((x$0, x$1) -> this.add(x$0, x$1)));
      }

      protected Stream<EntityType<?>> getKnownEntityTypes() {
         return Stream.of();
      }
   }
}
