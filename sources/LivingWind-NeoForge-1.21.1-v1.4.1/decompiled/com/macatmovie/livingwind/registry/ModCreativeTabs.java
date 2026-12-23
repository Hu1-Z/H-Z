package com.macatmovie.livingwind.registry;

import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.level.ItemLike;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;

public final class ModCreativeTabs {
   private ModCreativeTabs() {
   }

   public static void onBuildCreativeTab(BuildCreativeModeTabContentsEvent event) {
      if (event.getTabKey() == CreativeModeTabs.REDSTONE_BLOCKS) {
         event.accept((ItemLike)ModItems.WIND_VANE.get());
         event.accept((ItemLike)ModItems.REDSTONE_WIND_VANE.get());
         event.accept((ItemLike)ModItems.WINDMILL.get());
         event.accept((ItemLike)ModItems.REDSTONE_WINDMILL.get());
      }
   }
}
