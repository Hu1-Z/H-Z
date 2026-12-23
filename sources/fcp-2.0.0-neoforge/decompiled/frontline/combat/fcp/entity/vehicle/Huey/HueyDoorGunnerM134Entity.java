package frontline.combat.fcp.entity.vehicle.Huey;

import com.atsuishio.superbwarfare.entity.vehicle.damage.DamageModifier;
import frontline.combat.fcp.entity.vehicle.CamoVehicleBase;
import frontline.combat.fcp.entity.vehicle.VehicleInventory;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;

public class HueyDoorGunnerM134Entity extends CamoVehicleBase {
   public int INVENTORY_SIZE = 18;
   private int previousCannonAmmo = -1;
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

   public HueyDoorGunnerM134Entity(EntityType<HueyDoorGunnerM134Entity> type, Level world) {
      super(type, world);
   }

   public DamageModifier getDamageModifier() {
      return super.getDamageModifier().custom((entity, source, damage) -> this.getSourceAngle(source, 0.4F) * damage);
   }

   public void baseTick() {
      super.baseTick();
      this.barrelRotationOld = this.barrelRotation;
      int currentAmmo = this.getAmmoCount("m134");
      if (this.previousCannonAmmo == -1) {
         this.previousCannonAmmo = currentAmmo;
      }

      if (currentAmmo < this.previousCannonAmmo) {
         this.barrelRotation += 20.0F;
         if (this.barrelRotation >= 360.0F) {
            this.barrelRotation -= 360.0F;
         }
      }

      this.previousCannonAmmo = currentAmmo;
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
}
