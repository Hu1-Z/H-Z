package frontline.combat.fcp.entity.vehicle;

import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import org.jetbrains.annotations.Nullable;

public final class GunnerSmoke {
   private static final Set<String> GUNNER_SMOKE_VEHICLES = Set.of(
      "fcp:aavp",
      "fcp:brdm2",
      "fcp:btr80",
      "fcp:btr80_cope",
      "fcp:btr82",
      "fcp:btr82_cope",
      "fcp:btr82at",
      "fcp:btr3e",
      "fcp:btr4mv1",
      "fcp:btr4e",
      "fcp:btr4e1",
      "fcp:lav25",
      "fcp:lav25_mg",
      "fcp:m109",
      "fcp:msta",
      "fcp:2s31",
      "fcp:pantsir",
      "fcp:bmp1p",
      "fcp:bmp1am",
      "fcp:bmp1u",
      "fcp:bmp2",
      "fcp:puma",
      "fcp:puma_atgm",
      "fcp:marder1a3",
      "fcp:m2a2",
      "fcp:m2a2_busk",
      "fcp:m2a3",
      "fcp:m2a3_busk",
      "fcp:m6a2",
      "fcp:bmp3",
      "fcp:bmp3_cage",
      "fcp:bmp3m",
      "fcp:brm3k",
      "fcp:bmp2_noatgm",
      "fcp:bmp2d",
      "fcp:bmp2m",
      "fcp:bmp2md",
      "fcp:t72a",
      "fcp:t72av",
      "fcp:t72b",
      "fcp:t72b_1985",
      "fcp:t72b_1989",
      "fcp:t72b2",
      "fcp:t72b3",
      "fcp:t72b3_2016",
      "fcp:t72b3m",
      "fcp:t72m2_moderna",
      "fcp:t90a",
      "fcp:t90m",
      "fcp:t90m_2022",
      "fcp:t90m_2024",
      "fcp:t90ms",
      "fcp:stryker_m2",
      "fcp:stryker_mk19",
      "fcp:stryker_mgs",
      "fcp:stryker_dragoon",
      "fcp:stryker_tow",
      "fcp:typhoon_vdv",
      "fcp:gaz_tigr_rws",
      "fcp:m1a1",
      "fcp:type10",
      "fcp:leopard2a4",
      "fcp:leopard2a4_ukr",
      "fcp:leopard2a6",
      "fcp:leopard2a7v",
      "fcp:m1a1_aim",
      "fcp:m1a1_ukr",
      "fcp:m1a2",
      "fcp:m1a2_tusk1",
      "fcp:m1a2_tusk2"
   );
   private static final int HOLD_TICKS = 3;
   private static final Map<VehicleEntity, Integer> HELD_UNTIL = new WeakHashMap<>();

   private GunnerSmoke() {
   }

   public static boolean isGunnerSmokeVehicle(VehicleEntity vehicle) {
      return GUNNER_SMOKE_VEHICLES.contains(EntityType.getKey(vehicle.getType()).toString());
   }

   public static boolean isSmokeOperator(VehicleEntity vehicle, Player player) {
      return isGunnerSmokeVehicle(vehicle) && vehicle.getSeatIndex(player) == vehicle.getTurretControllerIndex();
   }

   public static boolean canFireSmoke(VehicleEntity vehicle, Player player) {
      if (!vehicle.hasDecoy()) {
         return false;
      } else {
         return isGunnerSmokeVehicle(vehicle) ? isSmokeOperator(vehicle, player) : vehicle.getFirstPassenger() == player;
      }
   }

   public static void hold(VehicleEntity vehicle) {
      HELD_UNTIL.put(vehicle, vehicle.tickCount + 3);
   }

   @Nullable
   public static Boolean decoyInput(VehicleEntity vehicle) {
      if (!isGunnerSmokeVehicle(vehicle)) {
         return null;
      }

      Integer until = HELD_UNTIL.get(vehicle);
      return until != null && vehicle.tickCount < until;
   }
}
