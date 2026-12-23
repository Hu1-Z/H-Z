package com.tryken.trydeas_meleez.block.entity;

import com.tryken.trydeas_meleez.block.ModBlocks;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.BlockEntityType.Builder;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModBlockEntities {
   public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, "trydeas_meleez");
   public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<InventorTableEntity>> INVENTOR_TABLE_ENTITY = BLOCK_ENTITIES.register(
      "inventor_table_entity", () -> Builder.of(InventorTableEntity::new, new Block[]{(Block)ModBlocks.INVENTOR_TABLE.get()}).build(null)
   );

   public static void register(IEventBus eventBus) {
      BLOCK_ENTITIES.register(eventBus);
   }
}
