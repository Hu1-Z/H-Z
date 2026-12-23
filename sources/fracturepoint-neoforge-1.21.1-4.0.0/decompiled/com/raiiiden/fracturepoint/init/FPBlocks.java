package com.raiiiden.fracturepoint.init;

import com.raiiiden.fracturepoint.workstation.WorkstationBlock;
import com.raiiiden.fracturepoint.workstation.WorkstationBlockEntity;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.BlockEntityType.Builder;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class FPBlocks {
   public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(BuiltInRegistries.BLOCK, "fracturepoint");
   public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES = DeferredRegister.create(BuiltInRegistries.BLOCK_ENTITY_TYPE, "fracturepoint");
   public static final DeferredHolder<Block, Block> INDUSTRIAL_PRESS = workstation("industrial_press", WorkstationBlock.WorkstationKind.INDUSTRIAL_PRESS);
   public static final DeferredHolder<Block, Block> BALLISTICS_BENCH = workstation("ballistics_bench", WorkstationBlock.WorkstationKind.BALLISTICS_BENCH);
   public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<WorkstationBlockEntity>> INDUSTRIAL_PRESS_ENTITY = BLOCK_ENTITIES.register(
      "industrial_press",
      () -> Builder.of(
            (pos, state) -> new WorkstationBlockEntity(WorkstationBlock.WorkstationKind.INDUSTRIAL_PRESS, pos, state),
            new Block[]{(Block)INDUSTRIAL_PRESS.get()}
         )
         .build(null)
   );
   public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<WorkstationBlockEntity>> BALLISTICS_BENCH_ENTITY = BLOCK_ENTITIES.register(
      "ballistics_bench",
      () -> Builder.of(
            (pos, state) -> new WorkstationBlockEntity(WorkstationBlock.WorkstationKind.BALLISTICS_BENCH, pos, state),
            new Block[]{(Block)BALLISTICS_BENCH.get()}
         )
         .build(null)
   );

   private FPBlocks() {
   }

   private static DeferredHolder<Block, Block> workstation(String name, WorkstationBlock.WorkstationKind kind) {
      return BLOCKS.register(
         name,
         () -> new WorkstationBlock(
            kind,
            Properties.of()
               .mapColor(MapColor.METAL)
               .strength(3.5F)
               .requiresCorrectToolForDrops()
               .lightLevel(state -> state.getValue(WorkstationBlock.LIT) ? 8 : 0)
               .sound(SoundType.METAL)
               .noOcclusion()
         )
      );
   }

   public static BlockEntityType<WorkstationBlockEntity> typeFor(WorkstationBlock.WorkstationKind kind) {
      return switch (kind) {
         case INDUSTRIAL_PRESS -> (BlockEntityType)INDUSTRIAL_PRESS_ENTITY.get();
         case BALLISTICS_BENCH -> (BlockEntityType)BALLISTICS_BENCH_ENTITY.get();
      };
   }
}
