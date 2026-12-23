package com.raiiiden.packengine.compat.legendarysurvivaloverhaul;

import com.raiiiden.packengine.event.UseAction;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

record LsoThirstAction(int hydration, float saturation) implements UseAction {
   @Override
   public void execute(Player user, LivingEntity target, ItemStack stack) {
      if (target instanceof Player player) {
         LegendarySurvivalOverhaulCompat.addThirst(player, this.hydration, this.saturation);
      }
   }
}
