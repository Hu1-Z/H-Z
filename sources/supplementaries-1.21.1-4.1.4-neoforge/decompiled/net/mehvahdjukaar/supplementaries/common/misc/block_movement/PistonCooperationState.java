package net.mehvahdjukaar.supplementaries.common.misc.block_movement;

import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public class PistonCooperationState {
   private Set<BlockPos> cooperatingPistons = Collections.emptySet();
   private Set<BlockPos> contributingCooperators = Collections.emptySet();
   private Set<BlockPos> cooperatorHeads = Collections.emptySet();
   @Nullable
   private Direction pistonDirection;
   private boolean extending;

   public void setCooperators(Set<BlockPos> allPistons, Direction pistonDirection, boolean extending) {
      this.cooperatingPistons = allPistons;
      this.pistonDirection = pistonDirection;
      this.extending = extending;
      this.contributingCooperators = Collections.emptySet();
      this.cooperatorHeads = new HashSet<>();
      if (!extending) {
         for (BlockPos cooperatorPos : allPistons) {
            this.cooperatorHeads.add(cooperatorPos.relative(pistonDirection));
         }
      }
   }

   public BlockState hideCooperatorHeads(BlockState original, BlockPos pos) {
      return original.is(Blocks.PISTON_HEAD) && this.cooperatorHeads.contains(pos) ? Blocks.AIR.defaultBlockState() : original;
   }

   public int getPushLimit() {
      return Math.max(1, this.cooperatingPistons.size()) * BlockMovementHelper.getPerPistonPushLimit();
   }

   public Set<BlockPos> getContributingCooperators() {
      return this.contributingCooperators;
   }

   public void copyContributorsFrom(PistonCooperationState other) {
      this.contributingCooperators = other.contributingCooperators;
   }

   public boolean keepContributorsAndCheckPushLimit(boolean originalResult, BlockPos pistonPos, List<BlockPos> toPush) {
      if (!originalResult) {
         return false;
      }

      if (this.cooperatingPistons.isEmpty()) {
         return true;
      }

      if (this.pistonDirection == null) {
         return true;
      }

      int distanceToFirstMoved = this.extending ? 1 : 2;
      Set<BlockPos> contributing = new HashSet<>();

      for (BlockPos cooperatorPos : this.cooperatingPistons) {
         if (!cooperatorPos.equals(pistonPos)) {
            BlockPos firstMovedPos = cooperatorPos.relative(this.pistonDirection, distanceToFirstMoved);
            if (toPush.contains(firstMovedPos)) {
               contributing.add(cooperatorPos);
            }
         }
      }

      this.contributingCooperators = contributing;
      return toPush.size() <= (1 + contributing.size()) * BlockMovementHelper.getPerPistonPushLimit();
   }

   public boolean isAnyMovingPiston(boolean isThisPiston, BlockPos candidate) {
      return isThisPiston || this.cooperatingPistons.contains(candidate);
   }
}
