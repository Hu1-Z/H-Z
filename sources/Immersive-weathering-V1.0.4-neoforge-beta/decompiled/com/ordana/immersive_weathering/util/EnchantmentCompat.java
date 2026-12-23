package com.ordana.immersive_weathering.util;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;

public final class EnchantmentCompat {
   private EnchantmentCompat() {
   }

   public static int getEnchantmentLevel(LivingEntity entity, ResourceKey<Enchantment> key) {
      Holder<Enchantment> holder = entity.level().registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(key);
      return EnchantmentHelper.getEnchantmentLevel(holder, entity);
   }

   public static boolean hasFrostWalker(LivingEntity entity) {
      return getEnchantmentLevel(entity, Enchantments.FROST_WALKER) > 0;
   }
}
