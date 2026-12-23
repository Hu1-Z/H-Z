package frontline.combat.fcp.entity.vehicle.Littlebird;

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

public class LittlebirdEntity extends CamoVehicleBase {
   public int INVENTORY_SIZE = 9;
   private static final EntityDataAccessor<Boolean> DOORS = SynchedEntityData.defineId(LittlebirdEntity.class, EntityDataSerializers.BOOLEAN);
   private boolean doorsInit = false;

   @Override
   public int inventorySize() {
      return this.INVENTORY_SIZE;
   }

   @Override
   public VehicleInventory.InventoryStyle inventoryStyle() {
      return VehicleInventory.InventoryStyle.GRID;
   }

   public LittlebirdEntity(EntityType<LittlebirdEntity> type, Level world) {
      super(type, world);
   }

   @Override
   protected void defineSynchedData(Builder builder) {
      super.defineSynchedData(builder);
      builder.define(DOORS, true);
   }

   public boolean hasDoors() {
      return (Boolean)this.entityData.get(DOORS);
   }

   public void setDoors(boolean v) {
      this.entityData.set(DOORS, v);
   }

   public void toggleDoors() {
      this.setDoors(!this.hasDoors());
   }

   public DamageModifier getDamageModifier() {
      return super.getDamageModifier().custom((entity, source, damage) -> this.getSourceAngle(source, 0.4F) * damage);
   }

   @Override
   public void addAdditionalSaveData(CompoundTag compound) {
      super.addAdditionalSaveData(compound);
      compound.putBoolean("Doors", this.hasDoors());
      compound.putBoolean("DoorsInit", this.doorsInit);
   }

   @Override
   public void readAdditionalSaveData(CompoundTag compound) {
      super.readAdditionalSaveData(compound);
      if (compound.contains("DoorsInit")) {
         this.doorsInit = compound.getBoolean("DoorsInit");
      }

      if (compound.contains("Doors")) {
         this.setDoors(compound.getBoolean("Doors"));
      }
   }

   public void baseTick() {
      super.baseTick();
      if (!this.level().isClientSide() && !this.doorsInit) {
         this.setDoors(this.random.nextBoolean());
         this.doorsInit = true;
      }
   }
}
