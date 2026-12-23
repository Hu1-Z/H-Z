package frontline.combat.fcp.entity.vehicle.Kamaz;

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

public class KamazLongEntity extends CamoVehicleBase {
   public int INVENTORY_SIZE = 108;
   private static final EntityDataAccessor<Float> STEERING_ANGLE = SynchedEntityData.defineId(KamazLongEntity.class, EntityDataSerializers.FLOAT);
   private static final EntityDataAccessor<Boolean> TENT = SynchedEntityData.defineId(KamazLongEntity.class, EntityDataSerializers.BOOLEAN);
   private boolean tentInit = false;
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

   public KamazLongEntity(EntityType<KamazLongEntity> type, Level world) {
      super(type, world);
   }

   @Override
   protected void defineSynchedData(Builder builder) {
      super.defineSynchedData(builder);
      builder.define(STEERING_ANGLE, 0.0F);
      builder.define(TENT, true);
   }

   public float getSteeringAngle() {
      return (Float)this.entityData.get(STEERING_ANGLE);
   }

   public void setSteeringAngle(float a) {
      this.entityData.set(STEERING_ANGLE, a);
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

   public boolean hasTent() {
      return (Boolean)this.entityData.get(TENT);
   }

   public void setTent(boolean v) {
      this.entityData.set(TENT, v);
   }

   public void toggleTent() {
      this.setTent(!this.hasTent());
   }

   public DamageModifier getDamageModifier() {
      return super.getDamageModifier().custom((entity, s, dmg) -> this.getSourceAngle(s, 0.4F) * dmg);
   }

   @Override
   public void addAdditionalSaveData(CompoundTag c) {
      super.addAdditionalSaveData(c);
      c.putFloat("SteeringAngle", this.getSteeringAngle());
      c.putBoolean("Tent", this.hasTent());
      c.putBoolean("TentInit", this.tentInit);
   }

   @Override
   public void readAdditionalSaveData(CompoundTag c) {
      super.readAdditionalSaveData(c);
      if (c.contains("Tent")) {
         this.setTent(c.getBoolean("Tent"));
      }

      if (c.contains("TentInit")) {
         this.tentInit = c.getBoolean("TentInit");
      }

      if (c.contains("SteeringAngle")) {
         this.setSteeringAngle(c.getFloat("SteeringAngle"));
      }
   }

   public void baseTick() {
      super.baseTick();
      if (!this.level().isClientSide() && !this.tentInit) {
         this.setTent(this.random.nextBoolean());
         this.tentInit = true;
      }

      this.prevSteeringAngle = this.getSteeringAngle();
      float a = this.getSteeringAngle();
      double sp = Math.sqrt(this.getDeltaMovement().x * this.getDeltaMovement().x + this.getDeltaMovement().z * this.getDeltaMovement().z);
      boolean mv = sp > 0.05;
      if (this.leftInputDown() && !this.rightInputDown()) {
         a = Math.min(45.0F, a + 2.0F);
         this.setSteeringAngle(a);
      } else if (this.rightInputDown() && !this.leftInputDown()) {
         a = Math.max(-45.0F, a - 2.0F);
         this.setSteeringAngle(a);
      } else if (mv && Math.abs(a) > 0.5F) {
         a *= 0.9F;
         this.setSteeringAngle(a);
      }

      if (mv && Math.abs(a) > 1.0F) {
         this.setYRot(this.getYRot() + a * 0.009F * (float)sp);
      }

      this.prevWheelRotation = this.wheelRotation;
      double fwd = this.getDeltaMovement().x * Math.sin(Math.toRadians(this.getYRot())) + this.getDeltaMovement().z * Math.cos(Math.toRadians(this.getYRot()));
      if (fwd > 0.0) {
         this.wheelRotation += (float)(sp * 20.0);
      } else if (fwd < 0.0) {
         this.wheelRotation -= (float)(sp * 20.0);
      }
   }
}
