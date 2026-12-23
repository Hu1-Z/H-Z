package net.mehvahdjukaar.supplementaries.common.block.blocks;

import com.mojang.serialization.MapCodec;
import net.mehvahdjukaar.supplementaries.reg.ModRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.ParticleUtils;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.MultifaceBlock;
import net.minecraft.world.level.block.MultifaceSpreader;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.MultifaceSpreader.DefaultSpreaderConfig;
import net.minecraft.world.level.block.MultifaceSpreader.SpreadPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.Vec3;

public class BarnaclesBlock extends MultifaceBlock implements BonemealableBlock, SimpleWaterloggedBlock {
   private static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
   public static final MapCodec<BarnaclesBlock> CODEC = simpleCodec(BarnaclesBlock::new);
   private final MultifaceSpreader spreader = new MultifaceSpreader(new BarnaclesBlock.UnderwaterSpreadConfig(this));

   public BarnaclesBlock(Properties properties) {
      super(properties);
      this.registerDefaultState((BlockState)this.defaultBlockState().setValue(WATERLOGGED, false));
   }

   private static BlockState removeFace(BlockState state, BooleanProperty faceProp) {
      BlockState blockState = (BlockState)state.setValue(faceProp, false);
      return hasAnyFace(blockState) ? blockState : Blocks.AIR.defaultBlockState();
   }

   protected boolean canBeAttachTo(BlockGetter level, Direction direction, BlockPos pos, BlockState state) {
      return MultifaceBlock.canAttachTo(level, direction, pos, state) && state.isSolid();
   }

   public boolean isValidStateForPlacement(BlockGetter level, BlockState state, BlockPos pos, Direction direction) {
      if (!this.isFaceSupported(direction) || state.is(this) && hasFace(state, direction)) {
         return false;
      }

      BlockPos blockPos = pos.relative(direction);
      return this.canBeAttachTo(level, direction, blockPos, level.getBlockState(blockPos));
   }

   protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
      boolean bl = false;

      for (Direction direction : DIRECTIONS) {
         if (hasFace(state, direction)) {
            BlockPos blockPos = pos.relative(direction);
            if (!this.canBeAttachTo(level, direction, blockPos, level.getBlockState(blockPos))) {
               return false;
            }

            bl = true;
         }
      }

      return bl;
   }

   protected BlockState updateShape(BlockState state, Direction direction, BlockState neighborState, LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
      if ((Boolean)state.getValue(WATERLOGGED)) {
         level.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
      }

      if (!hasAnyFace(state)) {
         return Blocks.AIR.defaultBlockState();
      } else {
         return hasFace(state, direction) && !this.canBeAttachTo(level, direction, neighborPos, neighborState)
            ? removeFace(state, getFaceProperty(direction))
            : state;
      }
   }

   public MapCodec<BarnaclesBlock> codec() {
      return CODEC;
   }

   public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
      super.animateTick(state, level, pos, random);
      if ((Boolean)state.getValue(WATERLOGGED) && random.nextInt(100) == 0) {
         Direction[] directions = MultifaceBlock.availableFaces(state).toArray(Direction[]::new);
         Direction dir = directions[random.nextInt(directions.length)];
         ParticleUtils.spawnParticleOnFace(level, pos, dir, ParticleTypes.BUBBLE, new Vec3(0.0, 0.1, 0.0), 0.44F);
      }
   }

   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      super.createBlockStateDefinition(builder);
      builder.add(new Property[]{WATERLOGGED});
   }

   protected boolean canBeReplaced(BlockState state, BlockPlaceContext useContext) {
      return !useContext.getItemInHand().is(ModRegistry.BARNACLES.get().asItem()) || super.canBeReplaced(state, useContext);
   }

   public boolean isValidBonemealTarget(LevelReader level, BlockPos pos, BlockState state) {
      return !state.getValue(WATERLOGGED)
         ? false
         : Direction.stream().anyMatch(arg4 -> this.spreader.canSpreadInAnyDirection(state, level, pos, arg4.getOpposite()));
   }

   public boolean isBonemealSuccess(Level level, RandomSource random, BlockPos pos, BlockState state) {
      return true;
   }

   public void performBonemeal(ServerLevel level, RandomSource random, BlockPos pos, BlockState state) {
      this.spreader.spreadFromRandomFaceTowardRandomDirection(state, level, pos, random);
   }

   protected FluidState getFluidState(BlockState state) {
      return state.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
   }

   protected boolean propagatesSkylightDown(BlockState state, BlockGetter level, BlockPos pos) {
      return state.getFluidState().isEmpty();
   }

   public MultifaceSpreader getSpreader() {
      return this.spreader;
   }

   private static class UnderwaterSpreadConfig extends DefaultSpreaderConfig {
      public UnderwaterSpreadConfig(MultifaceBlock block) {
         super(block);
      }

      public boolean canSpreadInto(BlockGetter level, BlockPos pos, SpreadPos spreadPos) {
         return level.getFluidState(spreadPos.pos()).getType() != Fluids.WATER ? false : super.canSpreadInto(level, pos, spreadPos);
      }
   }
}
