package com.raiiiden.packengine.api;

import com.raiiiden.packengine.common.item.PackEngineItem;
import com.raiiiden.packengine.pack.definition.ExtraAnimation;
import com.raiiiden.packengine.pack.definition.ItemDefinition;
import com.raiiiden.packengine.runtime.ActionTracker;
import com.raiiiden.packengine.runtime.UseTracker;
import java.util.Collections;
import java.util.Locale;
import java.util.Set;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

public final class PackEngineApi {
   private PackEngineApi() {
   }

   public static boolean isPackEngineItem(ItemStack stack) {
      return stack != null && stack.getItem() instanceof PackEngineItem;
   }

   @Nullable
   public static ItemDefinition definitionOf(ItemStack stack) {
      return stack != null && stack.getItem() instanceof PackEngineItem item ? item.getDefinition() : null;
   }

   public static Set<String> animationNames(ItemStack stack) {
      ItemDefinition definition = definitionOf(stack);
      return definition == null ? Set.of() : Collections.unmodifiableSet(definition.extraAnimations().keySet());
   }

   public static boolean hasAnimation(ItemStack stack, String name) {
      ItemDefinition definition = definitionOf(stack);
      return definition != null && definition.extraAnimation(name) != null;
   }

   public static boolean isBusy(Player player) {
      return player != null && (UseTracker.isUsing(player) || ActionTracker.isPlaying(player));
   }

   @Nullable
   public static String playingAnimation(Player player) {
      return player == null ? null : ActionTracker.playingName(player);
   }

   public static int playAnimation(Player player, String name) {
      return playAnimation(player, InteractionHand.MAIN_HAND, name);
   }

   public static int playAnimation(Player player, InteractionHand hand, String name) {
      if (player != null && hand != null && name != null && !player.level().isClientSide) {
         ItemStack stack = player.getItemInHand(hand);
         if (stack.getItem() instanceof PackEngineItem item) {
            ExtraAnimation extra = item.getDefinition().extraAnimation(name);
            if (extra == null) {
               return -1;
            } else {
               return UseTracker.isUsing(player) ? -1 : ActionTracker.start(player, hand, item, extra);
            }
         } else {
            return -1;
         }
      } else {
         return -1;
      }
   }

   public static void cancelAnimation(Player player) {
      if (player != null && !player.level().isClientSide) {
         ActionTracker.cancel(player);
      }
   }

   public static String normalizeName(String name) {
      return name == null ? "" : name.toLowerCase(Locale.ROOT);
   }
}
