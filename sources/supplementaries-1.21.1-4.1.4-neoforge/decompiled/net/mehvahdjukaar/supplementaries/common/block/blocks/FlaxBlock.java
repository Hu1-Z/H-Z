package net.mehvahdjukaar.supplementaries.common.block.blocks;

import com.google.common.base.Preconditions;
import net.mehvahdjukaar.moonlight.api.block.IBeeGrowable;
import net.mehvahdjukaar.moonlight.api.platform.ForgeHelper;
import net.mehvahdjukaar.moonlight.api.platform.PlatHelper;
import net.mehvahdjukaar.moonlight.api.util.Utils;
import net.mehvahdjukaar.supplementaries.SuppPlatformStuff;
import net.mehvahdjukaar.supplementaries.reg.ModRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

public class FlaxBlock extends CropBlock implements IBeeGrowable {
   public static final int DOUBLE_AGE = 4;
   public static final EnumProperty<DoubleBlockHalf> HALF = BlockStateProperties.DOUBLE_BLOCK_HALF;
   private static final VoxelShape FULL_BOTTOM = Block.box(1.0, 0.0, 1.0, 15.0, 16.0, 15.0);
   private static final VoxelShape[] SHAPES_BOTTOM = new VoxelShape[]{
      Block.box(4.0, 0.0, 4.0, 12.0, 6.0, 12.0),
      Block.box(3.0, 0.0, 3.0, 13.0, 10.0, 13.0),
      Block.box(3.0, 0.0, 3.0, 13.0, 13.0, 13.0),
      Block.box(3.0, 0.0, 3.0, 13.0, 16.0, 13.0),
      Block.box(2.0, 0.0, 2.0, 14.0, 16.0, 14.0),
      FULL_BOTTOM,
      FULL_BOTTOM,
      FULL_BOTTOM
   };
   private static final VoxelShape[] SHAPES_TOP = new VoxelShape[]{
      FULL_BOTTOM,
      FULL_BOTTOM,
      FULL_BOTTOM,
      FULL_BOTTOM,
      Block.box(2.0, 0.0, 2.0, 14.0, 3.0, 14.0),
      Block.box(1.0, 0.0, 1.0, 15.0, 7.0, 15.0),
      Block.box(1.0, 0.0, 1.0, 15.0, 14.0, 15.0),
      Block.box(1.0, 0.0, 1.0, 15.0, 16.0, 15.0)
   };

   public FlaxBlock(Properties properties) {
      super(properties);
      this.registerDefaultState(
         (BlockState)((BlockState)((BlockState)this.stateDefinition.any()).setValue(this.getAgeProperty(), 0)).setValue(HALF, DoubleBlockHalf.LOWER)
      );
   }

   protected static void removeBottomHalf(Level world, BlockPos pos, BlockState state, Player player) {
      DoubleBlockHalf doubleblockhalf = (DoubleBlockHalf)state.getValue(HALF);
      if (doubleblockhalf == DoubleBlockHalf.UPPER) {
         BlockPos blockpos = pos.below();
         BlockState blockstate = world.getBlockState(blockpos);
         if (blockstate.getBlock() == state.getBlock() && blockstate.getValue(HALF) == DoubleBlockHalf.LOWER) {
            world.setBlock(blockpos, Blocks.AIR.defaultBlockState(), 35);
            world.levelEvent(player, 2001, blockpos, Block.getId(blockstate));
         }
      }
   }

   public VoxelShape getShape(BlockState state, BlockGetter worldIn, BlockPos pos, CollisionContext context) {
      return state.getValue(HALF) == DoubleBlockHalf.LOWER ? SHAPES_BOTTOM[state.getValue(AGE)] : SHAPES_TOP[state.getValue(AGE)];
   }

   public BlockState updateShape(BlockState stateIn, Direction facing, BlockState facingState, LevelAccessor worldIn, BlockPos currentPos, BlockPos facingPos) {
      DoubleBlockHalf half = (DoubleBlockHalf)stateIn.getValue(HALF);
      if (facing.getAxis() != Axis.Y
         || half == DoubleBlockHalf.LOWER != (facing == Direction.UP)
         || this.isSingle(stateIn)
         || facingState.is(this) && facingState.getValue(HALF) != half) {
         return half == DoubleBlockHalf.LOWER && facing == Direction.DOWN && !stateIn.canSurvive(worldIn, currentPos)
            ? Blocks.AIR.defaultBlockState()
            : super.updateShape(stateIn, facing, facingState, worldIn, currentPos, facingPos);
      } else {
         return Blocks.AIR.defaultBlockState();
      }
   }

   public boolean isSingle(BlockState state) {
      return this.getAge(state) < 4;
   }

