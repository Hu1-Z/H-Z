package frontline.combat.fcp.entity.vehicle.Khrizantema;

import com.atsuishio.superbwarfare.data.gun.GunData;
import com.atsuishio.superbwarfare.entity.projectile.WireGuideMissileEntity;
import com.atsuishio.superbwarfare.entity.vehicle.damage.DamageModifier;
import com.atsuishio.superbwarfare.entity.vehicle.utils.VehicleVecUtils;
import com.mojang.math.Axis;
import frontline.combat.fcp.entity.vehicle.CamoVehicleBase;
import frontline.combat.fcp.entity.vehicle.VehicleInventory;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.network.syncher.SynchedEntityData.Builder;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4d;
import org.joml.Vector4d;

public class KhrizantemaEntity extends CamoVehicleBase {
   public static final String ATGM_WEAPON = "ATGM";
   public static final int GUNNER_SEAT = 1;
   public static final int PKT_SEAT = 2;
   public static final float DOORS = 15.0F;
   public static final float MAST = 30.0F;
   public static final float LAUNCHER = 126.0F;
   public static final float HATCH = 50.0F;
   private static final float LAUNCHER_STOW_STEP = 1.1130742F;
   private static final float MAST_SPEED = 6.0F;
   private static final float MAST_MIN_PITCH = -10.0F;
   private static final float MAST_MAX_PITCH = 20.0F;
   private static final float AT_REST = 0.5F;
   private static final float TRAVERSE = 85.0F;
   private static final Vec3 PKT_PIVOT = new Vec3(1.306, 1.7096, 2.2478);
   private static final Vec3 SIGHT_PIVOT = new Vec3(-0.9045, 2.0107, 2.8044);
   private static final Vec3 SIGHT_BARREL = new Vec3(0.0, -0.06375, 0.0);
   private static final double LAUNCHER_HITBOX_SINK = 1.6;
   private static final EntityDataAccessor<Float> SIGHT = SynchedEntityData.defineId(KhrizantemaEntity.class, EntityDataSerializers.FLOAT);
   private static final EntityDataAccessor<Float> ARM = SynchedEntityData.defineId(KhrizantemaEntity.class, EntityDataSerializers.FLOAT);
   private static final EntityDataAccessor<Boolean> SIGHT_WANTED = SynchedEntityData.defineId(KhrizantemaEntity.class, EntityDataSerializers.BOOLEAN);
   private static final EntityDataAccessor<Boolean> ARM_WANTED = SynchedEntityData.defineId(KhrizantemaEntity.class, EntityDataSerializers.BOOLEAN);
   private static final EntityDataAccessor<Boolean> GUIDING = SynchedEntityData.defineId(KhrizantemaEntity.class, EntityDataSerializers.BOOLEAN);
   private float sightO;
   private float sightNow;
   private float armO;
   private float armNow;
   private float mastYaw;
   private float mastPitch;
   private float mastYawO;
   private float mastPitchO;
   private float sightYaw;
   private float sightPitch;
   private float sightYawO;
   private float sightPitchO;
   private final List<WireGuideMissileEntity> guiding = new ArrayList<>();
   private float guideYRot;
   private float guideXRot;
   private float guideYRotO;
   private float guideXRotO;
   public int INVENTORY_SIZE = 9;

   public KhrizantemaEntity(EntityType<KhrizantemaEntity> type, Level world) {
      super(type, world);
      this.getPositionTransform().put("PktBarrel", pt -> this.pktTransform(pt, true));
      this.getVectorTransform().put("PktBarrel", pt -> forward(this.pktTransform(pt, true)));
      this.getPositionTransform().put("PktTurret", pt -> this.pktTransform(pt, false));
      this.getPositionTransform().put("SightBarrel", this::sightTransform);
      this.getVectorTransform().put("SightBarrel", pt -> forward(this.sightTransform(pt)));
      this.getPositionTransform().put("LauncherHitbox", this::launcherHitboxTransform);
   }

   @Override
   protected void defineSynchedData(Builder builder) {
      super.defineSynchedData(builder);
      builder.define(SIGHT, 0.0F);
      builder.define(ARM, 0.0F);
      builder.define(SIGHT_WANTED, false);
      builder.define(ARM_WANTED, false);
      builder.define(GUIDING, false);
   }

