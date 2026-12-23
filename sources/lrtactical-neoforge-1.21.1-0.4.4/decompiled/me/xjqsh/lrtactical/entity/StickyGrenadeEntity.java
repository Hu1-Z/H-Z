package me.xjqsh.lrtactical.entity;

import java.util.Optional;
import java.util.UUID;
import javax.annotation.ParametersAreNonnullByDefault;
import me.xjqsh.lrtactical.compat.sable.SableIntegration;
import me.xjqsh.lrtactical.init.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Rotations;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.EntityType.Builder;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;

public class StickyGrenadeEntity extends GrenadeEntity {
   private static final double BLOCK_ATTACHMENT_OFFSET = 0.15;
   private static final double SUB_LEVEL_LIGHT_PROBE_OFFSET = 1.0;
   public static EntityType<StickyGrenadeEntity> TYPE = Builder.of(StickyGrenadeEntity::new, MobCategory.MISC)
      .setShouldReceiveVelocityUpdates(true)
      .setTrackingRange(64)
      .setUpdateInterval(1)
      .sized(0.3F, 0.3F)
      .noSave()
      .noSummon()
      .fireImmune()
      .build("sticky_grenade_entity");
   private static final EntityDataAccessor<Boolean> STICKED = SynchedEntityData.defineId(StickyGrenadeEntity.class, EntityDataSerializers.BOOLEAN);
   private static final EntityDataAccessor<Integer> STUCK_ENTITY_ID = SynchedEntityData.defineId(StickyGrenadeEntity.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<Rotations> STUCK_OFFSET = SynchedEntityData.defineId(StickyGrenadeEntity.class, EntityDataSerializers.ROTATIONS);
   private static final EntityDataAccessor<Rotations> STUCK_ROTATION = SynchedEntityData.defineId(StickyGrenadeEntity.class, EntityDataSerializers.ROTATIONS);
   private static final EntityDataAccessor<Byte> STUCK_FACE = SynchedEntityData.defineId(StickyGrenadeEntity.class, EntityDataSerializers.BYTE);
   private static final EntityDataAccessor<Optional<UUID>> STUCK_SUB_LEVEL = SynchedEntityData.defineId(
      StickyGrenadeEntity.class, EntityDataSerializers.OPTIONAL_UUID
   );
   private static final EntityDataAccessor<BlockPos> STUCK_PLOT_BLOCK = SynchedEntityData.defineId(StickyGrenadeEntity.class, EntityDataSerializers.BLOCK_POS);
   private static final EntityDataAccessor<Vector3f> STUCK_PLOT_OFFSET = SynchedEntityData.defineId(StickyGrenadeEntity.class, EntityDataSerializers.VECTOR3);
   @Nullable
   private BlockPos stuckBlockPos;
   @Nullable
   private UUID stuckEntityUUID;

   public StickyGrenadeEntity(LivingEntity entity, Level level, int lifeTime) {
      super(TYPE, entity, level, lifeTime);
   }

   public StickyGrenadeEntity(EntityType<StickyGrenadeEntity> type, Level level) {
      super(type, level);
   }

   @Override
   protected void defineSynchedData(net.minecraft.network.syncher.SynchedEntityData.Builder builder) {
      super.defineSynchedData(builder);
      builder.define(STICKED, false);
      builder.define(STUCK_ENTITY_ID, -1);
      builder.define(STUCK_OFFSET, new Rotations(0.0F, 0.0F, 0.0F));
      builder.define(STUCK_ROTATION, new Rotations(0.0F, 0.0F, 0.0F));
      builder.define(STUCK_FACE, (byte)-1);
      builder.define(STUCK_SUB_LEVEL, Optional.empty());
      builder.define(STUCK_PLOT_BLOCK, BlockPos.ZERO);
      builder.define(STUCK_PLOT_OFFSET, new Vector3f());
   }

   @Override
   public boolean shouldBounce() {
      return false;
   }

   @Override
   public void tick() {
      super.tick();
      if ((Boolean)this.entityData.get(STICKED)) {
         this.setDeltaMovement(Vec3.ZERO);
         this.setNoGravity(true);
         if (!this.level().isClientSide && this.stuckBlockPos != null && ((Optional)this.entityData.get(STUCK_SUB_LEVEL)).isEmpty()) {
            BlockState state = this.level().getBlockState(this.stuckBlockPos);
            if (state.isAir()) {
               this.detach();
            }
         }

         int entityId = (Integer)this.entityData.get(STUCK_ENTITY_ID);
         if (entityId != -1) {
            Entity entity = this.level().getEntity(entityId);
            if (entity == null && !this.level().isClientSide && this.stuckEntityUUID != null && this.level() instanceof ServerLevel serverLevel) {
               entity = serverLevel.getEntity(this.stuckEntityUUID);
               if (entity != null) {
                  this.entityData.set(STUCK_ENTITY_ID, entity.getId());
               }
            }

            if (entity != null && entity.isAlive()) {
               Rotations offsetRot = (Rotations)this.entityData.get(STUCK_OFFSET);
               Vec3 offset = new Vec3(offsetRot.getX(), offsetRot.getY(), offsetRot.getZ());
               float yRot = this.getEntityRotation(entity);
               Vec3 rotatedOffset = offset.yRot(-yRot * (float) (Math.PI / 180.0));
               Vec3 newPos = entity.position().add(0.0, entity.getBbHeight() * 0.5, 0.0).add(rotatedOffset);
               this.setPos(newPos);
               Rotations relativeRot = (Rotations)this.entityData.get(STUCK_ROTATION);
               this.setYRot(yRot + relativeRot.getY());
               this.setXRot(relativeRot.getX());
            } else if (!this.level().isClientSide) {
               this.detach();
            }
         }
      }
   }

   public Rotations getStuckOffset() {
      return (Rotations)this.entityData.get(STUCK_OFFSET);
   }

   @Nullable
   public Direction getStuckFace() {
      byte value = (Byte)this.entityData.get(STUCK_FACE);
      return value >= 0 && value <= 5 ? Direction.from3DDataValue(value) : null;
   }

   @Nullable
   public BlockPos getStuckBlockPos() {
      return this.stuckBlockPos;
   }

   @Nullable
   public SableIntegration.AttachmentPose getSubLevelAttachment(@Nullable Float partialTick) {
      UUID id = (UUID)((Optional)this.entityData.get(STUCK_SUB_LEVEL)).orElse(null);
      Direction face = this.getStuckFace();
      if (id != null && face != null) {
         BlockPos blockPos = (BlockPos)this.entityData.get(STUCK_PLOT_BLOCK);
         Vector3f offset = (Vector3f)this.entityData.get(STUCK_PLOT_OFFSET);
         Vec3 plotPosition = blockPos.getCenter().add(offset.x(), offset.y(), offset.z());
         return SableIntegration.attachmentPose(this.level(), id, blockPos, plotPosition, face, partialTick);
      } else {
         return null;
      }
   }

   @NotNull
   public Vec3 getLightProbePosition(float partialTick) {
      SableIntegration.AttachmentPose attachment = this.getSubLevelAttachment(partialTick);
      return attachment != null ? attachment.position().add(attachment.normal().scale(1.0)) : super.getLightProbePosition(partialTick);
   }

   protected void updateRotation() {
      if (!(Boolean)this.entityData.get(STICKED)) {
         super.updateRotation();
      }
   }

   private void alignToVec(Vec3 vec) {
      if (!(vec.lengthSqr() < 1.0E-7)) {
         Vec3 normalized = vec.normalize();
         this.setYRot((float)(Mth.atan2(-normalized.x, normalized.z) * 180.0F / (float)Math.PI));
         this.setXRot((float)(-Mth.atan2(normalized.y, Math.sqrt(normalized.x * normalized.x + normalized.z * normalized.z)) * 180.0F / (float)Math.PI));
         this.yRotO = this.getYRot();
         this.xRotO = this.getXRot();
      }
   }

   @Override
   public ThrowableItemEntity.BounceResult doMultiBounce(Vec3 deltaMovement) {
      if (!(Boolean)this.entityData.get(STICKED)) {
         Vec3 start = this.position();
         Vec3 end = start.add(deltaMovement);
         HitResult hitResult = this.getHitResult(start, end, deltaMovement, x$0 -> this.canHitEntity(x$0), this.level());
         if (hitResult.getType() != Type.MISS) {
            if (!this.level().isClientSide()) {
               this.onHit(hitResult);
            }

            return new ThrowableItemEntity.BounceResult(this.position(), Vec3.ZERO);
         } else {
            return new ThrowableItemEntity.BounceResult(end, deltaMovement);
         }
      } else {
         if (((Optional)this.entityData.get(STUCK_SUB_LEVEL)).isPresent()) {
            SableIntegration.AttachmentPose pose = this.getSubLevelAttachment(null);
            if (pose != null && (this.level().isClientSide || !this.level().getBlockState((BlockPos)this.entityData.get(STUCK_PLOT_BLOCK)).isAir())) {
               return new ThrowableItemEntity.BounceResult(blockAttachmentPosition(pose.position(), pose.normal()), Vec3.ZERO);
            }

            if (!this.level().isClientSide) {
               this.detach();
            }
         }

         return new ThrowableItemEntity.BounceResult(this.position(), Vec3.ZERO);
      }
   }

   @Override
   public void onDeath(@Nullable HitResult hitResult) {
      SableIntegration.AttachmentPose attachment = this.getSubLevelAttachment(null);
      if (attachment != null) {
         this.setPos(blockAttachmentPosition(attachment.position(), attachment.normal()));
      }

      super.onDeath(hitResult);
   }

   public void lerpTo(double pX, double pY, double pZ, float pYRot, float pXRot, int pPosRotationIncrements) {
      if (!(Boolean)this.entityData.get(STICKED) || (Integer)this.entityData.get(STUCK_ENTITY_ID) == -1) {
         super.lerpTo(pX, pY, pZ, pYRot, pXRot, pPosRotationIncrements);
      }
   }

   private void detach() {
      this.entityData.set(STICKED, false);
      this.entityData.set(STUCK_ENTITY_ID, -1);
      this.entityData.set(STUCK_FACE, (byte)-1);
      this.entityData.set(STUCK_SUB_LEVEL, Optional.empty());
      this.setNoGravity(false);
      this.stuckBlockPos = null;
      this.stuckEntityUUID = null;
   }

   @ParametersAreNonnullByDefault
   @Override
   protected void onHit(HitResult result) {
      if (!(Boolean)this.entityData.get(STICKED)) {
         if (result.getType() != Type.MISS) {
            if (result.getType() == Type.BLOCK) {
               BlockHitResult blockResult = (BlockHitResult)result;
               BlockPos resultPos = blockResult.getBlockPos();
               BlockState state = this.level().getBlockState(resultPos);
               SoundEvent event = state.getBlock().getSoundType(state, this.level(), resultPos, this).getStepSound();
               this.level().playSound(null, result.getLocation().x, result.getLocation().y, result.getLocation().z, event, SoundSource.AMBIENT, 2.0F, 1.0F);
               this.level()
                  .playSound(
                     null,
                     result.getLocation().x,
                     result.getLocation().y,
                     result.getLocation().z,
                     (SoundEvent)ModSounds.GRENADE_BOUNCE.get(),
                     SoundSource.AMBIENT,
                     2.0F,
                     1.0F
                  );
               this.entityData.set(STICKED, true);
               this.entityData.set(STUCK_FACE, (byte)blockResult.getDirection().get3DDataValue());
               this.setNoGravity(true);
               this.setDeltaMovement(Vec3.ZERO);
               this.stuckBlockPos = resultPos;
               Vec3 localNormal = Vec3.atLowerCornerOf(blockResult.getDirection().getNormal());
               Vec3 worldNormal = SableIntegration.surfaceNormal(this.level(), blockResult);
               UUID subLevel = SableIntegration.subLevelId(this.level(), resultPos);
               if (subLevel != null) {
                  Vec3 plotHit = SableIntegration.plotHit(this.level(), blockResult).getLocation();
                  this.entityData.set(STUCK_PLOT_BLOCK, resultPos);
                  this.entityData.set(STUCK_PLOT_OFFSET, plotHit.subtract(resultPos.getCenter()).toVector3f());
                  this.entityData.set(STUCK_SUB_LEVEL, Optional.of(subLevel));
               }

               this.setPos(blockAttachmentPosition(result.getLocation(), worldNormal == null ? localNormal : worldNormal));
               this.alignToVec(localNormal);
            } else if (result.getType() == Type.ENTITY) {
               EntityHitResult entityResult = (EntityHitResult)result;
               Entity entity = entityResult.getEntity();
               if (entity == this.getOwner() || entity == this.getVehicle()) {
                  return;
               }

               entity.hurt(entity.damageSources().thrown(this, this.getOwner()), this.getHitDamage());
               this.entityData.set(STICKED, true);
               this.entityData.set(STUCK_FACE, (byte)-1);
               this.setNoGravity(true);
               this.setDeltaMovement(result.getLocation().subtract(this.position()));
               this.stuckEntityUUID = entity.getUUID();
               this.entityData.set(STUCK_ENTITY_ID, entity.getId());
               Vec3 globalOffset = result.getLocation().subtract(entity.position().add(0.0, entity.getBbHeight() * 0.5, 0.0));
               this.alignToVec(globalOffset);
               float entityYRot = this.getEntityRotation(entity);
               Vec3 localOffset = globalOffset.yRot(entityYRot * (float) (Math.PI / 180.0)).scale(0.75);
               this.entityData.set(STUCK_OFFSET, new Rotations((float)localOffset.x, (float)localOffset.y, (float)localOffset.z));
               float relativeYaw = this.getYRot() - entityYRot;
               float relativePitch = this.getXRot();
               this.entityData.set(STUCK_ROTATION, new Rotations(relativePitch, relativeYaw, 0.0F));
            }
         }
      }
   }

   private static Vec3 blockAttachmentPosition(Vec3 hit, Vec3 normal) {
      return hit.add(normal.scale(0.15)).add(0.0, -0.15, 0.0);
   }

   private float getEntityRotation(Entity entity) {
      return entity instanceof LivingEntity livingEntity ? livingEntity.yBodyRot : entity.getYRot();
   }
}
