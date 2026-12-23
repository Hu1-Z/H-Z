package com.raiiiden.packengine.event;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public record AbsorptionEvent(float amount, AbsorptionEvent.Mode mode) implements UseAction {
   @Override
   public void execute(Player user, LivingEntity target, ItemStack stack) {
      target.setAbsorptionAmount(this.mode == AbsorptionEvent.Mode.ADD ? target.getAbsorptionAmount() + this.amount : this.amount);
   }

   public enum Mode {
      ADD,
      SET;
   }
}
