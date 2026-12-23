package com.atsuishio.superbwarfare.datagen

import com.atsuishio.superbwarfare.init.ModEntities
import com.atsuishio.superbwarfare.init.ModItems
import java.util.stream.Stream
import net.minecraft.core.HolderLookup.Provider
import net.minecraft.data.loot.EntityLootSubProvider
import net.minecraft.world.entity.EntityType
import net.minecraft.world.flag.FeatureFlags
import net.minecraft.world.item.Items
import net.minecraft.world.level.ItemLike
import net.minecraft.world.level.storage.loot.LootPool
import net.minecraft.world.level.storage.loot.LootTable
import net.minecraft.world.level.storage.loot.entries.LootItem
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction
import net.minecraft.world.level.storage.loot.functions.LootItemFunction.Builder
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceCondition
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue
import net.minecraft.world.level.storage.loot.providers.number.NumberProvider

public class ModEntityLootProvider(registries: Provider) : EntityLootSubProvider(FeatureFlags.REGISTRY.allFlags(), registries) {
   public open fun generate() {
      this.add(
         ModEntities.STEEL_COIL.get() as EntityType,
         LootTable.lootTable()
            .withPool(
               LootPool.lootPool()
                  .setRolls(ConstantValue.exactly(1.0F) as NumberProvider)
                  .add(
                     LootItem.lootTableItem(ModItems.STEEL_BLOCK.get() as ItemLike)
                        .apply(SetItemCountFunction.setCount(ConstantValue.exactly(3.0F) as NumberProvider) as Builder) as net.minecraft.world.level.storage.loot.entries.LootPoolEntryContainer.Builder
                  )
            )
            .withPool(
               LootPool.lootPool()
                  .setRolls(ConstantValue.exactly(1.0F) as NumberProvider)
                  .add(LootItem.lootTableItem(ModItems.STEEL_BLOCK.get() as ItemLike).when(LootItemRandomChanceCondition.randomChance(0.5F)))
            )
      )
      this.add(ModEntities.TARGET.get() as EntityType, LootTable.lootTable())
      this.add(ModEntities.DPS_GENERATOR.get() as EntityType, LootTable.lootTable())
      this.add(
         ModEntities.SENPAI.get() as EntityType,
         LootTable.lootTable()
            .withPool(
               LootPool.lootPool()
                  .setRolls(ConstantValue.exactly(1.0F) as NumberProvider)
                  .add(
                     LootItem.lootTableItem(Items.APPLE as ItemLike).setWeight(80) as net.minecraft.world.level.storage.loot.entries.LootPoolEntryContainer.Builder
                  )
                  .add(
                     LootItem.lootTableItem(Items.GOLDEN_APPLE as ItemLike).setWeight(19) as net.minecraft.world.level.storage.loot.entries.LootPoolEntryContainer.Builder
                  )
                  .add(
                     LootItem.lootTableItem(Items.ENCHANTED_GOLDEN_APPLE as ItemLike).setWeight(1) as net.minecraft.world.level.storage.loot.entries.LootPoolEntryContainer.Builder
                  )
            )
      )
   }

   protected open fun getKnownEntityTypes(): Stream<EntityType<*>> {
      val var10000: Stream = ModEntities.INSTANCE.REGISTRY.getEntries().stream().map({ p0: Any ->
         `$tmp0`(p0) as EntityType
      })
      return var10000
   }
}
