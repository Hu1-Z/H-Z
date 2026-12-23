package frontline.combat.fcp.entity.vehicle.Himars;

import com.atsuishio.superbwarfare.data.gun.GunData;
import com.atsuishio.superbwarfare.data.gun.value.ReloadState;
import com.atsuishio.superbwarfare.entity.vehicle.damage.DamageModifier;
import com.mojang.logging.LogUtils;
import frontline.combat.fcp.entity.projectile.Himars.HimarsMissileEntity;
import frontline.combat.fcp.entity.vehicle.CamoVehicleBase;
import frontline.combat.fcp.entity.vehicle.SteerableVehicle;
import frontline.combat.fcp.entity.vehicle.VehicleInventory;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.network.syncher.SynchedEntityData.Builder;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;

public class HimarsEntity extends CamoVehicleBase implements SteerableVehicle {
   public static final String MAIN = "Main";
   public static final int COORDINATE_MODE = 1;
   public static final float COORD_ELEVATION = 20.0F;
   private static final double ON_TARGET = 1.5;
   private static final EntityDataAccessor<Float> STEERING_ANGLE = SynchedEntityData.defineId(HimarsEntity.class, EntityDataSerializers.FLOAT);
   private static final EntityDataAccessor<Optional<BlockPos>> COORD_TARGET = SynchedEntityData.defineId(
      HimarsEntity.class, EntityDataSerializers.OPTIONAL_BLOCK_POS
   );
   public int INVENTORY_SIZE = 18;
   private float prevSteeringAngle;
   private float wheelRotation;
   private float prevWheelRotation;
   @Nullable
   private LivingEntity pendingShooter;
   private boolean shotPending;
   private int lastMode = -1;
   private int lastAmmo;
   private int lastReloadTime;
   @Nullable
   private ReloadState lastReloadState;
   @Nullable
   private HimarsMissileEntity tvMissile;
   public static boolean localTvViewAway;
   private static final Logger DBG = LogUtils.getLogger();
   private int dbgUntil;

   public HimarsEntity(EntityType<HimarsEntity> type, Level world) {
      super(type, world);
   }

   @Override
   public int inventorySize() {
      return this.INVENTORY_SIZE;
   }

   @Override
   public VehicleInventory.InventoryStyle inventoryStyle() {
      return VehicleInventory.InventoryStyle.GRID;
   }

   @Override
   protected void defineSynchedData(Builder builder) {
      super.defineSynchedData(builder);
      builder.define(STEERING_ANGLE, 0.0F);
      builder.define(COORD_TARGET, Optional.empty());
   }

   public boolean coordinateMode() {
      GunData data = this.getGunData("Main");
      return data != null && data.selectedAmmoType.get() == 1;
   }

   public int missilesLoaded() {
      return this.getAmmoCount("Main");
   }

   public void setCoordTarget(@Nullable BlockPos pos) {
      this.entityData.set(COORD_TARGET, Optional.ofNullable(pos));
   }

   @Nullable
   private Vec3 coordTarget() {
      return ((Optional)this.entityData.get(COORD_TARGET)).<Vec3>map(BlockPos::getCenter).orElse(null);
   }

   private boolean gunnerSeated() {
      return this.getNthEntity(this.getTurretControllerIndex()) != null;
   }

   public void setTvMissile(@Nullable HimarsMissileEntity missile) {
      this.tvMissile = missile;
   }

   @Nullable
   public HimarsMissileEntity tvMissileOf(Entity pilot) {
      return this.flyingTvMissile() && this.tvMissile.pilotId() == pilot.getId() && this.tvMissile.level() == this.level() ? this.tvMissile : null;
   }

   private boolean flyingTvMissile() {
      if (this.tvMissile != null && (!this.tvMissile.isAlive() || this.tvMissile.pilotId() < 0)) {
         this.tvMissile = null;
      }

      return this.tvMissile != null;
   }

