package frontline.combat.fcp.mixins;

import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.entity.vehicle.utils.VehicleMotionUtils;
import frontline.combat.fcp.entity.vehicle.RigidTerrainRest;
import frontline.combat.fcp.team.VehicleTeamLock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(value = VehicleMotionUtils.class, remap = false)
public abstract class TerrainRestPlaneMixin {
   @Redirect(
      method = "terrainCompact",
      remap = false,
      at = @At(
         value = "INVOKE",
         remap = false,
         target = "Lcom/atsuishio/superbwarfare/entity/vehicle/utils/VehicleMotionUtils;updateTerrainCompact(Lcom/atsuishio/superbwarfare/entity/vehicle/base/VehicleEntity;DDDD)V"
      )
   )
   private static void fcp$restOnTerrain(VehicleEntity vehicle, double sumXH, double sumZH, double sumX2, double sumZ2) {
      if (VehicleTeamLock.isFcpVehicle(vehicle)) {
         RigidTerrainRest.apply(vehicle);
      } else {
         VehicleMotionUtils.updateTerrainCompact(vehicle, sumXH, sumZH, sumX2, sumZ2);
      }
   }
}
