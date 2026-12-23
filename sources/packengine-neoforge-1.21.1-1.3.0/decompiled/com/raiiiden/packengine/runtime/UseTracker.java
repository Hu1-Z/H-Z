package com.raiiiden.packengine.runtime;

import com.raiiiden.packengine.common.item.PackEngineItem;
import com.raiiiden.packengine.common.item.UseMode;
import com.raiiiden.packengine.event.AnimationEvent;
import com.raiiiden.packengine.event.EventRunner;
import com.raiiiden.packengine.pack.definition.ItemDefinition;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public final class UseTracker {
   private static final Map<UUID, UseTracker.PendingUse> PENDING = new HashMap<>();
   private static final Map<UUID, Map<String, Long>> GROUP_COOLDOWNS = new HashMap<>();

   private UseTracker() {
   }

   public static boolean isUsing(Player player) {
      return PENDING.containsKey(player.getUUID());
   }

   public static boolean canStart(Player player, PackEngineItem item) {
      if (isUsing(player) || player.getCooldowns().isOnCooldown(item)) {
         return false;
      }

      if (!ActionTracker.isPlaying(player) && !MeleeAttacks.isCharging(player)) {
         ItemDefinition definition = item.getDefinition();
         if (!definition.cooldownGroup().isBlank()) {
            long expires = GROUP_COOLDOWNS.getOrDefault(player.getUUID(), Map.of()).getOrDefault(definition.cooldownGroup(), 0L);
            if (expires > player.level().getGameTime()) {
               return false;
            }
         }

         return true;
      } else {
         return false;
      }
   }

   public static void schedule(
      Player player, InteractionHand hand, PackEngineItem item, int ticks, String triggerName, String animationName, LivingEntity interactedTarget
   ) {
      ItemDefinition definition = item.getDefinition();
      ItemStack stack = player.getItemInHand(hand);
      UseTracker.PendingUse pending = new UseTracker.PendingUse(
         hand, item, stack, triggerName, animationName, Math.max(1, ticks), definition.useEvents(), player.getInventory().selected, interactedTarget
      );
      PENDING.put(player.getUUID(), pending);
      commitIfDue(player, pending, 0);
      EventRunner.dispatch(pending.events, 0, pending.totalTicks, player, pending.interactedTarget, stack, animationName, SoundGroup.USE);
   }

   public static void cancel(Player player, InteractionHand hand) {
      UseTracker.PendingUse pending = PENDING.get(player.getUUID());
      if (pending != null && pending.hand == hand) {
         PENDING.remove(player.getUUID());
         pending.stopAnimation(player);
         PackEngineSounds.stop(player, SoundGroup.USE);
      }
   }

   public static void tick(Player player) {
      UseTracker.PendingUse pending = PENDING.get(player.getUUID());
      if (pending != null) {
         ItemStack held = player.getItemInHand(pending.hand);
         if (held == pending.expectedHeld && (pending.hand != InteractionHand.MAIN_HAND || player.getInventory().selected == pending.selectedSlot)) {
            int elapsed = ++pending.elapsed;
            commitIfDue(player, pending, elapsed);
            EventRunner.dispatch(pending.events, elapsed, pending.totalTicks, player, pending.interactedTarget, held, pending.animationName, SoundGroup.USE);
            if (elapsed >= pending.totalTicks) {
               PENDING.remove(player.getUUID());
               if (!player.getItemInHand(pending.hand).isEmpty()) {
                  pending.stopAnimation(player);
               }
            }
         } else {
            PENDING.remove(player.getUUID());
            pending.stopAnimation(player);
            PackEngineSounds.stop(player, SoundGroup.USE);
         }
      }
   }

   private static void commitIfDue(Player player, UseTracker.PendingUse pending, int elapsed) {
      if (!pending.committed) {
         int configured = pending.item.getDefinition().consumeTick();
         int commitTick = configured == -1 ? pending.totalTicks : Math.min(configured, pending.totalTicks);
         if (elapsed >= commitTick) {
            pending.committed = true;
            commit(player, pending);
         }
      }
   }

   private static void commit(Player player, UseTracker.PendingUse pending) {
      ItemDefinition definition = pending.item.getDefinition();
      ItemStack criterionStack = pending.stack.copy();
      if (player instanceof ServerPlayer serverPlayer) {
         CriteriaTriggers.CONSUME_ITEM.trigger(serverPlayer, criterionStack);
      }

      player.awardStat(Stats.ITEM_USED.get(pending.item));
      boolean spendsCharge = !player.getAbilities().instabuild || definition.consumeInCreative();
      if (spendsCharge) {
         switch (definition.useMode()) {
            case SINGLE_USE:
               pending.stack.shrink(1);
               break;
            case MULTIPLE:
               int next = pending.stack.getDamageValue() + 1;
               if (next >= pending.stack.getMaxDamage()) {
                  pending.stack.shrink(1);
               } else {
                  pending.stack.setDamageValue(next);
               }
            case INFINITE:
         }

         if (definition.useMode() != UseMode.INFINITE) {
            grantResult(player, pending.hand, pending.stack, definition.resultItem(), definition.resultCount());
         }
      }

      if (definition.cooldown() > 0) {
         player.getCooldowns().addCooldown(pending.item, definition.cooldown());
         if (!definition.cooldownGroup().isBlank()) {
            GROUP_COOLDOWNS.computeIfAbsent(player.getUUID(), ignored -> new HashMap<>())
               .put(definition.cooldownGroup(), player.level().getGameTime() + definition.cooldown());
         }
      }

      pending.expectedHeld = player.getItemInHand(pending.hand);
   }

   private static void grantResult(Player player, InteractionHand hand, ItemStack usedStack, ResourceLocation resultId, int count) {
      if (resultId != null) {
         Item result = (Item)BuiltInRegistries.ITEM.getOptional(resultId).orElse(null);
         if (result != null) {
            ItemStack output = new ItemStack(result, count);
            if (usedStack.isEmpty()) {
               player.setItemInHand(hand, output);
            } else if (!player.getInventory().add(output)) {
               player.drop(output, false);
            }
         }
      }
   }

   public static void clear(UUID player) {
      PENDING.remove(player);
      GROUP_COOLDOWNS.remove(player);
   }

   private static final class PendingUse {
      final InteractionHand hand;
      final PackEngineItem item;
      final ItemStack stack;
      final String triggerName;
      final String animationName;
      final int totalTicks;
      final List<AnimationEvent> events;
      final int selectedSlot;
      final LivingEntity interactedTarget;
      ItemStack expectedHeld;
      int elapsed;
      boolean committed;

      PendingUse(
         InteractionHand hand,
         PackEngineItem item,
         ItemStack stack,
         String triggerName,
         String animationName,
         int totalTicks,
         List<AnimationEvent> events,
         int selectedSlot,
         LivingEntity interactedTarget
      ) {
         this.hand = hand;
         this.item = item;
         this.stack = stack;
         this.triggerName = triggerName;
         this.animationName = animationName;
         this.totalTicks = totalTicks;
         this.events = events;
         this.selectedSlot = selectedSlot;
         this.interactedTarget = interactedTarget;
         this.expectedHeld = stack;
      }

      void stopAnimation(Player player) {
         if (this.triggerName != null) {
            ItemAnimationSync.stop(player, this.item, this.triggerName);
         }
      }
   }
}
