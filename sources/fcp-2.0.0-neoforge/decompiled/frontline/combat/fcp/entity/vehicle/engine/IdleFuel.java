package frontline.combat.fcp.entity.vehicle.engine;

import com.atsuishio.superbwarfare.data.vehicle.subdata.EngineType;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;

public final class IdleFuel {
   private static final double IDLE_SHARE = 0.1;

   private IdleFuel() {
   }

   public static double tick(VehicleEntity vehicle, double carry) {
      if (!vehicle.level().isClientSide() && !vehicle.isWreck() && vehicle.hasEnergyStorage() && vehicle.getEnergy() > 0) {
         EngineType type = vehicle.computed().getEngineType();
         if (type != EngineType.WHEEL && type != EngineType.TRACK) {
            return carry;
         }

         boolean running = EngineControl.appliesTo(vehicle) ? EngineControl.state(vehicle) == 2 : vehicle.getFirstPassenger() != null;
         if (!running) {
            return carry;
         }

         carry += vehicle.getEngineInfo().getEnergyCostRate() * 0.1;
         int whole = (int)carry;
         if (whole > 0) {
            vehicle.consumeEnergy(whole);
         }

         return carry - whole;
      } else {
         return carry;
      }
   }
}
