package com.atsuishio.superbwarfare.datagen

import com.atsuishio.superbwarfare.block.BlueprintResearchTableBlock
import com.atsuishio.superbwarfare.block.VehicleAssemblingTableBlock
import com.atsuishio.superbwarfare.block.property.BlockPart
import com.atsuishio.superbwarfare.init.ModBlocks
import com.atsuishio.superbwarfare.init.ModDataComponents
import com.atsuishio.superbwarfare.init.ModItems
import java.util.LinkedHashSet
import net.minecraft.advancements.critereon.StatePropertiesPredicate.Builder
import net.minecraft.core.HolderLookup.Provider
import net.minecraft.core.component.DataComponentType
import net.minecraft.core.component.DataComponents
import net.minecraft.data.loot.BlockLootSubProvider
import net.minecraft.world.flag.FeatureFlags
import net.minecraft.world.item.Item
import net.minecraft.world.level.ItemLike
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.Blocks
import net.minecraft.world.level.block.state.properties.BedPart
import net.minecraft.world.level.block.state.properties.Property
import net.minecraft.world.level.storage.loot.LootPool
import net.minecraft.world.level.storage.loot.LootTable
import net.minecraft.world.level.storage.loot.entries.LootItem
import net.minecraft.world.level.storage.loot.functions.CopyComponentsFunction
import net.minecraft.world.level.storage.loot.functions.FunctionUserBuilder
import net.minecraft.world.level.storage.loot.functions.CopyComponentsFunction.Source
import net.minecraft.world.level.storage.loot.predicates.ConditionUserBuilder
import net.minecraft.world.level.storage.loot.predicates.LootItemBlockStatePropertyCondition
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue
import net.minecraft.world.level.storage.loot.providers.number.NumberProvider

