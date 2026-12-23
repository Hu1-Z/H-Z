package eu.ha3.presencefootsteps.world;

import eu.ha3.presencefootsteps.compat.ContraptionCollidable;
import eu.ha3.presencefootsteps.sound.SoundEngine;
import eu.ha3.presencefootsteps.util.PlayerUtil;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import net.minecraft.client.player.RemotePlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.core.Direction.Axis;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;

public class PFSolver implements Solver {
   private static final double TRAP_DOOR_OFFSET = 0.1;
   private final SoundEngine engine;
   private long lastUpdateTime;
   private final Long2ObjectOpenHashMap<Association> associationCache = new Long2ObjectOpenHashMap();

   public PFSolver(SoundEngine engine) {
      this.engine = engine;
   }

   private BlockState getBlockStateAt(Entity entity, BlockPos pos) {
      Level world = entity.level();
      BlockState state = world.getBlockState(pos);
      if (state.isAir() && entity instanceof ContraptionCollidable collidable) {
         state = collidable.getCollidedStateAt(pos);
      }

      return state.getAppearance(world, pos, Direction.UP, state, pos);
   }

   private AABB getCollider(Entity player) {
      AABB collider = player.getBoundingBox();
      collider = collider.move(0.0, -(collider.minY - Math.floor(collider.minY)), 0.0);
      double expansionRatio = 0.1;
      collider = collider.inflate(expansionRatio);
      if (player.isSprinting()) {
         collider = collider.inflate(0.3, 0.5, 0.3);
      }

      return collider;
   }

   private boolean checkCollision(Level world, BlockState state, BlockPos pos, AABB collider) {
      VoxelShape shape = state.getCollisionShape(world, pos);
      if (shape.isEmpty()) {
         shape = state.getShape(world, pos);
      }

      return shape.isEmpty() || shape.bounds().move(pos).intersects(collider);
   }

   @Override
   public Association findAssociation(AssociationPool associations, LivingEntity ply, BlockPos pos, String strategy) {
      if (!"find_messy_foliage".equals(strategy)) {
         return Association.NOT_EMITTER;
      }

      pos = pos.above();
      BlockState above = this.getBlockStateAt(ply, pos);
      SoundsKey foliage = this.engine.getIsolator().blocks().getAssociation(above, "foliage");
      return foliage.isEmitter() && this.engine.getIsolator().blocks().getAssociation(above, "messy") == SoundsKey.MESSY_GROUND
         ? Association.of(above, pos, ply, SoundsKey.NON_EMITTER, SoundsKey.NON_EMITTER, foliage)
         : Association.NOT_EMITTER;
   }

   @Override
   public Association findAssociation(AssociationPool associations, LivingEntity ply, double verticalOffsetAsMinus, boolean isRightFoot) {
      double rot = Math.toRadians(Mth.wrapDegrees(ply.getYRot()));
      Vec3 pos = ply.position();
      float feetDistanceToCenter = 0.2F * (isRightFoot ? -1 : 1) * PlayerUtil.getScale(ply);
      BlockPos footPos = BlockPos.containing(
         pos.x + Math.cos(rot) * feetDistanceToCenter,
         ply.getBoundingBox().min(Axis.Y) - 0.1 - verticalOffsetAsMinus,
         pos.z + Math.sin(rot) * feetDistanceToCenter
      );
      if (!(ply instanceof RemotePlayer)) {
         Vec3 vel = ply.getDeltaMovement();
         if (vel.lengthSqr() != 0.0 && Math.abs(vel.y) < 0.004) {
            return Association.NOT_EMITTER;
         }
      }

      long time = ply.level().getGameTime();
      if (time != this.lastUpdateTime) {
         this.lastUpdateTime = time;
         this.associationCache.clear();
      }

      Association cached = (Association)this.associationCache.get(footPos.asLong());
      if (cached != null) {
         return cached;
      }

      AABB collider = this.getCollider(ply);
      MutableBlockPos mutableFootPos = footPos.mutable();
      if (feetDistanceToCenter > 1.0F) {
         for (BlockPos underfootPos : BlockPos.withinManhattan(footPos, (int)feetDistanceToCenter, 2, (int)feetDistanceToCenter)) {
            mutableFootPos.set(underfootPos);
            Association assos = this.findAssociation(associations, ply, collider, underfootPos, mutableFootPos);
            if (assos.isResult()) {
               this.associationCache.put(footPos.asLong(), assos);
               return assos;
            }
         }
      }

      Association assos = this.findAssociation(associations, ply, collider, footPos, mutableFootPos);
      this.associationCache.put(footPos.asLong(), assos);
      return assos;
   }

