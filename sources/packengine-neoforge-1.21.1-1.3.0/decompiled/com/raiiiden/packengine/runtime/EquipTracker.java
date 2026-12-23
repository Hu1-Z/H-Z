package com.raiiiden.packengine.runtime;

import com.raiiiden.packengine.common.item.PackEngineItem;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public final class EquipTracker {
   private static final Map<UUID, EquipTracker.HeldState> SELECTED = new HashMap<>();
   private static final Map<UUID, EquipTracker.HeldState> EQUIPPED = new HashMap<>();
   private static final Map<UUID, EquipTracker.Transition> TRANSITIONS = new HashMap<>();

   private EquipTracker() {
   }

   public static void tick(Player player) {
      UUID uuid = player.getUUID();
      ItemStack current = player.getMainHandItem();
      int currentSlot = player.getInventory().selected;
      EquipTracker.HeldState previousSelection = SELECTED.get(uuid);
      boolean selectionChanged = previousSelection == null || !previousSelection.matches(current, currentSlot);
      if (selectionChanged) {
         UseTracker.cancel(player, InteractionHand.MAIN_HAND);
         if (heldPackEngineItem(previousSelection) || heldPackEngineItem(EQUIPPED.get(uuid))) {
            PackEngineSounds.stopHeld(player);
         }

         SELECTED.put(uuid, EquipTracker.HeldState.capture(current, currentSlot));
         EquipTracker.Transition transition = TRANSITIONS.get(uuid);
         if (transition == null) {
            int holdoffTicks = fireUnequip(player, EQUIPPED.remove(uuid));
            if (holdoffTicks > 0) {
               TRANSITIONS.put(uuid, new EquipTracker.Transition(holdoffTicks));
            } else {
               activateCurrent(player, uuid);
            }
         }
      } else {
         refreshDamage(SELECTED.get(uuid), current);
         refreshDamage(EQUIPPED.get(uuid), current);
      }

      EquipTracker.Transition transition = TRANSITIONS.get(uuid);
      if (transition != null && transition.tick()) {
         TRANSITIONS.remove(uuid);
         PackEngineSounds.stop(player, SoundGroup.UNEQUIP);
         activateCurrent(player, uuid);
      }
   }

   private static boolean heldPackEngineItem(EquipTracker.HeldState state) {
      return state != null && state.snapshot.getItem() instanceof PackEngineItem;
   }

   private static int fireUnequip(Player player, EquipTracker.HeldState outgoing) {
      if (outgoing != null && outgoing.snapshot.getItem() instanceof PackEngineItem item) {
         String trigger = item.unequipTriggerKey(outgoing.snapshot);
         if (trigger == null) {
            return 0;
         }

         int damage = outgoing.snapshot.getDamageValue();
         int duration = item.getDefinition().unequipDurationFor(damage);
         ItemAnimationSync.trigger(player, item, trigger);
         PackEngineSounds.play(player, item.getDefinition().sound("unequip"), SoundGroup.UNEQUIP);
         LifecycleEventTracker.start(
            player, outgoing.snapshot, item.getDefinition().unequipAnimationFor(damage), duration, item.getDefinition().unequipEvents(), SoundGroup.UNEQUIP
         );
         return duration;
      } else {
         return 0;
      }
   }

   private static void activateCurrent(Player player, UUID uuid) {
      ItemStack current = player.getMainHandItem();
      EquipTracker.HeldState active = EquipTracker.HeldState.capture(current, player.getInventory().selected);
      EQUIPPED.put(uuid, active);
      if (current.getItem() instanceof PackEngineItem item) {
         String trigger = item.equipTriggerKey(current);
         if (trigger != null) {
            ItemAnimationSync.triggerForOthers(player, item, trigger);
            PackEngineSounds.play(player, item.getDefinition().sound("equip"), SoundGroup.EQUIP);
            LifecycleEventTracker.start(
               player,
               current,
               item.getDefinition().equipAnimationFor(current.getDamageValue()),
               item.getDefinition().equipDurationFor(current.getDamageValue()),
               item.getDefinition().equipEvents(),
               SoundGroup.EQUIP
            );
         }
      }
   }

   private static void refreshDamage(EquipTracker.HeldState state, ItemStack current) {
      if (state != null && state.reference == current && state.snapshot.getDamageValue() != current.getDamageValue()) {
         state.snapshot = current.copy();
      }
   }

   public static void clear(UUID uuid) {
      SELECTED.remove(uuid);
      EQUIPPED.remove(uuid);
      TRANSITIONS.remove(uuid);
   }

   private static final class HeldState {
      final ItemStack reference;
      final int slot;
      ItemStack snapshot;

      private HeldState(ItemStack reference, int slot) {
         this.reference = reference;
         this.slot = slot;
         this.snapshot = reference.copy();
      }

      static EquipTracker.HeldState capture(ItemStack stack, int slot) {
         return new EquipTracker.HeldState(stack, slot);
      }

      boolean matches(ItemStack stack, int selectedSlot) {
         return this.reference == stack
            && this.slot == selectedSlot
            && this.snapshot.getItem() == stack.getItem()
            && this.snapshot.isEmpty() == stack.isEmpty();
      }
   }

   private static final class Transition {
      int remainingTicks;

      Transition(int remainingTicks) {
         this.remainingTicks = remainingTicks;
      }

      boolean tick() {
         return --this.remainingTicks <= 0;
      }
   }
}