   public boolean canSurvive(BlockState state, LevelReader worldIn, BlockPos pos) {
      if (!state.is(this)) {
         throw new IllegalArgumentException(
            "Somebody (a mod) passed a [" + Utils.getID(state.getBlock()) + "] blockstate to a member function of [Flax] block. This breaks a contract"
         );
      }

      if (state.getValue(HALF) == DoubleBlockHalf.LOWER) {
         BlockState above = worldIn.getBlockState(pos.above());
         return above.getBlock() == this && this.isSingle(above) ? false : super.canSurvive(state, worldIn, pos);
      }

      if (this.isSingle(state)) {
         return false;
      }

      BlockState blockstate = worldIn.getBlockState(pos.below());
      return state.getBlock() != this
         ? super.canSurvive(state, worldIn, pos)
         : blockstate.is(this) && blockstate.getValue(HALF) == DoubleBlockHalf.LOWER && this.getAge(state) == this.getAge(blockstate);
   }

   public BlockState playerWillDestroy(Level worldIn, BlockPos pos, BlockState state, Player player) {
      if (!worldIn.isClientSide) {
         if (player.isCreative()) {
            removeBottomHalf(worldIn, pos, state, player);
         } else {
            dropResources(state, worldIn, pos, null, player, player.getMainHandItem());
         }
      }

      return super.playerWillDestroy(worldIn, pos, state, player);
   }

   public void playerDestroy(Level worldIn, Player player, BlockPos pos, BlockState state, @Nullable BlockEntity te, ItemStack stack) {
      super.playerDestroy(worldIn, player, pos, Blocks.AIR.defaultBlockState(), te, stack);
   }

   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      super.createBlockStateDefinition(builder);
      builder.add(new Property[]{HALF});
   }

   public void placeAt(LevelAccessor worldIn, BlockPos pos, int flags) {
      worldIn.setBlock(pos, (BlockState)this.defaultBlockState().setValue(HALF, DoubleBlockHalf.LOWER), flags);
      worldIn.setBlock(pos.above(), (BlockState)this.defaultBlockState().setValue(HALF, DoubleBlockHalf.UPPER), flags);
   }

   public void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
      if (PlatHelper.isAreaLoaded(level, pos, 1)) {
         if (state.getValue(HALF) != DoubleBlockHalf.UPPER) {
            if (level.getRawBrightness(pos, 0) >= 9 && this.isValidBonemealTarget(level, pos, state)) {
               float f = SuppPlatformStuff.getGrowthSpeed(state, level, pos);
               if (ForgeHelper.fireOnCropsGrowPre(level, pos, state, random.nextInt((int)(25.0F / f) + 1) == 0)) {
                  this.growCropBy(level, pos, state, 1);
                  ForgeHelper.fireOnCropsGrowPost(level, pos, state);
               }
            }
         }
      }
   }

   protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
      Preconditions.checkArgument(state.is(this), "Some mod passed a block that is not this own to the use method. This is bad!");
      InteractionResult old = super.useWithoutItem(state, level, pos, player, hitResult);
      if (!old.consumesAction() && !this.isSingle(state) && state.getValue(HALF) == DoubleBlockHalf.UPPER) {
         InteractionResult ev = ForgeHelper.fireOnRightClickBlock(player, InteractionHand.MAIN_HAND, pos.below(), hitResult);
         if (ev != null) {
            return ev;
         }

         BlockState below = level.getBlockState(pos.below());
         if (below.is(this)) {
            return this.useWithoutItem(below, level, pos.below(), player, hitResult);
         }
      }

      return old;
   }

   public boolean canGrowUp(BlockGetter worldIn, BlockPos downPos) {
      BlockState state = worldIn.getBlockState(downPos.above());
      return state.getBlock() instanceof FlaxBlock || state.canBeReplaced();
   }

   public boolean isValidBonemealTarget(LevelReader worldIn, BlockPos pos, BlockState state) {
      return !this.isMaxAge(state) && (this.canGrowUp(worldIn, pos) || this.getAge(state) < 3);
   }

   public void growCrops(Level level, BlockPos pos, BlockState state) {
      this.growCropBy(level, pos, state, this.getBonemealAgeIncrease(level));
   }

   public void growCropBy(Level level, BlockPos pos, BlockState state, int increment) {
      if (increment > 1 && this.isSingle(state) && !this.canGrowUp(level, pos)) {
         increment = 1;
      }

      if (state.getValue(HALF) == DoubleBlockHalf.UPPER) {
         pos = pos.below();
      }

      int newAge = this.getAge(state) + increment;
      newAge = Math.min(newAge, this.getMaxAge());
      if (newAge >= 4) {
         level.setBlock(pos.above(), (BlockState)this.getStateForAge(newAge).setValue(HALF, DoubleBlockHalf.UPPER), 2);
      }

      level.setBlock(pos, this.getStateForAge(newAge), 3);
   }

   public boolean canBeReplaced(BlockState pState, BlockPlaceContext pUseContext) {
      return false;
   }

   protected ItemLike getBaseSeedId() {
      return (ItemLike)ModRegistry.FLAX_SEEDS_ITEM.get();
   }

   public boolean getPollinated(Level level, BlockPos pos, BlockState state) {
      this.growCropBy(level, pos, state, 1);
      return true;
   }
}
