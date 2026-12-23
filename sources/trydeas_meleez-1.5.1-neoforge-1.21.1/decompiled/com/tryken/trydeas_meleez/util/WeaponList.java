package com.tryken.trydeas_meleez.util;

import com.tryken.trydeas_meleez.recipe.GuiRecipeLoader;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public class WeaponList {
   public static final List<ItemStack> WEAPONS_TO_DISPLAY = new ArrayList<>();
   private static final List<ResourceLocation> DEFAULT_ORDER = List.of(
      ResourceLocation.fromNamespaceAndPath("trydeas_meleez", "baseball_bat"),
      ResourceLocation.fromNamespaceAndPath("trydeas_meleez", "spike_baseball_bat"),
      ResourceLocation.fromNamespaceAndPath("trydeas_meleez", "alloy_steel_bat"),
      ResourceLocation.fromNamespaceAndPath("trydeas_meleez", "golf_club"),
      ResourceLocation.fromNamespaceAndPath("trydeas_meleez", "hockey_stick"),
      ResourceLocation.fromNamespaceAndPath("trydeas_meleez", "plank"),
      ResourceLocation.fromNamespaceAndPath("trydeas_meleez", "plank_with_nails"),
      ResourceLocation.fromNamespaceAndPath("trydeas_meleez", "macuahuitl"),
      ResourceLocation.fromNamespaceAndPath("trydeas_meleez", "spiked_mace"),
      ResourceLocation.fromNamespaceAndPath("trydeas_meleez", "rolling_pin"),
      ResourceLocation.fromNamespaceAndPath("trydeas_meleez", "table_knife"),
      ResourceLocation.fromNamespaceAndPath("trydeas_meleez", "bone_dagger"),
      ResourceLocation.fromNamespaceAndPath("trydeas_meleez", "knife"),
      ResourceLocation.fromNamespaceAndPath("trydeas_meleez", "ka-bar"),
      ResourceLocation.fromNamespaceAndPath("trydeas_meleez", "first_blood"),
      ResourceLocation.fromNamespaceAndPath("trydeas_meleez", "first_blood_2"),
      ResourceLocation.fromNamespaceAndPath("trydeas_meleez", "tactical_kama"),
      ResourceLocation.fromNamespaceAndPath("trydeas_meleez", "butcher_knife"),
      ResourceLocation.fromNamespaceAndPath("trydeas_meleez", "kitchen_fork"),
      ResourceLocation.fromNamespaceAndPath("trydeas_meleez", "lumberjack_axe"),
      ResourceLocation.fromNamespaceAndPath("trydeas_meleez", "tomahawk"),
      ResourceLocation.fromNamespaceAndPath("trydeas_meleez", "firefighter_axe"),
      ResourceLocation.fromNamespaceAndPath("trydeas_meleez", "short_axe"),
      ResourceLocation.fromNamespaceAndPath("trydeas_meleez", "saw"),
      ResourceLocation.fromNamespaceAndPath("trydeas_meleez", "tactical_shovel"),
      ResourceLocation.fromNamespaceAndPath("trydeas_meleez", "heavy_shovel"),
      ResourceLocation.fromNamespaceAndPath("trydeas_meleez", "sapper_shovel"),
      ResourceLocation.fromNamespaceAndPath("trydeas_meleez", "bow_saw"),
      ResourceLocation.fromNamespaceAndPath("trydeas_meleez", "handsaw"),
      ResourceLocation.fromNamespaceAndPath("trydeas_meleez", "machete"),
      ResourceLocation.fromNamespaceAndPath("trydeas_meleez", "kukri"),
      ResourceLocation.fromNamespaceAndPath("trydeas_meleez", "katana"),
      ResourceLocation.fromNamespaceAndPath("trydeas_meleez", "longsword"),
      ResourceLocation.fromNamespaceAndPath("trydeas_meleez", "scythe"),
      ResourceLocation.fromNamespaceAndPath("trydeas_meleez", "improvised_halberd"),
      ResourceLocation.fromNamespaceAndPath("trydeas_meleez", "wrench"),
      ResourceLocation.fromNamespaceAndPath("trydeas_meleez", "f_type_wrench"),
      ResourceLocation.fromNamespaceAndPath("trydeas_meleez", "crowbar"),
      ResourceLocation.fromNamespaceAndPath("trydeas_meleez", "hooligan_tool"),
      ResourceLocation.fromNamespaceAndPath("trydeas_meleez", "hammer"),
      ResourceLocation.fromNamespaceAndPath("trydeas_meleez", "sledge_hammer"),
      ResourceLocation.fromNamespaceAndPath("trydeas_meleez", "metal_pipe"),
      ResourceLocation.fromNamespaceAndPath("trydeas_meleez", "long_metal_pipe"),
      ResourceLocation.fromNamespaceAndPath("trydeas_meleez", "stop_sign"),
      ResourceLocation.fromNamespaceAndPath("trydeas_meleez", "farm_fork"),
      ResourceLocation.fromNamespaceAndPath("trydeas_meleez", "oak_spear"),
      ResourceLocation.fromNamespaceAndPath("trydeas_meleez", "oak_spear_with_stone"),
      ResourceLocation.fromNamespaceAndPath("trydeas_meleez", "spruce_spear"),
      ResourceLocation.fromNamespaceAndPath("trydeas_meleez", "spruce_spear_with_stone"),
      ResourceLocation.fromNamespaceAndPath("trydeas_meleez", "birch_spear"),
      ResourceLocation.fromNamespaceAndPath("trydeas_meleez", "birch_spear_with_stone"),
      ResourceLocation.fromNamespaceAndPath("trydeas_meleez", "jungle_spear"),
      ResourceLocation.fromNamespaceAndPath("trydeas_meleez", "jungle_spear_with_stone"),
      ResourceLocation.fromNamespaceAndPath("trydeas_meleez", "acacia_spear"),
      ResourceLocation.fromNamespaceAndPath("trydeas_meleez", "acacia_spear_with_stone"),
      ResourceLocation.fromNamespaceAndPath("trydeas_meleez", "dark_oak_spear"),
      ResourceLocation.fromNamespaceAndPath("trydeas_meleez", "dark_oak_spear_with_stone"),
      ResourceLocation.fromNamespaceAndPath("trydeas_meleez", "mangrove_spear"),
      ResourceLocation.fromNamespaceAndPath("trydeas_meleez", "mangrove_spear_with_stone"),
      ResourceLocation.fromNamespaceAndPath("trydeas_meleez", "cherry_spear"),
      ResourceLocation.fromNamespaceAndPath("trydeas_meleez", "cherry_spear_with_stone"),
      ResourceLocation.fromNamespaceAndPath("trydeas_meleez", "bamboo_spear"),
      ResourceLocation.fromNamespaceAndPath("trydeas_meleez", "bamboo_spear_with_stone")
   );

   public static int getDefaultOrderIndex(ResourceLocation id) {
      int idx = DEFAULT_ORDER.indexOf(id);
      return idx >= 0 ? idx : Integer.MAX_VALUE;
   }

   public static void registerWeapons() {
      WEAPONS_TO_DISPLAY.clear();

      for (ResourceLocation id : DEFAULT_ORDER) {
         Item item = (Item)BuiltInRegistries.ITEM.get(id);
         if (item != null && item != Items.AIR) {
            WEAPONS_TO_DISPLAY.add(new ItemStack(item));
         }
      }
   }

   public static void updateFromRecipes(Collection<GuiRecipeLoader.RecipeDefinition> recipes) {
      WEAPONS_TO_DISPLAY.clear();

      for (GuiRecipeLoader.RecipeDefinition def : recipes) {
         if (!def.ingredients().isEmpty()) {
            Item item = (Item)BuiltInRegistries.ITEM.get(def.resultId());
            if (item != null && item != Items.AIR) {
               WEAPONS_TO_DISPLAY.add(new ItemStack(item, Math.max(1, def.resultCount())));
            }
         }
      }
   }
}
