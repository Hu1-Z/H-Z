package dev.lopyluna.dndesires.register;

import com.simibubi.create.AllCreativeModeTabs;
import com.tterrag.registrate.util.entry.RegistryEntry;
import dev.lopyluna.dndesires.DnDesires;
import dev.lopyluna.dndesires.content.items.packages.BurstPackageItem;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.CreativeModeTab.TabVisibility;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.DeferredHolder;

public class DesiresCreativeTabs {
   public static final DeferredHolder<CreativeModeTab, CreativeModeTab> BASE_TAB = DnDesires.REGISTER
      .creativeTab()
      .register(
         "base_tab",
         () -> CreativeModeTab.builder()
            .title(Component.translatableWithFallback("itemGroup.dndesires.base", "DnDesires"))
            .withTabsBefore(new ResourceKey[]{AllCreativeModeTabs.PALETTES_CREATIVE_TAB.getKey()})
            .icon(DesiresBlocks.HYDRAULIC_PRESS::asStack)
            .build()
      );

   public static void register() {
   }

   public static void addCreative(BuildCreativeModeTabContentsEvent event) {
      if (event.getTabKey().equals(BASE_TAB.getKey())) {
         for (RegistryEntry<Item, Item> entry : DnDesires.REG.getAll(Registries.ITEM)) {
            if (entry.get() instanceof BurstPackageItem item) {
               event.remove(item.getDefaultInstance(), TabVisibility.PARENT_AND_SEARCH_TABS);
            }
         }
      }
   }
}
