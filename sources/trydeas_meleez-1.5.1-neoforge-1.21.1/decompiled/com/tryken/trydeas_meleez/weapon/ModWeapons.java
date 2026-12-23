package com.tryken.trydeas_meleez.weapon;

import com.tryken.trydeas_meleez.util.ModToolTiers;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ShovelItem;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Item.Properties;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredRegister.Items;

public class ModWeapons {
   public static final Items WEAPONS = DeferredRegister.createItems("trydeas_meleez");
   public static final DeferredItem<Item> HAMMER = WEAPONS.register(
      "hammer", () -> new HammerItem(ModToolTiers.HAMMER, new Properties().attributes(SwordItem.createAttributes(ModToolTiers.HAMMER, 0, -2.2F)))
   );
   public static final DeferredItem<Item> SLEDGE_HAMMER = WEAPONS.register(
      "sledge_hammer",
      () -> new SledgeHammerItem(ModToolTiers.SLEDGE_HAMMER, new Properties().attributes(SwordItem.createAttributes(ModToolTiers.SLEDGE_HAMMER, 0, -3.4F)))
   );
   public static final DeferredItem<Item> METAL_PIPE = WEAPONS.register(
      "metal_pipe", () -> new SwordItem(ModToolTiers.METAL_PIPE, new Properties().attributes(SwordItem.createAttributes(ModToolTiers.METAL_PIPE, 0, -2.5F)))
   );
   public static final DeferredItem<Item> BASEBALL_BAT = WEAPONS.register(
      "baseball_bat",
      () -> new SwordItem(ModToolTiers.BASEBALL_BAT, new Properties().attributes(SwordItem.createAttributes(ModToolTiers.BASEBALL_BAT, 0, -2.4F)))
   );
   public static final DeferredItem<Item> SPIKE_BASEBALL_BAT = WEAPONS.register(
      "spike_baseball_bat",
      () -> new SwordItem(ModToolTiers.SPIKE_BASEBALL_BAT, new Properties().attributes(SwordItem.createAttributes(ModToolTiers.SPIKE_BASEBALL_BAT, 0, -2.4F)))
   );
   public static final DeferredItem<Item> ALLOY_STEEL_BAT = WEAPONS.register(
      "alloy_steel_bat",
      () -> new SwordItem(ModToolTiers.ALLOY_STEEL_BAT, new Properties().attributes(SwordItem.createAttributes(ModToolTiers.ALLOY_STEEL_BAT, 0, -2.5F)))
   );
   public static final DeferredItem<Item> GOLF_CLUB = WEAPONS.register(
      "golf_club", () -> new SwordItem(ModToolTiers.GOLF_CLUB, new Properties().attributes(SwordItem.createAttributes(ModToolTiers.GOLF_CLUB, 0, -2.2F)))
   );
   public static final DeferredItem<Item> PLANK = WEAPONS.register(
      "plank", () -> new SwordItem(ModToolTiers.PLANK, new Properties().attributes(SwordItem.createAttributes(ModToolTiers.PLANK, 0, -3.2F)))
   );
   public static final DeferredItem<Item> PLANK_WITH_NAILS = WEAPONS.register(
      "plank_with_nails",
      () -> new SwordItem(ModToolTiers.PLANK_WITH_NAILS, new Properties().attributes(SwordItem.createAttributes(ModToolTiers.PLANK_WITH_NAILS, 0, -3.2F)))
   );
   public static final DeferredItem<Item> TABLE_KNIFE = WEAPONS.register(
      "table_knife", () -> new SwordItem(ModToolTiers.TABLE_KNIFE, new Properties().attributes(SwordItem.createAttributes(ModToolTiers.TABLE_KNIFE, 0, -1.7F)))
   );
   public static final DeferredItem<Item> KNIFE = WEAPONS.register(
      "knife", () -> new SwordItem(ModToolTiers.KNIFE, new Properties().attributes(SwordItem.createAttributes(ModToolTiers.KNIFE, 0, -2.2F)))
   );
   public static final DeferredItem<Item> KITCHEN_FORK = WEAPONS.register(
      "kitchen_fork",
      () -> new SwordItem(ModToolTiers.KITCHEN_FORK, new Properties().attributes(SwordItem.createAttributes(ModToolTiers.KITCHEN_FORK, 0, -2.3F)))
   );
   public static final DeferredItem<Item> MACHETE = WEAPONS.register(
      "machete", () -> new SwordItem(ModToolTiers.MACHETE, new Properties().attributes(SwordItem.createAttributes(ModToolTiers.MACHETE, 0, -2.5F)))
   );
   public static final DeferredItem<Item> BONE_DAGGER = WEAPONS.register(
      "bone_dagger", () -> new SwordItem(ModToolTiers.BONE_DAGGER, new Properties().attributes(SwordItem.createAttributes(ModToolTiers.BONE_DAGGER, 0, -2.0F)))
   );
   public static final DeferredItem<Item> BOW_SAW = WEAPONS.register(
      "bow_saw", () -> new ModAxeItem(ModToolTiers.BOW_SAW, new Properties().attributes(AxeItem.createAttributes(ModToolTiers.BOW_SAW, 0.0F, -2.6F)))
   );
   public static final DeferredItem<Item> FARM_FORK = WEAPONS.register(
      "farm_fork", () -> new SwordItem(ModToolTiers.FARM_FORK, new Properties().attributes(SwordItem.createAttributes(ModToolTiers.FARM_FORK, 0, -3.2F)))
   );
   public static final DeferredItem<Item> SHORT_AXE = WEAPONS.register(
      "short_axe",
      () -> new ThrowableAxeItem(ModToolTiers.SHORT_AXE, new Properties().attributes(AxeItem.createAttributes(ModToolTiers.SHORT_AXE, 0.0F, -2.2F)))
   );
   public static final DeferredItem<Item> CROWBAR = WEAPONS.register(
      "crowbar", () -> new CrowbarItem(ModToolTiers.CROWBAR, new Properties().attributes(SwordItem.createAttributes(ModToolTiers.CROWBAR, 0, -2.6F)))
   );
   public static final DeferredItem<Item> STOP_SIGN = WEAPONS.register(
      "stop_sign", () -> new SwordItem(ModToolTiers.STOP_SIGN, new Properties().attributes(SwordItem.createAttributes(ModToolTiers.STOP_SIGN, 0, -3.3F)))
   );
   public static final DeferredItem<Item> STOP_SIGN_HEAD = WEAPONS.register(
      "stop_sign_head",
      () -> new SwordItem(ModToolTiers.STOP_SIGN_HEAD, new Properties().attributes(SwordItem.createAttributes(ModToolTiers.STOP_SIGN_HEAD, 0, -2.6F)))
   );
   public static final DeferredItem<Item> WRENCH = WEAPONS.register(
      "wrench", () -> new SwordItem(ModToolTiers.WRENCH, new Properties().attributes(SwordItem.createAttributes(ModToolTiers.WRENCH, 0, -2.2F)))
   );
   public static final DeferredItem<Item> F_TYPE_WRENCH = WEAPONS.register(
      "f_type_wrench",
      () -> new SwordItem(ModToolTiers.F_TYPE_WRENCH, new Properties().attributes(SwordItem.createAttributes(ModToolTiers.F_TYPE_WRENCH, 0, -2.2F)))
   );
   public static final DeferredItem<Item> ROLLING_PIN = WEAPONS.register(
      "rolling_pin", () -> new SwordItem(ModToolTiers.ROLLING_PIN, new Properties().attributes(SwordItem.createAttributes(ModToolTiers.ROLLING_PIN, 0, -2.5F)))
   );
   public static final DeferredItem<Item> OAK_SPEAR = WEAPONS.register(
      "oak_spear", () -> new SwordItem(ModToolTiers.WOODEN_SPEAR, new Properties().attributes(SwordItem.createAttributes(ModToolTiers.WOODEN_SPEAR, 0, -3.2F)))
   );
   public static final DeferredItem<Item> SPRUCE_SPEAR = WEAPONS.register(
      "spruce_spear",
      () -> new SwordItem(ModToolTiers.WOODEN_SPEAR, new Properties().attributes(SwordItem.createAttributes(ModToolTiers.WOODEN_SPEAR, 0, -3.2F)))
   );
   public static final DeferredItem<Item> BIRCH_SPEAR = WEAPONS.register(
      "birch_spear",
      () -> new SwordItem(ModToolTiers.WOODEN_SPEAR, new Properties().attributes(SwordItem.createAttributes(ModToolTiers.WOODEN_SPEAR, 0, -3.2F)))
   );
   public static final DeferredItem<Item> BAMBOO_SPEAR = WEAPONS.register(
      "bamboo_spear",
      () -> new SwordItem(ModToolTiers.WOODEN_SPEAR, new Properties().attributes(SwordItem.createAttributes(ModToolTiers.WOODEN_SPEAR, 0, -3.2F)))
   );
   public static final DeferredItem<Item> CHERRY_SPEAR = WEAPONS.register(
      "cherry_spear",
      () -> new SwordItem(ModToolTiers.WOODEN_SPEAR, new Properties().attributes(SwordItem.createAttributes(ModToolTiers.WOODEN_SPEAR, 0, -3.2F)))
   );
   public static final DeferredItem<Item> JUNGLE_SPEAR = WEAPONS.register(
      "jungle_spear",
      () -> new SwordItem(ModToolTiers.WOODEN_SPEAR, new Properties().attributes(SwordItem.createAttributes(ModToolTiers.WOODEN_SPEAR, 0, -3.2F)))
   );
   public static final DeferredItem<Item> ACACIA_SPEAR = WEAPONS.register(
      "acacia_spear",
      () -> new SwordItem(ModToolTiers.WOODEN_SPEAR, new Properties().attributes(SwordItem.createAttributes(ModToolTiers.WOODEN_SPEAR, 0, -3.2F)))
   );
   public static final DeferredItem<Item> DARK_OAK_SPEAR = WEAPONS.register(
      "dark_oak_spear",
      () -> new SwordItem(ModToolTiers.WOODEN_SPEAR, new Properties().attributes(SwordItem.createAttributes(ModToolTiers.WOODEN_SPEAR, 0, -3.2F)))
   );
   public static final DeferredItem<Item> MANGROVE_SPEAR = WEAPONS.register(
      "mangrove_spear",
      () -> new SwordItem(ModToolTiers.WOODEN_SPEAR, new Properties().attributes(SwordItem.createAttributes(ModToolTiers.WOODEN_SPEAR, 0, -3.2F)))
   );
   public static final DeferredItem<Item> OAK_SPEAR_WITH_STONE = WEAPONS.register(
      "oak_spear_with_stone",
      () -> new SwordItem(
         ModToolTiers.WOODEN_SPEAR_WITH_STONE, new Properties().attributes(SwordItem.createAttributes(ModToolTiers.WOODEN_SPEAR_WITH_STONE, 0, -3.2F))
      )
   );
   public static final DeferredItem<Item> SPRUCE_SPEAR_WITH_STONE = WEAPONS.register(
      "spruce_spear_with_stone",
      () -> new SwordItem(
         ModToolTiers.WOODEN_SPEAR_WITH_STONE, new Properties().attributes(SwordItem.createAttributes(ModToolTiers.WOODEN_SPEAR_WITH_STONE, 0, -3.2F))
      )
   );
   public static final DeferredItem<Item> BIRCH_SPEAR_WITH_STONE = WEAPONS.register(
      "birch_spear_with_stone",
      () -> new SwordItem(
         ModToolTiers.WOODEN_SPEAR_WITH_STONE, new Properties().attributes(SwordItem.createAttributes(ModToolTiers.WOODEN_SPEAR_WITH_STONE, 0, -3.2F))
      )
   );
   public static final DeferredItem<Item> BAMBOO_SPEAR_WITH_STONE = WEAPONS.register(
      "bamboo_spear_with_stone",
      () -> new SwordItem(
         ModToolTiers.WOODEN_SPEAR_WITH_STONE, new Properties().attributes(SwordItem.createAttributes(ModToolTiers.WOODEN_SPEAR_WITH_STONE, 0, -3.2F))
      )
   );
   public static final DeferredItem<Item> CHERRY_SPEAR_WITH_STONE = WEAPONS.register(
      "cherry_spear_with_stone",
      () -> new SwordItem(
         ModToolTiers.WOODEN_SPEAR_WITH_STONE, new Properties().attributes(SwordItem.createAttributes(ModToolTiers.WOODEN_SPEAR_WITH_STONE, 0, -3.2F))
      )
   );
   public static final DeferredItem<Item> JUNGLE_SPEAR_WITH_STONE = WEAPONS.register(
      "jungle_spear_with_stone",
      () -> new SwordItem(
         ModToolTiers.WOODEN_SPEAR_WITH_STONE, new Properties().attributes(SwordItem.createAttributes(ModToolTiers.WOODEN_SPEAR_WITH_STONE, 0, -3.2F))
      )
   );
   public static final DeferredItem<Item> ACACIA_SPEAR_WITH_STONE = WEAPONS.register(
      "acacia_spear_with_stone",
      () -> new SwordItem(
         ModToolTiers.WOODEN_SPEAR_WITH_STONE, new Properties().attributes(SwordItem.createAttributes(ModToolTiers.WOODEN_SPEAR_WITH_STONE, 0, -3.2F))
      )
   );
   public static final DeferredItem<Item> DARK_OAK_SPEAR_WITH_STONE = WEAPONS.register(
      "dark_oak_spear_with_stone",
      () -> new SwordItem(
         ModToolTiers.WOODEN_SPEAR_WITH_STONE, new Properties().attributes(SwordItem.createAttributes(ModToolTiers.WOODEN_SPEAR_WITH_STONE, 0, -3.2F))
      )
   );
   public static final DeferredItem<Item> MANGROVE_SPEAR_WITH_STONE = WEAPONS.register(
      "mangrove_spear_with_stone",
      () -> new SwordItem(
         ModToolTiers.WOODEN_SPEAR_WITH_STONE, new Properties().attributes(SwordItem.createAttributes(ModToolTiers.WOODEN_SPEAR_WITH_STONE, 0, -3.2F))
      )
   );
   public static final DeferredItem<Item> HEAVY_SHOVEL = WEAPONS.register(
      "heavy_shovel",
      () -> new ModShovelItem(ModToolTiers.HEAVY_SHOVEL, new Properties().attributes(ShovelItem.createAttributes(ModToolTiers.HEAVY_SHOVEL, 0.0F, -3.1F)))
   );
   public static final DeferredItem<Item> LONGSWORD = WEAPONS.register(
      "longsword", () -> new SwordItem(ModToolTiers.LONGSWORD, new Properties().attributes(SwordItem.createAttributes(ModToolTiers.LONGSWORD, 0, -2.9F)))
   );
   public static final DeferredItem<Item> SPIKED_MACE = WEAPONS.register(
      "spiked_mace", () -> new SwordItem(ModToolTiers.SPIKED_MACE, new Properties().attributes(SwordItem.createAttributes(ModToolTiers.SPIKED_MACE, 0, -3.0F)))
   );
   public static final DeferredItem<Item> LONG_METAL_PIPE = WEAPONS.register(
      "long_metal_pipe",
      () -> new SwordItem(ModToolTiers.LONG_METAL_PIPE, new Properties().attributes(SwordItem.createAttributes(ModToolTiers.LONG_METAL_PIPE, 0, -3.5F)))
   );
   public static final DeferredItem<Item> HOOLIGAN_TOOL = WEAPONS.register(
      "hooligan_tool",
      () -> new SwordItem(ModToolTiers.HOOLIGAN_TOOL, new Properties().attributes(SwordItem.createAttributes(ModToolTiers.HOOLIGAN_TOOL, 0, -2.6F)))
   );
   public static final DeferredItem<Item> SAPPER_SHOVEL = WEAPONS.register(
      "sapper_shovel",
      () -> new ModShovelItem(ModToolTiers.SAPPER_SHOVEL, new Properties().attributes(ShovelItem.createAttributes(ModToolTiers.SAPPER_SHOVEL, 0.0F, -2.3F)))
   );

   public static void register(IEventBus eventBus) {
      WEAPONS.register(eventBus);
   }
}