   private Association findAssociation(AssociationPool associations, LivingEntity player, AABB collider, BlockPos originalFootPos, MutableBlockPos pos) {
      Association association;
      if ((association = this.findAssociation(associations, player, pos, collider)).isResult()) {
         return association;
      }

      pos.set(originalFootPos);
      double xdang = (player.getX() - pos.getX()) * 2.0 - 1.0;
      double zdang = (player.getZ() - pos.getZ()) * 2.0 - 1.0;
      if (Math.max(Math.abs(xdang), Math.abs(zdang)) <= 0.2F) {
         return association;
      }

      boolean isXdangMax = Math.abs(xdang) > Math.abs(zdang);
      if ((association = this.findAssociation(
            associations, player, isXdangMax ? pos.move(Direction.EAST, xdang > 0.0 ? 1 : -1) : pos.move(Direction.SOUTH, zdang > 0.0 ? 1 : -1), collider
         ))
         .isResult()) {
         return association;
      }

      pos.set(originalFootPos);
      return this.findAssociation(
         associations, player, isXdangMax ? pos.move(Direction.SOUTH, zdang > 0.0 ? 1 : -1) : pos.move(Direction.EAST, xdang > 0.0 ? 1 : -1), collider
      );
   }

   private Association findAssociation(AssociationPool associations, LivingEntity entity, MutableBlockPos pos, AABB collider) {
      associations.reset();
      BlockState target = this.getBlockStateAt(entity, pos);
      pos.move(Direction.UP);
      boolean hasRain = entity.level().isRainingAt(pos);
      BlockState carpet = this.getBlockStateAt(entity, pos);
      VoxelShape shape = carpet.getShape(entity.level(), pos);
      boolean isValidCarpet = !shape.isEmpty() && shape.max(Axis.Y) < 0.3F;
      SoundsKey association = SoundsKey.UNASSIGNED;
      SoundsKey foliage = SoundsKey.UNASSIGNED;
      SoundsKey wetAssociation = SoundsKey.UNASSIGNED;
      if (isValidCarpet && (association = associations.get(pos, carpet, "carpet")).isEmitter()) {
         target = carpet;
      } else {
         pos.move(Direction.DOWN);
         if (target.isAir()) {
            pos.move(Direction.DOWN);
            BlockState fence = this.getBlockStateAt(entity, pos);
            if ((association = associations.get(pos, fence, "bigger")).isResult()) {
               carpet = target;
               target = fence;
            } else {
               pos.move(Direction.UP);
            }
         }

         if (!association.isResult()) {
            association = associations.get(pos, target, "");
         }

         if (this.engine.getConfig().foliageSoundsVolume.get() > 0
            && (entity.getItemBySlot(EquipmentSlot.FEET).isEmpty() || entity.isSprinting())
            && association.isEmitter()
            && carpet.getCollisionShape(entity.level(), pos).isEmpty()) {
            pos.move(Direction.UP);
            foliage = associations.get(pos, carpet, "foliage");
            pos.move(Direction.DOWN);
         }
      }

      if (association.isResult() && !this.checkCollision(entity.level(), target, pos, collider)) {
         association = SoundsKey.NON_EMITTER;
      }

      if (association.isEmitter()
         && (hasRain || !associations.wasLastMatchGolem() && (target.getFluidState().is(FluidTags.WATER) || carpet.getFluidState().is(FluidTags.WATER)))) {
         wetAssociation = associations.get(pos, target, "wet");
      }

      return Association.of(target, pos, entity, association, wetAssociation, foliage);
   }
}
