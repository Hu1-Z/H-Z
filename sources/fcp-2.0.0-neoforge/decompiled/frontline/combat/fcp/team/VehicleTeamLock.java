package frontline.combat.fcp.team;

import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.scores.Team;

public final class VehicleTeamLock {
   public static final String TEAM_KEY = "fcp_team";

   private VehicleTeamLock() {
   }

   public static String getTeam(VehicleEntity vehicle) {
      CompoundTag data = vehicle.getPersistentData();
      if (data.contains("fcp_team", 8)) {
         String s = data.getString("fcp_team");
         return s.isEmpty() ? null : s;
      } else {
         return null;
      }
   }

   public static void setTeam(VehicleEntity vehicle, String teamName) {
      vehicle.getPersistentData().putString("fcp_team", teamName);
   }

   public static void clearTeam(VehicleEntity vehicle) {
      vehicle.getPersistentData().remove("fcp_team");
   }

   public static String teamNameOf(Entity entity) {
      Team team = entity.getTeam();
      return team == null ? null : team.getName();
   }

   public static boolean isFcpVehicle(VehicleEntity vehicle) {
      ResourceLocation key = BuiltInRegistries.ENTITY_TYPE.getKey(vehicle.getType());
      return key != null && key.getNamespace().equals("fcp");
   }
}
