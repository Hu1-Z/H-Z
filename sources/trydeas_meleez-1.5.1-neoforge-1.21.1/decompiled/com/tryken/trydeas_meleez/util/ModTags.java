package com.tryken.trydeas_meleez.util;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;

public class ModTags {
   public static final TagKey<Item> HAMMERS = ModTags.Items.HAMMERS;
   public static final TagKey<Item> PRY_TOOLS = ModTags.Items.PRY_TOOLS;
   public static final TagKey<Item> RARE_WEAPONS = ModTags.Items.RARE_WEAPONS;
   public static final TagKey<Item> SPECIAL_WEAPONS = ModTags.Items.SPECIAL_WEAPONS;

   public static class Items {
      public static final TagKey<Item> HAMMERS = tag("hammers");
      public static final TagKey<Item> PRY_TOOLS = tag("pry_tools");
      public static final TagKey<Item> RARE_WEAPONS = tag("rare_weapons");
      public static final TagKey<Item> SPECIAL_WEAPONS = tag("special_weapons");

      private static TagKey<Item> tag(String name) {
         return TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("trydeas_meleez", name));
      }
   }
}
