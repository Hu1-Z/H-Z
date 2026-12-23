package com.raiiiden.packengine.event;

import com.raiiiden.packengine.runtime.SoundGroup;
import java.util.List;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public final class EventRunner {
   private static SoundGroup activeGroup = SoundGroup.USE;
   private static String activeAnimation;
   private static int activeElapsed;

   private EventRunner() {
   }

   public static void dispatch(
      List<AnimationEvent> events, int elapsed, int totalTicks, Player player, LivingEntity interacted, ItemStack stack, String animationName, SoundGroup group
   ) {
      SoundGroup previous = activeGroup;
      String previousAnimation = activeAnimation;
      int previousElapsed = activeElapsed;
      activeGroup = group;
      activeAnimation = animationName;
      activeElapsed = elapsed;

      try {
         for (AnimationEvent event : events) {
            event.dispatch(elapsed, totalTicks, player, interacted, stack, animationName);
         }
      } finally {
         activeGroup = previous;
         activeAnimation = previousAnimation;
         activeElapsed = previousElapsed;
      }
   }

   public static String activeAnimation() {
      return activeAnimation;
   }

   public static int activeElapsed() {
      return activeElapsed;
   }

   public static SoundGroup activeGroup() {
      return activeGroup;
   }
}
