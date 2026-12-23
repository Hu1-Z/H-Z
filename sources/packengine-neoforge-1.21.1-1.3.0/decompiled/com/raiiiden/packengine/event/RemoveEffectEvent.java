package com.raiiiden.packengine.event;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public record RemoveEffectEvent(ResourceLocation effect) implements UseAction {
   @Override
   public void execute(Player user, LivingEntity target, ItemStack stack) {
      Holder<MobEffect> resolved = (Holder<MobEffect>)BuiltInRegistries.MOB_EFFECT.getHolder(this.effect).orElse(null);
      if (resolved != null) {
         target.removeEffect(resolved);
      }
   }
}