   public void vehicleShoot(@Nullable LivingEntity living, @Nullable UUID uuid, @Nullable Vec3 targetPos) {
      if (this.level().isClientSide() || this.coordinateMode() || !this.flyingTvMissile()) {
         if (this.level().isClientSide() || this.isWreck() || !this.coordinateMode()) {
            super.vehicleShoot(living, uuid, targetPos);
         } else if (targetPos == null) {
            if (living instanceof Player player) {
               player.displayClientMessage(Component.translatable("tips.fcp.himars.no_coordinates"), true);
            }
         } else {
            GunData data = this.getGunData("Main");
            if (data != null && data.canShoot(this.getAmmoSupplier())) {
               this.setCoordTarget(BlockPos.containing(targetPos));
               this.pendingShooter = living;
               this.shotPending = true;
            }
         }
      }
   }

   @Nullable
   private Vec3 layDirection() {
      Vec3 target = this.coordTarget();
      if (target == null) {
         return null;
      }

      Vec3 to = this.position().vectorTo(target);
      double flat = Math.sqrt(to.x * to.x + to.z * to.z);
      if (flat < 0.001) {
         return null;
      }

      double up = Math.tan(Math.toRadians(20.0)) * flat;
      return new Vec3(to.x, up, to.z).normalize();
   }

   @Nullable
   private Vec3 lockedLay() {
      return this.coordinateMode() && !this.isWreck() ? this.layDirection() : null;
   }

   public void adjustTurretAngle() {
      Vec3 lay = this.lockedLay();
      if (lay == null) {
         super.adjustTurretAngle();
      } else {
         this.turretAutoAimFromVector(lay);
      }
   }

   private void stowLauncher() {
      if (!this.isWreck()) {
         this.setTurretYRot(Mth.approachDegrees(this.getTurretYRot(), 0.0F, this.getTurretTurnYSpeed()));
         this.setTurretXRot(Mth.approach(this.getTurretXRot(), 0.0F, this.getTurretTurnXSpeed()));
      }
   }

   private void tickCoordinateFire() {
      if (this.shotPending && !this.level().isClientSide()) {
         Vec3 lay = this.lockedLay();
         if (lay != null && this.gunnerSeated()) {
            double off = Math.toDegrees(Math.acos(Mth.clamp(this.getBarrelVector(1.0F).normalize().dot(lay), -1.0, 1.0)));
            if (off <= 1.5) {
               this.shotPending = false;
               super.vehicleShoot(this.pendingShooter, (UUID)null, this.coordTarget());
            }
         } else {
            this.shotPending = false;
         }
      }
   }

   private void keepLoadOnModeSwitch() {
      if (!this.level().isClientSide()) {
         GunData data = this.getGunData("Main");
         if (data != null && this.lastMode >= 0 && data.selectedAmmoType.get() != this.lastMode) {
            int ammo = this.lastAmmo;
            int reloadTime = this.lastReloadTime;
            ReloadState reloadState = this.lastReloadState;
            this.modifyGunData("Main", d -> {
               d.ammo.set(ammo);
               if (reloadTime > 0 && reloadState != null) {
                  d.reload.setState(reloadState);
                  d.reload.setTime(reloadTime);
               }
            });
         }
      }
   }

   private void rememberLoad() {
      if (!this.level().isClientSide()) {
         GunData data = this.getGunData("Main");
         if (data != null) {
            this.lastMode = data.selectedAmmoType.get();
            this.lastAmmo = data.ammo.get();
            this.lastReloadTime = data.reload.time();
            this.lastReloadState = data.reload.state();
         }
      }
   }

   @Override
   public float getSteeringAngle() {
      return (Float)this.entityData.get(STEERING_ANGLE);
   }

   public void setSteeringAngle(float angle) {
      this.entityData.set(STEERING_ANGLE, angle);
   }

   @Override
   public float getPrevSteeringAngle() {
      return this.prevSteeringAngle;
   }

   public float getWheelRotation() {
      return this.wheelRotation;
   }

   public float getPrevWheelRotation() {
      return this.prevWheelRotation;
   }

   public DamageModifier getDamageModifier() {
      return super.getDamageModifier().custom((entity, source, damage) -> this.getSourceAngle(source, 0.4F) * damage);
   }

