package net.geforcemods.securitycraft.blocks.reinforced;

import net.geforcemods.securitycraft.api.IReinforcedBlock;
import net.geforcemods.securitycraft.util.BlockUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.block.state.properties.Half;

public class ReinforcedIronTrapDoorBlock extends BaseIronTrapDoorBlock implements IReinforcedBlock {
   public ReinforcedIronTrapDoorBlock(Properties properties, BlockSetType blockSetType) {
      super(properties, blockSetType);
   }

   public void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, BlockPos neighbor, boolean flag) {
      boolean hasActiveSCBlock = BlockUtils.hasActiveSCBlockNextTo(level, pos);
      if (hasActiveSCBlock != (Boolean)state.getValue(OPEN)) {
         level.setBlock(pos, (BlockState)state.setValue(OPEN, hasActiveSCBlock), 2);
         this.playSound((Player)null, level, pos, hasActiveSCBlock);
      }
   }

   public BlockState getStateForPlacement(BlockPlaceContext ctx) {
      boolean hasActiveSCBlock = BlockUtils.hasActiveSCBlockNextTo(ctx.getLevel(), ctx.getClickedPos());
      return (BlockState)((BlockState)super.getStateForPlacement(ctx).setValue(OPEN, hasActiveSCBlock)).setValue(POWERED, hasActiveSCBlock);
   }

   @Override
   public Block getVanillaBlock() {
      return Blocks.IRON_TRAPDOOR;
   }

   @Override
   public BlockState convertToReinforced(Level level, BlockPos pos, BlockState vanillaState) {
      return (BlockState)((BlockState)((BlockState)((BlockState)((BlockState)this.defaultBlockState()
                     .setValue(FACING, (Direction)vanillaState.getValue(FACING)))
                  .setValue(OPEN, BlockUtils.hasActiveSCBlockNextTo(level, pos)))
               .setValue(HALF, (Half)vanillaState.getValue(HALF)))
            .setValue(POWERED, false))
         .setValue(WATERLOGGED, (Boolean)vanillaState.getValue(WATERLOGGED));
   }

   @Override
   public BlockState convertToVanilla(Level level, BlockPos pos, BlockState reinforcedState) {
      boolean isPowered = level.hasNeighborSignal(pos);
      return (BlockState)((BlockState)((BlockState)((BlockState)((BlockState)this.defaultBlockState()
                     .setValue(FACING, (Direction)reinforcedState.getValue(FACING)))
                  .setValue(OPEN, isPowered))
               .setValue(HALF, (Half)reinforcedState.getValue(HALF)))
            .setValue(POWERED, isPowered))
         .setValue(WATERLOGGED, (Boolean)reinforcedState.getValue(WATERLOGGED));
   }
}
