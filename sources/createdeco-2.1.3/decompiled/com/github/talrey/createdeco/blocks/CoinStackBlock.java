package com.github.talrey.createdeco.blocks;

import com.github.talrey.createdeco.ItemRegistry;
import com.simibubi.create.foundation.block.ProperWaterloggedBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

public class CoinStackBlock extends Block implements ProperWaterloggedBlock {
   public final String material;
   private static final VoxelShape[] SHAPE = new VoxelShape[]{
      Block.box(0.0, 0.0, 0.0, 16.0, 2.0, 16.0),
      Block.box(0.0, 0.0, 0.0, 16.0, 4.0, 16.0),
      Block.box(0.0, 0.0, 0.0, 16.0, 6.0, 16.0),
      Block.box(0.0, 0.0, 0.0, 16.0, 8.0, 16.0),
      Block.box(0.0, 0.0, 0.0, 16.0, 10.0, 16.0),
      Block.box(0.0, 0.0, 0.0, 16.0, 12.0, 16.0),
      Block.box(0.0, 0.0, 0.0, 16.0, 14.0, 16.0),
      Block.box(0.0, 0.0, 0.0, 16.0, 16.0, 16.0)
   };

   public CoinStackBlock(Properties properties) {
      this(properties, "iron");
   }

   public CoinStackBlock(Properties properties, String material) {
      super(properties);
      this.material = material;
      this.registerDefaultState((BlockState)((BlockState)this.defaultBlockState().setValue(BlockStateProperties.LAYERS, 1)).setValue(WATERLOGGED, false));
   }

   public VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext ctx) {
      return SHAPE[state.getValue(BlockStateProperties.LAYERS) - 1];
   }

   public FluidState getFluidState(BlockState pState) {
      return this.fluidState(pState);
   }

   public BlockState updateShape(BlockState stateIn, Direction facing, BlockState facingState, LevelAccessor worldIn, BlockPos currentPos, BlockPos facingPos) {
      this.updateWater(worldIn, stateIn, currentPos);
      return facing == Direction.DOWN && !canSupportCenter(worldIn, facingPos, Direction.UP)
         ? Blocks.AIR.defaultBlockState()
         : super.updateShape(stateIn, facing, facingState, worldIn, currentPos, facingPos);
   }

   @Nullable
   public BlockState getStateForPlacement(BlockPlaceContext ctx) {
      return this.withWater(this.defaultBlockState(), ctx);
   }

   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      builder.add(new Property[]{BlockStateProperties.LAYERS, WATERLOGGED});
   }

   public ItemStack getCloneItemStack(LevelReader level, BlockPos pos, BlockState state) {
      return ItemRegistry.COINSTACKS.containsKey(this.material) ? ItemRegistry.COINSTACKS.get(this.material).asStack() : new ItemStack(Items.AIR);
   }

   protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
      return canSurvive(level, pos);
   }

   public static boolean canSurvive(LevelReader level, BlockPos pos) {
      return !level.isEmptyBlock(pos.below());
   }
}
