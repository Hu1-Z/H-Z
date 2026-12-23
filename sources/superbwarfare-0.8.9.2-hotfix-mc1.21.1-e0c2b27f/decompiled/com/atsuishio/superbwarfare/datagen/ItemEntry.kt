package com.atsuishio.superbwarfare.datagen

import java.util.ArrayList
import net.minecraft.world.level.ItemLike
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition.Builder
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue
import net.minecraft.world.level.storage.loot.providers.number.NumberProvider
import net.minecraft.world.level.storage.loot.providers.number.UniformGenerator

private class ItemEntry @JvmOverloads  public constructor(item: ItemLike, weight: Int, quality: Int = 0) {
   public final var item: ItemLike
      internal set

   public final var weight: Int
      internal set

   public final var quality: Int
      internal set

   public final var conditions: MutableList<Builder>
      internal set

   public final var functions: MutableList<net.minecraft.world.level.storage.loot.functions.LootItemFunction.Builder>
      internal set

   init {
      this.item = item
      this.weight = weight
      this.quality = quality
      this.conditions = ArrayList<>()
      this.functions = ArrayList<>()
   }

   public fun function(function: net.minecraft.world.level.storage.loot.functions.LootItemFunction.Builder): ItemEntry {
      this.functions.add(function)
      return this
   }

   public fun setCountBetween(min: Int, max: Int): ItemEntry {
      val var10001: net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction.Builder = SetItemCountFunction.setCount(
         UniformGenerator.between((float)min, (float)max) as NumberProvider
      )
      return this.function(var10001 as net.minecraft.world.level.storage.loot.functions.LootItemFunction.Builder)
   }

   public fun setCount(count: Int): ItemEntry {
      val var10001: net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction.Builder = SetItemCountFunction.setCount(
         ConstantValue.exactly((float)count) as NumberProvider
      )
      return this.function(var10001 as net.minecraft.world.level.storage.loot.functions.LootItemFunction.Builder)
   }

   @JvmOverloads
   fun ItemEntry(item: ItemLike, weight: Int) {
      this(item, weight, 0, 4, null)
   }
}
