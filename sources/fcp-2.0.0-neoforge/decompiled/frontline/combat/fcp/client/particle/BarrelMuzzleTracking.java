package frontline.combat.fcp.client.particle;

import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

public final class BarrelMuzzleTracking {
   private static final float REFERENCE_RECOIL_TICKS = 42.0F;
   private static final float SLIDE_MAX = 12.0F;
   private static final float KICK_MAX_DEG = 3.0F;
   private static final float GEO_TO_BLOCK = 0.0625F;

   private BarrelMuzzleTracking() {
   }

   public static Vec3 resolveMuzzle(VehicleEntity vehicle, int seatIndex) {
      Vec3 muzzle = vehicle.getShootPos(seatIndex, 1.0F);
      Vec3 forward = vehicle.getShootVec(seatIndex, 1.0F);
      if (forward != null && !(forward.lengthSqr() < 1.0E-8)) {
         forward = forward.normalize();
      } else {
         forward = vehicle.getViewVector(1.0F);
      }

      return applyVisualRecoilOffset(vehicle, muzzle, forward);
   }

   public static boolean applyFollowDelta(VehicleEntity vehicle, int seatIndex, double[] lastMuzzle, double[] position, float smoothing) {
      if (vehicle.getCannonRecoilTime() > 0) {
         Vec3 muzzle = resolveMuzzle(vehicle, seatIndex);
         lastMuzzle[0] = muzzle.x;
         lastMuzzle[1] = muzzle.y;
         lastMuzzle[2] = muzzle.z;
         return false;
      } else {
         Vec3 muzzle = resolveMuzzle(vehicle, seatIndex);
         if (Double.isNaN(lastMuzzle[0])) {
            lastMuzzle[0] = muzzle.x;
            lastMuzzle[1] = muzzle.y;
            lastMuzzle[2] = muzzle.z;
            return false;
         } else {
            double dx = (muzzle.x - lastMuzzle[0]) * smoothing;
            double dy = (muzzle.y - lastMuzzle[1]) * smoothing;
            double dz = (muzzle.z - lastMuzzle[2]) * smoothing;
            position[0] += dx;
            position[1] += dy;
            position[2] += dz;
            lastMuzzle[0] = muzzle.x;
            lastMuzzle[1] = muzzle.y;
            lastMuzzle[2] = muzzle.z;
            return true;
         }
      }
   }

   private static Vec3 applyVisualRecoilOffset(VehicleEntity vehicle, Vec3 muzzle, Vec3 forward) {
      int recoilTime = vehicle.getCannonRecoilTime();
      if (recoilTime <= 0) {
         return muzzle;
      }

      float force = Mth.clamp(vehicle.getCannonRecoilForce(), 0.0F, 2.0F);
      float progress = recoilTime / 42.0F;
      float slide = force * 12.0F * progress * progress * 0.0625F;
      float kick = force * 3.0F * progress * progress * (float)Math.sin((Math.PI / 5) * (recoilTime - 2.5)) * (float) (Math.PI / 180.0);
      Vec3 right = forward.cross(new Vec3(0.0, 1.0, 0.0));
      if (right.lengthSqr() < 1.0E-6) {
         right = forward.cross(new Vec3(1.0, 0.0, 0.0));
      }

      right = right.normalize();
      Vec3 up = right.cross(forward).normalize();
      return muzzle.subtract(forward.scale(slide)).add(up.scale(slide * kick * 4.0F));
   }
}
