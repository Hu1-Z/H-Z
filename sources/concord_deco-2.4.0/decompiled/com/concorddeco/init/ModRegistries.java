package com.concorddeco.init;

import com.concorddeco.platform.Registrar;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;

public final class ModRegistries {
   public static final Registrar<Block> BLOCKS = Registrar.of(Registries.BLOCK);
   public static final Registrar<Item> ITEMS = Registrar.of(Registries.ITEM);
   public static final Registrar<BlockEntityType<?>> BLOCK_ENTITIES = Registrar.of(Registries.BLOCK_ENTITY_TYPE);

   private ModRegistries() {
   }

   public static void register(IEventBus modEventBus) {
      ModBlocks.bootstrap();
      ModBlockEntities.bootstrap();
      ModItems.bootstrap();
      BLOCKS.attach(modEventBus);
      ITEMS.attach(modEventBus);
      BLOCK_ENTITIES.attach(modEventBus);
   }
}
