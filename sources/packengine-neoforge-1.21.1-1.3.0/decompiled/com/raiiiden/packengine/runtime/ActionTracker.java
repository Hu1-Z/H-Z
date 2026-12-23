package com.raiiiden.packengine.runtime;

import com.raiiiden.packengine.common.item.PackEngineItem;
import com.raiiiden.packengine.event.AnimationEvent;
import com.raiiiden.packengine.event.EventRunner;
import com.raiiiden.packengine.pack.definition.ExtraAnimation;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public final class ActionTracker {
   private static final Map<UUID, ActionTracker.PendingAction> PENDING = new HashMap<>();

   private ActionTracker() {
   }

   public static boolean isPlaying(Player player) {
      return PENDING.containsKey(player.getUUID());
   }

   public static String playingName(Player player) {
      ActionTracker.PendingAction pending = PENDING.get(player.getUUID());
      return pending == null ? null : pending.name;
   }

   public static int start(Player player, InteractionHand hand, PackEngineItem item, ExtraAnimation extra) {
      cancel(player);
      ItemStack stack = player.getItemInHand(hand);
      String trigger = PackEngineItem.extraTriggerKey(extra.name());
      ItemAnimationSync.stop(player, item, trigger);
      ItemAnimationSync.trigger(player, item, trigger);
      PackEngineSounds.play(player, item.getDefinition().sound(extra.name()), SoundGroup.ACTION);
      int totalTicks = Math.max(1, extra.duration());
      ActionTracker.PendingAction pending = new ActionTracker.PendingAction(
         hand, item, stack, trigger, extra.name(), extra.animation(), totalTicks, extra.events(), player.getInventory().selected
      );
      PENDING.put(player.getUUID(), pending);
      EventRunner.dispatch(pending.events, 0, pending.totalTicks, player, null, stack, pending.animationName, SoundGroup.ACTION);
      return totalTicks;
   }

   public static void cancel(Player player) {
      ActionTracker.PendingAction pending = PENDING.remove(player.getUUID());
      if (pending != null) {
         ItemAnimationSync.stop(player, pending.item, pending.triggerName);
         PackEngineSounds.stop(player, SoundGroup.ACTION);
      }
   }

   public static void tick(Player player) {
      ActionTracker.PendingAction pending = PENDING.get(player.getUUID());
      if (pending != null) {
         ItemStack held = player.getItemInHand(pending.hand);
         if (held == pending.stack && (pending.hand != InteractionHand.MAIN_HAND || player.getInventory().selected == pending.selectedSlot)) {
            int elapsed = ++pending.elapsed;
            EventRunner.dispatch(pending.events, elapsed, pending.totalTicks, player, null, held, pending.animationName, SoundGroup.ACTION);
            if (elapsed >= pending.totalTicks) {
               PENDING.remove(player.getUUID());
            }
         } else {
            PENDING.remove(player.getUUID());
            PackEngineSounds.stop(player, SoundGroup.ACTION);
         }
      }
   }

   public static void clear(UUID id) {
      PENDING.remove(id);
   }

   private static final class PendingAction {
      final InteractionHand hand;
      final PackEngineItem item;
      final ItemStack stack;
      final String triggerName;
      final String name;
      final String animationName;
      final int totalTicks;
      final List<AnimationEvent> events;
      final int selectedSlot;
      int elapsed;

      PendingAction(
         InteractionHand hand,
         PackEngineItem item,
         ItemStack stack,
         String triggerName,
         String name,
         String animationName,
         int totalTicks,
         List<AnimationEvent> events,
         int selectedSlot
      ) {
         this.hand = hand;
         this.item = item;
         this.stack = stack;
         this.triggerName = triggerName;
         this.name = name;
         this.animationName = animationName;
         this.totalTicks = totalTicks;
         this.events = events;
         this.selectedSlot = selectedSlot;
      }
   }
}
