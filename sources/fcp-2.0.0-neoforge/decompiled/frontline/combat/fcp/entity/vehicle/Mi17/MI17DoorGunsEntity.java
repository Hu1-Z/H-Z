package frontline.combat.fcp.entity.vehicle.Mi17;

import com.atsuishio.superbwarfare.entity.vehicle.damage.DamageModifier;
import com.atsuishio.superbwarfare.entity.vehicle.utils.VehicleVecUtils;
import com.mojang.math.Axis;
import frontline.combat.fcp.entity.vehicle.CamoVehicleBase;
import frontline.combat.fcp.entity.vehicle.VehicleInventory;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.network.syncher.SynchedEntityData.Builder;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4d;
import org.joml.Vector4d;

public class MI17DoorGunsEntity extends CamoVehicleBase {
   public int INVENTORY_SIZE = 54;
   private static final EntityDataAccessor<Boolean> TOGGLE6 = SynchedEntityData.defineId(MI17DoorGunsEntity.class, EntityDataSerializers.BOOLEAN);
   private static final EntityDataAccessor<Boolean> TOGGLE4 = SynchedEntityData.defineId(MI17DoorGunsEntity.class, EntityDataSerializers.BOOLEAN);
   private static final EntityDataAccessor<Boolean> TOGGLE5 = SynchedEntityData.defineId(MI17DoorGunsEntity.class, EntityDataSerializers.BOOLEAN);
   private static final EntityDataAccessor<Boolean> TOGGLE2 = SynchedEntityData.defineId(MI17DoorGunsEntity.class, EntityDataSerializers.BOOLEAN);
   private static final EntityDataAccessor<Boolean> TOGGLE1 = SynchedEntityData.defineId(MI17DoorGunsEntity.class, EntityDataSerializers.BOOLEAN);
   private static final EntityDataAccessor<Boolean> TOGGLE3 = SynchedEntityData.defineId(MI17DoorGunsEntity.class, EntityDataSerializers.BOOLEAN);
   private static final EntityDataAccessor<Boolean> TOGGLE = SynchedEntityData.defineId(MI17DoorGunsEntity.class, EntityDataSerializers.BOOLEAN);
   private boolean toggleInit = false;
   private static final int LEFT_GUN_SEAT = 3;
   private static final int RIGHT_GUN_SEAT = 2;
   private static final Vec3 LEFT_TURRET_POS = new Vec3(1.265, 1.52226, 1.6925);
   private static final Vec3 LEFT_BARREL_POS = new Vec3(0.11, 0.015, -0.155);
   private static final Vec3 RIGHT_TURRET_POS = new Vec3(-1.265, 1.52226, 1.6925);
   private static final Vec3 RIGHT_BARREL_POS = new Vec3(-0.11, 0.015, -0.145);

   @Override
   public int inventorySize() {
      return this.INVENTORY_SIZE;
   }

   @Override
   public VehicleInventory.InventoryStyle inventoryStyle() {
      return VehicleInventory.InventoryStyle.GRID;
   }

   public MI17DoorGunsEntity(EntityType<MI17DoorGunsEntity> type, Level world) {
      super(type, world);
      this.getPositionTransform().put("RightBarrel", pt -> this.getGunBarrelTransform(pt, 2, RIGHT_TURRET_POS, RIGHT_BARREL_POS, 1.0F));
      this.getPositionTransform().put("LeftBarrel", pt -> this.getGunBarrelTransform(pt, 3, LEFT_TURRET_POS, LEFT_BARREL_POS, -1.0F));
      this.getVectorTransform().put("RightBarrel", pt -> this.getGunBarrelVector(pt, 2, RIGHT_TURRET_POS, RIGHT_BARREL_POS, 1.0F));
      this.getVectorTransform().put("LeftBarrel", pt -> this.getGunBarrelVector(pt, 3, LEFT_TURRET_POS, LEFT_BARREL_POS, -1.0F));
      this.getPositionTransform().put("RightTurret", pt -> this.getGunTurretTransform(pt, 2, RIGHT_TURRET_POS));
      this.getPositionTransform().put("LeftTurret", pt -> this.getGunTurretTransform(pt, 3, LEFT_TURRET_POS));
   }

