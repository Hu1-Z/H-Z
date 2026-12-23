package com.atsuishio.superbwarfare.item.container

import com.atsuishio.superbwarfare.client.renderer.item.LuckyContainerBlockItemRenderer
import com.atsuishio.superbwarfare.init.ModBlockEntities
import com.atsuishio.superbwarfare.init.ModBlocks
import com.atsuishio.superbwarfare.init.ModItems
import net.minecraft.client.model.geom.EntityModelSet
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer
import net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher
import net.minecraft.nbt.CompoundTag
import net.minecraft.resources.ResourceLocation
import net.minecraft.tags.DamageTypeTags
import net.minecraft.world.InteractionHand
import net.minecraft.world.InteractionResult
import net.minecraft.world.InteractionResultHolder
import net.minecraft.world.damagesource.DamageSource
import net.minecraft.world.damagesource.DamageTypes
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.BlockItem
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Rarity
import net.minecraft.world.item.Item.Properties
import net.minecraft.world.item.context.UseOnContext
import net.minecraft.world.level.ItemLike
import net.minecraft.world.level.Level
import net.minecraft.world.level.ClipContext.Fluid
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.entity.BlockEntityType
import net.minecraft.world.phys.BlockHitResult
import net.minecraft.world.phys.HitResult.Type
import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.fml.common.EventBusSubscriber
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent
import org.jetbrains.annotations.NotNull

public class LuckyContainerBlockItem : BlockItem(ModBlocks.LUCKY_CONTAINER.get() as Block, Properties().stacksTo(1).rarity(Rarity.EPIC).fireResistant()) {
   public open fun canBeHurtBy(stack: ItemStack, source: DamageSource): Boolean {
      return super.canBeHurtBy(stack, source) && !source.is(DamageTypeTags.IS_EXPLOSION) && !source.is(DamageTypes.CACTUS)
   }

   public open fun useOn(context: UseOnContext): InteractionResult {
      return InteractionResult.PASS
   }

   public open fun use(level: Level, player: Player, hand: InteractionHand): InteractionResultHolder<ItemStack> {
      val playerPOVHitResult: BlockHitResult = BlockItem.getPlayerPOVHitResult(level, player, Fluid.ANY)
      if (playerPOVHitResult.getType() === Type.MISS) {
         val var10000: InteractionResultHolder = super.use(level, player, hand)
         return var10000
      } else {
         return InteractionResultHolder(
            super.useOn(UseOnContext(player, hand, playerPOVHitResult.withPosition(playerPOVHitResult.getBlockPos().above()))), player.getItemInHand(hand)
         )
      }
   }

   @EventBusSubscriber(modid = "superbwarfare")
   public companion object {
      @JvmField
      @NotNull
      public final val LUCKY_CONTAINERS: MutableList<() -> ItemStack>

      @JvmOverloads
      public fun createInstance(location: ResourceLocation, icon: ResourceLocation? = null): ItemStack {
         val stack: ItemStack = ItemStack(ModBlocks.LUCKY_CONTAINER.get() as ItemLike)
         val tag: CompoundTag = CompoundTag()
         tag.putString("Location", location.toString())
         if (icon != null) {
            tag.putString("Icon", icon.toString())
         }

         BlockItem.setBlockEntityData(stack, ModBlockEntities.LUCKY_CONTAINER.get() as BlockEntityType, tag)
         return stack
      }

      @SubscribeEvent
      private fun registerItemExtensions(event: RegisterClientExtensionsEvent) {
         event.registerItem(object : IClientItemExtensions {
            private final var renderer: BlockEntityWithoutLevelRenderer?

            public open fun getCustomRenderer(): BlockEntityWithoutLevelRenderer {
               if (this.renderer == null) {
                  val var10003: BlockEntityRenderDispatcher = mc.getBlockEntityRenderDispatcher()
                  val var10004: EntityModelSet = mc.getEntityModels()
                  this.renderer = LuckyContainerBlockItemRenderer(var10003, var10004)
               }

               val var10000: BlockEntityWithoutLevelRenderer = this.renderer
               return var10000
            }
         }, arrayOf(ModItems.LUCKY_CONTAINER))
      }

      @JvmOverloads
      fun createInstance(location: ResourceLocation): ItemStack {
         createInstance$default(this, location, null, 2, null)
      }
   }
}
