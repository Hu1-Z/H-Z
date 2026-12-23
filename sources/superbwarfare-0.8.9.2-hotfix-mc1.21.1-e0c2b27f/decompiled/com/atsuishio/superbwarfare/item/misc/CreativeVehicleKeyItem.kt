package com.atsuishio.superbwarfare.item.misc

import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import net.minecraft.ChatFormatting
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.MutableComponent
import net.minecraft.world.InteractionHand
import net.minecraft.world.InteractionResult
import net.minecraft.world.InteractionResultHolder
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.TooltipFlag
import net.minecraft.world.item.Item.TooltipContext
import net.minecraft.world.level.Level

public class CreativeVehicleKeyItem : VehicleKeyItem {
   public override fun appendHoverText(stack: ItemStack, context: TooltipContext, tooltip: MutableList<Component>, flag: TooltipFlag) {
      val var10001: MutableComponent = Component.translatable("des.superbwarfare.creative_vehicle_key").withStyle(ChatFormatting.GRAY)
      tooltip.add(var10001)
   }

   public override fun use(level: Level, player: Player, hand: InteractionHand): InteractionResultHolder<ItemStack> {
      val var10000: InteractionResultHolder = InteractionResultHolder.fail(player.getItemInHand(hand))
      return var10000
   }

   public override fun onInteractVehicle(vehicle: VehicleEntity, stack: ItemStack, player: Player, hand: InteractionHand): InteractionResult {
      if (!vehicle.passengers.isEmpty()) {
         player.displayClientMessage(Component.translatable("tips.superbwarfare.vehicle.lock_not_empty").withStyle(ChatFormatting.RED) as Component, true)
         return InteractionResult.FAIL
      } else if (!vehicle.locked) {
         val var7: java.lang.String = player.getStringUUID()
         vehicle.lastDriverUUID = var7
         vehicle.locked = true
         player.displayClientMessage(
            Component.translatable("tips.superbwarfare.vehicle.lock_vehicle", arrayOf(vehicle.getDisplayName())).withStyle(ChatFormatting.GREEN) as Component,
            true
         )
         return InteractionResult.SUCCESS
      } else {
         val var10001: java.lang.String = player.getStringUUID()
         vehicle.lastDriverUUID = var10001
         vehicle.locked = false
         player.displayClientMessage(
            Component.translatable("tips.superbwarfare.vehicle.unlock_vehicle", arrayOf(vehicle.getDisplayName())).withStyle(ChatFormatting.GREEN) as Component,
            true
         )
         return InteractionResult.SUCCESS
      }
   }
}
