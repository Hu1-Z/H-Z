package com.mrcrayfish.furniture.refurbished.platform.services;

import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public interface IEntityHelper {
   boolean isFakePlayer(Player var1);

   void spawnFoodParticles(Player var1, ItemStack var2);

   SimpleParticleType createSimpleParticleType(boolean var1);
}
