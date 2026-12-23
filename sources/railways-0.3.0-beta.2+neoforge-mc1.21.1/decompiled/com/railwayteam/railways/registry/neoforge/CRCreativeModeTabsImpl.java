package com.railwayteam.railways.registry.neoforge;

import com.railwayteam.railways.registry.CRBlocks;
import com.railwayteam.railways.registry.CRCreativeModeTabs;
import com.railwayteam.railways.registry.CRItems;
import com.railwayteam.railways.registry.CRPalettes;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.DyeColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class CRCreativeModeTabsImpl {
   private static final DeferredRegister<CreativeModeTab> TAB_REGISTER = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, "railways");
   public static final DeferredHolder<CreativeModeTab, CreativeModeTab> MAIN_TAB = TAB_REGISTER.register(
      "main",
      () -> CreativeModeTab.builder()
         .title(Component.translatable("itemGroup.railways"))
         .withTabsBefore(new ResourceKey[]{CreativeModeTabs.SPAWN_EGGS})
         .icon(() -> CRItems.ITEM_CONDUCTOR_CAP.get(DyeColor.BLUE).asStack())
         .displayItems(new CRCreativeModeTabs.RegistrateDisplayItemsGenerator(CRCreativeModeTabs.Tabs.MAIN))
         .build()
   );
   public static final DeferredHolder<CreativeModeTab, CreativeModeTab> TRACKS_TAB = TAB_REGISTER.register(
      "tracks",
      () -> CreativeModeTab.builder()
         .title(Component.translatable("itemGroup.railways_tracks"))
         .withTabsBefore(new ResourceKey[]{MAIN_TAB.getKey()})
         .icon(CRBlocks.DARK_OAK_TRACK::asStack)
         .displayItems(new CRCreativeModeTabs.RegistrateDisplayItemsGenerator(CRCreativeModeTabs.Tabs.TRACK))
         .build()
   );
   public static final DeferredHolder<CreativeModeTab, CreativeModeTab> PALETTES_TAB = TAB_REGISTER.register(
      "palettes",
      () -> CreativeModeTab.builder()
         .title(Component.translatable("itemGroup.railways_palettes"))
         .withTabsBefore(new ResourceKey[]{TRACKS_TAB.getKey()})
         .icon(() -> CRPalettes.Styles.BOILER.get(DyeColor.RED).asStack())
         .displayItems(new CRCreativeModeTabs.RegistrateDisplayItemsGenerator(CRCreativeModeTabs.Tabs.PALETTES))
         .build()
   );

   public static void register(IEventBus modEventBus) {
      TAB_REGISTER.register(modEventBus);
   }

   public static ResourceKey<CreativeModeTab> getBaseTabKey() {
      return MAIN_TAB.getKey();
   }

   public static ResourceKey<CreativeModeTab> getTracksTabKey() {
      return TRACKS_TAB.getKey();
   }

   public static ResourceKey<CreativeModeTab> getPalettesTabKey() {
      return PALETTES_TAB.getKey();
   }
}