public class ModBlockLootProvider(provider: Provider) : BlockLootSubProvider(LinkedHashSet(), FeatureFlags.REGISTRY.allFlags(), provider) {
   protected open fun generate() {
      this.dropSelf(ModBlocks.SANDBAG.get() as Block)
      this.dropSelf(ModBlocks.BARBED_WIRE.get() as Block)
      this.dropSelf(ModBlocks.JUMP_PAD.get() as Block)
      this.dropSelf(ModBlocks.DRAGON_TEETH.get() as Block)
      this.dropSelf(ModBlocks.REFORGING_TABLE.get() as Block)
      this.dropSelf(ModBlocks.LEAD_BLOCK.get() as Block)
      this.dropSelf(ModBlocks.STEEL_BLOCK.get() as Block)
      this.dropSelf(ModBlocks.TUNGSTEN_BLOCK.get() as Block)
      this.dropSelf(ModBlocks.CEMENTED_CARBIDE_BLOCK.get() as Block)
      this.dropSelf(ModBlocks.SILVER_BLOCK.get() as Block)
      this.dropSelf(ModBlocks.CREATIVE_CHARGING_STATION.get() as Block)
      this.dropSelf(ModBlocks.FUMO_25.get() as Block)
      this.dropSelf(ModBlocks.VEHICLE_DEPLOYER.get() as Block)
      this.dropSelf(ModBlocks.AIRCRAFT_CATAPULT.get() as Block)
      this.dropSelf(ModBlocks.CATAPULT_CONTROLLER.get() as Block)
      this.dropSelf(ModBlocks.SUPERB_ITEM_INTERFACE.get() as Block)
      this.dropSelf(ModBlocks.CREATIVE_SUPERB_ITEM_INTERFACE.get() as Block)
      this.dropSelf(ModBlocks.RAW_GALENA_BLOCK.get() as Block)
      this.dropSelf(ModBlocks.RAW_SCHEELITE_BLOCK.get() as Block)
      this.dropSelf(ModBlocks.RAW_SILVER_BLOCK.get() as Block)
      this.add(
         ModBlocks.BLUEPRINT_RESEARCH_TABLE.get() as Block,
         this.applyExplosionDecay(
            ModBlocks.BLUEPRINT_RESEARCH_TABLE.get() as ItemLike,
            LootTable.lootTable()
               .withPool(
                  LootPool.lootPool()
                     .add(
                        (LootItem.lootTableItem(ModBlocks.BLUEPRINT_RESEARCH_TABLE.get() as ItemLike)
                              .when(
                                 LootItemBlockStatePropertyCondition.hasBlockStateProperties(ModBlocks.BLUEPRINT_RESEARCH_TABLE.get() as Block)
                                    .setProperties(
                                       Builder.properties().hasProperty(BlueprintResearchTableBlock.PART as Property, BedPart.FOOT as java.lang.Comparable)
                                    ) as net.minecraft.world.level.storage.loot.predicates.LootItemCondition.Builder
                              ) as net.minecraft.world.level.storage.loot.entries.LootPoolSingletonContainer.Builder)
                           .otherwise(
                              LootItem.lootTableItem(Blocks.AIR as ItemLike) as net.minecraft.world.level.storage.loot.entries.LootPoolEntryContainer.Builder
                           ) as net.minecraft.world.level.storage.loot.entries.LootPoolEntryContainer.Builder
                     )
               ) as FunctionUserBuilder
         ) as net.minecraft.world.level.storage.loot.LootTable.Builder
      )
      this.add(
         ModBlocks.VEHICLE_ASSEMBLING_TABLE.get() as Block,
         this.applyExplosionDecay(
            ModBlocks.VEHICLE_ASSEMBLING_TABLE.get() as ItemLike,
            LootTable.lootTable()
               .withPool(
                  LootPool.lootPool()
                     .add(
                        (LootItem.lootTableItem(ModBlocks.VEHICLE_ASSEMBLING_TABLE.get() as ItemLike)
                              .when(
                                 LootItemBlockStatePropertyCondition.hasBlockStateProperties(ModBlocks.VEHICLE_ASSEMBLING_TABLE.get() as Block)
                                    .setProperties(Builder.properties().hasProperty(VehicleAssemblingTableBlock.BLOCK_PART as Property, BlockPart.FLB)) as net.minecraft.world.level.storage.loot.predicates.LootItemCondition.Builder
                              ) as net.minecraft.world.level.storage.loot.entries.LootPoolSingletonContainer.Builder)
                           .otherwise(
                              LootItem.lootTableItem(Blocks.AIR as ItemLike) as net.minecraft.world.level.storage.loot.entries.LootPoolEntryContainer.Builder
                           ) as net.minecraft.world.level.storage.loot.entries.LootPoolEntryContainer.Builder
                     )
               ) as FunctionUserBuilder
         ) as net.minecraft.world.level.storage.loot.LootTable.Builder
      )
      this.dropSelf(ModBlocks.BIOGAS_GENERATOR.get() as Block)
      val var10001: Block = ModBlocks.CHARGING_STATION.get() as Block
      val var10003: Any = ModBlocks.CHARGING_STATION.get()
      this.add(var10001, this.createCopyComponentsDrops(var10003 as Block, CollectionsKt.listOf(ModDataComponents.ENERGY.get())))
      this.add(ModBlocks.GALENA_ORE.get() as Block, this.createOreDrop(ModBlocks.GALENA_ORE.get() as Block, ModItems.GALENA.get() as Item))
      this.add(ModBlocks.SCHEELITE_ORE.get() as Block, this.createOreDrop(ModBlocks.SCHEELITE_ORE.get() as Block, ModItems.SCHEELITE.get() as Item))
      this.add(ModBlocks.SILVER_ORE.get() as Block, this.createOreDrop(ModBlocks.SILVER_ORE.get() as Block, ModItems.RAW_SILVER.get() as Item))
      this.add(ModBlocks.DEEPSLATE_GALENA_ORE.get() as Block, this.createOreDrop(ModBlocks.DEEPSLATE_GALENA_ORE.get() as Block, ModItems.GALENA.get() as Item))
      this.add(
         ModBlocks.DEEPSLATE_SCHEELITE_ORE.get() as Block,
         this.createOreDrop(ModBlocks.DEEPSLATE_SCHEELITE_ORE.get() as Block, ModItems.SCHEELITE.get() as Item)
      )
      this.add(
         ModBlocks.DEEPSLATE_SILVER_ORE.get() as Block, this.createOreDrop(ModBlocks.DEEPSLATE_SILVER_ORE.get() as Block, ModItems.RAW_SILVER.get() as Item)
      )
      this.add(
         ModBlocks.CONTAINER.get() as Block,
         LootTable.lootTable()
            .withPool(
               this.applyExplosionCondition(
                  ModBlocks.CONTAINER.get() as ItemLike,
                  LootPool.lootPool()
                     .setRolls(ConstantValue.exactly(1.0F) as NumberProvider)
                     .add(
                        LootItem.lootTableItem(ModBlocks.CONTAINER.get() as ItemLike) as net.minecraft.world.level.storage.loot.entries.LootPoolEntryContainer.Builder
                     )
                     .apply(
                        CopyComponentsFunction.copyComponents(Source.BLOCK_ENTITY).include(DataComponents.BLOCK_ENTITY_DATA) as net.minecraft.world.level.storage.loot.functions.LootItemFunction.Builder
                     ) as ConditionUserBuilder
               ) as net.minecraft.world.level.storage.loot.LootPool.Builder
            )
      )
      this.add(
         ModBlocks.SMALL_CONTAINER.get() as Block,
         LootTable.lootTable()
            .withPool(
               this.applyExplosionCondition(
                  ModBlocks.SMALL_CONTAINER.get() as ItemLike,
                  LootPool.lootPool()
                     .setRolls(ConstantValue.exactly(1.0F) as NumberProvider)
                     .add(
                        LootItem.lootTableItem(ModBlocks.SMALL_CONTAINER.get() as ItemLike) as net.minecraft.world.level.storage.loot.entries.LootPoolEntryContainer.Builder
                     )
                     .apply(
                        CopyComponentsFunction.copyComponents(Source.BLOCK_ENTITY).include(DataComponents.CONTAINER_LOOT) as net.minecraft.world.level.storage.loot.functions.LootItemFunction.Builder
                     ) as ConditionUserBuilder
               ) as net.minecraft.world.level.storage.loot.LootPool.Builder
            )
      )
      this.add(
         ModBlocks.LUCKY_CONTAINER.get() as Block,
         LootTable.lootTable()
            .withPool(
               this.applyExplosionCondition(
                  ModBlocks.LUCKY_CONTAINER.get() as ItemLike,
                  LootPool.lootPool()
                     .setRolls(ConstantValue.exactly(1.0F) as NumberProvider)
                     .add(
                        LootItem.lootTableItem(ModBlocks.LUCKY_CONTAINER.get() as ItemLike) as net.minecraft.world.level.storage.loot.entries.LootPoolEntryContainer.Builder
                     )
                     .apply(
                        CopyComponentsFunction.copyComponents(Source.BLOCK_ENTITY).include(DataComponents.BLOCK_ENTITY_DATA) as net.minecraft.world.level.storage.loot.functions.LootItemFunction.Builder
                     ) as ConditionUserBuilder
               ) as net.minecraft.world.level.storage.loot.LootPool.Builder
            )
      )
   }

