package com.atsuishio.superbwarfare.item.weapon

import com.atsuishio.superbwarfare.init.ModSounds
import com.atsuishio.superbwarfare.item.CustomDamageProperty
import com.atsuishio.superbwarfare.tiers.ModItemTier
import net.minecraft.core.Holder
import net.minecraft.sounds.SoundEvent
import net.minecraft.sounds.SoundSource
import net.minecraft.world.entity.EquipmentSlot
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Items
import net.minecraft.world.item.SwordItem
import org.joml.Math

public class SteelPipeItem : SwordItem(ModItemTier.STEEL, CustomDamageProperty(810).attributes(SwordItem.createAttributes(ModItemTier.STEEL, 4, -3.0F))) {
   public open fun hurtEnemy(stack: ItemStack, target: LivingEntity, attacker: LivingEntity): Boolean {
      attacker.level()
         .playSound(
            null,
            target.getOnPos(),
            ModSounds.STEEL_PIPE_HIT.get() as SoundEvent,
            SoundSource.PLAYERS,
            1.0F,
            (float)(((double)2 * Math.random() - (double)1) * (double)0.1F + (double)1.0F)
         )
         val result: Boolean = super.hurtEnemy(stack, target, attacker)
      stack.hurtAndBreak(1, attacker, EquipmentSlot.MAINHAND)
      if (stack.isEmpty()) {
         attacker.setItemSlot(EquipmentSlot.MAINHAND, ItemStack(Holder.direct(Items.STICK), 1, stack.getComponentsPatch()))
      }

      return result
   }
}
