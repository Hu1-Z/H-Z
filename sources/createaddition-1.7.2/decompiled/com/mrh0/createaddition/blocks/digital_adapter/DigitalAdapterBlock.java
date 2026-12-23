package com.mrh0.createaddition.blocks.digital_adapter;

import com.mrh0.createaddition.index.CABlockEntities;
import com.simibubi.create.content.equipment.wrench.IWrenchable;
import com.simibubi.create.foundation.block.IBE;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;

public class DigitalAdapterBlock extends Block implements IBE<DigitalAdapterBlockEntity>, IWrenchable {
   public DigitalAdapterBlock(Properties props) {
      super(props);
   }

   public Class<DigitalAdapterBlockEntity> getBlockEntityClass() {
      return DigitalAdapterBlockEntity.class;
   }

   public BlockEntityType<? extends DigitalAdapterBlockEntity> getBlockEntityType() {
      return (BlockEntityType<? extends DigitalAdapterBlockEntity>)CABlockEntities.DIGITAL_ADAPTER.get();
   }

   public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
      return CABlockEntities.DIGITAL_ADAPTER.create(pos, state);
   }
}
