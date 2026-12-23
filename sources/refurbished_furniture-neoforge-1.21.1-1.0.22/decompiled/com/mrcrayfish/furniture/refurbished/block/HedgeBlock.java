package com.mrcrayfish.furniture.refurbished.block;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.mrcrayfish.furniture.refurbished.data.tag.BlockTagSupplier;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CrossCollisionBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.pathfinder.PathComputationType;

public class HedgeBlock extends CrossCollisionBlock implements BlockTagSupplier {
   private static final MapCodec<HedgeBlock> CODEC = RecordCodecBuilder.mapCodec(
      builder -> builder.group(LeafType.CODEC.fieldOf("leaf_type").forGetter(block -> block.type), propertiesCodec()).apply(builder, HedgeBlock::new)
   );
   private final LeafType type;

   public HedgeBlock(LeafType type, Properties properties) {
      super(4.0F, 4.0F, 16.0F, 16.0F, 24.0F, properties);
      this.registerDefaultState(
         (BlockState)((BlockState)((BlockState)((BlockState)((BlockState)((BlockState)this.getStateDefinition().any()).setValue(NORTH, false))
                     .setValue(EAST, false))
                  .setValue(SOUTH, false))
               .setValue(WEST, false))
            .setValue(WATERLOGGED, false)
      );
      this.type = type;
   }

   public LeafType getLeafType() {
      return this.type;
   }

   protected MapCodec<HedgeBlock> codec() {
      return CODEC;
   }

   public BlockState updateShape(BlockState state, Direction direction, BlockState newState, LevelAccessor level, BlockPos pos, BlockPos newPos) {
      return this.getHedgeState(state, level, pos);
   }

   public BlockState getStateForPlacement(BlockPlaceContext context) {
      return this.getHedgeState(this.defaultBlockState(), context.getLevel(), context.getClickedPos());
   }

   private BlockState getHedgeState(BlockState state, LevelAccessor level, BlockPos pos) {
      FluidState fluid = level.getFluidState(pos);
      boolean north = this.canConnectToFace(level, pos, Direction.NORTH);
      boolean east = this.canConnectToFace(level, pos, Direction.EAST);
      boolean south = this.canConnectToFace(level, pos, Direction.SOUTH);
      boolean west = this.canConnectToFace(level, pos, Direction.WEST);
      return (BlockState)((BlockState)((BlockState)((BlockState)((BlockState)state.setValue(NORTH, north)).setValue(EAST, east)).setValue(SOUTH, south))
            .setValue(WEST, west))
         .setValue(WATERLOGGED, fluid.getType() == Fluids.WATER);
   }

   private boolean canConnectToFace(LevelAccessor level, BlockPos pos, Direction direction) {
      pos = pos.relative(direction);
      BlockState state = level.getBlockState(pos);
      return !isExceptionForConnection(state) && state.isFaceSturdy(level, pos, direction.getOpposite())
         || state.getBlock() instanceof HedgeBlock
         || state.getBlock() instanceof LeavesBlock;
   }

   protected boolean isPathfindable(BlockState state, PathComputationType type) {
      return false;
   }

   @Deprecated
   public int getLightBlock(BlockState state, BlockGetter worldIn, BlockPos pos) {
      return 1;
   }

   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      builder.add(new Property[]{NORTH, EAST, WEST, SOUTH, WATERLOGGED});
   }

   @Override
   public List<TagKey<Block>> getTags() {
      return List.of(BlockTags.MINEABLE_WITH_HOE);
   }
}
