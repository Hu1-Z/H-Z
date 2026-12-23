package com.atsuishio.superbwarfare.item.weapon

import com.atsuishio.superbwarfare.client.renderer.item.MilitaryShovelRenderer
import com.atsuishio.superbwarfare.init.ModItems
import com.atsuishio.superbwarfare.init.ModTags
import com.atsuishio.superbwarfare.item.CustomDamageProperty
import com.atsuishio.superbwarfare.tiers.ModItemTier
import kotlin.jvm.internal.SourceDebugExtension
import net.minecraft.ChatFormatting
import net.minecraft.advancements.CriteriaTriggers
import net.minecraft.client.model.geom.EntityModelSet
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer
import net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher
import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.core.Holder
import net.minecraft.core.component.DataComponents
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.MutableComponent
import net.minecraft.server.level.ServerPlayer
import net.minecraft.sounds.SoundEvents
import net.minecraft.sounds.SoundSource
import net.minecraft.world.InteractionResult
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.DiggerItem
import net.minecraft.world.item.HoeItem
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Rarity
import net.minecraft.world.item.TooltipFlag
import net.minecraft.world.item.Item.TooltipContext
import net.minecraft.world.item.component.Tool
import net.minecraft.world.item.component.Tool.Rule
import net.minecraft.world.item.context.UseOnContext
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.Blocks
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.gameevent.GameEvent
import net.minecraft.world.level.gameevent.GameEvent.Context
import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.fml.common.EventBusSubscriber
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent
import net.neoforged.neoforge.common.ItemAbilities
import net.neoforged.neoforge.common.ItemAbility

