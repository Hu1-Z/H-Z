package com.raiiiden.packengine.event;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public interface UseAction {
   void execute(Player var1, LivingEntity var2, ItemStack var3);
}
