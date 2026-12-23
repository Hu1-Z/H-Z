package frontline.combat.fcp.mixins;

import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.entity.vehicle.utils.VehicleEngineUtils;
import frontline.combat.fcp.entity.vehicle.HelicopterWaterDepth;
import frontline.combat.fcp.team.VehicleTeamLock;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(VehicleEngineUtils.class)
public abstract class HelicopterGroundLiftMixin {
   @Redirect(
      method = "helicopterEngine",
      remap = false,
      at = @At(
         value = "INVOKE",
         remap = false,
         target = "Lcom/atsuishio/superbwarfare/entity/vehicle/base/VehicleEntity;getUpVec(F)Lnet/minecraft/world/phys/Vec3;"
      )
   )
   private static Vec3 fcp$verticalLiftWhenLanded(VehicleEntity vehicle, float partialTicks) {
      return vehicle.onGround() && VehicleTeamLock.isFcpVehicle(vehicle) ? new Vec3(0.0, 1.0, 0.0) : vehicle.getUpVec(partialTicks);
   }

   @Redirect(
      method = "helicopterEngine",
      at = @At(
         value = "INVOKE",
         target = "Lcom/atsuishio/superbwarfare/entity/vehicle/base/VehicleEntity;hurt(Lnet/minecraft/world/damagesource/DamageSource;F)Z"
      )
   )
   private static boolean fcp$waterDamage(VehicleEntity vehicle, DamageSource source, float amount) {
      return HelicopterWaterDepth.gearDeep(vehicle) && vehicle.hurt(source, amount);
   }

   @Redirect(
      method = "helicopterEngine",
      remap = false,
      at = @At(value = "INVOKE", remap = false, target = "Lcom/atsuishio/superbwarfare/entity/vehicle/base/VehicleEntity;setCrash(Z)V")
   )
   private static void fcp$waterCrash(VehicleEntity vehicle, boolean crash) {
      if (HelicopterWaterDepth.gearDeep(vehicle)) {
         vehicle.setCrash(crash);
      }
   }
}
