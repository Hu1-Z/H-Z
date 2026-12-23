package com.moulberry.axiom.utils;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import com.moulberry.axiom.VersionUtilsNbt;
import com.moulberry.axiom.custom_blocks.CustomBlock;
import com.moulberry.axiom.custom_blocks.CustomBlockState;
import com.moulberry.axiom.custom_blocks.ServerCustomBlocks;
import java.time.Duration;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import net.minecraft.class_1747;
import net.minecraft.class_1799;
import net.minecraft.class_2487;
import net.minecraft.class_2520;
import net.minecraft.class_2561;
import net.minecraft.class_2680;
import net.minecraft.class_2769;
import net.minecraft.class_5455;
import net.minecraft.class_9275;
import net.minecraft.class_9279;
import net.minecraft.class_9280;
import net.minecraft.class_9282;
import net.minecraft.class_9290;
import net.minecraft.class_9334;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class ItemStackDataHelper {
   private static final Cache<class_1799, CustomBlockState> itemStackCache = Caffeine.newBuilder().expireAfterAccess(Duration.ofMinutes(1L)).build();

   public static CustomBlockState itemStackToBlockState(class_1799 itemStack) {
      return itemStackCache.get(itemStack, ItemStackDataHelper::calculateItemStackToBlockState);
   }

   private static CustomBlockState calculateItemStackToBlockState(class_1799 inventoryItem) {
      CustomBlock customBlock = ServerCustomBlocks.getFromItemStack(inventoryItem);
      CustomBlockState customBlockState = customBlock.axiom$defaultCustomState();
      class_2680 vanillaState = customBlockState.getVanillaState();
      class_2680 updatedVanillaState = updateBlockStateFromTag(vanillaState, inventoryItem);
      return vanillaState != updatedVanillaState ? (CustomBlockState)updatedVanillaState : customBlockState;
   }

   public static class_2520 save(class_1799 itemStack, class_5455 registryAccess) {
      return itemStack.method_57375(registryAccess);
   }

   @NotNull
   public static class_1799 loadOrEmpty(class_2487 tag, class_5455 registryAccess) {
      return Objects.requireNonNullElse(class_1799.method_57359(registryAccess, tag), class_1799.field_8037);
   }

   public static void setName(class_1799 itemStack, class_2561 name) {
      itemStack.method_57379(class_9334.field_50239, name);
   }

   public static void setLore(class_1799 itemStack, List<class_2561> lore) {
      itemStack.method_57379(class_9334.field_49632, new class_9290(lore));
   }

   public static boolean hasBlockStateTag(class_1799 itemStack) {
      return !itemStack.method_7960() && itemStack.method_7909() instanceof class_1747 ? itemStack.method_57826(class_9334.field_49623) : false;
   }

   public static class_2680 updateBlockStateFromTag(class_2680 blockState, class_1799 itemStack) {
      if (!itemStack.method_7960() && itemStack.method_7909() instanceof class_1747) {
         class_9275 properties = (class_9275)itemStack.method_57824(class_9334.field_49623);
         return properties == null ? blockState : properties.method_57415(blockState);
      } else {
         return blockState;
      }
   }

   public static <T extends Comparable<T>> class_2680 updateStateString(class_2680 blockState, class_2769<T> property, String string) {
      return property.method_11900(string).map(comparable -> (class_2680)blockState.method_11657(property, comparable)).orElse(blockState);
   }

   private static <T extends Comparable<T>> String serializeProperty(class_2680 blockState, class_2769<T> property) {
      T comparable = (T)blockState.method_11654(property);
      return property.method_11901(comparable);
   }

   public static void copyPropertiesToItemStack(class_2680 blockState, class_1799 itemStack) {
      if (!blockState.method_28501().isEmpty()) {
         Map<String, String> properties = new HashMap<>();

         for (class_2769<?> property : blockState.method_28501()) {
            properties.put(property.method_11899(), serializeProperty(blockState, property));
         }

         setBlockStateTag(itemStack, properties);
         itemStack.method_57379(class_9334.field_49641, true);
      }
   }

   public static void setBlockStateTag(class_1799 itemStack, Map<String, String> map) {
      if (!itemStack.method_7960() && itemStack.method_7909() instanceof class_1747) {
         itemStack.method_57379(class_9334.field_49623, new class_9275(map));
      }
   }

   @Nullable
   public static String getCustomBlockPlacer(class_1799 itemStack) {
      if (itemStack.method_7960()) {
         return null;
      }

      class_9279 customData = (class_9279)itemStack.method_57824(class_9334.field_49628);
      if (customData == null) {
         return null;
      }

      class_2487 tag = customData.method_57463();
      class_2487 axiom = tag.method_10562("Axiom");
      if (axiom.method_33133()) {
         return null;
      }

      String customBlockPlacer = VersionUtilsNbt.helperCompoundTagGetStringOr(axiom, "CustomBlockPlacer", "");
      return customBlockPlacer.isEmpty() ? null : customBlockPlacer;
   }

   public static void setCustomBlockPlacer(@NotNull class_1799 itemStack, String customBlockPlacer) {
      if (!itemStack.method_7960()) {
         class_9279.method_57452(class_9334.field_49628, itemStack, tag -> {
            class_2487 axiom = new class_2487();
            axiom.method_10582("CustomBlockPlacer", customBlockPlacer);
            tag.method_10566("Axiom", axiom);
         });
      }
   }

   @Nullable
   public static class_2487 getEntityPlacer(class_1799 itemStack) {
      if (itemStack.method_7960()) {
         return null;
      }

      class_9279 customData = (class_9279)itemStack.method_57824(class_9334.field_49628);
      if (customData == null) {
         return null;
      }

      class_2487 tag = customData.method_57463();
      class_2487 axiom = tag.method_10562("Axiom");
      if (axiom.method_33133()) {
         return null;
      }

      class_2487 entityPlacer = axiom.method_10562("EntityPlacer");
      return entityPlacer.method_33133() ? null : entityPlacer;
   }

   public static void setEntityPlacer(class_1799 itemStack, class_2487 entityPlacer) {
      class_9279.method_57452(class_9334.field_49628, itemStack, tag -> {
         class_2487 axiom = new class_2487();
         axiom.method_10566("EntityPlacer", entityPlacer);
         tag.method_10566("Axiom", axiom);
      });
      itemStack.method_57379(class_9334.field_49641, true);
   }

   public static void setCustomModelData(class_1799 itemStack, int customModelData) {
      itemStack.method_57379(class_9334.field_49637, new class_9280(customModelData));
   }

   public static void setHoverName(class_1799 itemStack, class_2561 component) {
      itemStack.method_57379(class_9334.field_49631, component);
   }

   public static boolean canBeDyed(class_1799 itemStack) {
      return itemStack.method_57826(class_9334.field_49644);
   }

   public static int getDyeColor(class_1799 itemStack) {
      return class_9282.method_57470(itemStack, -6265536) & 16777215;
   }

   public static void setDyeColor(class_1799 itemStack, int rgb) {
      boolean showInTooltip = true;
      class_9282 dyedColor = (class_9282)itemStack.method_57824(class_9334.field_49644);
      if (dyedColor != null) {
         showInTooltip = dyedColor.comp_2385();
      }

      itemStack.method_57379(class_9334.field_49644, new class_9282(rgb & 16777215, showInTooltip));
   }
}
