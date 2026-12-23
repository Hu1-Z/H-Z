package net.mehvahdjukaar.supplementaries.common.block.blocks;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Maps;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

public class SconceWallBlock extends SconceBlock {
   public static final DirectionProperty FACING = HorizontalDirectionalBlock.FACING;
   private static final Map<Direction, VoxelShape> SHAPES = Maps.newEnumMap(
      ImmutableMap.of(
         Direction.NORTH,
         box(6.0, 2.0, 10.0, 10.0, 13.0, 16.0),
         Direction.SOUTH,
         box(6.0, 2.0, 0.0, 10.0, 13.0, 6.0),
         Direction.WEST,
         box(10.0, 2.0, 6.0, 16.0, 13.0, 10.0),
         Direction.EAST,
         box(0.0, 2.0, 6.0, 6.0, 13.0, 10.0)
      )
   );

   public <T extends ParticleType<?>> SconceWallBlock(Properties properties, Supplier<T> particleData) {
      super(properties, particleData);
      this.registerDefaultState(
         (BlockState)((BlockState)((BlockState)((BlockState)this.stateDefinition.any()).setValue(FACING, Direction.NORTH)).setValue(WATERLOGGED, false))
            .setValue(LIT, true)
      );
   }

   @Override
   public BlockState updateShape(BlockState stateIn, Direction facing, BlockState facingState, LevelAccessor worldIn, BlockPos currentPos, BlockPos facingPos) {
      if ((Boolean)stateIn.getValue(WATERLOGGED)) {
         worldIn.scheduleTick(currentPos, Fluids.WATER, Fluids.WATER.getTickDelay(worldIn));
      }

      return facing.getOpposite() == stateIn.getValue(FACING) && !stateIn.canSurvive(worldIn, currentPos) ? Blocks.AIR.defaultBlockState() : stateIn;
   }

   @Override
   public void animateTick(BlockState stateIn, Level worldIn, BlockPos pos, RandomSource rand) {
      if ((Boolean)stateIn.getValue(LIT)) {
         Direction direction = (Direction)stateIn.getValue(FACING);
         double d0 = pos.getX() + 0.5;
         double d1 = pos.getY() + 0.7;
         double d2 = pos.getZ() + 0.5;
         Direction direction1 = direction.getOpposite();
         worldIn.addParticle(ParticleTypes.SMOKE, d0 + 0.25 * direction1.getStepX(), d1 + 0.15, d2 + 0.25 * direction1.getStepZ(), 0.0, 0.0, 0.0);
         worldIn.addParticle(
            (ParticleOptions)this.particleData.get(), d0 + 0.25 * direction1.getStepX(), d1 + 0.15, d2 + 0.25 * direction1.getStepZ(), 0.0, 0.0, 0.0
         );
      }
   }

   @Override
   public boolean canSurvive(BlockState state, LevelReader worldIn, BlockPos pos) {
      Direction direction = (Direction)state.getValue(FACING);
      BlockPos blockpos = pos.relative(direction.getOpposite());
      BlockState blockstate = worldIn.getBlockState(blockpos);
      return blockstate.isFaceSturdy(worldIn, blockpos, direction);
   }

   @Override
   public VoxelShape getShape(BlockState state, BlockGetter worldIn, BlockPos pos, CollisionContext context) {
      return SHAPES.get(state.getValue(FACING));
   }

   @Nullable
   @Override
   public BlockState getStateForPlacement(BlockPlaceContext context) {
      boolean flag = context.getLevel().getFluidState(context.getClickedPos()).getType() == Fluids.WATER;
      BlockState blockstate = this.defaultBlockState();
      LevelReader level = context.getLevel();
      BlockPos blockpos = context.getClickedPos();
      Direction[] nearestLookingDirections = context.getNearestLookingDirections();

      for (Direction direction : nearestLookingDirections) {
         if (direction.getAxis().isHorizontal()) {
            Direction direction1 = direction.getOpposite();
            blockstate = (BlockState)blockstate.setValue(FACING, direction1);
            if (blockstate.canSurvive(level, blockpos)) {
               return (BlockState)((BlockState)blockstate.setValue(WATERLOGGED, flag)).setValue(LIT, !flag);
            }
         }
      }

      return null;
   }

   @Override
   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      builder.add(new Property[]{LIT, FACING, WATERLOGGED});
   }

   public BlockState rotate(BlockState state, Rotation rot) {
      return (BlockState)state.setValue(FACING, rot.rotate((Direction)state.getValue(FACING)));
   }

   public BlockState mirror(BlockState state, Mirror mirrorIn) {
      return state.rotate(mirrorIn.getRotation((Direction)state.getValue(FACING)));
   }
}
