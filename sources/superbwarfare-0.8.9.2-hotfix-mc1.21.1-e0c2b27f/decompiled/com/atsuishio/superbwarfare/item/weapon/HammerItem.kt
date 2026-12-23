package com.atsuishio.superbwarfare.item.weapon

import com.atsuishio.superbwarfare.client.TooltipTool
import com.atsuishio.superbwarfare.init.ModSounds
import com.atsuishio.superbwarfare.init.ModTags
import com.atsuishio.superbwarfare.item.CustomDamageProperty
import com.atsuishio.superbwarfare.tools.NBTTool
import net.minecraft.ChatFormatting
import net.minecraft.nbt.CompoundTag
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.MutableComponent
import net.minecraft.sounds.SoundEvent
import net.minecraft.sounds.SoundSource
import net.minecraft.world.Container
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.SwordItem
import net.minecraft.world.item.Tier
import net.minecraft.world.item.TooltipFlag
import net.minecraft.world.item.Item.Properties
import net.minecraft.world.item.Item.TooltipContext
import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.fml.common.EventBusSubscriber
import net.neoforged.neoforge.event.entity.player.PlayerEvent.ItemCraftedEvent
import org.joml.Math

public open class HammerItem(tier: Tier, attackDamage: Int, attackSpeed: Float, properties: Properties) : SwordItem(
      tier, properties.attributes(SwordItem.createAttributes(tier, attackDamage, attackSpeed))
   ) {
   public constructor(tier: Tier, attackDamage: Int, attackSpeed: Float, maxDamage: Int) : this(
         tier, attackDamage, attackSpeed, CustomDamageProperty(maxDamage)
      )
   public open fun appendHoverText(stack: ItemStack, context: TooltipContext, tooltipComponents: MutableList<Component>, tooltipFlag: TooltipFlag) {
      val var10001: MutableComponent = Component.translatable("des.superbwarfare.hammer", arrayOf(NBTTool.getTag(stack).getInt("CraftCount")))
         .withStyle(ChatFormatting.GRAY)
         TooltipTool.addHideText(tooltipComponents, var10001 as Component)
   }

   public open fun hasCraftingRemainingItem(stack: ItemStack): Boolean {
      return true
   }

   public open fun getCraftingRemainingItem(itemstack: ItemStack): ItemStack {
      val stack: ItemStack = itemstack.copy()
      val tag: CompoundTag = NBTTool.getTag(stack)
      tag.putInt("CraftCount", tag.getInt("CraftCount") + 1)
      NBTTool.saveTag(stack, tag)
      if (!itemstack.isDamageableItem()) {
         return stack
      } else {
         stack.setDamageValue(itemstack.getDamageValue() + 1)
         if (stack.getDamageValue() >= stack.getMaxDamage()) {
            val var10000: ItemStack = ItemStack.EMPTY
            return var10000
         } else {
            return stack
         }
      }
   }

   public open fun isRepairable(itemstack: ItemStack): Boolean {
      return true
   }

   public open fun hurtEnemy(stack: ItemStack, target: LivingEntity, attacker: LivingEntity): Boolean {
      attacker.level()
         .playSound(
            null,
            target.getOnPos(),
            ModSounds.MELEE_HIT.get() as SoundEvent,
            SoundSource.PLAYERS,
            1.0F,
            (float)(((double)2 * Math.random() - (double)1) * (double)0.1F + (double)1.0F)
         )
         return super.hurtEnemy(stack, target, attacker)
   }

   @EventBusSubscriber
   public companion object {
      @SubscribeEvent
      public fun onItemCraftedByHammer(event: ItemCraftedEvent) {
         val item: ItemStack = event.getCrafting()
         val container: Container = event.getInventory()
         if (!event.getEntity().level().isClientSide) {
            if (item.is(ModTags.Items.HAMMER)) {
               var count: Int = 0
               var i: Int = 0

               for (var7 in container.getContainerSize()..i) {
                  if (container.getItem(i).is(ModTags.Items.HAMMER)) {
                     count++
                  }
               }

               if (count == 2) {
                  container.clearContent()
               }
            }
         }
      }
   }
}
