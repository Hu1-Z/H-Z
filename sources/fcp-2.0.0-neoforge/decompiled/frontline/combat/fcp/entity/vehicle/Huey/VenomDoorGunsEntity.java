package frontline.combat.fcp.entity.vehicle.Huey;

import com.atsuishio.superbwarfare.entity.vehicle.damage.DamageModifier;
import com.atsuishio.superbwarfare.entity.vehicle.utils.VehicleVecUtils;
import com.mojang.math.Axis;
import frontline.combat.fcp.entity.vehicle.CamoVehicleBase;
import frontline.combat.fcp.entity.vehicle.VehicleInventory;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4d;
import org.joml.Vector4d;

public class VenomDoorGunsEntity extends CamoVehicleBase {
   public int INVENTORY_SIZE = 18;
   private static final int RIGHT_GUN_SEAT = 2;
   private static final int LEFT_GUN_SEAT = 3;
   private static final Vec3 RIGHT_TURRET_POS = new Vec3(-1.72205, 1.43412, -0.08277);
   private static final Vec3 LEFT_TURRET_POS = new Vec3(1.72433, 1.43419, -0.08277);
   private float barrelRotationLeft = 0.0F;
   private float barrelRotationLeftOld = 0.0F;
   private float barrelRotationRight = 0.0F;
   private float barrelRotationRightOld = 0.0F;

   @Override
   public int inventorySize() {
      return this.INVENTORY_SIZE;
   }

   @Override
   public VehicleInventory.InventoryStyle inventoryStyle() {
      return VehicleInventory.InventoryStyle.GRID;
   }

   public VenomDoorGunsEntity(EntityType<VenomDoorGunsEntity> type, Level world) {
      super(type, world);
      this.getPositionTransform().put("LeftBarrel", pt -> this.getGunBarrelTransform(pt, 3, LEFT_TURRET_POS));
      this.getPositionTransform().put("RightBarrel", pt -> this.getGunBarrelTransform(pt, 2, RIGHT_TURRET_POS));
      this.getVectorTransform().put("LeftBarrel", pt -> this.getGunBarrelVector(pt, 3, LEFT_TURRET_POS));
      this.getVectorTransform().put("RightBarrel", pt -> this.getGunBarrelVector(pt, 2, RIGHT_TURRET_POS));
      this.getPositionTransform().put("LeftTurret", pt -> this.getGunTurretTransform(pt, 3, LEFT_TURRET_POS));
      this.getPositionTransform().put("RightTurret", pt -> this.getGunTurretTransform(pt, 2, RIGHT_TURRET_POS));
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

   private Matrix4d getGunBarrelTransform(float partialTicks, int seatIndex, Vec3 turretPos) {
      Matrix4d transform = this.getVehicleTransformWithCustomPitch(partialTicks);
      transform.translate(turretPos.x, turretPos.y, turretPos.z);
      transform.rotate(Axis.YP.rotationDegrees(this.getGunYawDeg(seatIndex, partialTicks)));
      transform.rotate(Axis.XP.rotationDegrees(-this.getGunPitchDeg(seatIndex, partialTicks)));
      return transform;
   }

   private Matrix4d getGunTurretTransform(float partialTicks, int seatIndex, Vec3 turretPos) {
      Matrix4d transform = this.getVehicleTransformWithCustomPitch(partialTicks);
      transform.translate(turretPos.x, turretPos.y, turretPos.z);
      transform.rotate(Axis.YP.rotationDegrees(this.getGunYawDeg(seatIndex, partialTicks)));
      return transform;
   }

   private Vec3 getGunBarrelVector(float partialTicks, int seatIndex, Vec3 turretPos) {
      Matrix4d transform = this.getGunBarrelTransform(partialTicks, seatIndex, turretPos);
      Vector4d root = transform.transform(new Vector4d(0.0, 0.0, 0.0, 1.0));
      Vector4d target = transform.transform(new Vector4d(0.0, 0.0, 1.0, 1.0));
      return new Vec3(root.x, root.y, root.z).vectorTo(new Vec3(target.x, target.y, target.z));
   }

   public DamageModifier getDamageModifier() {
      return super.getDamageModifier().custom((entity, source, damage) -> this.getSourceAngle(source, 0.4F) * damage);
   }

   public void baseTick() {
      super.baseTick();
      this.barrelRotationLeftOld = this.barrelRotationLeft;
      if (this.isWeaponFiring("MinigunLeft")) {
         this.barrelRotationLeft += 80.0F;
      }

      this.barrelRotationRightOld = this.barrelRotationRight;
      if (this.isWeaponFiring("MinigunRight")) {
         this.barrelRotationRight += 80.0F;
      }
   }

   public float getBarrelRotLeft() {
      return this.barrelRotationLeft;
   }

   public float getBarrelRotLeftOld() {
      return this.barrelRotationLeftOld;
   }

   public float getBarrelRotRight() {
      return this.barrelRotationRight;
   }

   public float getBarrelRotRightOld() {
      return this.barrelRotationRightOld;
   }
}
