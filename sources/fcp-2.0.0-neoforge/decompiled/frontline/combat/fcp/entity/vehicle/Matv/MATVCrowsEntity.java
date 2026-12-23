package frontline.combat.fcp.entity.vehicle.Matv;

import com.atsuishio.superbwarfare.entity.vehicle.damage.DamageModifier;
import frontline.combat.fcp.entity.vehicle.CamoVehicleBase;
import frontline.combat.fcp.entity.vehicle.VehicleInventory;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.network.syncher.SynchedEntityData.Builder;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;

public class MATVCrowsEntity extends CamoVehicleBase {
   public int INVENTORY_SIZE = 18;
   private static final EntityDataAccessor<Float> STEERING_ANGLE = SynchedEntityData.defineId(MATVCrowsEntity.class, EntityDataSerializers.FLOAT);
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

   public MATVCrowsEntity(EntityType<MATVCrowsEntity> type, Level world) {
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

   public void baseTick() {
      super.baseTick();
      this.prevSteeringAngle = this.getSteeringAngle();
      float currentAngle = this.getSteeringAngle();
      double speed = Math.sqrt(this.getDeltaMovement().x * this.getDeltaMovement().x + this.getDeltaMovement().z * this.getDeltaMovement().z);
      boolean isMoving = speed > 0.05;
      boolean turningLeft = this.leftInputDown();
      boolean turningRight = this.rightInputDown();
      if (turningLeft && !turningRight) {
         float var10 = currentAngle + 2.0F;
         currentAngle = Math.min(45.0F, var10);
         this.setSteeringAngle(currentAngle);
      } else if (turningRight && !turningLeft) {
         float var9 = currentAngle - 2.0F;
         currentAngle = Math.max(-45.0F, var9);
         this.setSteeringAngle(currentAngle);
      } else if (isMoving && Math.abs(currentAngle) > 0.5F) {
         currentAngle *= 0.9F;
         this.setSteeringAngle(currentAngle);
      }

      if (isMoving && Math.abs(currentAngle) > 1.0F) {
         float turnAmount = currentAngle * 0.009F * (float)speed;
         this.setYRot(this.getYRot() + turnAmount);
      }

      this.prevWheelRotation = this.wheelRotation;
      double forwardComponent = this.getDeltaMovement().x * Math.sin(Math.toRadians(this.getYRot()))
         + this.getDeltaMovement().z * Math.cos(Math.toRadians(this.getYRot()));
      if (forwardComponent > 0.0) {
         this.wheelRotation += (float)(speed * 20.0);
      } else if (forwardComponent < 0.0) {
         this.wheelRotation -= (float)(speed * 20.0);
      }
   }
}
