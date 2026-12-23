package com.raiiiden.packengine.compat.legendarysurvivaloverhaul;

import com.raiiiden.packengine.event.UseAction;
import java.util.Set;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

record LsoBodyHealAction(Set<LsoBodyPart> parts, float amount) implements UseAction {
   @Override
   public void execute(Player user, LivingEntity target, ItemStack stack) {
      if (target instanceof Player player) {
         LegendarySurvivalOverhaulCompat.healBodyParts(player, this.parts, this.amount);
      }
   }
}
