package com.atsuishio.superbwarfare.item.misc

import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.item.IVehicleInteract
import com.atsuishio.superbwarfare.tools.EntityFindUtil
import com.atsuishio.superbwarfare.tools.NBTTool
import net.minecraft.ChatFormatting
import net.minecraft.nbt.CompoundTag
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.MutableComponent
import net.minecraft.sounds.SoundEvents
import net.minecraft.world.InteractionHand
import net.minecraft.world.InteractionResult
import net.minecraft.world.InteractionResultHolder
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.TooltipFlag
import net.minecraft.world.item.Item.Properties
import net.minecraft.world.item.Item.TooltipContext
import net.minecraft.world.level.Level

public open class VehicleKeyItem(properties: Properties) : Item(properties), IVehicleInteract {
   public constructor()  {
      val var10001: Properties = Properties().stacksTo(1)
      this(var10001)
   }

   public open fun appendHoverText(stack: ItemStack, context: TooltipContext, tooltip: MutableList<Component>, flag: TooltipFlag) {
      val tag: CompoundTag = NBTTool.getTag(stack)
      val level: Level = context.level()
      if (!tag.contains("DriverUUID")) {
         val var10001: MutableComponent = Component.translatable("des.superbwarfare.vehicle_key.empty").withStyle(ChatFormatting.GRAY)
         tooltip.add(var10001)
      } else {
         val entity: Entity = if (level != null) EntityFindUtil.findEntity(level, tag.getString("DriverUUID")) else null
         if (entity != null && entity.getDisplayName() != null) {
            val var8: Array<Any> = arrayOfNulls(1)
            val var10004: MutableComponent = Component.empty()
            val var10005: Component = entity.getDisplayName()
            var8[0] = var10004.append(var10005).withStyle(ChatFormatting.GREEN)
            val var10: MutableComponent = Component.translatable("des.superbwarfare.vehicle_key.bind", var8).withStyle(ChatFormatting.GRAY)
            tooltip.add(var10)
         } else {
            val var9: MutableComponent = Component.translatable("des.superbwarfare.vehicle_key.not_found").withStyle(ChatFormatting.GRAY)
            tooltip.add(var9)
         }
      }
   }

   public open fun use(level: Level, player: Player, hand: InteractionHand): InteractionResultHolder<ItemStack> {
      val stack: ItemStack = player.getItemInHand(hand)
      val tag: CompoundTag = NBTTool.getTag(stack)
      if (!tag.contains("DriverUUID")) {
         tag.putString("DriverUUID", player.getStringUUID())
         NBTTool.saveTag(stack, tag)
         if (player.getDisplayName() != null) {
            val var6: Array<Any> = arrayOfNulls(1)
            val var10004: MutableComponent = Component.empty()
            val var10005: Component = player.getDisplayName()
            var6[0] = var10004.append(var10005).withStyle(ChatFormatting.GREEN)
            player.displayClientMessage(Component.translatable("des.superbwarfare.vehicle_key.bind", var6).withStyle(ChatFormatting.GRAY) as Component, true)
         }

         player.playSound(SoundEvents.ARROW_HIT_PLAYER)
         val var7: InteractionResultHolder = InteractionResultHolder.success(stack)
         return var7
      } else {
         val var10000: InteractionResultHolder = InteractionResultHolder.fail(stack)
         return var10000
      }
   }

   public override fun onInteractVehicle(vehicle: VehicleEntity, stack: ItemStack, player: Player, hand: InteractionHand): InteractionResult {
      val var10000: java.lang.String = NBTTool.getTag(stack).getString("DriverUUID")
      if (var10000 == null) {
         return InteractionResult.FAIL
      } else if (!vehicle.passengers.isEmpty()) {
         player.displayClientMessage(Component.translatable("tips.superbwarfare.vehicle.lock_not_empty").withStyle(ChatFormatting.RED) as Component, true)
         return InteractionResult.FAIL
      } else if (!vehicle.locked) {
         if (!(vehicle.lastDriverUUID == var10000) && !(vehicle.lastDriverUUID == "undefined")) {
            player.displayClientMessage(Component.translatable("tips.superbwarfare.vehicle.lock_fail").withStyle(ChatFormatting.RED) as Component, true)
            return InteractionResult.FAIL
         } else {
            vehicle.lastDriverUUID = var10000
            vehicle.locked = true
            player.displayClientMessage(
               Component.translatable("tips.superbwarfare.vehicle.lock_vehicle", arrayOf(vehicle.getDisplayName())).withStyle(ChatFormatting.GREEN) as Component,
               true
            )
            return InteractionResult.SUCCESS
         }
      } else if (vehicle.lastDriverUUID == var10000) {
         vehicle.lastDriverUUID = var10000
         vehicle.locked = false
         player.displayClientMessage(
            Component.translatable("tips.superbwarfare.vehicle.unlock_vehicle", arrayOf(vehicle.getDisplayName())).withStyle(ChatFormatting.GREEN) as Component,
            true
         )
         return InteractionResult.SUCCESS
      } else {
         player.displayClientMessage(Component.translatable("tips.superbwarfare.vehicle.lock_fail").withStyle(ChatFormatting.RED) as Component, true)
         return InteractionResult.FAIL
      }
   }

   public companion object {
      public const val TAG_UUID: String = "DriverUUID"
   }
}
