package net.mehvahdjukaar.supplementaries.common.misc.block_movement;

import com.google.common.collect.Lists;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.mehvahdjukaar.supplementaries.configs.CommonConfigs;
import net.mehvahdjukaar.supplementaries.reg.ModTags;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.PushReaction;
import org.jetbrains.annotations.Nullable;

public class PulleyStructureResolver {
   private final Level level;
   private final List<PulleyStructureResolver.RopeColumn> pulleys;
   private final Set<BlockPos> pulleyPositions;
   private final Direction pushDirection;
   private final boolean extending;
   private final int totalPushLimit;
   private final List<BlockPos> toPush = Lists.newArrayList();
   private final List<BlockPos> toDestroy = Lists.newArrayList();
   private final Set<BlockPos> ropePositions = new HashSet<>();
   private final Set<BlockPos> ropesRetractedIntoPulleys = new HashSet<>();
   private final Set<BlockPos> pulleysWhoseColumnMoves = new HashSet<>();
   private final Map<BlockPos, BlockState> ropesPlacedWithoutAnimation = new HashMap<>();

   public PulleyStructureResolver(Level level, List<PulleyStructureResolver.RopeColumn> pulleys) {
      if (pulleys.isEmpty()) {
         throw new IllegalArgumentException("need at least one pulley");
      }

      PulleyStructureResolver.RopeColumn first = pulleys.getFirst();

      for (PulleyStructureResolver.RopeColumn p : pulleys) {
         if (p.pushDirection() != first.pushDirection() || p.extending() != first.extending()) {
            throw new IllegalArgumentException("all pulleys must share push direction and extending mode");
         }
      }

      this.level = level;
      this.pulleys = pulleys;
      this.pulleyPositions = new HashSet<>();

      for (PulleyStructureResolver.RopeColumn p : pulleys) {
         this.pulleyPositions.add(p.pulleyPos());
      }

      this.pushDirection = first.pushDirection();
      this.extending = first.extending();
      this.totalPushLimit = pulleys.size() * CommonConfigs.Redstone.PULLEY_PULL_LIMIT.get();
   }

   private int blocksCountingTowardLimit() {
      int n = 0;

      for (BlockPos p : this.toPush) {
         if (!this.ropePositions.contains(p)) {
            n++;
         }
      }

      return n;
   }

   public boolean resolve() {
      this.toPush.clear();
      this.toDestroy.clear();
      this.ropePositions.clear();
      this.ropesRetractedIntoPulleys.clear();
      this.pulleysWhoseColumnMoves.clear();
      this.ropesPlacedWithoutAnimation.clear();
      List<PulleyStructureResolver.RopeEnd> ropeEnds = new ArrayList<>();

      for (PulleyStructureResolver.RopeColumn pulley : this.pulleys) {
         PulleyStructureResolver.RopeEnd end = this.addRopeColumn(pulley);
         if (end != null) {
            ropeEnds.add(end);
         }
      }

      for (PulleyStructureResolver.RopeEnd end : ropeEnds) {
         if (!this.addWhatHangsOnRope(end)) {
            return false;
         }
      }

      for (int i = 0; i < this.toPush.size(); i++) {
         BlockPos pos = this.toPush.get(i);
         if (!this.ropePositions.contains(pos) && BlockMovementHelper.isSticky(this.level.getBlockState(pos)) && !this.addBranchingBlocks(pos)) {
            return false;
         }
      }

      return true;
   }

   public boolean hasNothingToMove() {
      return this.toPush.isEmpty() && this.toDestroy.isEmpty() && this.ropesPlacedWithoutAnimation.isEmpty();
   }

   @Nullable
   private PulleyStructureResolver.RopeEnd addRopeColumn(PulleyStructureResolver.RopeColumn pulley) {
      int sizeBefore = this.toPush.size();
      Direction ropeDir = pulley.ropeHangDirection();
      BlockPos firstSlot = pulley.pulleyPos().relative(ropeDir);
      BlockPos walkPos = firstSlot;
      if (!this.extending) {
         boolean hasRopeToRetract = InstantPulleyMover.isCorrectRope(pulley.ropeBlock(), this.level.getBlockState(firstSlot), ropeDir);
         if (!hasRopeToRetract) {
            return null;
         }

         this.ropesRetractedIntoPulleys.add(firstSlot);
         walkPos = firstSlot.relative(ropeDir);
      }

      for (; InstantPulleyMover.isCorrectRope(pulley.ropeBlock(), this.level.getBlockState(walkPos), ropeDir); walkPos = walkPos.relative(ropeDir)) {
         if (!this.toPush.contains(walkPos)) {
            this.toPush.add(walkPos);
            this.ropePositions.add(walkPos);
         }
      }

      return new PulleyStructureResolver.RopeEnd(pulley, walkPos, this.toPush.size() > sizeBefore);
   }