   protected open fun getKnownBlocks(): Iterable<Block> {
      return ModBlockLootProvider$getKnownBlocks$$inlined$Iterable$1()
   }

   public fun createCopyComponentsDrops(pBlock: Block, components: List<DataComponentType<*>>): net.minecraft.world.level.storage.loot.LootTable.Builder {
      val pool: net.minecraft.world.level.storage.loot.LootPool.Builder = LootPool.lootPool()
         .setRolls(ConstantValue.exactly(1.0F) as NumberProvider)
         .add(LootItem.lootTableItem(pBlock as ItemLike) as net.minecraft.world.level.storage.loot.entries.LootPoolEntryContainer.Builder)
         if (!components.isEmpty()) {
         val copy: net.minecraft.world.level.storage.loot.functions.CopyComponentsFunction.Builder = CopyComponentsFunction.copyComponents(Source.BLOCK_ENTITY)

         for (type in components) {
            copy.include(type)
         }

         pool.apply(copy as net.minecraft.world.level.storage.loot.functions.LootItemFunction.Builder)
      }

      val var10000: net.minecraft.world.level.storage.loot.LootTable.Builder = LootTable.lootTable()
         .withPool(this.applyExplosionCondition(pBlock as ItemLike, pool as ConditionUserBuilder) as net.minecraft.world.level.storage.loot.LootPool.Builder)
         return var10000
   }
}
