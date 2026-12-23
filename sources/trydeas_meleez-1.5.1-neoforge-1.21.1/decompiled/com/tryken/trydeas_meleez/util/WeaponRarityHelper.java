package com.tryken.trydeas_meleez.util;

import java.util.Set;
import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;

public class WeaponRarityHelper {
   public static final ChatFormatting RARE_COLOR = ChatFormatting.GREEN;
   public static final ChatFormatting SPECIAL_COLOR = ChatFormatting.GOLD;
   private static final Set<ResourceLocation> SPECIAL_IDS = Set.of(
      ResourceLocation.fromNamespaceAndPath("trydeas_meleez", "katana"),
      ResourceLocation.fromNamespaceAndPath("trydeas_meleez", "sledge_hammer"),
      ResourceLocation.fromNamespaceAndPath("trydeas_meleez", "saw")
   );
   private static final Set<ResourceLocation> RARE_IDS = Set.of(
      ResourceLocation.fromNamespaceAndPath("trydeas_meleez", "stop_sign"),
      ResourceLocation.fromNamespaceAndPath("trydeas_meleez", "alloy_steel_bat"),
      ResourceLocation.fromNamespaceAndPath("trydeas_meleez", "butcher_knife"),
      ResourceLocation.fromNamespaceAndPath("trydeas_meleez", "firefighter_axe"),
      ResourceLocation.fromNamespaceAndPath("trydeas_meleez", "first_blood"),
      ResourceLocation.fromNamespaceAndPath("trydeas_meleez", "first_blood_2"),
      ResourceLocation.fromNamespaceAndPath("trydeas_meleez", "ka-bar"),
      ResourceLocation.fromNamespaceAndPath("trydeas_meleez", "kukri"),
      ResourceLocation.fromNamespaceAndPath("trydeas_meleez", "machete"),
      ResourceLocation.fromNamespaceAndPath("trydeas_meleez", "macuahuitl"),
      ResourceLocation.fromNamespaceAndPath("trydeas_meleez", "spiked_mace"),
      ResourceLocation.fromNamespaceAndPath("trydeas_meleez", "tactical_kama"),
      ResourceLocation.fromNamespaceAndPath("trydeas_meleez", "tactical_shovel"),
      ResourceLocation.fromNamespaceAndPath("trydeas_meleez", "tomahawk")
   );

   public static void init() {
   }

   public static boolean isSpecial(ItemStack stack) {
      if (stack == null || stack.isEmpty()) {
         return false;
      }

      if (stack.is(ModTags.SPECIAL_WEAPONS)) {
         return true;
      }

      ResourceLocation id = BuiltInRegistries.ITEM.getKey(stack.getItem());
      return SPECIAL_IDS.contains(id);
   }

   public static boolean isRare(ItemStack stack) {
      if (stack == null || stack.isEmpty()) {
         return false;
      }

      if (stack.is(ModTags.RARE_WEAPONS)) {
         return true;
      }

      ResourceLocation id = BuiltInRegistries.ITEM.getKey(stack.getItem());
      return RARE_IDS.contains(id);
   }

   public static Rarity getItemRarity(ItemStack stack, Rarity defaultRarity) {
      if (isSpecial(stack)) {
         return Rarity.EPIC;
      } else {
         return isRare(stack) ? Rarity.RARE : defaultRarity;
      }
   }

   public static Rarity getCustomRarity(ItemStack stack) {
      return stack != null && !stack.isEmpty() ? getItemRarity(stack, stack.getRarity()) : Rarity.COMMON;
   }

   public static boolean isCustomRarity(ItemStack stack) {
      return isSpecial(stack) || isRare(stack);
   }

   public static int getColorInt(ItemStack stack) {
      if (isSpecial(stack)) {
         return 16755200;
      } else {
         return isRare(stack) ? 5635925 : 4210752;
      }
   }

   public static MutableComponent formatName(ItemStack stack, Component originalName) {
      if (isSpecial(stack)) {
         return originalName.copy().setStyle(originalName.getStyle().withColor(SPECIAL_COLOR));
      } else {
         return isRare(stack) ? originalName.copy().setStyle(originalName.getStyle().withColor(RARE_COLOR)) : originalName.copy();
      }
   }
}
