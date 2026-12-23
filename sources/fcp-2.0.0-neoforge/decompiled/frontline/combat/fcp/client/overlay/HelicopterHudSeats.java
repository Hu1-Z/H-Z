package frontline.combat.fcp.client.overlay;

import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import java.util.List;
import java.util.Map;
import net.minecraft.world.entity.EntityType;

public final class HelicopterHudSeats {
   private static final Map<String, List<Integer>> NO_HELICOPTER_HUD_SEATS = Map.ofEntries(
      Map.entry("uh60_minigun", List.of(2, 3)),
      Map.entry("venom", List.of(1)),
      Map.entry("venom_gunship", List.of(1, 2, 3)),
      Map.entry("venom_door_guns", List.of(1, 2, 3)),
      Map.entry("huey_m60_door_guns", List.of(2, 3)),
      Map.entry("huey_m60_gunship", List.of(2, 3)),
      Map.entry("huey_m134_door_guns", List.of(2, 3)),
      Map.entry("huey_m134_gunship", List.of(2, 3)),
      Map.entry("mi17_door_guns", List.of(2, 3)),
      Map.entry("mi8_door_guns", List.of(2)),
      Map.entry("viper", List.of(1)),
      Map.entry("ka52", List.of(1))
   );

   private HelicopterHudSeats() {
   }

   public static boolean isStockHudHidden(VehicleEntity vehicle, int seatIndex) {
      List<Integer> hiddenSeats = NO_HELICOPTER_HUD_SEATS.get(EntityType.getKey(vehicle.getType()).getPath());
      return hiddenSeats != null && hiddenSeats.contains(seatIndex);
   }
}
