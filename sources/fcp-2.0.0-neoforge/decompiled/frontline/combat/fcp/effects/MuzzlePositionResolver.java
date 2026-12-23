package frontline.combat.fcp.effects;

import com.atsuishio.superbwarfare.data.gun.ShootParameters;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

public final class MuzzlePositionResolver {
   private MuzzlePositionResolver() {
   }

   public static MuzzlePositionResolver.MuzzlePose resolve(ShootParameters parameters) {
      Vec3 position = parameters.shootPosition;
      Vec3 direction = parameters.shootDirection;
      Entity supplier = parameters.ammoSupplier;
      Entity shooter = parameters.shooter;
      if (supplier instanceof VehicleEntity vehicle) {
         if (shooter != null) {
            position = vehicle.getShootPos(shooter, 1.0F);
            direction = vehicle.getShootVec(shooter, 1.0F);
         } else {
            position = vehicle.getShootPos(0, 1.0F);
            Vec3 seatDir = vehicle.getShootVec(0, 1.0F);
            if (seatDir != null) {
               direction = seatDir;
            }
         }
      }

      if (direction != null && !(direction.lengthSqr() < 1.0E-8)) {
         direction = direction.normalize();
      } else {
         direction = new Vec3(0.0, 0.0, 1.0);
      }

      return new MuzzlePositionResolver.MuzzlePose(position, direction);
   }

   public record MuzzlePose(Vec3 position, Vec3 direction) {
   }
}
