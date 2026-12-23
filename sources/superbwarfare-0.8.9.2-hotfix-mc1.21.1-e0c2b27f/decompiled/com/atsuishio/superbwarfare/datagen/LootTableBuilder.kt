package com.atsuishio.superbwarfare.datagen

import java.util.Arrays
import java.util.LinkedHashSet
import kotlin.jvm.internal.SourceDebugExtension
import net.minecraft.resources.ResourceKey
import net.minecraft.world.item.Item
import net.minecraft.world.level.ItemLike
import net.minecraft.world.level.storage.loot.LootTable
import net.minecraft.world.level.storage.loot.LootTable.Builder
import net.neoforged.neoforge.registries.DeferredHolder

@SourceDebugExtension(["SMAP\nModCustomLootProvider.kt\nKotlin\n*S Kotlin\n*F\n+ 1 ModCustomLootProvider.kt\ncom/atsuishio/superbwarfare/datagen/LootTableBuilder\n+ 2 ArraysJVM.kt\nkotlin/collections/ArraysKt__ArraysJVMKt\n*L\n1#1,492:1\n37#2,2:493\n37#2,2:495\n*S KotlinDebug\n*F\n+ 1 ModCustomLootProvider.kt\ncom/atsuishio/superbwarfare/datagen/LootTableBuilder\n*L\n132#1:493,2\n142#1:495,2\n*E\n"])
private class LootTableBuilder(key: ResourceKey<LootTable>, builder: Builder) {
   public final val key: ResourceKey<LootTable>
   public final val builder: Builder

   init {
      this.key = key
      this.builder = builder
   }

   public fun addSingleItem(item: Item, weight: Int) {
      this.builder.withPool(ModCustomLootProviderKt.access$singleItem(item as ItemLike, weight))
   }

   public fun addSingleItem(
      item: DeferredHolder<Item, *>,
      rolls: Float = 1.0F,
      bonus: Float = 0.0F,
      weight: Int,
      quality: Int = 0,
      block: (net.minecraft.world.level.storage.loot.LootPool.Builder) -> Unit = { var0: net.minecraft.world.level.storage.loot.LootPool.Builder ->
            Unit.INSTANCE
         }
   ) {
      val var10000: Builder = this.builder
      val var10001: Any = item.get()
      val var7: net.minecraft.world.level.storage.loot.LootPool.Builder = ModCustomLootProviderKt.access$singleItem(
         var10001 as ItemLike, rolls, bonus, weight, quality
      )
      block(var7)
      var10000.withPool(var7)
   }

   public fun addMultiItems(rolls: Float, bonus: Float, block: (com.atsuishio.superbwarfare.datagen.LootTableBuilder.MultiItemsBuilder) -> Unit) {
      val var10000: Builder = this.builder
      val `$this$toTypedArray$iv`: LootTableBuilder.MultiItemsBuilder = LootTableBuilder.MultiItemsBuilder()
      block(`$this$toTypedArray$iv`)
      val var4: Array<ItemEntry> = `$this$toTypedArray$iv`.entries.toArray(arrayOfNulls(0))
      var10000.withPool(ModCustomLootProviderKt.access$multiItems(rolls, bonus, Arrays.copyOf(var4, var4.length)))
   }

   public fun addMultiItems(
      rolls: Float,
      bonus: Float,
      block: (com.atsuishio.superbwarfare.datagen.LootTableBuilder.MultiItemsBuilder) -> Unit,
      poolModifier: (net.minecraft.world.level.storage.loot.LootPool.Builder) -> Unit
   ) {
      val var10000: Builder = this.builder
      val `$this$toTypedArray$iv`: LootTableBuilder.MultiItemsBuilder = LootTableBuilder.MultiItemsBuilder()
      block(`$this$toTypedArray$iv`)
      val var5: Array<ItemEntry> = `$this$toTypedArray$iv`.entries.toArray(arrayOfNulls(0))
      val var9: net.minecraft.world.level.storage.loot.LootPool.Builder = ModCustomLootProviderKt.access$multiItems(
         rolls, bonus, Arrays.copyOf(var5, var5.length)
      )
      poolModifier(var9)
      var10000.withPool(var9)
   }

   @SourceDebugExtension(["SMAP\nModCustomLootProvider.kt\nKotlin\n*S Kotlin\n*F\n+ 1 ModCustomLootProvider.kt\ncom/atsuishio/superbwarfare/datagen/LootTableBuilder$MultiItemsBuilder\n+ 2 _Arrays.kt\nkotlin/collections/ArraysKt___ArraysKt\n+ 3 fake.kt\nkotlin/jvm/internal/FakeKt\n*L\n1#1,492:1\n13805#2,2:493\n1#3:495\n*S KotlinDebug\n*F\n+ 1 ModCustomLootProvider.kt\ncom/atsuishio/superbwarfare/datagen/LootTableBuilder$MultiItemsBuilder\n*L\n104#1:493,2\n*E\n"])
   public class MultiItemsBuilder {
      public final val entries: MutableSet<ItemEntry> = LinkedHashSet() as java.util.Set

      public fun withWeight(weight: Int, vararg items: DeferredHolder<Item, *>) {
         for (`element$iv` in items) {
            `element$iv` weighted weight
         }
      }

      public infix fun DeferredHolder<Item, *>.weighted(weight: Int): ItemEntry {
         val var10002: Any = `$this$weighted`.get()
         val var3: ItemEntry = ItemEntry(var10002 as ItemLike, weight, 0, 4, null)
         this.entries.add(var3)
         return var3
      }

      public infix fun Item.weighted(weight: Int): ItemEntry {
         val var3: ItemEntry = ItemEntry(`$this$weighted` as ItemLike, weight, 0, 4, null)
         this.entries.add(var3)
         return var3
      }

      public infix fun ItemEntry.withCount(count: Int) {
         `$this$withCount`.setCount(count)
      }

      public infix fun ItemEntry.withCount(range: IntRange) {
         `$this$withCount`.setCountBetween(range.getFirst(), range.getLast())
      }
   }
}
