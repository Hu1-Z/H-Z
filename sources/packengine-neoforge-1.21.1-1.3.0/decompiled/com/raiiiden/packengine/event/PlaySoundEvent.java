package com.raiiiden.packengine.event;

import com.raiiiden.packengine.runtime.PackEngineSounds;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public record PlaySoundEvent(ResourceLocation sound, float volume, float pitch) implements UseAction {
   @Override
   public void execute(Player user, LivingEntity target, ItemStack stack) {
      PackEngineSounds.play(user, target, this.sound, this.volume, this.pitch, EventRunner.activeGroup());
   }
}
