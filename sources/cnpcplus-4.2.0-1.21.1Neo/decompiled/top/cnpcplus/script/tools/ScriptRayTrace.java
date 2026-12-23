package top.cnpcplus.script.tools;

import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import noppes.npcs.api.IWorld;
import noppes.npcs.api.NpcAPI;
import noppes.npcs.api.entity.IEntity;

public final class ScriptRayTrace {
   public ScriptRayTrace.Options options(double maxDistance) {
      return this.options(maxDistance, false, false, null, null, null, "COLLIDER", true, true);
   }

   public ScriptRayTrace.Options options(
      double maxDistance,
      boolean includeFluids,
      boolean includePassableBlocks,
      IEntity<?> ignoreEntity,
      Predicate<IEntity<?>> entityFilter,
      Predicate<ScriptWorld.BlockSnapshot> blockFilter,
      String collisionMode,
      boolean traceBlocks,
      boolean traceEntities
   ) {
      return new ScriptRayTrace.Options(
         maxDistance, includeFluids, includePassableBlocks, ignoreEntity, entityFilter, blockFilter, collisionMode, traceBlocks, traceEntities
      );
   }

   public ScriptRayTrace.Result cast(IWorld world, ScriptMath.Ray ray, ScriptRayTrace.Options options) {
      return this.cast(world, ray, options, options.traceBlocks, options.traceEntities);
   }

   public ScriptRayTrace.Result castBlocks(IWorld world, ScriptMath.Ray ray, ScriptRayTrace.Options options) {
      return this.cast(world, ray, options, true, false);
   }

   public ScriptRayTrace.Result castEntities(IWorld world, ScriptMath.Ray ray, ScriptRayTrace.Options options) {
      return this.cast(world, ray, options, false, true);
   }

