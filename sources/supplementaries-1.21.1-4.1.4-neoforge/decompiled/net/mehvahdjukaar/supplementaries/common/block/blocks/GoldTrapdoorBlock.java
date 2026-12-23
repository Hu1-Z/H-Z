package net.mehvahdjukaar.supplementaries.common.block.blocks;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;

public class GoldTrapdoorBlock extends TrapDoorBlock {
   public GoldTrapdoorBlock(Properties properties) {
      super(BlockSetType.GOLD, properties);
   }

   public boolean canBeOpened(BlockState state) {
      return !(Boolean)state.getValue(POWERED);
   }

   protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
      if (this.canBeOpened(state)) {
         state = (BlockState)state.cycle(OPEN);
         level.setBlock(pos, state, 2);
         if ((Boolean)state.getValue(WATERLOGGED)) {
            level.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
         }

         this.playSound(player, level, pos, (Boolean)state.getValue(OPEN));
         return InteractionResult.sidedSuccess(level.isClientSide);
      } else {
         return InteractionResult.PASS;
      }
   }

   public void neighborChanged(BlockState state, Level worldIn, BlockPos pos, Block blockIn, BlockPos fromPos, boolean isMoving) {
      if (!worldIn.isClientSide) {
         boolean hasPower = worldIn.hasNeighborSignal(pos);
         if (hasPower != (Boolean)state.getValue(POWERED)) {
            worldIn.setBlock(pos, (BlockState)state.setValue(POWERED, hasPower), 2);
            if ((Boolean)state.getValue(WATERLOGGED)) {
               worldIn.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(worldIn));
            }
         }
      }
   }

   public BlockState getStateForPlacement(BlockPlaceContext context) {
      BlockState blockstate = this.defaultBlockState();
      FluidState fluidstate = context.getLevel().getFluidState(context.getClickedPos());
      Direction direction = context.getClickedFace();
      if (!context.replacingClickedOnBlock() && direction.getAxis().isHorizontal()) {
         blockstate = (BlockState)((BlockState)blockstate.setValue(FACING, direction))
            .setValue(HALF, context.getClickLocation().y - context.getClickedPos().getY() > 0.5 ? Half.TOP : Half.BOTTOM);
      } else {
         blockstate = (BlockState)((BlockState)blockstate.setValue(FACING, context.getHorizontalDirection().getOpposite()))
            .setValue(HALF, direction == Direction.UP ? Half.BOTTOM : Half.TOP);
      }

      if (context.getLevel().hasNeighborSignal(context.getClickedPos())) {
         blockstate = (BlockState)blockstate.setValue(POWERED, Boolean.TRUE);
      }

      return (BlockState)blockstate.setValue(WATERLOGGED, fluidstate.getType() == Fluids.WATER);
   }
}
