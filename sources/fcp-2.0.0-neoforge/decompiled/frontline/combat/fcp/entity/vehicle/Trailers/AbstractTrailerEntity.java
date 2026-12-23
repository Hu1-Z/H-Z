package frontline.combat.fcp.entity.vehicle.Trailers;

import com.atsuishio.superbwarfare.entity.vehicle.base.GeoVehicleEntity;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.tools.OBB;
import com.atsuishio.superbwarfare.tools.OBB.Part;
import frontline.combat.fcp.entity.vehicle.CamoVehicleBase;
import frontline.combat.fcp.entity.vehicle.JohnDeere.FarmingVehicle;
import frontline.combat.fcp.init.TrailerDriverConfigs;
import frontline.combat.fcp.init.TrailerTowedConfigs;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodHandles.Lookup;
import java.util.List;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.core.Direction.Axis;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.network.syncher.SynchedEntityData.Builder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;

public abstract class AbstractTrailerEntity extends CamoVehicleBase {
   private static final EntityDataAccessor<Integer> DRIVER_ID = SynchedEntityData.defineId(AbstractTrailerEntity.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<Boolean> ATTACHED = SynchedEntityData.defineId(AbstractTrailerEntity.class, EntityDataSerializers.BOOLEAN);
   private static final EntityDataAccessor<Float> HITCH_X = SynchedEntityData.defineId(AbstractTrailerEntity.class, EntityDataSerializers.FLOAT);
   private static final EntityDataAccessor<Float> HITCH_Y = SynchedEntityData.defineId(AbstractTrailerEntity.class, EntityDataSerializers.FLOAT);
   private static final EntityDataAccessor<Float> HITCH_Z = SynchedEntityData.defineId(AbstractTrailerEntity.class, EntityDataSerializers.FLOAT);
   private static final EntityDataAccessor<Float> TOW_X = SynchedEntityData.defineId(AbstractTrailerEntity.class, EntityDataSerializers.FLOAT);
   private static final EntityDataAccessor<Float> TOW_Y = SynchedEntityData.defineId(AbstractTrailerEntity.class, EntityDataSerializers.FLOAT);
   private static final EntityDataAccessor<Float> TOW_Z = SynchedEntityData.defineId(AbstractTrailerEntity.class, EntityDataSerializers.FLOAT);
   private static final EntityDataAccessor<Float> MAX_ART = SynchedEntityData.defineId(AbstractTrailerEntity.class, EntityDataSerializers.FLOAT);
   private static final double HITCH_QUERY_MARGIN = 10.0;
   private static final double MAX_HITCH_JUMP_SQ = 16.0;
   private static final float MAX_YAW_STEP = 50.0F;
   private static final int MAX_GLITCH_TICKS = 5;
   private static final int MISSING_DRIVER_GRACE_TICKS = 600;
   private static final float MAX_TERRAIN_PITCH = 35.0F;
   private static final float PITCH_SMOOTHING = 0.25F;
   private static final int GROUND_PROBE_DEPTH = 8;
   private static final int ATTACH_LERP_TICKS = 10;
   private static final float MAX_ROLL_STEP = 4.0F;
   private static final double GROUND_FRICTION = 0.6;
   private float lastRoll = 0.0F;
   private int hitchGlitchTicks = 0;
   private int yawGlitchTicks = 0;
   private int missingDriverTicks = 0;
   private float terrainPitch = 0.0F;
   private int attachLerpTicks = 0;
   private boolean wasAttached = false;
   @Nullable
   private UUID driverUUID;
   @Nullable
   private static final MethodHandle FAKE_PITCH = resolveSbw("getFakePitch", "fakePitch");
   @Nullable
   private static final MethodHandle FAKE_ROLL = resolveSbw("getFakeRoll", "fakeRoll");
   @Nullable
   private static final MethodHandle ROLL = resolveSbw("getRoll", "roll");
   @Nullable
   private static final MethodHandle ROTATE_OFFSET_HEIGHT = resolveSbw("getRotateOffsetHeight", "rotateOffsetHeight");
   private static final double OBB_CONTAINS_EPSILON = 0.01;

   protected AbstractTrailerEntity(EntityType<? extends GeoVehicleEntity> type, Level world) {
      super(type, world);
   }

   @Override
   protected void defineSynchedData(Builder builder) {
      super.defineSynchedData(builder);
      builder.define(DRIVER_ID, -1);
      builder.define(ATTACHED, false);
      builder.define(HITCH_X, 0.0F);
      builder.define(HITCH_Y, 0.5F);
      builder.define(HITCH_Z, 0.0F);
      builder.define(TOW_X, 0.0F);
      builder.define(TOW_Y, 0.5F);
      builder.define(TOW_Z, 0.0F);
      builder.define(MAX_ART, 110.0F);
   }

   private static Vec3 localToWorld(double ox, double oy, double oz, float yawDeg, double lx, double ly, double lz) {
      return localToWorldTilted(ox, oy, oz, yawDeg, 0.0F, lx, ly, lz);
   }

   private static Vec3 localToWorldTilted(double ox, double oy, double oz, float yawDeg, float pitchDeg, double lx, double ly, double lz) {
      double pitch = Math.toRadians(pitchDeg);
      double cp = Math.cos(pitch);
      double sp = Math.sin(pitch);
      double py = ly * cp - lz * sp;
      double pz = ly * sp + lz * cp;
      double theta = Math.toRadians(yawDeg);
      double cos = Math.cos(theta);
      double sin = Math.sin(theta);
      return new Vec3(ox + (lx * cos - pz * sin), oy + py, oz + (lx * sin + pz * cos));
   }

   @Nullable
   public TrailerTowedData getTowedData() {
      ResourceLocation id = BuiltInRegistries.ENTITY_TYPE.getKey(this.getType());
      return id == null ? null : TrailerTowedConfigs.get(id);
   }

   public boolean isAttached() {
      return (Boolean)this.entityData.get(ATTACHED);
   }

   public boolean isDrivenBy(Entity candidate) {
      if (!this.isAttached()) {
         return false;
      } else {
         return this.driverUUID != null ? candidate.getUUID().equals(this.driverUUID) : candidate.getId() == (Integer)this.entityData.get(DRIVER_ID);
      }
   }

   public Vec3 getHitchOffset() {
      return new Vec3(
         ((Float)this.entityData.get(HITCH_X)).floatValue(),
         ((Float)this.entityData.get(HITCH_Y)).floatValue(),
         ((Float)this.entityData.get(HITCH_Z)).floatValue()
      );
   }

   public Vec3 getTowOffset() {
      return new Vec3(
         ((Float)this.entityData.get(TOW_X)).floatValue(), ((Float)this.entityData.get(TOW_Y)).floatValue(), ((Float)this.entityData.get(TOW_Z)).floatValue()
      );
   }

   public float getMaxArticulation() {
      return (Float)this.entityData.get(MAX_ART);
   }

   public void baseTick() {
      boolean attached = this.isAttached();
      if (attached) {
         this.xOld = this.getX();
         this.yOld = this.getY();
         this.zOld = this.getZ();
         this.yRotO = this.getYRot();
         this.xRotO = this.getXRot();
      }

      super.baseTick();
      if (!this.level().isClientSide() && !attached && this.tickCount % 20 == 0) {
         this.syncTowDataFromConfig();
      }

      if (attached && !this.wasAttached) {
         this.attachLerpTicks = 10;
      }

      this.wasAttached = attached;
      if (!attached) {
         this.attachLerpTicks = 0;
         this.applyGroundFriction();
      } else {
         this.limitRollStep();
         Entity driver = this.resolveDriver();
         if (driver != null) {
            this.applyHitchConstraint(driver);
         }
      }
   }

   private void limitRollStep() {
      float roll = Mth.clamp(this.getRoll(), this.lastRoll - 4.0F, this.lastRoll + 4.0F);
      this.setZRot(roll);
      this.lastRoll = roll;
   }

   private void applyGroundFriction() {
      this.lastRoll = this.getRoll();
      if (this.onGround()) {
         Vec3 v = this.getDeltaMovement();
         double x = v.x * 0.6;
         double z = v.z * 0.6;
         if (x * x + z * z < 1.0E-5) {
            z = 0.0;
            x = 0.0;
         }

         this.setDeltaMovement(x, v.y, z);
      }
   }

   public boolean towedForWork() {
      return this.isAttached() && this.resolveDriver() instanceof FarmingVehicle farm && farm.isFarming();
   }

   private void applyHitchConstraint(Entity driver) {
      double antX = 0.0;
      double antZ = 0.0;
      if (driver.tickCount < this.tickCount) {
         Vec3 dv = driver.getDeltaMovement();
         antX = dv.x;
         antZ = dv.z;
      }

      Vec3 hitchOff = this.getHitchOffset();
      Vec3 towOff = this.getTowOffset();
      float maxArt = (Float)this.entityData.get(MAX_ART);
      Vec3 hitch = driverHitchWorld(driver, driver.getX() + antX, driver.getY(), driver.getZ() + antZ, driver.getYRot(), hitchOff);
      boolean easing = this.attachLerpTicks > 0;
      if (!easing) {
         Vec3 tongue = this.getTongueWorldPos();
         double jx = hitch.x - tongue.x;
         double jz = hitch.z - tongue.z;
         if (jx * jx + jz * jz > 16.0 && this.hitchGlitchTicks < 5) {
            this.hitchGlitchTicks++;
            this.setDeltaMovement(Vec3.ZERO);
            return;
         }

         this.hitchGlitchTicks = 0;
      }

      double dx = hitch.x - this.getX();
      double dz = hitch.z - this.getZ();
      float yaw = dx * dx + dz * dz < 1.0E-6 ? this.getYRot() : (float)Math.toDegrees(Math.atan2(-dx, dz));
      float rel = Mth.clamp(Mth.wrapDegrees(yaw - driver.getYRot()), -maxArt, maxArt);
      yaw = Mth.wrapDegrees(driver.getYRot() + rel);
      if (!easing) {
         float yawStep = Mth.wrapDegrees(yaw - this.getYRot());
         if (Math.abs(yawStep) > 50.0F && this.yawGlitchTicks < 5) {
            this.yawGlitchTicks++;
            yaw = this.getYRot();
         } else {
            this.yawGlitchTicks = 0;
         }
      }

      this.updateTerrainPitch(yaw, hitch);
      if (easing) {
         float alpha = 1.0F / this.attachLerpTicks;
         this.attachLerpTicks--;
         Vec3 tongueFromOrigin = localToWorldTilted(0.0, 0.0, 0.0, yaw, this.terrainPitch, towOff.x, towOff.y, towOff.z);
         double tx = hitch.x - tongueFromOrigin.x;
         double ty = hitch.y - tongueFromOrigin.y;
         double tz = hitch.z - tongueFromOrigin.z;
         this.setPos(Mth.lerp(alpha, this.getX(), tx), Mth.lerp(alpha, this.getY(), ty), Mth.lerp(alpha, this.getZ(), tz));
         this.setYRot(Mth.rotLerp(alpha, this.getYRot(), yaw));
         this.setXRot(Mth.rotLerp(alpha, this.getXRot(), this.terrainPitch));
         this.setDeltaMovement(Vec3.ZERO);
      } else {
         this.placeTongueOnHitch(hitch, yaw, this.terrainPitch, towOff);
      }
   }

   private static Vec3 driverHitchWorld(Entity driver, double ox, double oy, double oz, float yawDeg, Vec3 offset) {
      double pivotY = sbwFloat(driver, ROTATE_OFFSET_HEIGHT);
      float pitchDeg = driver.getXRot() + sbwFloat(driver, FAKE_PITCH);
      float rollDeg = sbwFloat(driver, ROLL) + sbwFloat(driver, FAKE_ROLL);
      double lx = offset.x;
      double ly = offset.y - pivotY;
      double lz = offset.z;
      double r = Math.toRadians(rollDeg);
      double cr = Math.cos(r);
      double sr = Math.sin(r);
      double rx = lx * cr - ly * sr;
      double ry = lx * sr + ly * cr;
      return localToWorldTilted(ox, oy + pivotY, oz, yawDeg, pitchDeg, rx, ry, lz);
   }

   private static Vec3 driverHitchWorldLerped(Entity driver, Vec3 pos, float yawDeg, float partialTick, Vec3 offset) {
      double pivotY = sbwFloat(driver, ROTATE_OFFSET_HEIGHT);
      float pitchDeg = Mth.lerp(partialTick, driver.xRotO, driver.getXRot()) + sbwFloat(driver, FAKE_PITCH);
      float rollDeg = sbwFloat(driver, ROLL) + sbwFloat(driver, FAKE_ROLL);
      double lx = offset.x;
      double ly = offset.y - pivotY;
      double lz = offset.z;
      double r = Math.toRadians(rollDeg);
      double cr = Math.cos(r);
      double sr = Math.sin(r);
      double rx = lx * cr - ly * sr;
      double ry = lx * sr + ly * cr;
      return localToWorldTilted(pos.x, pos.y + pivotY, pos.z, yawDeg, pitchDeg, rx, ry, lz);
   }

   private static float sbwFloat(Entity driver, @Nullable MethodHandle handle) {
      if (handle != null && driver instanceof VehicleEntity vehicle) {
         try {
            return (Number)handle.invoke((VehicleEntity)vehicle).floatValue();
         } catch (Throwable var4) {
         }
      }

      return 0.0F;
   }

   @Nullable
   private static MethodHandle resolveSbw(String getter, String field) {
      Lookup lookup = MethodHandles.lookup();

      try {
         return lookup.unreflect(VehicleEntity.class.getMethod(getter));
      } catch (Exception var5) {
         try {
            return lookup.unreflectGetter(VehicleEntity.class.getField(field));
         } catch (Exception var4) {
            return null;
         }
      }
   }

   private void placeTongueOnHitch(Vec3 hitch, float yaw, float pitch, Vec3 towOff) {
      Vec3 tongueFromOrigin = localToWorldTilted(0.0, 0.0, 0.0, yaw, pitch, towOff.x, towOff.y, towOff.z);
      this.setPos(hitch.x - tongueFromOrigin.x, hitch.y - tongueFromOrigin.y, hitch.z - tongueFromOrigin.z);
      this.setYRot(yaw);
      this.setXRot(pitch);
      this.setDeltaMovement(Vec3.ZERO);
   }

   private void updateTerrainPitch(float yaw, Vec3 hitch) {
      Vec3 tow = this.getTowOffset();
      double rearZ = -Math.max(1.5, Math.abs(tow.z));
      double run = Math.abs(tow.z - rearZ);
      Vec3 rear = localToWorld(this.getX(), this.getY(), this.getZ(), yaw, 0.0, 0.0, rearZ);
      double rearGround = this.groundYAt(rear);
      double dy = hitch.y - tow.y - rearGround;
      float target = (float)(-Math.toDegrees(Math.atan2(dy, run)));
      target = Mth.clamp(target, -35.0F, 35.0F);
      this.terrainPitch = this.terrainPitch + (target - this.terrainPitch) * 0.25F;
   }

   private double groundYAt(Vec3 point) {
      MutableBlockPos pos = new MutableBlockPos(Mth.floor(point.x), Mth.floor(point.y + 1.0), Mth.floor(point.z));
      if (!this.level().hasChunkAt(pos)) {
         return point.y;
      }

      for (int i = 0; i <= 8; i++) {
         BlockState state = this.level().getBlockState(pos);
         if (!state.isAir()) {
            VoxelShape shape = state.getCollisionShape(this.level(), pos);
            if (!shape.isEmpty()) {
               return pos.getY() + shape.max(Axis.Y);
            }
         }

         pos.move(0, -1, 0);
      }

      return point.y;
   }

   public boolean attach(Entity driver) {
      if (driver == null) {
         return false;
      }

      if (this.level().isClientSide()) {
         return false;
      }

      ResourceLocation driverId = BuiltInRegistries.ENTITY_TYPE.getKey(driver.getType());
      if (driverId == null) {
         return false;
      }

      TrailerDriverData drv = TrailerDriverConfigs.get(driverId);
      if (drv == null) {
         return false;
      }

      TrailerTowedData towed = this.getTowedData();
      if (towed == null) {
         return false;
      }

      if (!towed.canBeTowedBy(driverId)) {
         return false;
      }

      if (isHitchTaken(driver, this)) {
         return false;
      }

      this.driverUUID = driver.getUUID();
      this.entityData.set(DRIVER_ID, driver.getId());
      this.entityData.set(ATTACHED, true);
      this.entityData.set(HITCH_X, (float)drv.hitchX());
      this.entityData.set(HITCH_Y, (float)drv.hitchY());
      this.entityData.set(HITCH_Z, (float)drv.hitchZ());
      this.entityData.set(TOW_X, (float)towed.towX());
      this.entityData.set(TOW_Y, (float)towed.towY());
      this.entityData.set(TOW_Z, (float)towed.towZ());
      this.entityData.set(MAX_ART, towed.maxArticulation());
      this.hitchGlitchTicks = 0;
      this.yawGlitchTicks = 0;
      this.missingDriverTicks = 0;
      return true;
   }

   public void detach() {
      this.driverUUID = null;
      this.entityData.set(DRIVER_ID, -1);
      this.entityData.set(ATTACHED, false);
      this.hitchGlitchTicks = 0;
      this.yawGlitchTicks = 0;
      this.missingDriverTicks = 0;
      this.terrainPitch = 0.0F;
      this.attachLerpTicks = 0;
   }

   @Nullable
   public Entity getDriver() {
      return this.resolveDriver();
   }

   @Nullable
   private Entity resolveDriver() {
      if (!this.isAttached()) {
         return null;
      }

      if (this.level() instanceof ServerLevel sl) {
         Entity e = this.driverUUID == null ? null : sl.getEntity(this.driverUUID);
         if (e != null) {
            this.missingDriverTicks = 0;
            if ((Integer)this.entityData.get(DRIVER_ID) != e.getId()) {
               this.entityData.set(DRIVER_ID, e.getId());
            }

            return e;
         } else {
            if (this.driverUUID == null || ++this.missingDriverTicks > 600) {
               this.detach();
            }

            return null;
         }
      } else {
         int id = (Integer)this.entityData.get(DRIVER_ID);
         return id < 0 ? null : this.level().getEntity(id);
      }
   }

   public Vec3 renderPinCorrection(float partialTick) {
      if (this.isAttached() && this.attachLerpTicks <= 0) {
         Entity driver = this.resolveDriver();
         if (driver == null) {
            return Vec3.ZERO;
         }

         Vec3 hitchOff = this.getHitchOffset();
         float driverYaw = Mth.rotLerp(partialTick, driver.yRotO, driver.getYRot());
         Vec3 driverPos = driver.getPosition(partialTick);
         Vec3 hitch = driverHitchWorldLerped(driver, driverPos, driverYaw, partialTick, hitchOff);
         Vec3 tow = this.getTowOffset();
         float myYaw = Mth.rotLerp(partialTick, this.yRotO, this.getYRot());
         float myPitch = Mth.lerp(partialTick, this.xRotO, this.getXRot());
         Vec3 myPos = this.getPosition(partialTick);
         Vec3 tongue = localToWorldTilted(myPos.x, myPos.y, myPos.z, myYaw, myPitch, tow.x, tow.y, tow.z);
         Vec3 fix = hitch.subtract(tongue);
         return fix.lengthSqr() > 4.0 ? Vec3.ZERO : fix;
      } else {
         return Vec3.ZERO;
      }
   }

   protected Vec3 rotateBodyLocal(double lx, double ly, double lz) {
      return localToWorldTilted(0.0, 0.0, 0.0, this.getYRot(), this.getXRot(), lx, ly, lz);
   }

   public Vec3 getTongueWorldPos() {
      Vec3 tow = this.getTowOffset();
      return localToWorldTilted(this.getX(), this.getY(), this.getZ(), this.getYRot(), this.getXRot(), tow.x, tow.y, tow.z);
   }

   @Nullable
   public static Vec3 getHitchWorldPos(Entity driver) {
      ResourceLocation id = BuiltInRegistries.ENTITY_TYPE.getKey(driver.getType());
      if (id == null) {
         return null;
      }

      TrailerDriverData drv = TrailerDriverConfigs.get(id);
      return drv == null ? null : localToWorld(driver.getX(), driver.getY(), driver.getZ(), driver.getYRot(), drv.hitchX(), drv.hitchY(), drv.hitchZ());
   }

   private static boolean isHitchTaken(Entity driver, @Nullable AbstractTrailerEntity ignore) {
      return !driver.level()
         .getEntitiesOfClass(AbstractTrailerEntity.class, driver.getBoundingBox().inflate(10.0), t -> t != ignore && t.isDrivenBy(driver))
         .isEmpty();
   }

   private AbstractTrailerEntity.DriverSearch findNearestDriver() {
      TrailerTowedData towed = this.getTowedData();
      if (towed == null) {
         return new AbstractTrailerEntity.DriverSearch(null, false);
      }

      double radiusSq = towed.attachSearchRadius() * towed.attachSearchRadius();
      Vec3 tongue = this.getTongueWorldPos();
      List<Entity> candidates = this.level().getEntities(this, new AABB(tongue, tongue).inflate(towed.attachSearchRadius() + 10.0), entity -> {
         if (!(entity instanceof GeoVehicleEntity)) {
            return false;
         }

         if (entity instanceof AbstractTrailerEntity) {
            return false;
         }

         ResourceLocation id = BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType());
         return id != null && towed.canBeTowedBy(id);
      });
      Entity best = null;
      double bestDistSq = Double.MAX_VALUE;
      boolean sawTakenHitch = false;

      for (Entity candidate : candidates) {
         Vec3 hitch = getHitchWorldPos(candidate);
         if (hitch != null) {
            double distSq = hitch.distanceToSqr(tongue);
            if (!(distSq > radiusSq)) {
               if (isHitchTaken(candidate, this)) {
                  sawTakenHitch = true;
               } else if (distSq < bestDistSq) {
                  bestDistSq = distSq;
                  best = candidate;
               }
            }
         }
      }

      return new AbstractTrailerEntity.DriverSearch(best, sawTakenHitch);
   }

