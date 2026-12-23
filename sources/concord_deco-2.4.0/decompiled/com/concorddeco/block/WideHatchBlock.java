package com.concorddeco.block;

import com.concorddeco.init.DecoBlock;
import com.concorddeco.platform.Interactions;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;

public class WideHatchBlock extends HatchBlock {
   public static final EnumProperty<RowBlock.Join> JOIN = EnumProperty.create("join", RowBlock.Join.class, join -> !join.isCorner());
   private static final int MAX_REACH = 16;

   public WideHatchBlock(Properties properties, DecoBlock definition) {
      super(properties, definition);
   }

   @Override
   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      super.createBlockStateDefinition(builder);
      builder.add(new Property[]{JOIN});
   }

   @Override
   public String modelFor(DecoBlock definition, BlockState state) {
      RowBlock.Join join = (RowBlock.Join)state.getValue(JOIN);
      return "block/"
         + definition.path()
         + (join == RowBlock.Join.NONE ? "" : "_" + join.getSerializedName())
         + (state.getValue(MOUNT) == HatchBlock.Mount.ROOF ? "_roof" : "")
         + (state.getValue(OPEN) ? "_open" : "");
   }

   private static Direction left(BlockState state) {
      return turned(state, Direction.EAST);
   }

   private boolean joins(BlockState state, BlockState neighbour) {
      return neighbour.is(this) && neighbour.getValue(FACING) == state.getValue(FACING) && neighbour.getValue(MOUNT) == state.getValue(MOUNT);
   }

   private BlockState joined(BlockState state, BlockGetter level, BlockPos pos) {
      Direction left = left(state);
      boolean onLeft = this.joins(state, level.getBlockState(pos.relative(left)));
      boolean onRight = this.joins(state, level.getBlockState(pos.relative(left.getOpposite())));
      return (BlockState)state.setValue(JOIN, RowBlock.Join.of(onLeft, onRight));
   }

   public List<BlockPos> pieces(BlockGetter level, BlockPos pos, BlockState state) {
      Direction left = left(state);
      List<BlockPos> pieces = new ArrayList<>();
      BlockPos end = pos;

      for (int i = 0; i < 16 && this.joins(state, level.getBlockState(end.relative(left))); i++) {
         end = end.relative(left);
      }

      for (int i = 0; i <= 32 && this.joins(state, level.getBlockState(end)); i++) {
         pieces.add(end.immutable());
         end = end.relative(left.getOpposite());
      }

      return pieces;
   }

   @Nullable
   @Override
   public BlockState getStateForPlacement(BlockPlaceContext context) {
      BlockState state = super.getStateForPlacement(context);
      if (state == null) {
         return null;
      }

      Level level = context.getLevel();
      BlockPos pos = context.getClickedPos();
      state = this.joined(state, level, pos);
      Direction left = left(state);

      for (BlockPos side : new BlockPos[]{pos.relative(left), pos.relative(left.getOpposite())}) {
         BlockState neighbour = level.getBlockState(side);
         if (this.joins(state, neighbour)) {
            boolean open = (Boolean)neighbour.getValue(OPEN) || (Boolean)state.getValue(POWERED);
            return (BlockState)state.setValue(OPEN, open);
         }
      }

      return state;
   }

   @Override
   public BlockState updateShape(BlockState state, Direction direction, BlockState neighbour, LevelAccessor level, BlockPos pos, BlockPos neighbourPos) {
      BlockState updated = super.updateShape(state, direction, neighbour, level, pos, neighbourPos);
      return direction.getAxis() == left(state).getAxis() ? this.joined(updated, level, pos) : updated;
   }

   private void setOpen(Level level, List<BlockPos> pieces, boolean open, @Nullable Boolean powered) {
      for (BlockPos piece : pieces) {
         BlockState state = (BlockState)level.getBlockState(piece).setValue(OPEN, open);
         if (powered != null) {
            state = (BlockState)state.setValue(POWERED, powered);
         }

         level.setBlock(piece, state, 2);
         if ((Boolean)state.getValue(WATERLOGGED)) {
            level.scheduleTick(piece, Fluids.WATER, Fluids.WATER.getTickDelay(level));
         }
      }
   }

   @Override
   protected ItemInteractionResult useItemOn(
      ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit
   ) {
      return Interactions.item(this.use(state, level, pos, player, hand, hit));
   }

   @Override
   public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
      boolean open = !(Boolean)state.getValue(OPEN);
      this.setOpen(level, this.pieces(level, pos, state), open, null);
      this.playSound(player, level, pos, open);
      return InteractionResult.sidedSuccess(level.isClientSide);
   }

   @Override
   public void neighborChanged(BlockState state, Level level, BlockPos pos, Block neighbour, BlockPos neighbourPos, boolean moving) {
      if (!level.isClientSide) {
         List<BlockPos> pieces = this.pieces(level, pos, state);
         boolean powered = pieces.stream().anyMatch(level::hasNeighborSignal);
         if (powered != (Boolean)state.getValue(POWERED)) {
            if ((Boolean)state.getValue(OPEN) != powered) {
               this.playSound(null, level, pos, powered);
            }

            this.setOpen(level, pieces, powered, powered);
         }
      }
   }

   @Override
   public BlockState mirror(BlockState state, Mirror mirror) {
      BlockState mirrored = super.mirror(state, mirror);
      return mirror == Mirror.NONE ? mirrored : (BlockState)mirrored.setValue(JOIN, ((RowBlock.Join)state.getValue(JOIN)).swapped());
   }
}
