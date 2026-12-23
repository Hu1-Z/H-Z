package com.atsuishio.superbwarfare.datagen

import com.atsuishio.superbwarfare.Mod
import java.util.function.BiConsumer
import net.minecraft.core.registries.Registries
import net.minecraft.resources.ResourceKey
import net.minecraft.world.level.ItemLike
import net.minecraft.world.level.storage.loot.LootPool
import net.minecraft.world.level.storage.loot.LootTable
import net.minecraft.world.level.storage.loot.LootPool.Builder
import net.minecraft.world.level.storage.loot.entries.LootItem
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue
import net.minecraft.world.level.storage.loot.providers.number.NumberProvider

private fun containers(name: String): ResourceKey<LootTable> {
   val var10000: ResourceKey = ResourceKey.create(Registries.LOOT_TABLE, Mod.Companion.loc("containers/$name"))
   return var10000
}

private fun chests(name: String): ResourceKey<LootTable> {
   val var10000: ResourceKey = ResourceKey.create(Registries.LOOT_TABLE, Mod.Companion.loc("chests/$name"))
   return var10000
}

private fun special(name: String): ResourceKey<LootTable> {
   val var10000: ResourceKey = ResourceKey.create(Registries.LOOT_TABLE, Mod.Companion.loc("special/$name"))
   return var10000
}

private fun singleItem(item: ItemLike, weight: Int): Builder {
   return singleItem(item, 1.0F, 0.0F, weight, 0)
}

private fun singleItem(item: ItemLike, rolls: Float, bonus: Float, weight: Int, quality: Int): Builder {
   val var10000: Builder = LootPool.lootPool()
      .setRolls(ConstantValue.exactly(rolls) as NumberProvider)
      .setBonusRolls(ConstantValue.exactly(bonus) as NumberProvider)
      .add(LootItem.lootTableItem(item).setWeight(weight).setQuality(quality) as net.minecraft.world.level.storage.loot.entries.LootPoolEntryContainer.Builder)
      return var10000
}

private fun multiItems(rolls: Float, bonus: Float, vararg triplet: ItemEntry): Builder {
   val builder: Builder = LootPool.lootPool()
      .setRolls(ConstantValue.exactly(rolls) as NumberProvider)
      .setBonusRolls(ConstantValue.exactly(bonus) as NumberProvider)

   for (t in triplet) {
      val var10000: net.minecraft.world.level.storage.loot.entries.LootPoolSingletonContainer.Builder = LootItem.lootTableItem(t.item)
         .setWeight(t.weight)
         .setQuality(t.quality)
         val entry: net.minecraft.world.level.storage.loot.entries.LootPoolSingletonContainer.Builder = var10000

      for (f in t.conditions) {
         entry.when(f)
      }

      for (var11 in t.functions) {
         entry.apply(var11)
      }

      builder.add(entry as net.minecraft.world.level.storage.loot.entries.LootPoolEntryContainer.Builder)
   }

   return builder
}

private operator fun BiConsumer<ResourceKey<LootTable>, net.minecraft.world.level.storage.loot.LootTable.Builder>.plusAssign(builder: LootTableBuilder) {
   `$this$plusAssign`.accept(builder.key, builder.builder)
}

private fun buildLootTable(key: ResourceKey<LootTable>, block: (LootTableBuilder) -> Unit): LootTableBuilder {
   val var10003: net.minecraft.world.level.storage.loot.LootTable.Builder = LootTable.lootTable()
   val var2: LootTableBuilder = LootTableBuilder(key, var10003)
   block(var2)
   return var2
}
