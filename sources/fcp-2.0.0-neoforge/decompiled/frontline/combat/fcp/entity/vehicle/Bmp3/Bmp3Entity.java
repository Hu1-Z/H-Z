package frontline.combat.fcp.entity.vehicle.Bmp3;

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

public class Bmp3Entity extends CamoVehicleBase {
   public static final int PKT_SEAT = 2;
   public static final int PKT2_SEAT = 3;
   private static final Vec3 PKT_PIVOT = new Vec3(1.306, 1.7096, 2.2478);
   private static final Vec3 PKT2_PIVOT = new Vec3(-1.306, 1.7096, 2.2478);
   public int INVENTORY_SIZE = 18;

   public Bmp3Entity(EntityType<Bmp3Entity> type, Level world) {
      super(type, world);
      this.getPositionTransform().put("PktBarrel", pt -> this.pktTransform(pt, 2, PKT_PIVOT, true));
      this.getVectorTransform().put("PktBarrel", pt -> forward(this.pktTransform(pt, 2, PKT_PIVOT, true)));
      this.getPositionTransform().put("PktTurret", pt -> this.pktTransform(pt, 2, PKT_PIVOT, false));
      this.getPositionTransform().put("Pkt2Barrel", pt -> this.pktTransform(pt, 3, PKT2_PIVOT, true));
      this.getVectorTransform().put("Pkt2Barrel", pt -> forward(this.pktTransform(pt, 3, PKT2_PIVOT, true)));
      this.getPositionTransform().put("Pkt2Turret", pt -> this.pktTransform(pt, 3, PKT2_PIVOT, false));
   }

   @Override
   public int inventorySize() {
      return this.INVENTORY_SIZE;
   }

   @Override
   public VehicleInventory.InventoryStyle inventoryStyle() {
      return VehicleInventory.InventoryStyle.GRID;
   }

   public float pktYaw(int seat, float partialTicks) {
      if (this.getNthEntity(seat) != null && this.getGunData(seat) != null) {
         Vec3 target = this.getShootVec(seat, partialTicks);
         Vec3 rest = this.getDefaultBarrelDirection(seat, partialTicks);
         return target != null && rest != null
            ? (float)Mth.wrapDegrees(-VehicleVecUtils.getYRotFromVector(target) + VehicleVecUtils.getYRotFromVector(rest)) * -1.0F
            : 0.0F;
      } else {
         return 0.0F;
      }
   }

   public float pktPitch(int seat, float partialTicks) {
      if (this.getNthEntity(seat) != null && this.getGunData(seat) != null) {
         Vec3 target = this.getShootVec(seat, partialTicks);
         Vec3 rest = this.getDefaultBarrelDirection(seat, partialTicks);
         return target != null && rest != null
            ? (float)Mth.wrapDegrees(-VehicleVecUtils.getXRotFromVector(target) + VehicleVecUtils.getXRotFromVector(rest)) * -1.0F
            : 0.0F;
      } else {
         return 0.0F;
      }
   }

   private Matrix4d pktTransform(float partialTicks, int seat, Vec3 pivot, boolean withPitch) {
      Matrix4d t = this.getVehicleTransform(partialTicks);
      t.translate(pivot.x, pivot.y, pivot.z);
      t.rotate(Axis.YP.rotationDegrees(this.pktYaw(seat, partialTicks)));
      if (withPitch) {
         t.rotate(Axis.XP.rotationDegrees(-this.pktPitch(seat, partialTicks)));
      }

      return t;
   }

   private static Vec3 forward(Matrix4d t) {
      Vector4d o = t.transform(new Vector4d(0.0, 0.0, 0.0, 1.0));
      Vector4d f = t.transform(new Vector4d(0.0, 0.0, 1.0, 1.0));
      return new Vec3(o.x, o.y, o.z).vectorTo(new Vec3(f.x, f.y, f.z));
   }

   public DamageModifier getDamageModifier() {
      return super.getDamageModifier().custom((entity, source, damage) -> this.getSourceAngle(source, 0.4F) * damage);
   }
}
