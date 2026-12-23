package frontline.combat.fcp.entity.vehicle.Viper;

import com.atsuishio.superbwarfare.entity.vehicle.damage.DamageModifier;
import com.mojang.math.Axis;
import frontline.combat.fcp.entity.vehicle.CamoVehicleBase;
import frontline.combat.fcp.entity.vehicle.VehicleInventory;
import java.util.Set;
import java.util.UUID;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4d;
import org.joml.Vector4d;

public class ViperEntity extends CamoVehicleBase {
   private static final Vec3 GUN_PIVOT = new Vec3(0.0, 0.8125, 3.237137);
   private static final Vec3 GUN_BARREL = new Vec3(0.0, 0.0, 0.069288);
   public static final float GUN_MAX_YAW = 75.0F;
   public static final float GUN_MAX_ELEVATION = 0.0F;
   public static final float GUN_MAX_DEPRESSION = 60.0F;
   public int INVENTORY_SIZE = 27;
   private float barrelRotation = 0.0F;
   private float barrelRotationOld = 0.0F;

   @Override
   public int inventorySize() {
      return this.INVENTORY_SIZE;
   }

   @Override
   public VehicleInventory.InventoryStyle inventoryStyle() {
      return VehicleInventory.InventoryStyle.GRID;
   }

   public ViperEntity(EntityType<ViperEntity> type, Level world) {
      super(type, world);
      this.getPositionTransform().put("GunTurret", this::gunTurretTransform);
      this.getVectorTransform().put("GunTurret", pt -> forward(this.gunTurretTransform(pt)));
      this.getPositionTransform().put("GunBarrel", this::gunBarrelTransform);
      this.getVectorTransform().put("GunBarrel", pt -> forward(this.gunBarrelTransform(pt)));
   }

   @Override
   protected Set<String> lockOnlyWeapons() {
      return Set.of("Sidewinder");
   }

   public void vehicleShoot(@Nullable LivingEntity living, @Nullable UUID target, @Nullable Vec3 targetPos) {
      if (!this.refuseUnlocked(living, target)) {
         super.vehicleShoot(living, target, targetPos);
      }
   }

   public DamageModifier getDamageModifier() {
      return super.getDamageModifier().custom((entity, source, damage) -> this.getSourceAngle(source, 0.4F) * damage);
   }

   public void baseTick() {
      super.baseTick();
      this.barrelRotationOld = this.barrelRotation;
      if (this.isWeaponFiring("Cannon")) {
         this.barrelRotation += 80.0F;
      }
   }

   public boolean GetWeaponState(String WeaponName, int Count) {
      return this.getAmmoCount(WeaponName) == Count ? true : this.getAmmoCount(WeaponName) < Count;
   }

   public float getBarrelRot() {
      return this.barrelRotation;
   }

   public float getBarrelRot0() {
      return this.barrelRotationOld;
   }

   public float gunYaw(float partialTicks) {
      return Mth.clamp(Mth.lerp(partialTicks, this.getTurretYRotO(), this.getTurretYRot()), -75.0F, 75.0F);
   }

   public float gunPitch(float partialTicks) {
      return Mth.clamp(Mth.lerp(partialTicks, this.getTurretXRotO(), this.getTurretXRot()), -0.0F, 60.0F);
   }

   private Matrix4d gunTurretTransform(float partialTicks) {
      Matrix4d t = this.getVehicleTransformWithCustomPitch(partialTicks);
      t.translate(GUN_PIVOT.x, GUN_PIVOT.y, GUN_PIVOT.z);
      t.rotate(Axis.YP.rotationDegrees(this.gunYaw(partialTicks)));
      return t;
   }

   private Matrix4d gunBarrelTransform(float partialTicks) {
      Matrix4d t = this.gunTurretTransform(partialTicks);
      t.translate(GUN_BARREL.x, GUN_BARREL.y, GUN_BARREL.z);
      t.rotate(Axis.XP.rotationDegrees(this.gunPitch(partialTicks)));
      return t;
   }

   private static Vec3 forward(Matrix4d t) {
      Vector4d o = t.transform(new Vector4d(0.0, 0.0, 0.0, 1.0));
      Vector4d f = t.transform(new Vector4d(0.0, 0.0, 1.0, 1.0));
      return new Vec3(o.x, o.y, o.z).vectorTo(new Vec3(f.x, f.y, f.z));
   }
}