   private ScriptRayTrace.Result cast(IWorld world, ScriptMath.Ray ray, ScriptRayTrace.Options options, boolean blocks, boolean entities) {
      ServerLevel level = ScriptWorld.level(world);
      double max = options.maxDistance;
      if (max >= 0.0 && max <= 1024.0) {
         Position direction = ray.direction().normalize();
         Position end = ray.origin().add(direction.scale(max));
         if (ScriptWorld.valid(ray.origin()) && ScriptWorld.valid(end) && !direction.isZero()) {
            Block mode = switch (options.collisionMode) {
               case "COLLIDER" -> options.includePassableBlocks ? Block.OUTLINE : Block.COLLIDER;
               case "OUTLINE" -> Block.OUTLINE;
               case "VISUAL" -> Block.VISUAL;
               default -> null;
            };
            if (mode == null) {
               return miss(ray.origin(), 0.0, "INVALID_COLLISION_MODE");
            }

            Vec3 start = ScriptWorld.vec(ray.origin());
            Vec3 finish = ScriptWorld.vec(end);
            Entity ignored = options.ignoreEntity == null ? null : options.ignoreEntity.getMCEntity();
            CollisionContext collision = ignored == null ? CollisionContext.empty() : CollisionContext.of(ignored);
            ClipContext clip = new ClipContext(start, finish, mode, options.includeFluids ? Fluid.ANY : Fluid.NONE, collision);
            ScriptRayTrace.Result hit = (ScriptRayTrace.Result)BlockGetter.traverseBlocks(
               start,
               finish,
               clip,
               (context, mutablePos) -> {
                  BlockPos pos = mutablePos.immutable();
                  if (!ScriptWorld.loaded(level, pos)) {
                     AABB cell = new AABB(pos).inflate(1.0E-6);
                     Vec3 boundary = cell.contains(start) ? start : cell.clip(start, finish).orElse(start);
                     return miss(ScriptWorld.position(boundary), start.distanceTo(boundary), "NOT_LOADED");
                  }

                  if (blocks && !level.isOutsideBuildHeight(pos)) {
                     BlockState state = level.getBlockState(pos);
                     FluidState fluid = state.getFluidState();
                     if (state.isAir() && fluid.isEmpty()) {
                        return null;
                     }

                     ScriptWorld.BlockSnapshot snapshot = ScriptWorld.snapshot(level, pos, state);
                     if (options.blockFilter != null && !options.blockFilter.test(snapshot)) {
                        return null;
                     }

                     BlockHitResult blockHit = level.clipWithInteractionOverride(start, finish, pos, context.getBlockShape(state, level, pos), state);
                     BlockHitResult fluidHit = context.getFluidShape(fluid, level, pos).clip(start, finish, pos);
                     BlockHitResult closestx = fluidHit != null
                           && (blockHit == null || !(blockHit.getLocation().distanceToSqr(start) <= fluidHit.getLocation().distanceToSqr(start)))
                        ? fluidHit
                        : blockHit;
                     if (closestx == null) {
                        return null;
                     }

                     double squaredx = closestx.getLocation().distanceToSqr(start);
                     return new ScriptRayTrace.Result(
                        true,
                        "BLOCK",
                        ScriptWorld.position(closestx.getLocation()),
                        Math.sqrt(squaredx),
                        squaredx,
                        closestx.getDirection().getName(),
                        new ScriptMath.BlockPosition(pos.getX(), pos.getY(), pos.getZ()),
                        null,
                        snapshot,
                        closestx.isInside(),
                        null
                     );
                  } else {
                     return null;
                  }
               },
               context -> miss(end, max, "NO_HIT")
            );
            if (entities && (hit.hitDistance != 0.0 || "NO_HIT".equals(hit.missReason))) {
               double closest = hit.hitDistanceSquared;
               Entity winner = null;
               Vec3 winnerPosition = null;
               Vec3 scanEnd = ScriptWorld.vec(hit.hitPosition);

               for (Entity entity : level.getEntities(ignored, new AABB(start, scanEnd).inflate(1.0), Entity::isPickable)) {
                  AABB bounds = entity.getBoundingBox().inflate(entity.getPickRadius());
                  Vec3 point = bounds.contains(start) ? start : (Vec3)bounds.clip(start, finish).orElse(null);
                  if (point != null) {
                     double squared = point.distanceToSqr(start);
                     if (!(squared > closest)
                        && (squared != closest || "NO_HIT".equals(hit.missReason))
                        && (winner == null || squared != closest || entity.getUUID().compareTo(winner.getUUID()) < 0)
                        && (options.entityFilter == null || options.entityFilter.test(NpcAPI.Instance().getIEntity(entity)))) {
                        winner = entity;
                        winnerPosition = point;
                        closest = squared;
                     }
                  }
               }

               return winner == null
                  ? hit
                  : new ScriptRayTrace.Result(
                     true,
                     "ENTITY",
                     ScriptWorld.position(winnerPosition),
                     Math.sqrt(closest),
                     closest,
                     null,
                     null,
                     NpcAPI.Instance().getIEntity(winner),
                     null,
                     closest == 0.0,
                     null
                  );
            } else {
               return hit;
            }
         } else {
            return miss(ray.origin(), 0.0, "INVALID_RAY");
         }
      } else {
         return miss(ray.origin(), 0.0, "INVALID_DISTANCE");
      }
   }

   private static ScriptRayTrace.Result miss(Position position, double distance, String reason) {
      return new ScriptRayTrace.Result(false, "MISS", position, distance, distance * distance, null, null, null, null, false, reason);
   }

   public record Options(
      double maxDistance,
      boolean includeFluids,
      boolean includePassableBlocks,
      IEntity<?> ignoreEntity,
      Predicate<IEntity<?>> entityFilter,
      Predicate<ScriptWorld.BlockSnapshot> blockFilter,
      String collisionMode,
      boolean traceBlocks,
      boolean traceEntities
   ) {
   }

   public record Result(
      boolean hit,
      String hitType,
      Position hitPosition,
      double hitDistance,
      double hitDistanceSquared,
      String hitFace,
      ScriptMath.BlockPosition blockPosition,
      IEntity<?> entity,
      ScriptWorld.BlockSnapshot blockState,
      boolean isInside,
      String missReason
   ) {
   }
}
