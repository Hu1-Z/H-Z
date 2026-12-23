package com.raiiiden.packengine.event;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public final class ExtinguishEvent implements UseAction {
   @Override
   public void execute(Player user, LivingEntity target, ItemStack stack) {
      target.clearFire();
   }
}
