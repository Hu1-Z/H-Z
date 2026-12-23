package frontline.combat.fcp.entity.vehicle;

import com.atsuishio.superbwarfare.data.vehicle.subdata.EngineInfo;
import com.atsuishio.superbwarfare.data.vehicle.subdata.EngineInfo.Track;
import com.atsuishio.superbwarfare.data.vehicle.subdata.EngineInfo.Wheel;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.tools.OBB;
import frontline.combat.fcp.team.VehicleTeamLock;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.FluidTags;
import org.joml.Vector3d;

public final class EngineFlooding {
   private static final float DRAIN = 0.01F;
   private static final float REPAIR = 0.0025F;
   private static final float HIT = 0.1F;
   private static final int HIT_INTERVAL = 20;

   private EngineFlooding() {
   }

   public static void tick(VehicleEntity vehicle) {
      if (!vehicle.level().isClientSide() && !vehicle.isWreck() && VehicleTeamLock.isFcpVehicle(vehicle)) {
         EngineInfo engine = vehicle.getEngineInfo();
         if ((engine instanceof Track || engine instanceof Wheel) && engine.getBuoyancy() == 0.0) {
            if (hullSubmerged(vehicle)) {
               float max = vehicle.getMainEngineMaxHealth();
               vehicle.setMainEngineHealth(Math.max(0.0F, vehicle.getMainEngineHealth() - max * 0.012499999F));
               if (!(vehicle.getMainEngineHealth() > 0.0F)) {
                  if (vehicle.tickCount % 20 == 0) {
                     vehicle.onHurt(0.1F * vehicle.getMaxHealth(), vehicle.getLastAttacker(), false);
                  }
               }
            }
         }
      }
   }

   private static boolean hullSubmerged(VehicleEntity vehicle) {
      OBB box = vehicle.getCollisionOBB();
      if (box == null) {
         return vehicle.isUnderWater();
      }

      Vector3d c = box.center;
      BlockPos roof = BlockPos.containing(c.x, c.y + box.extents().y, c.z);
      return vehicle.level().getFluidState(roof).is(FluidTags.WATER);
   }
}
