package net.mehvahdjukaar.supplementaries.common.entities.controllers;

import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.SectionPos;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.network.protocol.game.DebugPackets;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.level.pathfinder.PathFinder;
import net.minecraft.world.phys.Vec3;

public class BoatPathNavigation extends PathNavigation {
   private static final float MIN_FOLLOW_RANGE = 24.0F;
   private static final int VISITED_NODES_MULTIPLIER = 2;

   public BoatPathNavigation(Mob mob, Level level) {
      super(mob, level);
   }

   protected PathFinder createPathFinder(int maxVisitedNodes) {
      this.nodeEvaluator = new BoatNodeEvaluator();
      return new PathFinder(this.nodeEvaluator, maxVisitedNodes * 2);
   }

   private Entity getBoat() {
      Entity vehicle = this.mob.getControlledVehicle();
      return (Entity)(vehicle != null ? vehicle : this.mob);
   }

   protected boolean canUpdatePath() {
      Entity vehicle = this.mob.getControlledVehicle();
      return vehicle != null && !vehicle.isUnderWater();
   }

   protected Vec3 getTempMobPos() {
      return this.getBoat().position();
   }

   protected double getGroundY(Vec3 vec) {
      return this.getBoat().getY();
   }

   public void tick() {
      this.tick++;
      if (this.hasDelayedRecomputation) {
         this.recomputePath();
      }

      if (!this.isDone()) {
         if (this.canUpdatePath()) {
            this.followThePath();
         }

         DebugPackets.sendPathFindingPacket(this.level, this.mob, this.path, this.maxDistanceToWaypoint);
         if (!this.isDone()) {
            Vec3 wanted = this.getNextWaypoint();
            this.mob.getMoveControl().setWantedPosition(wanted.x, this.getGroundY(wanted), wanted.z, this.speedModifier);
         }
      }
   }

   private Vec3 getNextWaypoint() {
      return this.path.getEntityPosAtNode(this.getBoat(), this.path.getNextNodeIndex());
   }

   protected void followThePath() {
      Entity boat = this.getBoat();
      Vec3 pos = this.getTempMobPos();
      this.maxDistanceToWaypoint = boat.getBbWidth() > 0.75F ? boat.getBbWidth() / 2.0F : 0.75F - boat.getBbWidth() / 2.0F;
      Vec3 waypoint = this.getNextWaypoint();
      double dx = Math.abs(pos.x - waypoint.x);
      double dy = Math.abs(pos.y - waypoint.y);
      double dz = Math.abs(pos.z - waypoint.z);
      boolean reached = dx < this.maxDistanceToWaypoint && dz < this.maxDistanceToWaypoint && dy < 1.0;
      if (reached || this.canCutCorner(this.path.getNextNode().type) && this.shouldTargetNextNodeInDirection(pos)) {
         this.path.advance();
      }

      this.doStuckDetection(pos);
   }

   protected boolean canMoveDirectly(Vec3 from, Vec3 to) {
      return isClearForMovementBetween(this.mob, from, to, false);
   }

   protected Path createPath(Set<BlockPos> targets, int regionOffset, boolean offsetUpward, int accuracy) {
      float followRange = (float)this.mob.getAttributeValue(Attributes.FOLLOW_RANGE);
      return this.createPath(targets, regionOffset, offsetUpward, accuracy, Math.max(followRange, 24.0F));
   }

   public Path createPath(Entity entity, int accuracy) {
      return this.createPath(entity.blockPosition(), accuracy);
   }

   public Path createPath(BlockPos pos, int accuracy) {
      LevelChunk chunk = this.level.getChunkSource().getChunkNow(SectionPos.blockToSectionCoord(pos.getX()), SectionPos.blockToSectionCoord(pos.getZ()));
      return chunk == null ? null : super.createPath(this.toSurfaceTarget(chunk, pos), accuracy);
   }

   private BlockPos toSurfaceTarget(LevelChunk chunk, BlockPos pos) {
      MutableBlockPos p = pos.mutable();

      while (p.getY() > this.level.getMinBuildHeight() && chunk.getBlockState(p).isAir()) {
         p.move(Direction.DOWN);
      }

      if (!chunk.getFluidState(p).is(FluidTags.WATER)) {
         return pos;
      }

      while (p.getY() < this.level.getMaxBuildHeight() && chunk.getFluidState(p.above()).is(FluidTags.WATER)) {
         p.move(Direction.UP);
      }

      return p.immutable();
   }

   public boolean isStableDestination(BlockPos pos) {
      return super.isStableDestination(pos) || this.level.getFluidState(pos).is(FluidTags.WATER);
   }

   public void setCanFloat(boolean canSwim) {
   }

   public boolean canFloat() {
      return true;
   }
}
