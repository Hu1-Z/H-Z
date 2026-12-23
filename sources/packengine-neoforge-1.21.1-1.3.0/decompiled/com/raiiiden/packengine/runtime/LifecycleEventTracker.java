package com.raiiiden.packengine.runtime;

import com.raiiiden.packengine.event.AnimationEvent;
import com.raiiiden.packengine.event.EventRunner;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public final class LifecycleEventTracker {
   private static final Map<UUID, LifecycleEventTracker.PendingLifecycle> PENDING = new HashMap<>();

   private LifecycleEventTracker() {
   }

   public static void start(Player player, ItemStack stack, String animationName, int duration, List<AnimationEvent> events, SoundGroup group) {
      UUID id = player.getUUID();
      PENDING.remove(id);
      if (events != null && !events.isEmpty()) {
         int totalTicks = Math.max(0, duration);
         ItemStack contextStack = stack.copy();
         EventRunner.dispatch(events, 0, totalTicks, player, null, contextStack, animationName, group);
         if (totalTicks > 0) {
            PENDING.put(id, new LifecycleEventTracker.PendingLifecycle(contextStack, animationName, totalTicks, events, group));
         }
      }
   }

   public static void cancel(Player player) {
      PENDING.remove(player.getUUID());
   }

   public static void tick(Player player) {
      LifecycleEventTracker.PendingLifecycle pending = PENDING.get(player.getUUID());
      if (pending != null) {
         int elapsed = ++pending.elapsed;
         EventRunner.dispatch(pending.events, elapsed, pending.totalTicks, player, null, pending.stack, pending.animationName, pending.group);
         if (elapsed >= pending.totalTicks) {
            PENDING.remove(player.getUUID());
         }
      }
   }

   public static void clear(UUID id) {
      PENDING.remove(id);
   }

   private static final class PendingLifecycle {
      final ItemStack stack;
      final String animationName;
      final int totalTicks;
      final List<AnimationEvent> events;
      final SoundGroup group;
      int elapsed;

      PendingLifecycle(ItemStack stack, String animationName, int totalTicks, List<AnimationEvent> events, SoundGroup group) {
         this.stack = stack;
         this.animationName = animationName;
         this.totalTicks = totalTicks;
         this.events = events;
         this.group = group;
      }
   }
}