   @Override
   public int inventorySize() {
      return this.INVENTORY_SIZE;
   }

   @Override
   public VehicleInventory.InventoryStyle inventoryStyle() {
      return VehicleInventory.InventoryStyle.GRID;
   }

   public float sight() {
      return (Float)this.entityData.get(SIGHT);
   }

   public float arm() {
      return (Float)this.entityData.get(ARM);
   }

   public float sight(float partialTick) {
      return Mth.lerp(partialTick, this.sightO, this.sightNow);
   }

   public float arm(float partialTick) {
      return Mth.lerp(partialTick, this.armO, this.armNow);
   }

   public boolean turretLocked() {
      return this.arm() < 126.0F || !(Boolean)this.entityData.get(ARM_WANTED);
   }

   private boolean mastLocked() {
      return this.sight() < 30.0F || !(Boolean)this.entityData.get(SIGHT_WANTED);
   }

   public void baseTick() {
      super.baseTick();
      this.sightO = this.sightNow;
      this.sightNow = this.sight();
      this.armO = this.armNow;
      this.armNow = this.arm();
      this.updateMast();
      if (this.turretLocked()) {
         this.lockTurret();
      }

      if (!this.level().isClientSide) {
         this.stepDeploy();
      }
   }

   private void trackLaunches() {
      this.guiding.removeIf(mx -> !mx.isAlive());

      for (WireGuideMissileEntity m : this.level()
         .getEntitiesOfClass(WireGuideMissileEntity.class, this.getBoundingBox().inflate(8.0), mx -> this.getUUID().equals(mx.getLauncherVehicleUUID()))) {
         if (!this.guiding.contains(m)) {
            this.guiding.add(m);
         }
      }
   }

   private void stepDeploy() {
      Entity gunner = this.getNthEntity(1);
      GunData atgm = gunner == null ? null : this.getGunData(1);
      boolean sightWanted = gunner != null && !this.isWreck();
      this.trackLaunches();
      boolean armWanted = sightWanted && (atgm == null || !atgm.reloading());
      this.entityData.set(GUIDING, gunner != null && !this.guiding.isEmpty());
      this.entityData.set(SIGHT_WANTED, sightWanted);
      this.entityData.set(ARM_WANTED, armWanted);
      float a = this.arm();
      if (armWanted) {
         a = Math.min(126.0F, a + 1.0F);
      } else if (a > 0.0F && (a < 126.0F || this.turretAtRest())) {
         a = Math.max(0.0F, a - 1.1130742F);
      }

      this.entityData.set(ARM, a);
      float s = this.sight();
      if (sightWanted) {
         s = Math.min(30.0F, s + 1.0F);
      } else if (s > 0.0F && (s < 30.0F || this.mastAtRest())) {
         s = Math.max(0.0F, s - 1.0F);
      }

      this.entityData.set(SIGHT, s);
   }

   public void adjustTurretAngle() {
      this.guideYRotO = this.guideYRot;
      this.guideXRotO = this.guideXRot;
      if (!this.turretLocked()) {
         super.adjustTurretAngle();
      } else if (this.guidingDetached()) {
         float y = this.getTurretYRot();
         float x = this.getTurretXRot();
         float yo = this.getTurretYRotO();
         float xo = this.getTurretXRotO();
         this.setTurretYRot(this.guideYRot);
         this.setTurretXRot(this.guideXRot);
         this.setTurretYRotO(this.guideYRotO);
         this.setTurretXRotO(this.guideXRotO);
         super.adjustTurretAngle();
         this.guideYRot = this.getTurretYRot();
         this.guideXRot = this.getTurretXRot();
         this.setTurretYRot(y);
         this.setTurretXRot(x);
         this.setTurretYRotO(yo);
         this.setTurretXRotO(xo);
         this.setTurretYRotLock(0.0F);
         return;
      }

      this.guideYRot = this.getTurretYRot();
      this.guideXRot = this.getTurretXRot();
   }

   private boolean guidingDetached() {
      return (Boolean)this.entityData.get(GUIDING) && this.turretLocked();
   }

