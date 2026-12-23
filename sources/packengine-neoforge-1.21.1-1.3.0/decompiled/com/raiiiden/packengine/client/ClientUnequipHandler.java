package com.raiiiden.packengine.client;

import com.raiiiden.packengine.client.anim.ItemAnimations;
import com.raiiiden.packengine.common.item.PackEngineItem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public final class ClientUnequipHandler {
   private static final int MIN_PING_COMPENSATION_TICKS = 2;
   private static final int MAX_PING_COMPENSATION_TICKS = 30;
   private static final int FALLBACK_PING_COMPENSATION_TICKS = 6;
   private static ItemStack phantomStack = ItemStack.EMPTY;
   private static int remainingTicks = 0;
   private static ItemStack lastStack = ItemStack.EMPTY;
   private static int lastSlot = -1;
   private static boolean phantomExpiredThisTick = false;

   private ClientUnequipHandler() {
   }

   public static ItemStack getPhantomStack() {
      return remainingTicks > 0 ? phantomStack : ItemStack.EMPTY;
   }

   public static boolean phantomJustExpired() {
      return phantomExpiredThisTick;
   }

   public static void update(Player player, ItemStack current) {
      phantomExpiredThisTick = false;
      int currentSlot = player == null ? -1 : player.getInventory().selected;
      boolean selectionChanged = currentSlot != lastSlot || current.getItem() != lastStack.getItem() || current.isEmpty() != lastStack.isEmpty();
      if (selectionChanged) {
         boolean startedUnequip = remainingTicks <= 0
            && !lastStack.isEmpty()
            && lastStack.getItem() instanceof PackEngineItem
            && !((PackEngineItem)lastStack.getItem()).getDefinition().unequipAnimation().isBlank();
         if (startedUnequip) {
            PackEngineItem prev = (PackEngineItem)lastStack.getItem();
            phantomStack = lastStack.copy();
            int naturalDuration = prev.getDefinition().unequipDurationFor(lastStack.getDamageValue());
            remainingTicks = naturalDuration + pingCompensationTicks(player);
         }

         lastStack = current.isEmpty() ? ItemStack.EMPTY : current.copy();
         lastSlot = currentSlot;
         if (!startedUnequip && remainingTicks <= 0) {
            triggerLocalEquip(player, current);
         }
      } else if (!current.isEmpty() && current.getDamageValue() != lastStack.getDamageValue()) {
         lastStack = current.copy();
      }

      if (remainingTicks > 0) {
         remainingTicks--;
         if (remainingTicks == 0) {
            phantomStack = ItemStack.EMPTY;
            phantomExpiredThisTick = true;
            triggerLocalEquip(player, current);
         }
      }
   }

   private static void triggerLocalEquip(Player player, ItemStack stack) {
      if (player != null && stack.getItem() instanceof PackEngineItem item) {
         String trigger = item.equipTriggerKey(stack);
         if (trigger != null) {
            ItemAnimations.trigger(player.getId(), item, trigger);
         }
      }
   }

   private static int pingCompensationTicks(Player player) {
      if (player == null) {
         return 6;
      }

      Minecraft mc = Minecraft.getInstance();
      if (mc.hasSingleplayerServer()) {
         return 0;
      }

      ClientPacketListener connection = mc.getConnection();
      if (connection == null) {
         return 6;
      }

      PlayerInfo info = connection.getPlayerInfo(player.getUUID());
      if (info == null) {
         return 6;
      }

      int pingMs = info.getLatency();
      if (pingMs <= 0) {
         return 2;
      }

      int ticks = Mth.ceil(pingMs / 50.0F) + 1;
      return Mth.clamp(ticks, 2, 30);
   }

   public static void reset() {
      phantomStack = ItemStack.EMPTY;
      remainingTicks = 0;
      lastStack = ItemStack.EMPTY;
      lastSlot = -1;
      phantomExpiredThisTick = false;
   }
}
