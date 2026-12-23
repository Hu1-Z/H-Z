package net.mehvahdjukaar.supplementaries.common.block.blocks;

import java.util.function.BiConsumer;
import net.mehvahdjukaar.moonlight.api.block.WaterBlock;
import net.mehvahdjukaar.supplementaries.configs.CommonConfigs;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.StemBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.levelgen.feature.configurations.TreeConfiguration;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class PlanterBlock extends WaterBlock {
   public static final BooleanProperty EXTENDED = BlockStateProperties.EXTENDED;
   protected static final VoxelShape SHAPE = Shapes.or(Shapes.box(0.125, 0.0, 0.125, 0.875, 0.687, 0.875), Shapes.box(0.0, 0.687, 0.0, 1.0, 1.0, 1.0));
   protected static final VoxelShape SHAPE_C = Shapes.or(Shapes.box(0.0, 0.0, 0.0, 1.0, 0.9375, 1.0), new VoxelShape[0]);

   public PlanterBlock(Properties properties) {
      super(properties);
      this.registerDefaultState((BlockState)((BlockState)((BlockState)this.stateDefinition.any()).setValue(WATERLOGGED, false)).setValue(EXTENDED, false));
   }

   public VoxelShape getShape(BlockState state, BlockGetter worldIn, BlockPos pos, CollisionContext context) {
      return SHAPE;
   }

   protected boolean isPathfindable(BlockState state, PathComputationType pathComputationType) {
      return false;
   }

   public VoxelShape getCollisionShape(BlockState state, BlockGetter worldIn, BlockPos pos, CollisionContext context) {
      return SHAPE;
   }

   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      builder.add(new Property[]{EXTENDED, WATERLOGGED});
   }

   public BlockState getStateForPlacement(BlockPlaceContext context) {
      return (BlockState)super.getStateForPlacement(context).setValue(EXTENDED, this.canConnect(context.getLevel(), context.getClickedPos()));
   }

   public BlockState updateShape(BlockState stateIn, Direction facing, BlockState facingState, LevelAccessor worldIn, BlockPos currentPos, BlockPos facingPos) {
      super.updateShape(stateIn, facing, facingState, worldIn, currentPos, facingPos);
      return facing == Direction.UP ? (BlockState)stateIn.setValue(EXTENDED, this.canConnect(worldIn, currentPos)) : stateIn;
   }

   private boolean canConnect(LevelAccessor world, BlockPos pos) {
      BlockPos up = pos.above();
      BlockState state = world.getBlockState(up);
      Block b = state.getBlock();
      VoxelShape shape = state.getShape(world, up);
      boolean connect = !shape.isEmpty() && shape.bounds().minY < 0.06;
      return connect && !(b instanceof StemBlock) && !(b instanceof CropBlock);
   }

   public boolean onTreeGrow(
      BlockState state, LevelReader level, BiConsumer<BlockPos, BlockState> placeFunction, RandomSource randomSource, BlockPos pos, TreeConfiguration config
   ) {
      if (CommonConfigs.Building.PLANTER_BREAKS.get()) {
         placeFunction.accept(pos, Blocks.ROOTED_DIRT.defaultBlockState());
         if (level instanceof Level l) {
            l.levelEvent(2001, pos.below(), Block.getId(state));
            l.playSound(null, pos, SoundEvents.GLASS_BREAK, SoundSource.BLOCKS, 1.0F, 0.71F);
         }

         return true;
      } else {
         return false;
      }
   }
}