@SourceDebugExtension(["SMAP\nMilitaryShovelItem.kt\nKotlin\n*S Kotlin\n*F\n+ 1 MilitaryShovelItem.kt\ncom/atsuishio/superbwarfare/item/weapon/MilitaryShovelItem\n+ 2 fake.kt\nkotlin/jvm/internal/FakeKt\n*L\n1#1,204:1\n1#2:205\n*E\n"])
public open class MilitaryShovelItem : DiggerItem(
      ModItemTier.CEMENTED_CARBIDE,
      ModTags.Blocks.MINEABLE_WITH_MILITARY_SHOVEL,
      CustomDamageProperty(810)
         .rarity(Rarity.RARE)
         .component(
            DataComponents.TOOL,
            Tool(
               CollectionsKt.listOf(
                  arrayOf(
                     Rule.deniesDrops(ModItemTier.CEMENTED_CARBIDE.getIncorrectBlocksForDrops()),
                     Rule.minesAndDrops(ModTags.Blocks.MINEABLE_WITH_MILITARY_SHOVEL, ModItemTier.CEMENTED_CARBIDE.getSpeed())
                  )
               ),
               1.0F,
               1
            )
         )
         .attributes(DiggerItem.createAttributes(ModItemTier.CEMENTED_CARBIDE, 2.0F, -2.6F))
   ) {
   public open fun appendHoverText(stack: ItemStack, context: TooltipContext, tooltipComponents: MutableList<Component>, tooltipFlag: TooltipFlag) {
      val var10001: MutableComponent = Component.translatable("des.superbwarfare.military_shovel").withStyle(ChatFormatting.GRAY)
      tooltipComponents.add(var10001)
   }

   public open fun getDestroySpeed(stack: ItemStack, state: BlockState): Float {
      return (if (state.is(ModTags.Blocks.MINEABLE_WITH_MILITARY_SHOVEL)) ModItemTier.CEMENTED_CARBIDE.getSpeed() else 1.0F)
         * (if (state.is(Blocks.COBWEB)) 3.0F else 1.0F)
      }

   public open fun isCorrectToolForDrops(stack: ItemStack, state: BlockState): Boolean {
      return state.is(ModTags.Blocks.MINEABLE_WITH_MILITARY_SHOVEL) && !state.is(ModItemTier.CEMENTED_CARBIDE.getIncorrectBlocksForDrops())
   }

   public open fun canPerformAction(stack: ItemStack, itemAbility: ItemAbility): Boolean {
      return TOOL_ACTIONS.contains(itemAbility)
   }

   public open fun useOn(context: UseOnContext): InteractionResult {
      val level: Level = context.getLevel()
      val blockpos: BlockPos = context.getClickedPos()
      val var10000: Player = context.getPlayer()
      if (var10000 == null) {
         return InteractionResult.PASS
      } else {
         val blockstate: BlockState = level.getBlockState(blockpos)
         var resultToSet: BlockState = this.getAxeResult(blockstate, context)
         if (resultToSet != null) {
            return this.applyModifiedState(context, resultToSet)
         } else if (var10000.isShiftKeyDown()) {
            val var14: BlockState = blockstate.getToolModifiedState(context, ItemAbilities.HOE_TILL, false)
            if (var14 == null) {
               return InteractionResult.PASS
            } else {
               level.playSound(var10000, blockpos, SoundEvents.HOE_TILL, SoundSource.BLOCKS, 1.0F, 1.0F)
               if (!level.isClientSide) {
                  HoeItem.changeIntoState(var14).accept(context)
                  context.getItemInHand().hurtAndBreak(1, var10000 as LivingEntity, LivingEntity.getSlotForHand(context.getHand()))
               }

               val var15: InteractionResult = InteractionResult.sidedSuccess(level.isClientSide)
               return var15
            }
         } else if (context.getClickedFace() === Direction.DOWN) {
            return InteractionResult.PASS
         } else {
            resultToSet = blockstate.getToolModifiedState(context, ItemAbilities.SHOVEL_FLATTEN, false)
            if (resultToSet != null && level.isEmptyBlock(blockpos.above())) {
               level.playSound(var10000, blockpos, SoundEvents.SHOVEL_FLATTEN, SoundSource.BLOCKS, 1.0F, 1.0F)
            } else {
               resultToSet = blockstate.getToolModifiedState(context, ItemAbilities.SHOVEL_DOUSE, false)
               if (resultToSet != null && !level.isClientSide) {
                  level.levelEvent(null, 1009, blockpos, 0)
               }
            }

            if (resultToSet != null) {
               val var13: InteractionResult = this.applyModifiedState(context, resultToSet)
               if (var13 != null) {
                  return var13
               }
            }

            return InteractionResult.PASS
         }
      }
   }

   private fun applyModifiedState(context: UseOnContext, state: BlockState): InteractionResult {
      val level: Level = context.getLevel()
      if (!level.isClientSide) {
         val stack: ItemStack = context.getItemInHand()
         val player: Player = context.getPlayer()
         if (player is ServerPlayer) {
            CriteriaTriggers.ITEM_USED_ON_BLOCK.trigger(player as ServerPlayer, context.getClickedPos(), stack)
         }

         level.setBlock(context.getClickedPos(), state, 11)
         level.gameEvent(GameEvent.BLOCK_CHANGE as Holder, context.getClickedPos(), Context.of(player as Entity, state))
         if (player != null) {
            stack.hurtAndBreak(1, player as LivingEntity, LivingEntity.getSlotForHand(context.getHand()))
         }
      }

      val var10000: InteractionResult = InteractionResult.sidedSuccess(level.isClientSide)
      return var10000
   }

   private fun getAxeResult(state: BlockState, context: UseOnContext): BlockState? {
      val level: Level = context.getLevel()
      val pos: BlockPos = context.getClickedPos()
      val player: Player = context.getPlayer()
      var resultToSet: BlockState = state.getToolModifiedState(context, ItemAbilities.AXE_STRIP, false)
      if (resultToSet != null) {
         level.playSound(player, pos, SoundEvents.AXE_STRIP, SoundSource.BLOCKS, 1.0F, 1.0F)
         return resultToSet
      } else {
         resultToSet = state.getToolModifiedState(context, ItemAbilities.AXE_SCRAPE, false)
         if (resultToSet != null) {
            level.playSound(player, pos, SoundEvents.AXE_SCRAPE, SoundSource.BLOCKS, 1.0F, 1.0F)
            level.levelEvent(player, 3005, pos, 0)
            return resultToSet
         } else {
            resultToSet = state.getToolModifiedState(context, ItemAbilities.AXE_WAX_OFF, false)
            if (resultToSet != null) {
               level.playSound(player, pos, SoundEvents.AXE_WAX_OFF, SoundSource.BLOCKS, 1.0F, 1.0F)
               level.levelEvent(player, 3004, pos, 0)
               return resultToSet
            } else {
               return null
            }
         }
      }
   }

   public open fun getEnchantmentValue(): Int {
      return ModItemTier.CEMENTED_CARBIDE.getEnchantmentValue()
   }

   @JvmStatic
   fun {
      val var0: java.util.Set = SetsKt.createSetBuilder()
      var var10001: java.util.Set = ItemAbilities.DEFAULT_HOE_ACTIONS
      var0.addAll(var10001)
      var10001 = ItemAbilities.DEFAULT_SHOVEL_ACTIONS
      var0.addAll(var10001)
      var10001 = ItemAbilities.DEFAULT_AXE_ACTIONS
      var0.addAll(var10001)
      var0.add(ItemAbilities.SWORD_SWEEP)
      TOOL_ACTIONS = SetsKt.build(var0)
   }

   @EventBusSubscriber
   public companion object {
      private final val TOOL_ACTIONS: Set<ItemAbility>

      @SubscribeEvent
      public fun registerRenderer(event: RegisterClientExtensionsEvent) {
         event.registerItem(object : IClientItemExtensions {
            private final var renderer: BlockEntityWithoutLevelRenderer?

            public open fun getCustomRenderer(): BlockEntityWithoutLevelRenderer {
               if (this.renderer == null) {
                  val var10003: BlockEntityRenderDispatcher = mc.getBlockEntityRenderDispatcher()
                  val var10004: EntityModelSet = mc.getEntityModels()
                  this.renderer = MilitaryShovelRenderer(var10003, var10004)
               }

               val var10000: BlockEntityWithoutLevelRenderer = this.renderer
               return var10000
            }
         }, arrayOf(ModItems.MILITARY_SHOVEL.get()))
      }
   }
}