   @Override
   public void addAdditionalSaveData(CompoundTag compound) {
      super.addAdditionalSaveData(compound);
      compound.putFloat("SteeringAngle", this.getSteeringAngle());
   }

   @Override
   public void readAdditionalSaveData(CompoundTag compound) {
      super.readAdditionalSaveData(compound);
      if (compound.contains("SteeringAngle")) {
         this.setSteeringAngle(compound.getFloat("SteeringAngle"));
      }
   }

   @Override
   public void tick() {
      boolean hold = this.level().isClientSide() && !this.isControlledByLocalInstance() && (this.localViewAway() || !this.groundLoaded());
      this.debugLog(hold);
      if (hold) {
         this.setDeltaMovement(Vec3.ZERO);
      } else {
         super.tick();
         this.keepToServerHeight();
      }
   }

   private void keepToServerHeight() {
      if (this.level().isClientSide() && !this.isControlledByLocalInstance()) {
         double serverY = this.getPositionCodec().decode(0L, 0L, 0L).y;
         if (this.getY() < serverY - 0.05) {
            this.setPos(this.getX(), serverY, this.getZ());
            this.setDeltaMovement(this.getDeltaMovement().multiply(1.0, 0.0, 1.0));
         }
      }
   }

   private void debugLog(boolean hold) {
      boolean flying = this.flyingTvMissile() || this.level().isClientSide() && localTvViewAway;
      if (flying) {
         this.dbgUntil = this.tickCount + 200;
      }

      if (this.tickCount <= this.dbgUntil && this.tickCount % 5 == 0) {
         String passengers = this.getPassengers().stream().map(p -> String.format("%s y=%.2f", p.getName().getString(), p.getY())).toList().toString();
         DBG.info(
            "[HIMARS-DBG] {} t={} id={} y={} dy={} hold={} viewAway={} ground={} chunk={} passengers={}",
            new Object[]{
               this.level().isClientSide() ? "CLIENT" : "SERVER",
               this.tickCount,
               this.getId(),
               String.format("%.2f", this.getY()),
               String.format("%.3f", this.getDeltaMovement().y),
               hold,
               localTvViewAway,
               this.groundLoaded(),
               this.level().hasChunkAt(this.blockPosition()),
               passengers
            }
         );
      }
   }

   private boolean localViewAway() {
      return localTvViewAway && this.getPassengers().stream().anyMatch(p -> p instanceof Player player && player.isLocalPlayer());
   }

   private boolean groundLoaded() {
      AABB box = this.getBoundingBox().inflate(16.0);
      return this.level().hasChunksAt(Mth.floor(box.minX), Mth.floor(box.minZ), Mth.floor(box.maxX), Mth.floor(box.maxZ));
   }

   public void baseTick() {
      this.keepLoadOnModeSwitch();
      super.baseTick();
      if (!this.gunnerSeated()) {
         this.stowLauncher();
      }

      this.tickCoordinateFire();
      this.rememberLoad();
      this.prevSteeringAngle = this.getSteeringAngle();
      float angle = this.getSteeringAngle();
      double speed = Math.sqrt(this.getDeltaMovement().x * this.getDeltaMovement().x + this.getDeltaMovement().z * this.getDeltaMovement().z);
      boolean moving = speed > 0.05;
      if (this.leftInputDown() && !this.rightInputDown()) {
         angle = Math.min(35.0F, angle + 2.0F);
         this.setSteeringAngle(angle);
      } else if (this.rightInputDown() && !this.leftInputDown()) {
         angle = Math.max(-35.0F, angle - 2.0F);
         this.setSteeringAngle(angle);
      } else if (moving && Math.abs(angle) > 0.5F) {
         angle *= 0.9F;
         this.setSteeringAngle(angle);
      }

      if (moving && Math.abs(angle) > 1.0F) {
         this.setYRot(this.getYRot() + angle * 0.009F * (float)speed);
      }

      this.prevWheelRotation = this.wheelRotation;
      this.wheelRotation += (float)(speed * 20.0);
   }
}