   public void handleClientSync() {
      if (!this.isAttached()) {
         super.handleClientSync();
      }
   }

   public void lerpTo(double x, double y, double z, float yaw, float pitch, int steps) {
      if (!this.isAttached()) {
         super.lerpTo(x, y, z, yaw, pitch, steps);
      }
   }

   private void syncTowDataFromConfig() {
      TrailerTowedData towed = this.getTowedData();
      if (towed != null) {
         this.entityData.set(TOW_X, (float)towed.towX());
         this.entityData.set(TOW_Y, (float)towed.towY());
         this.entityData.set(TOW_Z, (float)towed.towZ());
         this.entityData.set(MAX_ART, towed.maxArticulation());
      }
   }

   protected double hitchZoneRadius() {
      return 1.0;
   }

   protected boolean isInHitchZone(Vec3 vec) {
      Vec3 world = this.position().add(vec);
      boolean hasZoneBox = false;

      for (OBB obb : this.getOBBs()) {
         if (obb.part == Part.INTERACTIVE) {
            hasZoneBox = true;
            Vec3 centre = new Vec3(obb.center.x, obb.center.y, obb.center.z);
            Vec3 probe = world;
            Vec3 inward = centre.subtract(world);
            if (inward.lengthSqr() > 1.0E-9) {
               probe = world.add(inward.normalize().scale(0.01));
            }

            if (obb.contains(probe)) {
               return true;
            }
         }
      }

      return !hasZoneBox && this.isNearTonguePoint(vec);
   }

