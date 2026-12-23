package frontline.combat.fcp.client;

import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.event.ClientEventHandler;
import frontline.combat.fcp.entity.vehicle.Abrams.M1a1Entity;
import frontline.combat.fcp.entity.vehicle.Leopard2.Leopard2Entity;
import frontline.combat.fcp.entity.vehicle.T72.T72Entity;
import frontline.combat.fcp.entity.vehicle.T90M.T90MEntity;
import frontline.combat.fcp.entity.vehicle.Type10.Type10Entity;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ViewportEvent.ComputeFov;

@EventBusSubscriber(modid = "fcp", value = Dist.CLIENT)
public final class GunnerSightFov {
   private static final double TANK_GUNNER_ZOOM = 2.0;

   private GunnerSightFov() {
   }

   @SubscribeEvent(priority = EventPriority.LOW)
   public static void onFov(ComputeFov event) {
      Minecraft mc = Minecraft.getInstance();
      Player player = mc.player;
      if (player != null && !ClientEventHandler.zoomVehicle && mc.options.getCameraType().isFirstPerson()) {
         if (player.getVehicle() instanceof VehicleEntity tank
            && (
               tank instanceof M1a1Entity
                  || tank instanceof T72Entity
                  || tank instanceof T90MEntity
                  || tank instanceof Type10Entity
                  || tank instanceof Leopard2Entity
            )) {
            if (tank.getSeatIndex(player) == tank.computed().getTurretControllerIndex()) {
               event.setFOV(event.getFOV() / 2.0);
            }
         }
      }
   }
}
