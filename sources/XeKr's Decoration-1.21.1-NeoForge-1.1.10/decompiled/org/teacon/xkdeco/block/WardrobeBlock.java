package org.teacon.xkdeco.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.AbstractChestBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.DoubleBlockCombiner.Combiner;
import net.minecraft.world.level.block.DoubleBlockCombiner.NeighborCombineResult;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.DoorHingeSide;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.teacon.xkdeco.blockentity.WardrobeBlockEntity;
import org.teacon.xkdeco.init.XKDecoEntityTypes;
import snownee.kiwi.util.NotNullByDefault;

@NotNullByDefault
public final class WardrobeBlock extends AbstractChestBlock<WardrobeBlockEntity> {
   public static final DirectionProperty FACING = HorizontalDirectionalBlock.FACING;
   public static final BooleanProperty OPEN = BlockStateProperties.OPEN;
   public static final EnumProperty<DoorHingeSide> HINGE = BlockStateProperties.DOOR_HINGE;
   public static final EnumProperty<DoubleBlockHalf> HALF = BlockStateProperties.DOUBLE_BLOCK_HALF;
   public static final BooleanProperty DOUBLE = BooleanProperty.create("double");
   public static final VoxelShape SHAPE_NORTH_OPEN = Block.box(0.0, 0.0, 1.0, 16.0, 16.0, 16.0);
   public static final VoxelShape SHAPE_SOUTH_OPEN = Block.box(0.0, 0.0, 0.0, 16.0, 16.0, 15.0);
   public static final VoxelShape SHAPE_WEST_OPEN = Block.box(1.0, 0.0, 0.0, 16.0, 16.0, 16.0);
   public static final VoxelShape SHAPE_EAST_OPEN = Block.box(0.0, 0.0, 0.0, 15.0, 16.0, 16.0);
   public static final MapCodec<WardrobeBlock> CODEC = simpleCodec(WardrobeBlock::new);

   public WardrobeBlock(Properties pProperties) {
      super(pProperties.pushReaction(PushReaction.BLOCK), XKDecoEntityTypes.WARDROBE::get);
   }

   protected MapCodec<WardrobeBlock> codec() {
      return CODEC;
   }

