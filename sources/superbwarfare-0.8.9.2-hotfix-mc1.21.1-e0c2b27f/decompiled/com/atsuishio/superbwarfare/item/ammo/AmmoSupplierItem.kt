package com.atsuishio.superbwarfare.item.ammo

import com.atsuishio.superbwarfare.capability.player.PlayerVariable
import com.atsuishio.superbwarfare.data.gun.Ammo
import com.atsuishio.superbwarfare.init.ModAttachments
import com.atsuishio.superbwarfare.init.ModItems
import com.atsuishio.superbwarfare.init.ModSounds
import com.atsuishio.superbwarfare.tools.InventoryTool
import net.minecraft.ChatFormatting
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.MutableComponent
import net.minecraft.sounds.SoundEvent
import net.minecraft.sounds.SoundSource
import net.minecraft.world.InteractionHand
import net.minecraft.world.InteractionResultHolder
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.TooltipFlag
import net.minecraft.world.item.Item.Properties
import net.minecraft.world.item.Item.TooltipContext
import net.minecraft.world.level.Level

public open class AmmoSupplierItem(type: Ammo, ammoToAdd: Int, properties: Properties) : Item(properties) {
   public final val type: Ammo
   public final val ammoToAdd: Int

   init {
      this.type = type
      this.ammoToAdd = ammoToAdd
   }

   public open fun appendHoverText(stack: ItemStack, context: TooltipContext, tooltipComponents: MutableList<Component>, tooltipFlag: TooltipFlag) {
      val var10001: MutableComponent = Component.translatable("des.superbwarfare.ammo_supplier").withStyle(ChatFormatting.AQUA)
      tooltipComponents.add(var10001)
   }

   public open fun use(level: Level, player: Player, hand: InteractionHand): InteractionResultHolder<ItemStack> {
      val stack: ItemStack = player.getItemInHand(hand)
      var count: Int = stack.getCount()
      if (player.isShiftKeyDown()) {
         val var10000: Entity = player as Entity
         val var10001: Item = stack.getItem()
         count = InventoryTool.countItem(var10000, var10001)
      }

      val offhandItem: ItemStack = player.getOffhandItem()
      val var14: Int
      if (offhandItem.is(ModItems.AMMO_BOX.get() as Item)) {
         val canAddAmount: Int = RangesKt.coerceAtMost((this.type.getAmmoBoxLimit() - this.type.get(offhandItem)) / this.ammoToAdd, count)
         if (canAddAmount <= 0) {
            player.displayClientMessage(Component.translatable("item.superbwarfare.ammo_supplier.fail").withStyle(ChatFormatting.RED) as Component, true)
            val var15: InteractionResultHolder = InteractionResultHolder.fail(stack)
            return var15
         }

         this.type.add(offhandItem, this.ammoToAdd * canAddAmount)
         var14 = canAddAmount
      } else {
         val var11: PlayerVariable = (player.getData(ModAttachments.PLAYER_VARIABLE) as PlayerVariable).watch()
         val toAddCount: Int = RangesKt.coerceAtMost((this.type.getLimit() - this.type.get(var11)) / this.ammoToAdd, count)
         if (toAddCount <= 0) {
            player.displayClientMessage(Component.translatable("item.superbwarfare.ammo_supplier.fail").withStyle(ChatFormatting.RED) as Component, true)
            val var18: InteractionResultHolder = InteractionResultHolder.fail(stack)
            return var18
         }

         this.type.add(var11, this.ammoToAdd * toAddCount)
         player.setData(ModAttachments.PLAYER_VARIABLE, var11)
         var11.sync(player as Entity)
         var14 = toAddCount
      }

      player.getCooldowns().addCooldown(this, 10)
      if (!player.isCreative()) {
         val var16: Entity = player as Entity
         val var19: Item = stack.getItem()
         InventoryTool.consumeItem(var16, var19, var14)
      }

      if (!level.isClientSide()) {
         player.displayClientMessage(
            Component.translatable("item.superbwarfare.ammo_supplier.supply", arrayOf(Component.translatable(this.type.translationKey), this.ammoToAdd * count)) as Component,
            true
         )
         level.playSound(null, player.blockPosition(), ModSounds.BULLET_SUPPLY.get() as SoundEvent, SoundSource.PLAYERS, 1.0F, 1.0F)
      }

      val var17: InteractionResultHolder = InteractionResultHolder.success(stack)
      return var17
   }
}
