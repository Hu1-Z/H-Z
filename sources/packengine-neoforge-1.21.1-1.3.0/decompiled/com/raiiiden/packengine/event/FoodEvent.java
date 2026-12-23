package com.raiiiden.packengine.event;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public record FoodEvent(int nutrition, float saturation) implements UseAction {
   @Override
   public void execute(Player user, LivingEntity target, ItemStack stack) {
      if (target instanceof Player player) {
         player.getFoodData().eat(this.nutrition, this.saturation);
      }
   }
}
