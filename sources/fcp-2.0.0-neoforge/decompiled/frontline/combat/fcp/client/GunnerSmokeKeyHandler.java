package frontline.combat.fcp.client;

import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.init.ModKeyMappings;
import frontline.combat.fcp.entity.vehicle.GunnerSmoke;
import frontline.combat.fcp.network.FCPNetwork;
import frontline.combat.fcp.network.GunnerSmokePacket;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent.Post;

@EventBusSubscriber(modid = "fcp", value = Dist.CLIENT)
public final class GunnerSmokeKeyHandler {
   private GunnerSmokeKeyHandler() {
   }

   @SubscribeEvent
   public static void onClientTick(Post event) {
      Minecraft mc = Minecraft.getInstance();
      Player player = mc.player;
      if (player != null && mc.screen == null) {
         if (ModKeyMappings.RELEASE_DECOY.isDown() && player.getVehicle() instanceof VehicleEntity vehicle && GunnerSmoke.isSmokeOperator(vehicle, player)) {
            FCPNetwork.FCP_HANDLER.sendToServer(new GunnerSmokePacket());
         }
      }
   }
}
