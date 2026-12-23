package com.atsuishio.superbwarfare.item.misc

import com.atsuishio.superbwarfare.entity.projectile.C4Entity
import com.atsuishio.superbwarfare.tools.FormatTool
import com.atsuishio.superbwarfare.tools.TraceTool
import net.minecraft.ChatFormatting
import net.minecraft.network.chat.Component
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.InteractionHand
import net.minecraft.world.InteractionResultHolder
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EquipmentSlot
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Item.Properties
import net.minecraft.world.level.Level

public open class DefuserItem : Item(Properties().durability(8)) {
   public open fun use(pLevel: Level, pPlayer: Player, pUsedHand: InteractionHand): InteractionResultHolder<ItemStack> {
      val stack: ItemStack = pPlayer.getItemInHand(pUsedHand)
      if (Companion.findBombInSight(pPlayer) != null) {
         pPlayer.startUsingItem(pUsedHand)
         val var5: InteractionResultHolder = InteractionResultHolder.consume(stack)
         return var5
      } else {
         val var10000: InteractionResultHolder = InteractionResultHolder.fail(stack)
         return var10000
      }
   }

   public open fun onUseTick(pLevel: Level, player: LivingEntity, pStack: ItemStack, pRemainingUseDuration: Int) {
      if (player is Player) {
         val var10000: C4Entity = Companion.findBombInSight(player as Player)
         if (var10000 != null) {
            val useTick: Int = pStack.getUseDuration(player) - pRemainingUseDuration
            if (!pLevel.isClientSide) {
               (player as Player)
                  .displayClientMessage(
                     Component.literal(FormatTool.format1DZZ((double)(100 - useTick) / 20.0, "s")).withStyle(ChatFormatting.GREEN) as Component, true
                  )
               }

            if (useTick >= 100 && pLevel is ServerLevel) {
               player.stopUsingItem()
               pStack.hurtAndBreak(
                  1, player, if ((player as Player).getUsedItemHand() === InteractionHand.MAIN_HAND) EquipmentSlot.MAINHAND else EquipmentSlot.OFFHAND
               )
               var10000.defuse()
            }
         }
      }
   }

   public open fun getUseDuration(pStack: ItemStack, entity: LivingEntity): Int {
      return 72000
   }

   public companion object {
      private fun findBombInSight(player: Player): C4Entity? {
         val target: Entity = TraceTool.findLookingEntity(player as Entity, 4.0)
         return target as? C4Entity
      }
   }
}
