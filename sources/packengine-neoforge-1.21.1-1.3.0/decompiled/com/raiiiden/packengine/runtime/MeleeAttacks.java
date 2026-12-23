package com.raiiiden.packengine.runtime;

import com.raiiiden.packengine.common.item.PackEngineItem;
import com.raiiiden.packengine.pack.definition.ExtraAnimation;
import com.raiiiden.packengine.pack.definition.ItemDefinition;
import com.raiiiden.packengine.pack.definition.MeleeDefinition;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public final class MeleeAttacks {
   public static final String ATTACK = "attack";
   public static final int CLICK = 0;
   public static final int CHARGE_START = 1;
   public static final int CHARGE_RELEASE = 2;
   private static final int BUFFER_TICKS = 5;
   private static final int CHARGE_TIMEOUT_TICKS = 1200;
   private static final Map<UUID, MeleeAttacks.Combo> COMBOS = new HashMap<>();
   private static final Map<UUID, MeleeAttacks.Charging> CHARGING = new HashMap<>();

   private MeleeAttacks() {
   }

   public static boolean isWeapon(ItemStack stack) {
      return melee(stack) != null;
   }

   public static boolean canCharge(ItemStack stack) {
      MeleeDefinition melee = melee(stack);
      return melee != null && melee.charge() != null;
   }

   public static boolean isCharging(Player player) {
      return CHARGING.containsKey(player.getUUID());
   }

   private static MeleeDefinition melee(ItemStack stack) {
      return stack.getItem() instanceof PackEngineItem item ? item.getDefinition().melee() : null;
   }

   public static void handle(ServerPlayer player, int action) {
      switch (action) {
         case 1:
            startCharge(player);
            break;
         case 2:
            release(player);
            break;
         default:
            attack(player);
      }
   }

   public static void attack(ServerPlayer player) {
      if (ready(player)) {
         PackEngineItem item = (PackEngineItem)player.getMainHandItem().getItem();
         MeleeDefinition melee = item.getDefinition().melee();
         MeleeAttacks.Combo combo = COMBOS.get(player.getUUID());
         if (ActionTracker.isPlaying(player)) {
            if (combo != null && combo.item == item && combo.endTick - player.level().getGameTime() <= 5L) {
               combo.queued = true;
            }
         } else {
            swing(player, item, MeleeDefinition.stepName(nextStep(player, item, melee, combo)), 1.0F, true);
         }
      }
   }

   private static int nextStep(Player player, PackEngineItem item, MeleeDefinition melee, MeleeAttacks.Combo combo) {
      if (combo != null && combo.item == item && melee.combo().size() >= 2) {
         long now = player.level().getGameTime();
         return now > combo.endTick + melee.comboWindow() ? 0 : (combo.step + 1) % melee.combo().size();
      } else {
         return 0;
      }
   }

   private static void startCharge(ServerPlayer player) {
      if (ready(player)) {
         ItemStack stack = player.getMainHandItem();
         PackEngineItem item = (PackEngineItem)stack.getItem();
         ItemDefinition definition = item.getDefinition();
         if (definition.melee().charge() != null && !ActionTracker.isPlaying(player)) {
            CHARGING.put(player.getUUID(), new MeleeAttacks.Charging(item, stack, player.getInventory().selected, player.level().getGameTime()));
            ExtraAnimation clip = definition.extraAnimation("attack_charge");
            if (clip != null) {
               ActionTracker.start(player, InteractionHand.MAIN_HAND, item, clip);
            }
         } else {
            attack(player);
         }
      }
   }

   private static void release(ServerPlayer player) {
      MeleeAttacks.Charging charging = CHARGING.remove(player.getUUID());
      if (charging != null) {
         if (stillHeld(player, charging)) {
            ActionTracker.cancel(player);
            MeleeDefinition melee = charging.item.getDefinition().melee();
            MeleeDefinition.Charge charge = melee.charge();
            int held = (int)(player.level().getGameTime() - charging.startTick);
            if (held < charge.minTicks()) {
               attack(player);
            } else {
               String heavy = charging.item.getDefinition().extraAnimation("attack_heavy") != null ? "attack_heavy" : "attack";
               swing(player, charging.item, heavy, charge.multiplier(held), false);
            }
         }
      }
   }

   private static void swing(ServerPlayer player, PackEngineItem item, String name, float multiplier, boolean comboStep) {
      ExtraAnimation clip = item.getDefinition().extraAnimation(name);
      if (clip != null) {
         MeleeDefinition melee = item.getDefinition().melee();
         Hitboxes.beginSwing(player, melee.maxTargets(), melee.durabilityPerHit(), multiplier, player.getAttackStrengthScale(0.5F));
         int ticks = ActionTracker.start(player, InteractionHand.MAIN_HAND, item, clip);
         player.resetAttackStrengthTicker();
         long now = player.level().getGameTime();
         MeleeAttacks.Combo combo = COMBOS.computeIfAbsent(player.getUUID(), id -> new MeleeAttacks.Combo());
         combo.item = item;
         combo.step = comboStep ? melee.combo().indexOf(name) : -1;
         combo.startTick = now;
         combo.endTick = now + ticks;
         combo.queued = false;
      }
   }

   public static void tick(ServerPlayer player) {
      MeleeAttacks.Charging charging = CHARGING.get(player.getUUID());
      if (charging != null) {
         if (!stillHeld(player, charging)) {
            CHARGING.remove(player.getUUID());
            ActionTracker.cancel(player);
         } else if (player.level().getGameTime() - charging.startTick > 1200L) {
            release(player);
         }
      }

      MeleeAttacks.Combo combo = COMBOS.get(player.getUUID());
      if (combo != null && combo.queued && !ActionTracker.isPlaying(player)) {
         combo.queued = false;
         attack(player);
      }
   }

   public static void clear(UUID player) {
      COMBOS.remove(player);
      CHARGING.remove(player);
   }

   private static boolean stillHeld(Player player, MeleeAttacks.Charging charging) {
      return player.isAlive() && player.getMainHandItem() == charging.stack && player.getInventory().selected == charging.slot;
   }

   private static boolean ready(ServerPlayer player) {
      if (!player.isSpectator() && player.isAlive()) {
         ItemStack stack = player.getMainHandItem();
         if (!(stack.getItem() instanceof PackEngineItem item && item.getDefinition().melee() != null)) {
            return false;
         } else {
            return !UseTracker.isUsing(player) && !isCharging(player) ? !player.getCooldowns().isOnCooldown(item) : false;
         }
      } else {
         return false;
      }
   }

   private record Charging(PackEngineItem item, ItemStack stack, int slot, long startTick) {
   }

   private static final class Combo {
      PackEngineItem item;
      int step;
      long startTick;
      long endTick;
      boolean queued;
   }
}
