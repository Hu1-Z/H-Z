package com.raiiiden.packengine.event;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public record DamageEvent(float amount, DamageEvent.Source source) implements UseAction {
   @Override
   public void execute(Player user, LivingEntity target, ItemStack stack) {
      DamageSource damage = switch (this.source) {
         case GENERIC -> user.damageSources().generic();
         case MAGIC -> user.damageSources().magic();
         case PLAYER -> user.damageSources().playerAttack(user);
      };
      target.hurt(damage, this.amount);
   }

   public enum Source {
      GENERIC,
      MAGIC,
      PLAYER;
   }
}
