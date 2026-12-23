package com.raiiiden.packengine.runtime;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;

final class VanillaMelee {
   private VanillaMelee() {
   }

   static float enchantedDamage(ServerLevel level, ItemStack weapon, Entity target, DamageSource source, float base) {
      return EnchantmentHelper.modifyDamage(level, weapon, target, source, base);
   }

   static float enchantedKnockback(ServerLevel level, ItemStack weapon, Entity target, DamageSource source, Player user, float base) {
      return EnchantmentHelper.modifyKnockback(level, weapon, target, source, base);
   }

   static void postAttack(ServerLevel level, Player user, Entity target, DamageSource source, ItemStack weapon) {
      EnchantmentHelper.doPostAttackEffects(level, target, source);
   }

   static void wear(ItemStack stack, int amount, Player user) {
      stack.hurtAndBreak(amount, user, EquipmentSlot.MAINHAND);
   }
}
