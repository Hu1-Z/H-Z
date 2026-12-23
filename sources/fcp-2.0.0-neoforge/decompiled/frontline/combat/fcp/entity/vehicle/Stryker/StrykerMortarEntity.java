package frontline.combat.fcp.entity.vehicle.Stryker;

import com.atsuishio.superbwarfare.entity.vehicle.damage.DamageModifier;
import com.atsuishio.superbwarfare.entity.vehicle.utils.VehicleVecUtils;
import com.mojang.math.Axis;
import frontline.combat.fcp.entity.vehicle.CamoArtilleryBase;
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

public class StrykerMortarEntity extends CamoArtilleryBase {
   public int INVENTORY_SIZE = 9;
   private static final EntityDataAccessor<Float> STEERING_ANGLE = SynchedEntityData.defineId(StrykerMortarEntity.class, EntityDataSerializers.FLOAT);
   private float prevSteeringAngle = 0.0F;
   private float wheelRotation = 0.0F;
   private float prevWheelRotation = 0.0F;
   public static final int MG_SEAT = 2;
   private static final Vec3 MG_PIVOT = new Vec3(-0.5465, 2.68, 0.269);

   @Override
   public int inventorySize() {
      return this.INVENTORY_SIZE;
   }

   @Override
   public VehicleInventory.InventoryStyle inventoryStyle() {
      return VehicleInventory.InventoryStyle.GRID;
   }

   @Override
   protected int fireDelayTicks() {
      return 20;
   }

   public StrykerMortarEntity(EntityType<StrykerMortarEntity> type, Level world) {
      super(type, world);
      this.registerMgTransforms();
   }

   @Override
   protected void defineSynchedData(Builder builder) {
      super.defineSynchedData(builder);
      builder.define(STEERING_ANGLE, 0.0F);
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

   private void registerMgTransforms() {
      this.getPositionTransform().put("MgBarrel", pt -> this.mgTransform(pt, true));
      this.getVectorTransform().put("MgBarrel", pt -> {
         Matrix4d t = this.mgTransform(pt, true);
         Vector4d root = t.transform(new Vector4d(0.0, 0.0, 0.0, 1.0));
         Vector4d tip = t.transform(new Vector4d(0.0, 0.0, 1.0, 1.0));
         return new Vec3(tip.x - root.x, tip.y - root.y, tip.z - root.z);
      });
      this.getPositionTransform().put("MgTurret", pt -> this.mgTransform(pt, false));
   }

   public float mgYawDeg(float partialTicks) {
      if (this.getNthEntity(2) == null) {
         return 0.0F;
      }

      Vec3 aim = this.getShootVec(2, partialTicks);
      Vec3 rest = this.getDefaultBarrelDirection(2, partialTicks);
      return aim != null && rest != null ? (float)Mth.wrapDegrees(VehicleVecUtils.getYRotFromVector(aim) - VehicleVecUtils.getYRotFromVector(rest)) : 0.0F;
   }

   public float mgPitchDeg(float partialTicks) {
      if (this.getNthEntity(2) == null) {
         return 0.0F;
      }

      Vec3 aim = this.getShootVec(2, partialTicks);
      Vec3 rest = this.getDefaultBarrelDirection(2, partialTicks);
      return aim != null && rest != null ? (float)Mth.wrapDegrees(VehicleVecUtils.getXRotFromVector(aim) - VehicleVecUtils.getXRotFromVector(rest)) : 0.0F;
   }

   private Matrix4d mgTransform(float partialTicks, boolean pitched) {
      Matrix4d t = this.getVehicleTransformWithCustomPitch(partialTicks);
      t.translate(MG_PIVOT.x, MG_PIVOT.y, MG_PIVOT.z);
      t.rotate(Axis.YP.rotationDegrees(this.mgYawDeg(partialTicks)));
      if (pitched) {
         t.rotate(Axis.XP.rotationDegrees(-this.mgPitchDeg(partialTicks)));
      }

      return t;
   }

   public DamageModifier getDamageModifier() {
      return super.getDamageModifier().custom((entity, source, damage) -> this.getSourceAngle(source, 0.4F) * damage);
   }

   @Override
   public void addAdditionalSaveData(CompoundTag c) {
      super.addAdditionalSaveData(c);
      c.putFloat("SteeringAngle", this.getSteeringAngle());
   }

   @Override
   public void readAdditionalSaveData(CompoundTag c) {
      super.readAdditionalSaveData(c);
      if (c.contains("SteeringAngle")) {
         this.setSteeringAngle(c.getFloat("SteeringAngle"));
      }
   }

   @Override
   public void baseTick() {
      super.baseTick();
      this.prevSteeringAngle = this.getSteeringAngle();
      float a = this.getSteeringAngle();
      double speed = Math.sqrt(this.getDeltaMovement().x * this.getDeltaMovement().x + this.getDeltaMovement().z * this.getDeltaMovement().z);
      boolean moving = speed > 0.05;
      if (this.leftInputDown() && !this.rightInputDown()) {
         a = Math.min(45.0F, a + 2.0F);
         this.setSteeringAngle(a);
      } else if (this.rightInputDown() && !this.leftInputDown()) {
         a = Math.max(-45.0F, a - 2.0F);
         this.setSteeringAngle(a);
      } else if (moving && Math.abs(a) > 0.5F) {
         a *= 0.9F;
         this.setSteeringAngle(a);
      }

      if (moving && Math.abs(a) > 1.0F) {
         this.setYRot(this.getYRot() + a * 0.009F * (float)speed);
      }

      this.prevWheelRotation = this.wheelRotation;
      this.wheelRotation += (float)(speed * 20.0);
   }
}