   public Vec3 getBarrelVector(float partialTicks) {
      if (!this.guidingDetached()) {
         return super.getBarrelVector(partialTicks);
      }

      float y = this.getTurretYRot();
      float x = this.getTurretXRot();
      float yo = this.getTurretYRotO();
      float xo = this.getTurretXRotO();
      this.setTurretYRot(this.guideYRot);
      this.setTurretXRot(this.guideXRot);
      this.setTurretYRotO(this.guideYRotO);
      this.setTurretXRotO(this.guideXRotO);
      Vec3 v = super.getBarrelVector(partialTicks);
      this.setTurretYRot(y);
      this.setTurretXRot(x);
      this.setTurretYRotO(yo);
      this.setTurretXRotO(xo);
      return v;
   }

   private void lockTurret() {
      float ys = this.getTurretTurnYSpeed();
      float xs = this.getTurretTurnXSpeed();
      float y = Mth.wrapDegrees(this.getTurretYRot());
      this.setTurretYRot(this.getTurretYRot() - Mth.clamp(y, -ys, ys));
      this.setTurretXRot(this.getTurretXRot() - Mth.clamp(this.getTurretXRot(), -xs, xs));
      this.setTurretYRotLock(0.0F);
   }

   private boolean turretAtRest() {
      return Math.abs(Mth.wrapDegrees(this.getTurretYRot())) < 0.5F && Math.abs(this.getTurretXRot()) < 0.5F;
   }

   public boolean canShoot(@Nullable LivingEntity living) {
      return living != null && this.getSeatIndex(living) == 1 && this.turretLocked() ? false : super.canShoot(living);
   }

   public void vehicleShoot(@Nullable LivingEntity living, @Nullable UUID uuid, @Nullable Vec3 targetPos) {
      if (living == null || this.getSeatIndex(living) != 1 || !this.turretLocked()) {
         super.vehicleShoot(living, uuid, targetPos);
      }
   }

   private void updateMast() {
      this.mastYawO = this.mastYaw;
      this.mastPitchO = this.mastPitch;
      this.sightYawO = this.sightYaw;
      this.sightPitchO = this.sightPitch;
      float lookYaw = 0.0F;
      float lookPitch = 0.0F;
      Entity gunner = this.getNthEntity(1);
      if (gunner != null) {
         Vec3 look = gunner.getViewVector(1.0F);
         Vec3 hull = this.hullForward();
         lookYaw = Mth.clamp((float)(-Mth.wrapDegrees(-VehicleVecUtils.getYRotFromVector(look) + VehicleVecUtils.getYRotFromVector(hull))), -85.0F, 85.0F);
         lookPitch = (float)(-Mth.wrapDegrees(-VehicleVecUtils.getXRotFromVector(look) + VehicleVecUtils.getXRotFromVector(hull)));
      }

      boolean mastFree = !this.mastLocked() && gunner != null;
      float wantYaw = mastFree ? lookYaw : 0.0F;
      float wantPitch = mastFree ? Mth.clamp(lookPitch, -10.0F, 20.0F) : 0.0F;
      this.mastYaw = this.mastYaw + Mth.clamp(Mth.wrapDegrees(wantYaw - this.mastYaw), -6.0F, 6.0F);
      this.mastPitch = this.mastPitch + Mth.clamp(wantPitch - this.mastPitch, -6.0F, 6.0F);
      boolean sightFree = gunner != null && (Boolean)this.entityData.get(SIGHT_WANTED) && this.sight() >= 15.0F;
      float ys = this.getTurretTurnYSpeed();
      float xs = this.getTurretTurnXSpeed();
      wantYaw = sightFree ? lookYaw : 0.0F;
      wantPitch = sightFree ? Mth.clamp(lookPitch, -this.getTurretMaxPitch(), -this.getTurretMinPitch()) : 0.0F;
      this.sightYaw = this.sightYaw + Mth.clamp(Mth.wrapDegrees(wantYaw - this.sightYaw), -ys, ys);
      this.sightPitch = this.sightPitch + Mth.clamp(wantPitch - this.sightPitch, -xs, xs);
   }

