package frontline.combat.fcp.event;

import com.atsuishio.superbwarfare.api.event.ShootEvent.Post;
import com.atsuishio.superbwarfare.data.gun.ShootParameters;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import frontline.combat.fcp.effects.FCPMuzzleEffects;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;

@EventBusSubscriber(modid = "fcp")
public final class MuzzleShootEventHandler {
   private MuzzleShootEventHandler() {
   }

   @SubscribeEvent
   public static void onShootPost(Post event) {
      ShootParameters parameters = event.getParameters();
      if (parameters.ammoSupplier instanceof VehicleEntity vehicle && FCPMuzzleEffects.isFCPVehicle(vehicle)) {
         FCPMuzzleEffects.spawnFromShoot(parameters);
      }
   }
}
