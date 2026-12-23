package frontline.combat.fcp.entity.vehicle;

import com.atsuishio.superbwarfare.data.gun.GunData;
import com.atsuishio.superbwarfare.data.gun.GunProp;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;

public final class LauncherTube {
   private LauncherTube() {
   }

   public static boolean off(VehicleEntity vehicle, String weapon) {
      GunData data;
      try {
         data = vehicle.getGunData(weapon);
      } catch (RuntimeException e) {
         return false;
      }

      if (data != null && data.reloading() && vehicle.getAmmoCount(weapon) <= 0) {
         int total = (Integer)data.get(GunProp.EMPTY_RELOAD_TIME);
         return data.reload.time() <= total / 2;
      } else {
         return false;
      }
   }
}
