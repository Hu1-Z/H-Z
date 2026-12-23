package com.github.talrey.createdeco.blocks;

import com.github.talrey.createdeco.BlockRegistry;
import com.simibubi.create.content.decoration.placard.PlacardBlock;
import com.simibubi.create.content.decoration.placard.PlacardBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;

public class DyedPlacardBlock extends PlacardBlock {
   public DyedPlacardBlock(Properties props) {
      super(props);
   }

   public BlockEntityType<? extends PlacardBlockEntity> getBlockEntityType() {
      return (BlockEntityType<? extends PlacardBlockEntity>)BlockRegistry.PLACARD_ENTITIES.get();
   }

   public static class Entity extends PlacardBlockEntity {
      public Entity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
         super(type, pos, state);
      }
   }
}
