package com.macatmovie.livingwind.registry;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.level.block.Block;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModItems {
   private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(Registries.ITEM, "livingwind");
   public static final DeferredHolder<Item, BlockItem> WIND_VANE = ITEMS.register(
      "wind_vane", () -> new BlockItem((Block)ModBlocks.WIND_VANE.get(), new Properties())
   );
   public static final DeferredHolder<Item, BlockItem> BIRD_WIND_VANE = ITEMS.register(
      "bird_wind_vane", () -> new BlockItem((Block)ModBlocks.BIRD_WIND_VANE.get(), new Properties())
   );
   public static final DeferredHolder<Item, BlockItem> REDSTONE_WIND_VANE = ITEMS.register(
      "redstone_wind_vane", () -> new BlockItem((Block)ModBlocks.REDSTONE_WIND_VANE.get(), new Properties())
   );
   public static final DeferredHolder<Item, BlockItem> WINDMILL = ITEMS.register(
      "windmill", () -> new BlockItem((Block)ModBlocks.WINDMILL.get(), new Properties())
   );
   public static final DeferredHolder<Item, BlockItem> REDSTONE_WINDMILL = ITEMS.register(
      "redstone_windmill", () -> new BlockItem((Block)ModBlocks.REDSTONE_WINDMILL.get(), new Properties())
   );

   private ModItems() {
   }

   public static void register(IEventBus bus) {
      ITEMS.register(bus);
   }
}
