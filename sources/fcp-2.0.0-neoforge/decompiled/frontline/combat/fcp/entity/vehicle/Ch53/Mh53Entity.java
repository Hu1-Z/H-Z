package frontline.combat.fcp.entity.vehicle.Ch53;

import com.atsuishio.superbwarfare.entity.vehicle.damage.DamageModifier;
import frontline.combat.fcp.entity.vehicle.CamoVehicleBase;
import frontline.combat.fcp.entity.vehicle.VehicleInventory;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;

public class Mh53Entity extends CamoVehicleBase {
   public int INVENTORY_SIZE = 108;

   @Override
   public int inventorySize() {
      return this.INVENTORY_SIZE;
   }

   @Override
   public VehicleInventory.InventoryStyle inventoryStyle() {
      return VehicleInventory.InventoryStyle.GRID;
   }

   public Mh53Entity(EntityType<Mh53Entity> type, Level world) {
      super(type, world);
   }

   public DamageModifier getDamageModifier() {
      return super.getDamageModifier().custom((entity, source, damage) -> this.getSourceAngle(source, 0.4F) * damage);
   }
}
