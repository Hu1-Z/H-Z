package frontline.combat.fcp.entity.vehicle.T72;

import com.atsuishio.superbwarfare.entity.vehicle.damage.DamageModifier;
import com.mojang.math.Axis;
import frontline.combat.fcp.entity.vehicle.CamoVehicleBase;
import frontline.combat.fcp.entity.vehicle.VehicleInventory;
import java.util.Map;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4d;

public class T72Entity extends CamoVehicleBase {
   public static final String COAX_BARREL = "CoaxBarrel";
   public static final String AUTOCANNON_BARREL = "AutocannonBarrel";
   private static final Vec3 COAX_FORWARD = new Vec3(-0.4452, -0.1909, 0.6657);
   private static final Vec3 COAX_REAR = new Vec3(-0.398, -0.188, 0.5167);
   private static final Map<String, Vec3> COAX_PIVOT = Map.of(
      "t72av", COAX_REAR, "t72b", COAX_REAR, "t72b_1985", COAX_REAR, "t90a", new Vec3(-0.3129, -0.3547, 0.4728)
   );
   private static final Vec3 AUTOCANNON_PIVOT = new Vec3(-1.1048, 0.5195, -1.3701);
   public int INVENTORY_SIZE = 9;

   public T72Entity(EntityType<T72Entity> type, Level world) {
      super(type, world);
      this.getPositionTransform().put("CoaxBarrel", pt -> this.gunTransform(pt, COAX_PIVOT.getOrDefault(this.variant(), COAX_FORWARD)));
      this.getPositionTransform().put("AutocannonBarrel", pt -> this.gunTransform(pt, AUTOCANNON_PIVOT));
   }

   public String variant() {
      return EntityType.getKey(this.getType()).getPath();
   }

   @Override
   public int inventorySize() {
      return this.INVENTORY_SIZE;
   }

   @Override
   public VehicleInventory.InventoryStyle inventoryStyle() {
      return VehicleInventory.InventoryStyle.GRID;
   }

   private Matrix4d gunTransform(float partialTicks, Vec3 pivot) {
      Matrix4d t = this.getTurretTransform(partialTicks);
      t.translate(pivot.x, pivot.y, pivot.z);
      t.rotate(Axis.XP.rotationDegrees(Mth.lerp(partialTicks, this.getTurretXRotO(), this.getTurretXRot())));
      return t;
   }

   public DamageModifier getDamageModifier() {
      return super.getDamageModifier().custom((entity, source, damage) -> this.getSourceAngle(source, 0.4F) * damage);
   }
}