   public float sightYaw(float partialTick) {
      return this.sightYawO + Mth.wrapDegrees(this.sightYaw - this.sightYawO) * partialTick;
   }

   public float sightPitch(float partialTick) {
      return Mth.lerp(partialTick, this.sightPitchO, this.sightPitch);
   }

   private boolean mastAtRest() {
      return Math.abs(Mth.wrapDegrees(this.mastYaw)) < 0.5F && Math.abs(this.mastPitch) < 0.5F;
   }

   public float mastYaw(float partialTick) {
      return this.mastYawO + Mth.wrapDegrees(this.mastYaw - this.mastYawO) * partialTick;
   }

   public float mastPitch(float partialTick) {
      return Mth.lerp(partialTick, this.mastPitchO, this.mastPitch);
   }

   private Vec3 hullForward() {
      Matrix4d t = this.getVehicleTransform(1.0F);
      Vector4d o = t.transform(new Vector4d(0.0, 0.0, 0.0, 1.0));
      Vector4d f = t.transform(new Vector4d(0.0, 0.0, 1.0, 1.0));
      return new Vec3(f.x - o.x, f.y - o.y, f.z - o.z);
   }

   public float pktYaw(float partialTicks) {
      if (this.getNthEntity(2) == null) {
         return 0.0F;
      }

      Vec3 target = this.getShootVec(2, partialTicks);
      Vec3 rest = this.getDefaultBarrelDirection(2, partialTicks);
      return target != null && rest != null
         ? (float)Mth.wrapDegrees(-VehicleVecUtils.getYRotFromVector(target) + VehicleVecUtils.getYRotFromVector(rest)) * -1.0F
         : 0.0F;
   }

   public float pktPitch(float partialTicks) {
      if (this.getNthEntity(2) == null) {
         return 0.0F;
      }

      Vec3 target = this.getShootVec(2, partialTicks);
      Vec3 rest = this.getDefaultBarrelDirection(2, partialTicks);
      return target != null && rest != null
         ? (float)Mth.wrapDegrees(-VehicleVecUtils.getXRotFromVector(target) + VehicleVecUtils.getXRotFromVector(rest)) * -1.0F
         : 0.0F;
   }

   private Matrix4d pktTransform(float partialTicks, boolean withPitch) {
      Matrix4d t = this.getVehicleTransform(partialTicks);
      t.translate(PKT_PIVOT.x, PKT_PIVOT.y, PKT_PIVOT.z);
      t.rotate(Axis.YP.rotationDegrees(this.pktYaw(partialTicks)));
      if (withPitch) {
         t.rotate(Axis.XP.rotationDegrees(-this.pktPitch(partialTicks)));
      }

      return t;
   }

   private Matrix4d sightTransform(float partialTicks) {
      Matrix4d t = this.getVehicleTransform(partialTicks);
      t.translate(SIGHT_PIVOT.x, SIGHT_PIVOT.y, SIGHT_PIVOT.z);
      t.rotate(Axis.YP.rotationDegrees(this.sightYaw(partialTicks)));
      t.translate(SIGHT_BARREL.x, SIGHT_BARREL.y, SIGHT_BARREL.z);
      t.rotate(Axis.XP.rotationDegrees(-this.sightPitch(partialTicks)));
      return t;
   }

   private Matrix4d launcherHitboxTransform(float partialTicks) {
      Matrix4d t = this.getTurretTransform(partialTicks);
      t.translate(0.0, -1.6 * (1.0F - this.arm() / 126.0F), 0.0);
      return t;
   }

   private static Vec3 forward(Matrix4d t) {
      Vector4d o = t.transform(new Vector4d(0.0, 0.0, 0.0, 1.0));
      Vector4d f = t.transform(new Vector4d(0.0, 0.0, 1.0, 1.0));
      return new Vec3(o.x, o.y, o.z).vectorTo(new Vec3(f.x, f.y, f.z));
   }

   public boolean GetWeaponState(String weaponName, int count) {
      return this.getAmmoCount(weaponName) <= count;
   }

   public DamageModifier getDamageModifier() {
      return super.getDamageModifier().custom((entity, source, damage) -> this.getSourceAngle(source, 0.4F) * damage);
   }
}
