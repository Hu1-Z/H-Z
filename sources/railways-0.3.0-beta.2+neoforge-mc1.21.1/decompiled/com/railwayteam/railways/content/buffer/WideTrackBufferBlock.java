package com.railwayteam.railways.content.buffer;

import com.mojang.serialization.MapCodec;
import com.railwayteam.railways.registry.CRBlockEntities;
import javax.annotation.ParametersAreNonnullByDefault;
import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public class WideTrackBufferBlock extends TrackBufferBlock<TrackBufferBlockEntity> {
   public static final MapCodec<WideTrackBufferBlock> CODEC = simpleCodec(WideTrackBufferBlock::new);

   protected MapCodec<? extends WideTrackBufferBlock> codec() {
      return CODEC;
   }

   public WideTrackBufferBlock(Properties pProperties) {
      super(pProperties);
   }

   @Override
   public Class<TrackBufferBlockEntity> getBlockEntityClass() {
      return TrackBufferBlockEntity.class;
   }

   @Override
   public BlockEntityType<? extends TrackBufferBlockEntity> getBlockEntityType() {
      return (BlockEntityType<? extends TrackBufferBlockEntity>)CRBlockEntities.TRACK_BUFFER.get();
   }

   @Override
   protected BlockState getCycledStyle(BlockState originalState, Direction targetedFace) {
      return originalState;
   }
}