   private boolean isNearTonguePoint(Vec3 vec) {
      double theta = Math.toRadians(this.getYRot());
      double cos = Math.cos(theta);
      double sin = Math.sin(theta);
      double lx = vec.x * cos + vec.z * sin;
      double lz = -vec.x * sin + vec.z * cos;
      Vec3 tow = this.getTowOffset();
      double dx = lx - tow.x;
      double dy = vec.y - tow.y;
      double dz = lz - tow.z;
      double r = this.hitchZoneRadius();
      return dx * dx + dy * dy + dz * dz <= r * r;
   }

   @Override
   protected boolean opensHoldOnPlainClick() {
      return true;
   }

   public InteractionResult interactAt(Player player, Vec3 vec, InteractionHand hand) {
      if (!player.getItemInHand(hand).isEmpty()) {
         return InteractionResult.PASS;
      }

      if (!this.isInHitchZone(vec)) {
         return InteractionResult.PASS;
      }

      if (this.level().isClientSide()) {
         return InteractionResult.SUCCESS;
      }

      if (this.isAttached()) {
         this.detach();
         say(player, "fcp.trailer.detached");
         return InteractionResult.SUCCESS;
      }

      AbstractTrailerEntity.DriverSearch search = this.findNearestDriver();
      Entity driver = search.driver();
      if (driver == null) {
         say(player, search.sawTakenHitch() ? "fcp.trailer.hitch_taken" : "fcp.trailer.no_vehicle_nearby");
         return InteractionResult.SUCCESS;
      }

      if (this.attach(driver)) {
         say(player, "fcp.trailer.attached");
      } else {
         say(player, "fcp.trailer.cannot_attach");
      }

      return InteractionResult.SUCCESS;
   }

