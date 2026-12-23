package com.atsuishio.superbwarfare.item.weapon

import com.atsuishio.superbwarfare.Mod
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.item.IVehicleInteract
import com.google.common.collect.ImmutableList
import net.minecraft.ChatFormatting
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.MutableComponent
import net.minecraft.world.InteractionHand
import net.minecraft.world.InteractionResult
import net.minecraft.world.entity.EquipmentSlotGroup
import net.minecraft.world.entity.Entity.RemovalReason
import net.minecraft.world.entity.ai.attributes.AttributeModifier
import net.minecraft.world.entity.ai.attributes.Attributes
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.SwordItem
import net.minecraft.world.item.TooltipFlag
import net.minecraft.world.item.Item.Properties
import net.minecraft.world.item.Item.TooltipContext
import net.neoforged.neoforge.items.ItemHandlerHelper

public open class CrowbarItem : SwordItem(
         CrowbarItemKt.access$getTIER$p(),
         Properties()
            .stacksTo(1)
            .attributes(
               SwordItem.createAttributes(CrowbarItemKt.access$getTIER$p(), 2, -2.0F)
                  .withModifierAdded(
                     Attributes.BLOCK_INTERACTION_RANGE, AttributeModifier(Mod.ATTRIBUTE_MODIFIER, 3.0, Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND
                  )
            )
      ),
   IVehicleInteract {
   public open fun appendHoverText(stack: ItemStack, context: TooltipContext, tooltipComponents: MutableList<Component>, tooltipFlag: TooltipFlag) {
      var var10001: MutableComponent = Component.translatable("des.superbwarfare.crowbar").withStyle(ChatFormatting.GRAY)
      tooltipComponents.add(var10001)
      var10001 = Component.translatable("des.superbwarfare.crowbar_2").withStyle(ChatFormatting.GRAY)
      tooltipComponents.add(var10001)
   }

   public override fun onInteractVehicle(vehicle: VehicleEntity, stack: ItemStack, player: Player, hand: InteractionHand): InteractionResult? {
      return Companion.crowbarInteract(vehicle, stack, player, hand)
   }

   public companion object {
      public fun crowbarInteract(vehicle: VehicleEntity, stack: ItemStack, player: Player, hand: InteractionHand): InteractionResult? {
         if (player.isShiftKeyDown()) {
            val var10000: ImmutableList = vehicle.passengers
            if ((var10000 as java.util.Collection).isEmpty()) {
               if (vehicle.isWreck) {
                  return InteractionResult.PASS
               }

               vehicle.clearTowingInfo()

               for (item in vehicle.getRetrieveItems()) {
                  ItemHandlerHelper.giveItemToPlayer(player, item)
               }

               vehicle.remove(RemovalReason.DISCARDED)
               vehicle.discard()
               return InteractionResult.SUCCESS
            }
         }

         return null
      }
   }
}