   @Override
   protected void defineSynchedData(Builder builder) {
      super.defineSynchedData(builder);
      builder.define(TOGGLE6, true);
      builder.define(TOGGLE4, true);
      builder.define(TOGGLE5, true);
      builder.define(TOGGLE2, true);
      builder.define(TOGGLE1, true);
      builder.define(TOGGLE3, true);
      builder.define(TOGGLE, true);
   }

   public boolean hasToggle6() {
      return (Boolean)this.entityData.get(TOGGLE6);
   }

   public void setToggle6(boolean v) {
      this.entityData.set(TOGGLE6, v);
   }

   public void toggleToggle6() {
      this.setToggle6(!this.hasToggle6());
   }

   public boolean hasToggle4() {
      return (Boolean)this.entityData.get(TOGGLE4);
   }

   public void setToggle4(boolean v) {
      this.entityData.set(TOGGLE4, v);
   }

   public void toggleToggle4() {
      this.setToggle4(!this.hasToggle4());
   }

   public boolean hasToggle5() {
      return (Boolean)this.entityData.get(TOGGLE5);
   }

   public void setToggle5(boolean v) {
      this.entityData.set(TOGGLE5, v);
   }

   public void toggleToggle5() {
      this.setToggle5(!this.hasToggle5());
   }

   public boolean hasToggle2() {
      return (Boolean)this.entityData.get(TOGGLE2);
   }

   public void setToggle2(boolean v) {
      this.entityData.set(TOGGLE2, v);
   }

   public void toggleToggle2() {
      this.setToggle2(!this.hasToggle2());
   }

   public boolean hasToggle1() {
      return (Boolean)this.entityData.get(TOGGLE1);
   }

   public void setToggle1(boolean v) {
      this.entityData.set(TOGGLE1, v);
   }

   public void toggleToggle1() {
      this.setToggle1(!this.hasToggle1());
   }

   public boolean hasToggle3() {
      return (Boolean)this.entityData.get(TOGGLE3);
   }

   public void setToggle3(boolean v) {
      this.entityData.set(TOGGLE3, v);
   }

   public void toggleToggle3() {
      this.setToggle3(!this.hasToggle3());
   }

   public boolean hasToggle() {
      return (Boolean)this.entityData.get(TOGGLE);
   }

   public void setToggle(boolean v) {
      this.entityData.set(TOGGLE, v);
   }

   public void toggleToggle() {
      this.setToggle(!this.hasToggle());
   }

   public DamageModifier getDamageModifier() {
      return super.getDamageModifier().custom((entity, source, damage) -> this.getSourceAngle(source, 0.4F) * damage);
   }

   @Override
   public void addAdditionalSaveData(CompoundTag compound) {
      super.addAdditionalSaveData(compound);
      compound.putBoolean("Toggle6", this.hasToggle6());
      compound.putBoolean("Toggle4", this.hasToggle4());
      compound.putBoolean("Toggle5", this.hasToggle5());
      compound.putBoolean("Toggle2", this.hasToggle2());
      compound.putBoolean("Toggle1", this.hasToggle1());
      compound.putBoolean("Toggle3", this.hasToggle3());
      compound.putBoolean("Toggle", this.hasToggle());
      compound.putBoolean("ToggleInit", this.toggleInit);
   }

   @Override
   public void readAdditionalSaveData(CompoundTag compound) {
      super.readAdditionalSaveData(compound);
      if (compound.contains("ToggleInit")) {
         this.toggleInit = compound.getBoolean("ToggleInit");
      }

      if (compound.contains("Toggle6")) {
         this.setToggle6(compound.getBoolean("Toggle6"));
      }

      if (compound.contains("Toggle4")) {
         this.setToggle4(compound.getBoolean("Toggle4"));
      }

      if (compound.contains("Toggle5")) {
         this.setToggle5(compound.getBoolean("Toggle5"));
      }

      if (compound.contains("Toggle2")) {
         this.setToggle2(compound.getBoolean("Toggle2"));
      }

      if (compound.contains("Toggle1")) {
         this.setToggle1(compound.getBoolean("Toggle1"));
      }

      if (compound.contains("Toggle3")) {
         this.setToggle3(compound.getBoolean("Toggle3"));
      }

      if (compound.contains("Toggle")) {
         this.setToggle(compound.getBoolean("Toggle"));
      }
   }