   private static void say(Player player, String key) {
      player.displayClientMessage(Component.translatable(key), true);
   }

   public boolean canCollideWith(Entity other) {
      return this.isAttached() && other.getId() == this.entityData.get(DRIVER_ID) ? false : super.canCollideWith(other);
   }

   public boolean isPushable() {
      return !this.isAttached() && super.isPushable();
   }

   public void push(Entity other) {
      if (!this.isAttached()) {
         super.push(other);
      }
   }

   protected void checkFallDamage(double y, boolean onGround, BlockState state, BlockPos pos) {
      if (!this.isAttached()) {
         super.checkFallDamage(y, onGround, state, pos);
      }
   }

   @Override
   public void addAdditionalSaveData(CompoundTag compound) {
      super.addAdditionalSaveData(compound);
      compound.putBoolean("TrailerAttached", this.isAttached());
      if (this.driverUUID != null) {
         compound.putUUID("TrailerDriverUUID", this.driverUUID);
      }

      compound.putFloat("HitchX", (Float)this.entityData.get(HITCH_X));
      compound.putFloat("HitchY", (Float)this.entityData.get(HITCH_Y));
      compound.putFloat("HitchZ", (Float)this.entityData.get(HITCH_Z));
      compound.putFloat("TowX", (Float)this.entityData.get(TOW_X));
      compound.putFloat("TowY", (Float)this.entityData.get(TOW_Y));
      compound.putFloat("TowZ", (Float)this.entityData.get(TOW_Z));
      compound.putFloat("MaxArt", (Float)this.entityData.get(MAX_ART));
   }

   @Override
   public void readAdditionalSaveData(CompoundTag compound) {
      super.readAdditionalSaveData(compound);
      this.entityData.set(ATTACHED, compound.getBoolean("TrailerAttached"));
      this.driverUUID = compound.hasUUID("TrailerDriverUUID") ? compound.getUUID("TrailerDriverUUID") : null;
      if (compound.contains("HitchX")) {
         this.entityData.set(HITCH_X, compound.getFloat("HitchX"));
         this.entityData.set(HITCH_Y, compound.getFloat("HitchY"));
         this.entityData.set(HITCH_Z, compound.getFloat("HitchZ"));
         this.entityData.set(TOW_X, compound.getFloat("TowX"));
         this.entityData.set(TOW_Y, compound.getFloat("TowY"));
         this.entityData.set(TOW_Z, compound.getFloat("TowZ"));
         this.entityData.set(MAX_ART, compound.getFloat("MaxArt"));
      }
   }

   private record DriverSearch(@Nullable Entity driver, boolean sawTakenHitch) {
   }
}
