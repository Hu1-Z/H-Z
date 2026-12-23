package com.railwayteam.railways.content.cycle_menu;

import com.railwayteam.railways.Railways;
import com.railwayteam.railways.registry.CRPalettes;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;

public class TagCycleHandlerServer {
   public static final TagCycleTracker CYCLE_TRACKER = new TagCycleTracker();

   private static boolean select(ServerPlayer player, Item target, InteractionHand hand) {
      ItemStack handStack = player.getItemInHand(hand);
      if (handStack.getItem() == target) {
         return true;
      }

      TagKey<Item> handTag = CYCLE_TRACKER.getCycleTag(handStack.getItem());
      TagKey<Item> targetTag = CYCLE_TRACKER.getCycleTag(target);
      if (handTag != null && handTag.equals(targetTag)) {
         ItemStack newStack = new ItemStack(target, handStack.getCount());
         CustomData customData = (CustomData)handStack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY);
         if (!customData.isEmpty()) {
            newStack.set(DataComponents.CUSTOM_DATA, customData);
         }

         player.setItemInHand(hand, newStack);
         return true;
      } else {
         return false;
      }
   }

   public static void select(ServerPlayer player, Item target) {
      if (!select(player, target, InteractionHand.MAIN_HAND) && !select(player, target, InteractionHand.OFF_HAND)) {
         Railways.LOGGER.warn("Player {} tried to select {} through tag cycling but failed", player.getName().getString(), target.getDescription().getString());
         player.connection.disconnect(Component.literal("Invalid tag selection"));
      }
   }

   public static void onTagsUpdated() {
      CYCLE_TRACKER.scheduleRecompute();
   }

   static {
      CRPalettes.CYCLE_GROUPS.values().forEach(CYCLE_TRACKER::registerCycle);
      CYCLE_TRACKER.scheduleRecompute();
   }
}
