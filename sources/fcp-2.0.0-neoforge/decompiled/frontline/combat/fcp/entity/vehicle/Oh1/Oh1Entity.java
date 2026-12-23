package frontline.combat.fcp.entity.vehicle.Oh1;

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

public class Oh1Entity extends CamoVehicleBase {
   public int INVENTORY_SIZE = 9;
   private static final EntityDataAccessor<Boolean> TOGGLE1 = SynchedEntityData.defineId(Oh1Entity.class, EntityDataSerializers.BOOLEAN);
   private static final EntityDataAccessor<Boolean> TOGGLE2 = SynchedEntityData.defineId(Oh1Entity.class, EntityDataSerializers.BOOLEAN);
   private boolean toggleInit = false;

   @Override
   public int inventorySize() {
      return this.INVENTORY_SIZE;
   }

   @Override
   public VehicleInventory.InventoryStyle inventoryStyle() {
      return VehicleInventory.InventoryStyle.GRID;
   }

   public Oh1Entity(EntityType<Oh1Entity> type, Level world) {
      super(type, world);
   }

   @Override
   protected void defineSynchedData(Builder builder) {
      super.defineSynchedData(builder);
      builder.define(TOGGLE1, true);
      builder.define(TOGGLE2, true);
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

   public boolean hasToggle2() {
      return (Boolean)this.entityData.get(TOGGLE2);
   }

   public void setToggle2(boolean v) {
      this.entityData.set(TOGGLE2, v);
   }

   public void toggleToggle2() {
      this.setToggle2(!this.hasToggle2());
   }

   public DamageModifier getDamageModifier() {
      return super.getDamageModifier().custom((entity, source, damage) -> this.getSourceAngle(source, 0.4F) * damage);
   }

   @Override
   public void addAdditionalSaveData(CompoundTag compound) {
      super.addAdditionalSaveData(compound);
      compound.putBoolean("Toggle1", this.hasToggle1());
      compound.putBoolean("Toggle2", this.hasToggle2());
      compound.putBoolean("ToggleInit", this.toggleInit);
   }

   @Override
   public void readAdditionalSaveData(CompoundTag compound) {
      super.readAdditionalSaveData(compound);
      if (compound.contains("ToggleInit")) {
         this.toggleInit = compound.getBoolean("ToggleInit");
      }

      if (compound.contains("Toggle1")) {
         this.setToggle1(compound.getBoolean("Toggle1"));
      }

      if (compound.contains("Toggle2")) {
         this.setToggle2(compound.getBoolean("Toggle2"));
      }
   }

   public void baseTick() {
      super.baseTick();
      if (!this.level().isClientSide() && !this.toggleInit) {
         this.setToggle1(this.random.nextBoolean());
         this.setToggle2(this.random.nextBoolean());
         this.toggleInit = true;
      }
   }
}