   private boolean addWhatHangsOnRope(PulleyStructureResolver.RopeEnd end) {
      PulleyStructureResolver.RopeColumn pulley = end.pulley();
      Direction ropeDir = pulley.ropeHangDirection();
      BlockPos firstSlot = pulley.pulleyPos().relative(ropeDir);
      BlockPos anchorPos = end.anchorPos();
      BlockState anchorState = this.level.getBlockState(anchorPos);
      boolean anchorIsAir = anchorState.isAir();
      boolean nothingHangsOnRope = anchorIsAir || this.pulleyPositions.contains(anchorPos);
      if (nothingHangsOnRope) {
         if (end.movedSomeRope()) {
            this.pulleysWhoseColumnMoves.add(pulley.pulleyPos());
         } else if (this.extending && anchorIsAir) {
            this.ropesPlacedWithoutAnimation.put(firstSlot, pulley.ropeBlock().defaultBlockState());
            this.pulleysWhoseColumnMoves.add(pulley.pulleyPos());
         }

         return true;
      } else {
         if (!isPullable(anchorState, this.level, anchorPos, this.pushDirection, false, ropeDir)) {
            return false;
         }

         if (!this.toPush.contains(anchorPos) && !this.addBlockLine(anchorPos, this.pushDirection)) {
            return false;
         }

         this.pulleysWhoseColumnMoves.add(pulley.pulleyPos());
         return true;
      }
   }

   private boolean addBlockLine(BlockPos originPos, Direction approachDir) {
      BlockState currentState = this.level.getBlockState(originPos);
      if (currentState.isAir()) {
         return true;
      }

      if (!isPullable(currentState, this.level, originPos, this.pushDirection, false, approachDir)) {
         return true;
      }

      if (this.pulleyPositions.contains(originPos)) {
         return true;
      }

      if (this.ropesRetractedIntoPulleys.contains(originPos)) {
         return true;
      }

      if (this.toPush.contains(originPos)) {
         return true;
      }

      int trailingCount = 1;
      if (this.blocksCountingTowardLimit() + trailingCount > this.totalPushLimit) {
         return false;
      }

      while (BlockMovementHelper.isSticky(currentState)) {
         BlockPos trailingPos = originPos.relative(this.pushDirection.getOpposite(), trailingCount);
         BlockState prevTrailingState = currentState;
         currentState = this.level.getBlockState(trailingPos);
         if (currentState.isAir()
            || !BlockMovementHelper.canStickToEachOther(prevTrailingState, currentState, this.pushDirection.getOpposite())
            || !isPullable(currentState, this.level, trailingPos, this.pushDirection, false, this.pushDirection.getOpposite())
            || this.pulleyPositions.contains(trailingPos)
            || this.ropePositions.contains(trailingPos)
            || this.ropesRetractedIntoPulleys.contains(trailingPos)) {
            break;
         }

         if (this.blocksCountingTowardLimit() + ++trailingCount > this.totalPushLimit) {
            return false;
         }
      }

      int addedToThisLine = 0;

      for (int i1 = trailingCount - 1; i1 >= 0; i1--) {
         this.toPush.add(originPos.relative(this.pushDirection.getOpposite(), i1));
         addedToThisLine++;
      }

      int forwardScanStep = 1;

      while (true) {
         BlockPos forwardPos = originPos.relative(this.pushDirection, forwardScanStep);
         boolean reachedPulleyMouth = this.ropesRetractedIntoPulleys.contains(forwardPos);
         if (reachedPulleyMouth) {
            return true;
         }

         int collisionIndex = this.toPush.indexOf(forwardPos);
         if (collisionIndex > -1) {
            this.reorderListAtCollision(addedToThisLine, collisionIndex);

            for (int k = 0; k <= collisionIndex + addedToThisLine; k++) {
               BlockPos mergedPos = this.toPush.get(k);
               if (!this.ropePositions.contains(mergedPos)
                  && BlockMovementHelper.isSticky(this.level.getBlockState(mergedPos))
                  && !this.addBranchingBlocks(mergedPos)) {
                  return false;
               }
            }

            return true;
         }

         currentState = this.level.getBlockState(forwardPos);
         if (currentState.isAir()) {
            return true;
         }

         if (!isPullable(currentState, this.level, forwardPos, this.pushDirection, true, this.pushDirection) || this.pulleyPositions.contains(forwardPos)) {
            return false;
         }

         if (currentState.getPistonPushReaction() == PushReaction.DESTROY) {
            this.toDestroy.add(forwardPos);
            return true;
         }

         if (this.blocksCountingTowardLimit() >= this.totalPushLimit) {
            return false;
         }

         this.toPush.add(forwardPos);
         addedToThisLine++;
         forwardScanStep++;
      }
   }

