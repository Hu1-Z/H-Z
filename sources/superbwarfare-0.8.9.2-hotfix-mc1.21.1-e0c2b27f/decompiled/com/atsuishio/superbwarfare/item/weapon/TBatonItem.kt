package com.atsuishio.superbwarfare.item.weapon

import com.atsuishio.superbwarfare.init.ModSounds
import com.atsuishio.superbwarfare.item.CustomDamageProperty
import com.atsuishio.superbwarfare.tiers.ModItemTier
import net.minecraft.sounds.SoundEvent
import net.minecraft.sounds.SoundSource
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.SwordItem
import org.joml.Math

public class TBatonItem : SwordItem(ModItemTier.STEEL, CustomDamageProperty(1115).attributes(SwordItem.createAttributes(ModItemTier.STEEL, 3, -2.0F))) {
   public open fun hurtEnemy(pStack: ItemStack, pTarget: LivingEntity, pAttacker: LivingEntity): Boolean {
      pAttacker.level()
         .playSound(
            null,
            pTarget.getOnPos(),
            ModSounds.MELEE_HIT.get() as SoundEvent,
            SoundSource.PLAYERS,
            1.0F,
            (float)(((double)2 * Math.random() - (double)1) * (double)0.1F + (double)1.0F)
         )
         return super.hurtEnemy(pStack, pTarget, pAttacker)
   }
}
