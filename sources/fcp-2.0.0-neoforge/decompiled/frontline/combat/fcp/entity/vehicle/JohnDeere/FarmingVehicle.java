package frontline.combat.fcp.entity.vehicle.JohnDeere;

import com.atsuishio.superbwarfare.data.gun.GunData;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;

public interface FarmingVehicle {
   String FARM_WEAPON = "Farming";

   static boolean isSwitchWeapon(String name) {
      return "Farming".equals(name) || "Auger".equals(name);
   }

   boolean isFarming();

   float farmPowerCap();

   static boolean switchedOn(VehicleEntity vehicle) {
      return switchedOn(vehicle, "Farming");
   }

   static boolean switchedOn(VehicleEntity vehicle, String weapon) {
      GunData data = vehicle.getGunData(weapon);
      return data != null && data.selectedAmmoType.get() == 1;
   }

   static void capPower(VehicleEntity vehicle) {
      if (vehicle instanceof FarmingVehicle farm && farm.isFarming()) {
         float cap = farm.farmPowerCap();
         float power = vehicle.getPower();
         if (Math.abs(power) > cap) {
            vehicle.setPower(Math.copySign(cap, power));
         }
      }
   }
}
