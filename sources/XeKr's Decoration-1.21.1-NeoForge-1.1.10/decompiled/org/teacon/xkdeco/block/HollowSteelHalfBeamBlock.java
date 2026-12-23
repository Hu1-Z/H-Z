package org.teacon.xkdeco.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.FrontAndTop;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import snownee.kiwi.customization.block.component.FrontAndTopComponent;
import snownee.kiwi.util.NotNullByDefault;

@NotNullByDefault
public class HollowSteelHalfBeamBlock extends XKDBlock {
   public HollowSteelHalfBeamBlock(Properties pProperties) {
      super(pProperties);
   }

   public boolean canSurvive(BlockState pState, LevelReader pLevel, BlockPos pPos) {
      Direction connectedDirection = this.getConnectedDirection(pState);
      BlockState connectedState = pLevel.getBlockState(pPos.relative(connectedDirection.getOpposite()));
      if (!(connectedState.getBlock() instanceof HollowSteelHalfBeamBlock)) {
         return true;
      } else if (connectedDirection != this.getConnectedDirection(connectedState).getOpposite()) {
         return true;
      } else {
         return connectedDirection.getAxis().isVertical()
            ? ((FrontAndTop)pState.getValue(FrontAndTopComponent.ORIENTATION)).top().getAxis()
               != ((FrontAndTop)connectedState.getValue(FrontAndTopComponent.ORIENTATION)).top().getAxis()
            : false;
      }
   }

   private Direction getConnectedDirection(BlockState blockState) {
      return ((FrontAndTop)blockState.getValue(FrontAndTopComponent.ORIENTATION)).front();
   }
}
