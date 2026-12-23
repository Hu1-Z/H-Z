package net.mehvahdjukaar.supplementaries.common.block.blocks;

import net.mehvahdjukaar.supplementaries.common.block.ModBlockProperties;
import net.mehvahdjukaar.supplementaries.common.block.tiles.NoticeBoardBlockTile;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

public class NoticeBoardBlock extends Block implements EntityBlock {
   public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
   public static final BooleanProperty HAS_BOOK = BlockStateProperties.HAS_BOOK;
   public static final BooleanProperty CULLED = ModBlockProperties.CULLED;
   public static final BooleanProperty POWERED = BlockStateProperties.POWERED;

   public NoticeBoardBlock(Properties properties) {
      super(properties);
      this.registerDefaultState(
         (BlockState)((BlockState)((BlockState)((BlockState)((BlockState)this.stateDefinition.any()).setValue(CULLED, false)).setValue(POWERED, false))
               .setValue(FACING, Direction.NORTH))
            .setValue(HAS_BOOK, false)
      );
   }

   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      builder.add(new Property[]{FACING, HAS_BOOK, CULLED, POWERED});
   }

   public BlockState rotate(BlockState state, Rotation rot) {
      return (BlockState)state.setValue(FACING, rot.rotate((Direction)state.getValue(FACING)));
   }

   public BlockState mirror(BlockState state, Mirror mirrorIn) {
      return state.rotate(mirrorIn.getRotation((Direction)state.getValue(FACING)));
   }

   public BlockState getStateForPlacement(BlockPlaceContext context) {
      Direction dir = context.getHorizontalDirection().getOpposite();
      Level level = context.getLevel();
      BlockPos pos = context.getClickedPos();
      BlockPos facingPos = pos.relative(dir);
      BlockState facingState = level.getBlockState(facingPos);
      boolean culled = facingState.isSolidRender(level, pos) && facingState.isFaceSturdy(level, facingPos, dir.getOpposite());
      boolean powered = level.getBestNeighborSignal(pos) > 0;
      return (BlockState)((BlockState)((BlockState)this.defaultBlockState().setValue(FACING, dir)).setValue(CULLED, culled)).setValue(POWERED, powered);
   }

   protected ItemInteractionResult useItemOn(
      ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hitResult
   ) {
      return level.getBlockEntity(pos) instanceof NoticeBoardBlockTile tile
         ? tile.interact(player, hand, hitResult, stack)
         : ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
   }

   public MenuProvider getMenuProvider(BlockState state, Level worldIn, BlockPos pos) {
      return worldIn.getBlockEntity(pos) instanceof MenuProvider menuProvider ? menuProvider : null;
   }

   @Nullable
   public BlockEntity newBlockEntity(BlockPos pPos, BlockState pState) {
      return new NoticeBoardBlockTile(pPos, pState);
   }

   public BlockState updateShape(BlockState state, Direction facing, BlockState facingState, LevelAccessor level, BlockPos currentPos, BlockPos facingPos) {
      if (facing == state.getValue(FACING) && level.getBlockEntity(currentPos) instanceof NoticeBoardBlockTile) {
         boolean culled = facingState.isSolidRender(level, currentPos) && facingState.isFaceSturdy(level, facingPos, facing.getOpposite());
         state = (BlockState)state.setValue(CULLED, culled);
      }

      return state;
   }

   public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
      Containers.dropContentsOnDestroy(state, newState, level, pos);
      super.onRemove(state, level, pos, newState, isMoving);
   }

   public boolean hasAnalogOutputSignal(BlockState state) {
      return true;
   }

   public int getAnalogOutputSignal(BlockState blockState, Level world, BlockPos pos) {
      return world.getBlockEntity(pos) instanceof NoticeBoardBlockTile tile && !tile.isEmpty() ? (int)Mth.clamp(tile.getPageProgress() + 1.0F, 1.0F, 15.0F) : 0;
   }

   public void neighborChanged(BlockState state, Level world, BlockPos pos, Block pBlock, BlockPos pFromPos, boolean pIsMoving) {
      super.neighborChanged(state, world, pos, pBlock, pFromPos, pIsMoving);
      boolean powered = world.getBestNeighborSignal(pos) > 0;
      if (powered != (Boolean)state.getValue(POWERED)) {
         if (powered && world.getBlockEntity(pos) instanceof NoticeBoardBlockTile tile) {
            tile.turnPage();
         }

         world.setBlockAndUpdate(pos, (BlockState)state.setValue(POWERED, powered));
      }
   }
}