   @NotNull
   public RenderShape getRenderShape(@NotNull BlockState pState) {
      return RenderShape.MODEL;
   }

   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      builder.add(new Property[]{FACING, OPEN, HINGE, HALF, DOUBLE});
   }

   public VoxelShape getShape(BlockState pState, BlockGetter pLevel, BlockPos pPos, CollisionContext pContext) {
      VoxelShape var10000;
      if (!(Boolean)pState.getValue(OPEN)) {
         var10000 = Shapes.block();
      } else {
         switch ((Direction)pState.getValue(FACING)) {
            case NORTH:
               var10000 = SHAPE_NORTH_OPEN;
               break;
            case SOUTH:
               var10000 = SHAPE_SOUTH_OPEN;
               break;
            case WEST:
               var10000 = SHAPE_WEST_OPEN;
               break;
            case EAST:
               var10000 = SHAPE_EAST_OPEN;
               break;
            default:
               throw new IllegalStateException(
                  "Block %s has an invalid state property: %s=%s".formatted(pState.toString(), FACING.getName(), pState.getValue(FACING))
               );
         }
      }

      return var10000;
   }

   public BlockState rotate(BlockState pState, Rotation pRotation) {
      return (BlockState)pState.setValue(FACING, pRotation.rotate((Direction)pState.getValue(FACING)));
   }

   public BlockState mirror(BlockState state, Mirror mirror) {
      return state.rotate(mirror.getRotation((Direction)state.getValue(FACING)));
   }

   @Nullable
   public BlockState getStateForPlacement(BlockPlaceContext pContext) {
      BlockPos blockpos = pContext.getClickedPos();
      Level level = pContext.getLevel();
      return blockpos.getY() < level.getMaxBuildHeight() - 1 && level.getBlockState(blockpos.above()).canBeReplaced(pContext)
         ? (BlockState)((BlockState)((BlockState)((BlockState)((BlockState)this.defaultBlockState()
                        .setValue(FACING, pContext.getHorizontalDirection().getOpposite()))
                     .setValue(OPEN, false))
                  .setValue(HINGE, this.getHinge(pContext)))
               .setValue(HALF, DoubleBlockHalf.LOWER))
            .setValue(DOUBLE, false)
         : null;
   }

   public void setPlacedBy(Level pLevel, BlockPos pPos, BlockState pState, LivingEntity pPlacer, ItemStack pStack) {
      pLevel.setBlock(pPos.above(), (BlockState)pState.setValue(HALF, DoubleBlockHalf.UPPER), 3);
   }

   public BlockState playerWillDestroy(Level pLevel, BlockPos pPos, BlockState pState, Player pPlayer) {
      if (!pLevel.isClientSide && pPlayer.isCreative()) {
         preventCreativeDropFromBottomPart(pLevel, pPos, pState, pPlayer);
      }

      return super.playerWillDestroy(pLevel, pPos, pState, pPlayer);
   }

   public BlockState updateShape(BlockState pState, Direction pFacing, BlockState pFacingState, LevelAccessor pLevel, BlockPos pCurrentPos, BlockPos pFacingPos) {
      DoubleBlockHalf currentHalf = (DoubleBlockHalf)pState.getValue(HALF);
      if (pFacing.getAxis() != Axis.Y || currentHalf == DoubleBlockHalf.LOWER != (pFacing == Direction.UP)) {
         return super.updateShape(pState, pFacing, pFacingState, pLevel, pCurrentPos, pFacingPos);
      } else {
         return pFacingState.is(this) && pFacingState.getValue(HALF) != currentHalf
            ? (BlockState)((BlockState)((BlockState)((BlockState)pState.setValue(FACING, (Direction)pFacingState.getValue(FACING)))
                     .setValue(OPEN, (Boolean)pFacingState.getValue(OPEN)))
                  .setValue(HINGE, (DoorHingeSide)pFacingState.getValue(HINGE)))
               .setValue(DOUBLE, (Boolean)pFacingState.getValue(DOUBLE))
            : Blocks.AIR.defaultBlockState();
      }
   }

   public NeighborCombineResult<? extends ChestBlockEntity> combine(BlockState pState, Level pLevel, BlockPos pPos, boolean pOverride) {
      return Combiner::acceptNone;
   }

   public boolean propagatesSkylightDown(BlockState pState, BlockGetter pLevel, BlockPos pPos) {
      return pState.getValue(HALF) == DoubleBlockHalf.UPPER;
   }

   public int getLightBlock(BlockState pState, BlockGetter pLevel, BlockPos pPos) {
      return this.propagatesSkylightDown(pState, pLevel, pPos) ? 0 : 15;
   }

   @Nullable
   public BlockEntity newBlockEntity(BlockPos pPos, BlockState pState) {
      return null;
   }

   private DoorHingeSide getHinge(BlockPlaceContext pContext) {
      BlockPos clickPos = pContext.getClickedPos();
      Direction facing = pContext.getHorizontalDirection();
      int stepX = facing.getStepX();
      int stepZ = facing.getStepZ();
      Vec3 clickLocation = pContext.getClickLocation();
      double xDiff = clickLocation.x - clickPos.getX();
      double zDiff = clickLocation.z - clickPos.getZ();
      return stepX < 0 && zDiff < 0.5 || stepX > 0 && zDiff > 0.5 || stepZ < 0 && xDiff > 0.5 || stepZ > 0 && xDiff < 0.5
         ? DoorHingeSide.RIGHT
         : DoorHingeSide.LEFT;
   }

   public static void preventCreativeDropFromBottomPart(Level pLevel, BlockPos pPos, BlockState pState, Player pPlayer) {
      DoubleBlockHalf doubleblockhalf = (DoubleBlockHalf)pState.getValue(HALF);
      if (doubleblockhalf == DoubleBlockHalf.UPPER) {
         BlockPos blockpos = pPos.below();
         BlockState blockstate = pLevel.getBlockState(blockpos);
         if (blockstate.is(pState.getBlock()) && blockstate.getValue(HALF) == DoubleBlockHalf.LOWER) {
            BlockState blockstate1 = blockstate.hasProperty(BlockStateProperties.WATERLOGGED) && blockstate.getValue(BlockStateProperties.WATERLOGGED)
               ? Blocks.WATER.defaultBlockState()
               : Blocks.AIR.defaultBlockState();
            pLevel.setBlock(blockpos, blockstate1, 35);
            pLevel.levelEvent(pPlayer, 2001, blockpos, Block.getId(blockstate));
         }
      }
   }
}
