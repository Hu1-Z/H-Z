package net.mehvahdjukaar.supplementaries.common.entities.controllers;

import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.core.Direction.Axis;
import net.minecraft.core.Direction.Plane;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.CollisionGetter;
import net.minecraft.world.level.PathNavigationRegion;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.pathfinder.Node;
import net.minecraft.world.level.pathfinder.NodeEvaluator;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.level.pathfinder.PathfindingContext;
import net.minecraft.world.level.pathfinder.Target;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

public class BoatNodeEvaluator extends NodeEvaluator {
   private static final double HULL_DRAFT = 0.4;
   private static final int MAX_DROP = 3;
   private static final float WATER_MALUS = 0.0F;
   private static final float IMPASSABLE = -1.0F;
   private final Long2ObjectMap<PathType> pathTypeCache = new Long2ObjectOpenHashMap();
   private final Node[] straightNeighbors = new Node[Plane.HORIZONTAL.length()];
   private Entity boat;

   public void prepare(PathNavigationRegion level, Mob mob) {
      super.prepare(level, mob);
      Entity vehicle = mob.getVehicle();
      this.boat = (Entity)(vehicle != null ? vehicle : mob);
      this.entityWidth = Mth.floor(this.boat.getBbWidth() + 1.0F);
      this.entityDepth = this.entityWidth;
      this.entityHeight = Mth.floor(mob.getBbHeight() + 1.0F);
   }

   public void done() {
      this.pathTypeCache.clear();
      this.boat = null;
      super.done();
   }

   public Node getStart() {
      int x = this.footprintOrigin(this.boat.getX());
      int z = this.footprintOrigin(this.boat.getZ());
      int y = this.findSurfaceY(this.boat.getBlockX(), this.boat.getBlockY(), this.boat.getBlockZ());
      Node node = this.getNode(x, y, z);
      node.type = this.getCachedPathType(x, y, z);
      node.costMalus = getMalus(node.type);
      return node;
   }

   private int footprintOrigin(double coord) {
      return Mth.floor(coord - this.entityWidth * 0.5 + 0.5);
   }

   private int findSurfaceY(int x, int y, int z) {
      CollisionGetter level = this.currentContext.level();
      MutableBlockPos pos = new MutableBlockPos(x, y, z);
      if (!level.getFluidState(pos).is(FluidTags.WATER)) {
         if (!level.getFluidState(pos.move(Direction.DOWN)).is(FluidTags.WATER)) {
            return y;
         }

         y--;
      }

      while (level.getFluidState(pos.set(x, y + 1, z)).is(FluidTags.WATER)) {
         y++;
      }

      return y;
   }

   public Target getTarget(double x, double y, double z) {
      return this.getTargetNodeAt(x, y, z);
   }

   public int getNeighbors(Node[] outputArray, Node node) {
      int count = 0;

      for (Direction dir : Plane.HORIZONTAL) {
         Node neighbor = this.findNeighbor(node.x + dir.getStepX(), node.y, node.z + dir.getStepZ());
         this.straightNeighbors[dir.get2DDataValue()] = neighbor;
         if (isNeighborValid(neighbor)) {
            outputArray[count++] = neighbor;
         }
      }

      for (Direction dir : Plane.HORIZONTAL) {
         Direction clockWise = dir.getClockWise();
         Node side1 = this.straightNeighbors[dir.get2DDataValue()];
         Node side2 = this.straightNeighbors[clockWise.get2DDataValue()];
         if (canCutDiagonal(node, side1) && canCutDiagonal(node, side2)) {
            Node neighbor = this.findNeighbor(node.x + dir.getStepX() + clockWise.getStepX(), node.y, node.z + dir.getStepZ() + clockWise.getStepZ());
            if (isNeighborValid(neighbor)) {
               outputArray[count++] = neighbor;
            }
         }
      }

      return count;
   }

   private static boolean isNeighborValid(@Nullable Node neighbor) {
      return neighbor != null && !neighbor.closed && neighbor.costMalus >= 0.0F;
   }

   private static boolean canCutDiagonal(Node from, @Nullable Node side) {
      return side != null && side.costMalus >= 0.0F && side.y == from.y;
   }

   private Node findNeighbor(int x, int y, int z) {
      PathType type = this.getCachedPathType(x, y, z);
      if (type == PathType.WATER) {
         return this.getNodeWithType(x, y, z, type);
      }

      if (type == PathType.OPEN) {
         for (int drop = 1; drop <= 3; drop++) {
            PathType below = this.getCachedPathType(x, y - drop, z);
            if (below == PathType.WATER) {
               return this.getNodeWithType(x, y - drop, z, below);
            }

            if (below != PathType.OPEN) {
               break;
            }
         }
      }

      return this.getNodeWithType(x, y, z, type);
   }

   private Node getNodeWithType(int x, int y, int z, PathType type) {
      Node node = this.getNode(x, y, z);
      node.type = type;
      node.costMalus = Math.max(node.costMalus, getMalus(type));
      return node;
   }

   private static float getMalus(PathType type) {
      return type == PathType.WATER ? 0.0F : -1.0F;
   }

   public float getPathfindingMalus(PathType type, Mob mob) {
      return getMalus(type);
   }

   private PathType getCachedPathType(int x, int y, int z) {
      return (PathType)this.pathTypeCache.computeIfAbsent(BlockPos.asLong(x, y, z), l -> this.getPathTypeOfMob(this.currentContext, x, y, z, this.mob));
   }

   public PathType getPathType(Mob mob, BlockPos pos) {
      this.entityHeight = Mth.floor(mob.getBbHeight() + 1.0F);
      return super.getPathType(mob, pos);
   }

   public PathType getPathType(PathfindingContext context, int x, int y, int z) {
      return this.getColumnType(context.level(), x, y, z);
   }

   public PathType getPathTypeOfMob(PathfindingContext context, int x, int y, int z, Mob mob) {
      boolean anyWater = false;

      for (int dx = 0; dx < this.entityWidth; dx++) {
         for (int dz = 0; dz < this.entityDepth; dz++) {
            PathType column = this.getColumnType(context.level(), x + dx, y, z + dz);
            if (column == PathType.BLOCKED) {
               return PathType.BLOCKED;
            }

            anyWater |= column == PathType.WATER;
         }
      }

      return anyWater ? PathType.WATER : PathType.OPEN;
   }

   private PathType getColumnType(CollisionGetter level, int x, int y, int z) {
      MutableBlockPos pos = new MutableBlockPos(x, y, z);
      BlockState state = level.getBlockState(pos);
      FluidState fluid = state.getFluidState();
      boolean isWater = fluid.is(FluidTags.WATER);
      if (!isWater && !fluid.isEmpty()) {
         return PathType.BLOCKED;
      }

      if (!hullClears(state, level, pos)) {
         return PathType.BLOCKED;
      }

      for (int dy = 1; dy < this.entityHeight; dy++) {
         pos.set(x, y + dy, z);
         if (!isHeadroom(level.getBlockState(pos), level, pos)) {
            return PathType.BLOCKED;
         }
      }

      return isWater ? PathType.WATER : PathType.OPEN;
   }

   private static boolean hullClears(BlockState state, CollisionGetter level, BlockPos pos) {
      VoxelShape shape = state.getCollisionShape(level, pos);
      return shape.isEmpty() || shape.max(Axis.Y) <= 0.4;
   }

   private static boolean isHeadroom(BlockState state, CollisionGetter level, BlockPos pos) {
      return state.getFluidState().isEmpty() && state.getCollisionShape(level, pos).isEmpty();
   }
}
