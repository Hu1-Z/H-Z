package frontline.combat.fcp.entity.projectile.Himars;

import com.atsuishio.superbwarfare.config.server.ExplosionConfig;
import com.atsuishio.superbwarfare.entity.projectile.MissileProjectile;
import com.atsuishio.superbwarfare.init.ModDamageTypes;
import com.atsuishio.superbwarfare.init.ModItems;
import com.atsuishio.superbwarfare.init.ModSounds;
import com.atsuishio.superbwarfare.tools.DamageHandler;
import com.atsuishio.superbwarfare.tools.ParticleTool;
import com.atsuishio.superbwarfare.tools.RangeTool;
import com.atsuishio.superbwarfare.tools.ParticleTool.ParticleType;
import com.mojang.logging.LogUtils;
import frontline.combat.fcp.entity.vehicle.Himars.HimarsEntity;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.network.syncher.SynchedEntityData.Builder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Entity.RemovalReason;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.animation.PlayState;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.animation.AnimatableManager.ControllerRegistrar;
import software.bernie.geckolib.util.GeckoLibUtil;

public class HimarsMissileEntity extends MissileProjectile implements GeoEntity {
   private static final EntityDataAccessor<Integer> PILOT = SynchedEntityData.defineId(HimarsMissileEntity.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<Float> HEADING_YAW = SynchedEntityData.defineId(HimarsMissileEntity.class, EntityDataSerializers.FLOAT);
   private static final EntityDataAccessor<Float> HEADING_PITCH = SynchedEntityData.defineId(HimarsMissileEntity.class, EntityDataSerializers.FLOAT);
   private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
   private static final int BOOST = 8;
   private static final float MAX_TURN = 1.5F;
   private static final float MAX_TURN_COORD = 2.5F;
   private static final float TURN_RAMP = 0.15F;
   private static final double DIVE_LEAD = 70.0;
   private static final double CRUISE_LOOKAHEAD = 150.0;
   private static final double CLIENT_EASE = 0.5;
   @Nullable
   private UUID launcher;
   private float aimYaw;
   private float aimPitch;
   @Nullable
   private Vec3 serverPos;

   public HimarsMissileEntity(EntityType<? extends HimarsMissileEntity> type, Level level) {
      super(type, level);
      this.noCulling = true;
      this.setDistracted(false);
   }

   protected void defineSynchedData(Builder builder) {
      super.defineSynchedData(builder);
      builder.define(PILOT, -1);
      builder.define(HEADING_YAW, Float.NaN);
      builder.define(HEADING_PITCH, Float.NaN);
   }

   public void remove(RemovalReason reason) {
      LogUtils.getLogger()
         .info(
            "[HIMARS-DBG] MISSILE {} removed: id={} reason={} t={} pos={} pilot={}",
            new Object[]{
               this.level().isClientSide() ? "CLIENT" : "SERVER",
               this.getId(),
               reason,
               this.tickCount,
               String.format("%.0f,%.0f,%.0f", this.getX(), this.getY(), this.getZ()),
               this.pilotId()
            }
         );
      super.remove(reason);
   }

   public boolean isAlwaysTicking() {
      return this.level() != null && this.level().isClientSide();
   }

   public void lerpTo(double x, double y, double z, float yRot, float xRot, int steps) {
      this.serverPos = new Vec3(x, y, z);
   }

   public int pilotId() {
      return (Integer)this.entityData.get(PILOT);
   }

   public void setPilotAim(ServerPlayer player, float yaw, float pitch) {
      if (player.getId() == this.pilotId()) {
         this.aimYaw = yaw;
         this.aimPitch = Mth.clamp(pitch, -90.0F, 90.0F);
      }
   }

   @NotNull
   protected Item getDefaultItem() {
      return (Item)ModItems.EXTRA_LARGE_ANTI_GROUND_MISSILE.get();
   }

   public void onHitEntity(@NotNull EntityHitResult result) {
      super.onHitEntity(result);
      Entity entity = result.getEntity();
      if (entity != this.getOwner() && (this.getOwner() == null || entity != this.getOwner().getVehicle()) && !(entity instanceof HimarsMissileEntity)) {
         if (this.level() instanceof ServerLevel) {
            DamageHandler.doDamage(entity, ModDamageTypes.causeProjectileHitDamage(this.level().registryAccess(), this, this.getOwner()), this.getDamage());
            if (entity instanceof LivingEntity) {
               entity.invulnerableTime = 0;
            }

            this.explode(result.getLocation());
            this.discard();
         }
      }
   }

   public void onHitBlock(@NotNull BlockHitResult hit) {
      super.onHitBlock(hit);
      if (this.level() instanceof ServerLevel) {
         BlockPos pos = hit.getBlockPos();
         if (this.level().getBlockState(pos).getBlock().defaultDestroyTime() != -1.0F
            && (Boolean)ExplosionConfig.EXPLOSION_DESTROY.get()
            && (Boolean)ExplosionConfig.EXTRA_EXPLOSION_EFFECT.get()) {
            this.level().destroyBlock(pos, true);
         }

         this.explode(hit.getLocation());
         this.discard();
      }
   }

   private void explode(Vec3 pos) {
      new com.atsuishio.superbwarfare.tools.CustomExplosion.Builder(this)
         .damageSource(ModDamageTypes.causeProjectileExplosionDamage(this.level().registryAccess(), this, this.getOwner()))
         .attacker(this.getOwner())
         .damage(this.getExplosionDamage())
         .radius(this.getExplosionRadius())
         .position(pos)
         .withParticleType(ParticleType.GIANT)
         .explode();
   }

   private void dropPilot() {
      if (this.pilotId() >= 0) {
         this.entityData.set(PILOT, -1);
      }
   }

   @Nullable
   private Vec3 tvHeading() {
      Entity owner = this.getOwner();
      if (owner instanceof Player && owner.getVehicle() instanceof HimarsEntity himars) {
         if (this.launcher == null) {
            if (this.tickCount > 5) {
               return null;
            }

            this.launcher = himars.getUUID();
            this.aimYaw = this.getYRot();
            this.aimPitch = this.getXRot();
            this.entityData.set(PILOT, owner.getId());
            himars.setTvMissile(this);
         }

         if (this.pilotId() < 0) {
            return null;
         }

         if (this.launcher.equals(himars.getUUID()) && himars.getSeatIndex(owner) == himars.getTurretControllerIndex()) {
            return Vec3.directionFromRotation(this.aimPitch, this.aimYaw);
         }

         this.dropPilot();
         return null;
      } else {
         this.dropPilot();
         return null;
      }
   }

   public void tick() {
      if (this.level().isClientSide()) {
         this.setLife(Integer.MAX_VALUE);
      }

      super.tick();
      this.largeTrail();
      Vec3 toVec = null;
      float maxTurn = 1.5F;
      if (this.level() instanceof ServerLevel) {
         if (this.getGuideType() == 1) {
            Vec3 target = this.getTargetPos();
            Vec3 flat = new Vec3(target.x - this.getX(), 0.0, target.z - this.getZ());
            double dis = flat.length();
            Vec3 aim = target;
            if (dis > this.ceiling() - target.y + 70.0) {
               Vec3 ahead = this.position().add(flat.scale(Math.min(150.0, dis) / dis));
               aim = new Vec3(ahead.x, this.ceiling(), ahead.z);
            }

            toVec = RangeTool.calculateFiringSolution(this.position(), aim, Vec3.ZERO, this.getDeltaMovement().length(), 0.0);
            maxTurn = 2.5F;
         } else {
            toVec = this.tvHeading();
         }
      }

      if (this.tickCount > 8) {
         this.setDeltaMovement(this.getDeltaMovement().scale(0.05).add(this.getLookAngle().scale(8.0)));
         this.setDeltaMovement(this.getDeltaMovement().multiply(0.85, 0.85, 0.85));
         if (toVec != null) {
            this.turn(toVec, Mth.clamp((this.tickCount - 8) * 0.15F, 0.0F, maxTurn));
         }
      } else {
         this.setDeltaMovement(this.getDeltaMovement().add(0.0, -0.03, 0.0).multiply(0.99, 0.99, 0.99));
      }

      if (this.level().isClientSide()) {
         if (this.serverPos != null) {
            this.setPos(new Vec3(this.xo, this.yo, this.zo).lerp(this.serverPos, 0.5));
         }

         float yaw = (Float)this.entityData.get(HEADING_YAW);
         float pitch = (Float)this.entityData.get(HEADING_PITCH);
         if (!Float.isNaN(yaw) && !Float.isNaN(pitch)) {
            this.setYRot(yaw);
            this.setXRot(pitch);
         }
      } else {
         if (this.getGuideType() == 1) {
            this.holdCeiling();
         }

         this.entityData.set(HEADING_YAW, this.getYRot());
         this.entityData.set(HEADING_PITCH, this.getXRot());
      }

      if (this.tickCount == 8) {
         this.level().playSound(null, BlockPos.containing(this.position()), (SoundEvent)ModSounds.MISSILE_START.get(), SoundSource.PLAYERS, 4.0F, 1.0F);
         if (this.level() instanceof ServerLevel server) {
            ParticleTool.sendParticle(server, ParticleTypes.CLOUD, this.xo, this.yo, this.zo, 15, 0.8, 0.8, 0.8, 0.01, true);
            ParticleTool.sendParticle(server, ParticleTypes.CAMPFIRE_COSY_SMOKE, this.xo, this.yo, this.zo, 10, 0.8, 0.8, 0.8, 0.01, true);
         }
      }
   }

   private double ceiling() {
      return this.level().getMaxBuildHeight() - 2;
   }

   private void holdCeiling() {
      double ceiling = this.ceiling();
      if (this.getY() > ceiling) {
         this.setPos(this.getX(), ceiling, this.getZ());
      }

      if (this.getY() >= ceiling - 0.5) {
         if (this.getXRot() < 0.0F) {
            this.setXRot(0.0F);
         }

         Vec3 v = this.getDeltaMovement();
         if (v.y > 0.0) {
            this.setDeltaMovement(v.x, 0.0, v.z);
         }
      }
   }

   protected double getDefaultGravity() {
      return this.tickCount < 8 ? 0.15 : super.getDefaultGravity();
   }

   private PlayState movementPredicate(AnimationState<HimarsMissileEntity> event) {
      return event.setAndContinue(RawAnimation.begin().thenLoop("animation.jvm.idle"));
   }

   public void registerControllers(ControllerRegistrar data) {
      data.add(new AnimationController(this, "movement", 0, this::movementPredicate));
   }

   public AnimatableInstanceCache getAnimatableInstanceCache() {
      return this.cache;
   }

   @NotNull
   public SoundEvent getSound() {
      return (SoundEvent)ModSounds.ROCKET_FLY.get();
   }

   public float getVolume() {
      return 0.8F;
   }

   public float getMaxHealth() {
      return 70.0F;
   }
}
