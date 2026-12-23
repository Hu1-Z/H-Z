package com.raiiiden.packengine.event;

import java.util.Set;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public record AnimationEvent(EventTiming timing, UseAction action, Set<String> animations, EventTarget target) {
   public boolean appliesTo(String animationName) {
      return this.animations.isEmpty() || this.animations.contains(animationName);
   }

   public void dispatch(int elapsed, int totalTicks, Player user, LivingEntity interacted, ItemStack stack, String animationName) {
      if (this.appliesTo(animationName) && this.timing.firesAt(elapsed, totalTicks)) {
         LivingEntity resolved = (LivingEntity)(this.target == EventTarget.INTERACTED ? interacted : user);
         if (resolved != null && resolved.isAlive()) {
            this.action.execute(user, resolved, stack);
         }
      }
   }
}
