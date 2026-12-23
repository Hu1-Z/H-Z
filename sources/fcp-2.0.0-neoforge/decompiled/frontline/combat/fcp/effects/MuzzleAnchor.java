package frontline.combat.fcp.effects;

import com.atsuishio.superbwarfare.data.gun.ShootParameters;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public record MuzzleAnchor(int vehicleId, int seatIndex) {
   public static final MuzzleAnchor NONE = new MuzzleAnchor(-1, 0);

   public boolean isValid() {
      return this.vehicleId >= 0;
   }

   public static MuzzleAnchor from(ShootParameters parameters) {
      if (parameters.ammoSupplier instanceof VehicleEntity vehicle) {
         int seat = parameters.shooter != null ? vehicle.getSeatIndex(parameters.shooter) : 0;
         return new MuzzleAnchor(vehicle.getId(), seat);
      } else {
         return NONE;
      }
   }

   public MuzzlePositionResolver.MuzzlePose resolve(Level level) {
      if (!this.isValid()) {
         return null;
      } else if (!(level.getEntity(this.vehicleId) instanceof VehicleEntity vehicle)) {
         MuzzleBurstTracker.clear(this.vehicleId);
         return null;
      } else {
         Vec3 position = vehicle.getShootPos(this.seatIndex, 1.0F);
         Vec3 direction = vehicle.getShootVec(this.seatIndex, 1.0F);
         if (direction != null && !(direction.lengthSqr() < 1.0E-8)) {
            direction = direction.normalize();
         } else {
            direction = vehicle.getViewVector(1.0F);
         }

         return new MuzzlePositionResolver.MuzzlePose(position, direction);
      }
   }
}