   private void reorderListAtCollision(int newBlockCount, int collisionIndex) {
      List<BlockPos> beforeCollision = new ArrayList<>(this.toPush.subList(0, collisionIndex));
      List<BlockPos> newlyAdded = new ArrayList<>(this.toPush.subList(this.toPush.size() - newBlockCount, this.toPush.size()));
      List<BlockPos> afterCollisionOld = new ArrayList<>(this.toPush.subList(collisionIndex, this.toPush.size() - newBlockCount));
      this.toPush.clear();
      this.toPush.addAll(beforeCollision);
      this.toPush.addAll(newlyAdded);
      this.toPush.addAll(afterCollisionOld);
   }

   private boolean addBranchingBlocks(BlockPos fromPos) {
      BlockState fromState = this.level.getBlockState(fromPos);

      for (Direction direction : Direction.values()) {
         if (direction.getAxis() != this.pushDirection.getAxis()) {
            BlockPos neighborPos = fromPos.relative(direction);
            BlockState neighborState = this.level.getBlockState(neighborPos);
            if (BlockMovementHelper.canStickToEachOther(neighborState, fromState, direction.getOpposite()) && !this.addBlockLine(neighborPos, direction)) {
               return false;
            }
         }
      }

      return true;
   }

   public Direction getPushDirection() {
      return this.pushDirection;
   }

   public List<BlockPos> getToPush() {
      return this.toPush;
   }

   public List<BlockPos> getToDestroy() {
      return this.toDestroy;
   }

   public Set<BlockPos> getRopesRetractedIntoPulleys() {
      return this.ropesRetractedIntoPulleys;
   }

   public Map<BlockPos, BlockState> getRopesEmergingFromPulleys() {
      Map<BlockPos, BlockState> emergingRopes = new HashMap<>();
      if (!this.extending) {
         return emergingRopes;
      }

      for (PulleyStructureResolver.RopeColumn p : this.pulleys) {
         BlockPos firstSlot = p.pulleyPos().relative(p.ropeHangDirection());
         if (this.toPush.contains(firstSlot)) {
            emergingRopes.put(firstSlot, p.ropeBlock().defaultBlockState());
         }
      }

      return emergingRopes;
   }

   public Set<BlockPos> getPulleysWhoseColumnMoves() {
      return this.pulleysWhoseColumnMoves;
   }

   public Map<BlockPos, BlockState> getRopesPlacedWithoutAnimation() {
      return this.ropesPlacedWithoutAnimation;
   }

   private static boolean isPullable(BlockState state, Level level, BlockPos pos, Direction movementDirection, boolean allowDestroy, Direction approachDir) {
      return state.is(ModTags.ROPE_PUSH_BLACKLIST)
         ? false
         : BlockMovementHelper.isPushableByOurMovers(state, level, pos, movementDirection, allowDestroy, approachDir);
   }

   public record RopeColumn(BlockPos pulleyPos, Block ropeBlock, Direction ropeHangDirection, boolean extending) {
      public Direction pushDirection() {
         return this.extending ? this.ropeHangDirection : this.ropeHangDirection.getOpposite();
      }
   }

   private record RopeEnd(PulleyStructureResolver.RopeColumn pulley, BlockPos anchorPos, boolean movedSomeRope) {
   }
}