   public void baseTick() {
      super.baseTick();
      if (!this.level().isClientSide() && !this.toggleInit) {
         this.setToggle6(this.random.nextBoolean());
         this.setToggle4(this.random.nextBoolean());
         this.setToggle5(this.random.nextBoolean());
         this.setToggle2(this.random.nextBoolean());
         this.setToggle1(this.random.nextBoolean());
         this.setToggle3(this.random.nextBoolean());
         this.setToggle(this.random.nextBoolean());
         this.toggleInit = true;
      }
   }

   public float getGunYawDeg(int seatIndex, float partialTicks) {
      if (this.getNthEntity(seatIndex) == null) {
         return 0.0F;
      } else {
         Vec3 targetVec = this.getShootVec(seatIndex, partialTicks);
         Vec3 defaultVec = this.getDefaultBarrelDirection(seatIndex, partialTicks);
         if (targetVec != null && defaultVec != null) {
            double diffY = Mth.wrapDegrees(-VehicleVecUtils.getYRotFromVector(targetVec) + VehicleVecUtils.getYRotFromVector(defaultVec));
            return (float)(-diffY);
         } else {
            return 0.0F;
         }
      }
   }

   public float getGunPitchDeg(int seatIndex, float partialTicks) {
      if (this.getNthEntity(seatIndex) == null) {
         return 0.0F;
      } else {
         Vec3 targetVec = this.getShootVec(seatIndex, partialTicks);
         Vec3 defaultVec = this.getDefaultBarrelDirection(seatIndex, partialTicks);
         if (targetVec != null && defaultVec != null) {
            double diffX = Mth.wrapDegrees(-VehicleVecUtils.getXRotFromVector(targetVec) + VehicleVecUtils.getXRotFromVector(defaultVec));
            return (float)(-diffX);
         } else {
            return 0.0F;
         }
      }
   }

   private Matrix4d getGunBarrelTransform(float partialTicks, int seatIndex, Vec3 turretPos, Vec3 barrelPos, float pitchSign) {
      Matrix4d transform = this.getVehicleTransformWithCustomPitch(partialTicks);
      Vec3 pivot = turretPos.add(barrelPos);
      transform.translate(pivot.x, pivot.y, pivot.z);
      transform.rotate(Axis.YP.rotationDegrees(this.getGunYawDeg(seatIndex, partialTicks)));
      transform.rotate(Axis.ZP.rotationDegrees(pitchSign * -this.getGunPitchDeg(seatIndex, partialTicks)));
      return transform;
   }

   private Matrix4d getGunTurretTransform(float partialTicks, int seatIndex, Vec3 turretPos) {
      Matrix4d transform = this.getVehicleTransformWithCustomPitch(partialTicks);
      transform.translate(turretPos.x, turretPos.y, turretPos.z);
      transform.rotate(Axis.YP.rotationDegrees(this.getGunYawDeg(seatIndex, partialTicks)));
      return transform;
   }

   private Vec3 getGunBarrelVector(float partialTicks, int seatIndex, Vec3 turretPos, Vec3 barrelPos, float pitchSign) {
      Matrix4d transform = this.getGunBarrelTransform(partialTicks, seatIndex, turretPos, barrelPos, pitchSign);
      Vector4d root = transform.transform(new Vector4d(0.0, 0.0, 0.0, 1.0));
      Vector4d target = transform.transform(new Vector4d(0.0, 0.0, 1.0, 1.0));
      return new Vec3(root.x, root.y, root.z).vectorTo(new Vec3(target.x, target.y, target.z));
   }
}
