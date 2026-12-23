package com.tryken.trydeas_meleez.creativemodetab;

import com.tryken.trydeas_meleez.block.ModBlocks;
import com.tryken.trydeas_meleez.item.ModItems;
import com.tryken.trydeas_meleez.weapon.ModWeapons;
import com.tryken.trydeas_meleez.weapon.ModWeaponsGeckolib;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModCreativeModeTabs {
   public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, "trydeas_meleez");
   public static final DeferredHolder<CreativeModeTab, CreativeModeTab> TRYDEAS_MELEEZ_TAB = CREATIVE_MODE_TABS.register(
      "trydeas_meleez_tab",
      () -> CreativeModeTab.builder()
         .icon(() -> new ItemStack((ItemLike)ModWeapons.METAL_PIPE.get()))
         .title(Component.translatable("creativetab.trydeas_meleez_tab"))
         .displayItems((params, output) -> {
            output.accept((ItemLike)ModWeapons.BASEBALL_BAT.get());
            output.accept((ItemLike)ModWeapons.SPIKE_BASEBALL_BAT.get());
            output.accept((ItemLike)ModWeapons.ALLOY_STEEL_BAT.get());
            output.accept((ItemLike)ModWeapons.GOLF_CLUB.get());
            output.accept((ItemLike)ModWeaponsGeckolib.HOCKEY_STICK.get());
            output.accept((ItemLike)ModWeapons.PLANK.get());
            output.accept((ItemLike)ModWeapons.PLANK_WITH_NAILS.get());
            output.accept((ItemLike)ModWeaponsGeckolib.MACUAHUITL.get());
            output.accept((ItemLike)ModWeapons.SPIKED_MACE.get());
            output.accept((ItemLike)ModWeapons.ROLLING_PIN.get());
            output.accept((ItemLike)ModWeapons.TABLE_KNIFE.get());
            output.accept((ItemLike)ModWeapons.BONE_DAGGER.get());
            output.accept((ItemLike)ModWeapons.KNIFE.get());
            output.accept((ItemLike)ModWeaponsGeckolib.KA_BAR.get());
            output.accept((ItemLike)ModWeaponsGeckolib.FIRST_BLOOD.get());
            output.accept((ItemLike)ModWeaponsGeckolib.FIRST_BLOOD_2.get());
            output.accept((ItemLike)ModWeaponsGeckolib.TACTICAL_KAMA.get());
            output.accept((ItemLike)ModWeaponsGeckolib.BUTCHER_KNIFE.get());
            output.accept((ItemLike)ModWeapons.KITCHEN_FORK.get());
            output.accept((ItemLike)ModWeaponsGeckolib.LUMBERJACK_AXE.get());
            output.accept((ItemLike)ModWeaponsGeckolib.TOMAHAWK.get());
            output.accept((ItemLike)ModWeaponsGeckolib.FIREFIGHTER_AXE.get());
            output.accept((ItemLike)ModWeapons.SHORT_AXE.get());
            output.accept((ItemLike)ModWeaponsGeckolib.SAW.get());
            output.accept((ItemLike)ModWeaponsGeckolib.TACTICAL_SHOVEL.get());
            output.accept((ItemLike)ModWeapons.HEAVY_SHOVEL.get());
            output.accept((ItemLike)ModWeapons.SAPPER_SHOVEL.get());
            output.accept((ItemLike)ModWeapons.BOW_SAW.get());
            output.accept((ItemLike)ModWeaponsGeckolib.HANDSAW.get());
            output.accept((ItemLike)ModWeapons.MACHETE.get());
            output.accept((ItemLike)ModWeaponsGeckolib.KUKRI.get());
            output.accept((ItemLike)ModWeaponsGeckolib.KATANA.get());
            output.accept((ItemLike)ModWeapons.LONGSWORD.get());
            output.accept((ItemLike)ModWeaponsGeckolib.SCYTHE.get());
            output.accept((ItemLike)ModWeaponsGeckolib.IMPROVISED_HALBERD.get());
            output.accept((ItemLike)ModWeapons.WRENCH.get());
            output.accept((ItemLike)ModWeapons.F_TYPE_WRENCH.get());
            output.accept((ItemLike)ModWeapons.CROWBAR.get());
            output.accept((ItemLike)ModWeapons.HOOLIGAN_TOOL.get());
            output.accept((ItemLike)ModWeapons.HAMMER.get());
            output.accept((ItemLike)ModWeapons.SLEDGE_HAMMER.get());
            output.accept((ItemLike)ModWeapons.METAL_PIPE.get());
            output.accept((ItemLike)ModWeapons.LONG_METAL_PIPE.get());
            output.accept((ItemLike)ModWeapons.STOP_SIGN.get());
            output.accept((ItemLike)ModWeapons.FARM_FORK.get());
            output.accept((ItemLike)ModWeapons.OAK_SPEAR.get());
            output.accept((ItemLike)ModWeapons.OAK_SPEAR_WITH_STONE.get());
            output.accept((ItemLike)ModWeapons.SPRUCE_SPEAR.get());
            output.accept((ItemLike)ModWeapons.SPRUCE_SPEAR_WITH_STONE.get());
            output.accept((ItemLike)ModWeapons.BIRCH_SPEAR.get());
            output.accept((ItemLike)ModWeapons.BIRCH_SPEAR_WITH_STONE.get());
            output.accept((ItemLike)ModWeapons.JUNGLE_SPEAR.get());
            output.accept((ItemLike)ModWeapons.JUNGLE_SPEAR_WITH_STONE.get());
            output.accept((ItemLike)ModWeapons.ACACIA_SPEAR.get());
            output.accept((ItemLike)ModWeapons.ACACIA_SPEAR_WITH_STONE.get());
            output.accept((ItemLike)ModWeapons.DARK_OAK_SPEAR.get());
            output.accept((ItemLike)ModWeapons.DARK_OAK_SPEAR_WITH_STONE.get());
            output.accept((ItemLike)ModWeapons.MANGROVE_SPEAR.get());
            output.accept((ItemLike)ModWeapons.MANGROVE_SPEAR_WITH_STONE.get());
            output.accept((ItemLike)ModWeapons.CHERRY_SPEAR.get());
            output.accept((ItemLike)ModWeapons.CHERRY_SPEAR_WITH_STONE.get());
            output.accept((ItemLike)ModWeapons.BAMBOO_SPEAR.get());
            output.accept((ItemLike)ModWeapons.BAMBOO_SPEAR_WITH_STONE.get());
            output.accept((ItemLike)ModWeapons.STOP_SIGN_HEAD.get());
            output.accept((ItemLike)ModItems.WEAPON_BOX.get());
            output.accept((ItemLike)ModItems.CHROMITE.get());
            output.accept((ItemLike)ModItems.REFINED_CHROMITE.get());
            output.accept((ItemLike)ModItems.CHROME.get());
            output.accept((ItemLike)ModItems.RAW_ALLOY_STEEL.get());
            output.accept((ItemLike)ModItems.ALLOY_STEEL_INGOT.get());
            output.accept((ItemLike)ModBlocks.ALLOY_STEEL_BLOCK.get());
            output.accept((ItemLike)ModBlocks.INVENTOR_TABLE_ITEM.get());
            output.accept((ItemLike)ModBlocks.PRIED_IRON_DOOR_ITEM.get());
            output.accept((ItemLike)ModBlocks.PRIED_IRON_TRAPDOOR_ITEM.get());
         })
         .build()
   );

   public static void register(IEventBus eventBus) {
      CREATIVE_MODE_TABS.register(eventBus);
   }
}
