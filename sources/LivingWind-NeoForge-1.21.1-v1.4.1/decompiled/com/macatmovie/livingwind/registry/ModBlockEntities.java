package com.macatmovie.livingwind.registry;

import com.macatmovie.livingwind.block.entity.WindVaneBlockEntity;
import com.macatmovie.livingwind.block.entity.WindmillBlockEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.BlockEntityType.Builder;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModBlockEntities {
   private static final DeferredRegister<BlockEntityType<?>> TYPES = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, "livingwind");
   public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<WindVaneBlockEntity>> WIND_VANE = TYPES.register(
      "wind_vane",
      () -> Builder.of(
            WindVaneBlockEntity::new,
            new Block[]{(Block)ModBlocks.WIND_VANE.get(), (Block)ModBlocks.BIRD_WIND_VANE.get(), (Block)ModBlocks.REDSTONE_WIND_VANE.get()}
         )
         .build(null)
   );
   public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<WindmillBlockEntity>> WINDMILL = TYPES.register(
      "windmill",
      () -> Builder.of(WindmillBlockEntity::new, new Block[]{(Block)ModBlocks.WINDMILL.get(), (Block)ModBlocks.REDSTONE_WINDMILL.get()}).build(null)
   );

   private ModBlockEntities() {
   }

   public static void register(IEventBus bus) {
      TYPES.register(bus);
   }
}
