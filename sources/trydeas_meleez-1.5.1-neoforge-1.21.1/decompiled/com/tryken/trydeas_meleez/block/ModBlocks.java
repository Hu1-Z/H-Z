package com.tryken.trydeas_meleez.block;

import com.tryken.trydeas_meleez.item.ModItems;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.level.block.Block;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredRegister.Blocks;
import net.neoforged.neoforge.registries.DeferredRegister.Items;

public class ModBlocks {
   public static final Blocks BLOCKS = DeferredRegister.createBlocks("trydeas_meleez");
   public static final Items ITEMS = ModItems.ITEMS;
   public static final DeferredBlock<Block> ALLOY_STEEL_BLOCK = BLOCKS.register("alloy_steel_block", AlloySteelBlock::new);
   public static final DeferredItem<Item> ALLOY_STEEL_BLOCK_ITEM = ITEMS.register(
      "alloy_steel_block", () -> new BlockItem((Block)ALLOY_STEEL_BLOCK.get(), new Properties())
   );
   public static final DeferredBlock<Block> INVENTOR_TABLE = BLOCKS.register("inventor_table", InventorTable::new);
   public static final DeferredItem<Item> INVENTOR_TABLE_ITEM = ITEMS.register(
      "inventor_table", () -> new BlockItem((Block)INVENTOR_TABLE.get(), new Properties())
   );
   public static final DeferredBlock<Block> PRIED_IRON_DOOR = BLOCKS.register("pried_iron_door", () -> new PriedIronDoorBlock());
   public static final DeferredItem<Item> PRIED_IRON_DOOR_ITEM = ITEMS.register(
      "pried_iron_door", () -> new BlockItem((Block)PRIED_IRON_DOOR.get(), new Properties())
   );
   public static final DeferredBlock<Block> PRIED_IRON_TRAPDOOR = BLOCKS.register("pried_iron_trapdoor", () -> new PriedIronTrapDoorBlock());
   public static final DeferredItem<Item> PRIED_IRON_TRAPDOOR_ITEM = ITEMS.register(
      "pried_iron_trapdoor", () -> new BlockItem((Block)PRIED_IRON_TRAPDOOR.get(), new Properties())
   );

   public static void register(IEventBus eventBus) {
      BLOCKS.register(eventBus);
   }
}
