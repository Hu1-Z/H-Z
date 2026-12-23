package frontline.combat.fcp.entity.vehicle.M109;

import com.atsuishio.superbwarfare.entity.vehicle.damage.DamageModifier;
import frontline.combat.fcp.entity.vehicle.CamoArtilleryBase;
import frontline.combat.fcp.entity.vehicle.VehicleInventory;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.network.syncher.SynchedEntityData.Builder;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;

public class M109Entity extends CamoArtilleryBase {
   public int INVENTORY_SIZE = 9;
   private static final EntityDataAccessor<Float> STEERING_ANGLE = SynchedEntityData.defineId(M109Entity.class, EntityDataSerializers.FLOAT);
   private float prevSteeringAngle = 0.0F;
   private float wheelRotation = 0.0F;
   private float prevWheelRotation = 0.0F;

   @Override
   public int inventorySize() {
      return this.INVENTORY_SIZE;
   }

   @Override
   public VehicleInventory.InventoryStyle inventoryStyle() {
      return VehicleInventory.InventoryStyle.GRID;
   }

   public M109Entity(EntityType<M109Entity> type, Level world) {
      super(type, world);
   }

   @Override
   protected void defineSynchedData(Builder builder) {
      super.defineSynchedData(builder);
      builder.define(STEERING_ANGLE, 0.0F);
   }

   public float getSteeringAngle() {
      return (Float)this.entityData.get(STEERING_ANGLE);
   }

   public void setSteeringAngle(float angle) {
      this.entityData.set(STEERING_ANGLE, angle);
   }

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

   public boolean GetWeaponState(String WeaponName, int Count) {
      return this.getAmmoCount(WeaponName) == Count ? true : this.getAmmoCount(WeaponName) < Count;
   }

   @Override
   public void baseTick() {
      super.baseTick();
      this.prevSteeringAngle = this.getSteeringAngle();
      float currentAngle = this.getSteeringAngle();
      double speed = Math.sqrt(this.getDeltaMovement().x * this.getDeltaMovement().x + this.getDeltaMovement().z * this.getDeltaMovement().z);
      boolean isMoving = speed > 0.05;
      boolean turningLeft = this.leftInputDown();
      boolean turningRight = this.rightInputDown();
      if (turningLeft && !turningRight) {
         float var12 = currentAngle + 2.0F;
         currentAngle = Math.min(45.0F, var12);
         this.setSteeringAngle(currentAngle);
      } else if (turningRight && !turningLeft) {
         float var11 = currentAngle - 2.0F;
         currentAngle = Math.max(-45.0F, var11);
         this.setSteeringAngle(currentAngle);
      } else if (isMoving && Math.abs(currentAngle) > 0.5F) {
         currentAngle *= 0.9F;
         this.setSteeringAngle(currentAngle);
      }

      if (isMoving && Math.abs(currentAngle) > 1.0F) {
         float turnAmount = currentAngle * 0.009F * (float)speed;
         this.setYRot(this.getYRot() + turnAmount);
      }

      float TRACK_STEER_DIFF = 0.15F;
      float WHEEL_STEER_DIFF = 0.05F;
      if (isMoving && Math.abs(currentAngle) > 1.0F) {
         float dTrack = currentAngle * 0.15F * (float)speed;
         this.setLeftTrack(this.getLeftTrack() - dTrack);
         this.setRightTrack(this.getRightTrack() + dTrack);
         float dWheel = currentAngle * 0.05F * (float)speed;
         this.setLeftWheelRot(this.getLeftWheelRot() - dWheel);
         this.setRightWheelRot(this.getRightWheelRot() + dWheel);
      }

      this.prevWheelRotation = this.wheelRotation;
      this.wheelRotation += (float)(speed * 20.0);
   }
}
