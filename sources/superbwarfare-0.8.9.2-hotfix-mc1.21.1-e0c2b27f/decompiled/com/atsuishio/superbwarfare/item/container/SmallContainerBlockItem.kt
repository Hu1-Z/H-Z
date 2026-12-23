package com.atsuishio.superbwarfare.item.container

import com.atsuishio.superbwarfare.client.renderer.item.SmallContainerBlockItemRenderer
import com.atsuishio.superbwarfare.init.ModBlocks
import com.atsuishio.superbwarfare.init.ModItems
import net.minecraft.client.model.geom.EntityModelSet
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer
import net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher
import net.minecraft.core.component.DataComponents
import net.minecraft.core.registries.Registries
import net.minecraft.resources.ResourceKey
import net.minecraft.resources.ResourceLocation
import net.minecraft.tags.DamageTypeTags
import net.minecraft.world.damagesource.DamageSource
import net.minecraft.world.damagesource.DamageTypes
import net.minecraft.world.item.BlockItem
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Item.Properties
import net.minecraft.world.item.component.SeededContainerLoot
import net.minecraft.world.level.ItemLike
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.storage.loot.LootTable
import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.fml.common.EventBusSubscriber
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent
import org.jetbrains.annotations.NotNull

public class SmallContainerBlockItem : BlockItem(ModBlocks.SMALL_CONTAINER.get() as Block, Properties().stacksTo(1).fireResistant()) {
   public open fun canBeHurtBy(stack: ItemStack, source: DamageSource): Boolean {
      return super.canBeHurtBy(stack, source) && !source.is(DamageTypeTags.IS_EXPLOSION) && !source.is(DamageTypes.CACTUS)
   }

   @EventBusSubscriber(modid = "superbwarfare")
   public companion object {
      @JvmField
      @NotNull
      public final val SMALL_CONTAINERS: MutableList<() -> ItemStack>

      @JvmOverloads
      public fun createInstance(lootTable: ResourceLocation, lootTableSeed: Long = 0L): ItemStack {
         val var10001: ResourceKey = ResourceKey.create(Registries.LOOT_TABLE, lootTable)
         return this.createInstance(var10001, lootTableSeed)
      }

      @JvmOverloads
      public fun createInstance(lootTable: ResourceKey<LootTable>, lootTableSeed: Long = 0L): ItemStack {
         val stack: ItemStack = ItemStack(ModBlocks.SMALL_CONTAINER.get() as ItemLike)
         stack.set(DataComponents.CONTAINER_LOOT, SeededContainerLoot(lootTable, lootTableSeed))
         return stack
      }

      @SubscribeEvent
      public fun registerArmorExtensions(event: RegisterClientExtensionsEvent) {
         event.registerItem(object : IClientItemExtensions {
            private final var renderer: BlockEntityWithoutLevelRenderer?

            public open fun getCustomRenderer(): BlockEntityWithoutLevelRenderer {
               if (this.renderer == null) {
                  val var10003: BlockEntityRenderDispatcher = mc.getBlockEntityRenderDispatcher()
                  val var10004: EntityModelSet = mc.getEntityModels()
                  this.renderer = SmallContainerBlockItemRenderer(var10003, var10004)
               }

               val var10000: BlockEntityWithoutLevelRenderer = this.renderer
               return var10000
            }
         }, arrayOf(ModItems.SMALL_CONTAINER))
      }

      @JvmOverloads
      fun createInstance(lootTable: ResourceLocation): ItemStack {
         createInstance$default(this, lootTable, 0L, 2, null)
      }

      @JvmOverloads
      fun createInstance(lootTable: ResourceKey<LootTable>): ItemStack {
         createInstance$default(this, lootTable, 0L, 2, null)
      }
   }
}
