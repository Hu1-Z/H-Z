package frontline.combat.fcp.entity.vehicle.Bradley;

import com.atsuishio.superbwarfare.data.gun.GunData;
import com.atsuishio.superbwarfare.entity.vehicle.damage.DamageModifier;
import frontline.combat.fcp.entity.vehicle.AtgmLauncherVehicle;
import frontline.combat.fcp.entity.vehicle.CamoVehicleBase;
import frontline.combat.fcp.entity.vehicle.VehicleInventory;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.network.syncher.SynchedEntityData.Builder;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;

public class BradleyEntity extends CamoVehicleBase implements AtgmLauncherVehicle {
   public static final String TOW_WEAPON = "TOW";
   public static final String STINGER_WEAPON = "Stinger";
   private static final EntityDataAccessor<Boolean> TOW_RELOADING = SynchedEntityData.defineId(BradleyEntity.class, EntityDataSerializers.BOOLEAN);
   public int INVENTORY_SIZE = 18;

   public BradleyEntity(EntityType<BradleyEntity> type, Level world) {
      super(type, world);
   }

   public String variant() {
      return EntityType.getKey(this.getType()).getPath();
   }

   public boolean isLinebacker() {
      return this.variant().equals("m6a2");
   }

   @Override
   protected void defineSynchedData(Builder builder) {
      super.defineSynchedData(builder);
      builder.define(TOW_RELOADING, false);
   }

   public void baseTick() {
      super.baseTick();
      if (!this.level().isClientSide) {
         GunData tow = this.getGunData(this.atgmWeapon());
         this.entityData.set(TOW_RELOADING, tow != null && tow.reloading());
      }
   }

   @Override
   public boolean hasAtgmLauncher() {
      return true;
   }

   @Override
   public String atgmWeapon() {
      return this.isLinebacker() ? "Stinger" : "TOW";
   }

   @Override
   public boolean atgmReloading() {
      return (Boolean)this.entityData.get(TOW_RELOADING);
   }

   public boolean towAtMost(int count) {
      return this.getAmmoCount("TOW") <= count;
   }

   @Override
   public int inventorySize() {
      return this.INVENTORY_SIZE;
   }

   @Override
   public VehicleInventory.InventoryStyle inventoryStyle() {
      return VehicleInventory.InventoryStyle.GRID;
   }

   public DamageModifier getDamageModifier() {
      return super.getDamageModifier().custom((entity, source, damage) -> this.getSourceAngle(source, 0.4F) * damage);
   }
}
