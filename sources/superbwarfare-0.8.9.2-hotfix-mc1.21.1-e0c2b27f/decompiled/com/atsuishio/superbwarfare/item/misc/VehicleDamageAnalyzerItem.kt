package com.atsuishio.superbwarfare.item.misc

import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.item.IVehicleInteract
import net.minecraft.ChatFormatting
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.MutableComponent
import net.minecraft.world.InteractionHand
import net.minecraft.world.InteractionResult
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Rarity
import net.minecraft.world.item.TooltipFlag
import net.minecraft.world.item.Item.Properties
import net.minecraft.world.item.Item.TooltipContext

public class VehicleDamageAnalyzerItem : Item(Properties().stacksTo(1).rarity(Rarity.UNCOMMON)), IVehicleInteract {
   public open fun appendHoverText(stack: ItemStack, context: TooltipContext, tooltipComponents: MutableList<Component>, tooltipFlag: TooltipFlag) {
      val var10001: MutableComponent = Component.translatable("des.superbwarfare.vehicle_damage_analyzer").withStyle(ChatFormatting.GRAY)
      tooltipComponents.add(var10001)
   }

   public override fun onInteractVehicle(vehicle: VehicleEntity, stack: ItemStack, player: Player, hand: InteractionHand): InteractionResult {
      if (!player.level().isClientSide) {
         if (vehicle.damageDebugResultReceiver != null) {
            vehicle.damageDebugResultReceiver = null
            player.displayClientMessage(
               Component.translatable("des.superbwarfare.vehicle_damage_analyzer.unbind", arrayOf(vehicle.getDisplayName())) as Component, true
            )
         } else {
            vehicle.damageDebugResultReceiver = player
            player.displayClientMessage(
               Component.translatable("des.superbwarfare.vehicle_damage_analyzer.bind", arrayOf(vehicle.getDisplayName())) as Component, true
            )
         }
      }

      return InteractionResult.SUCCESS
   }
}
