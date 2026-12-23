package frontline.combat.fcp.client;

import com.atsuishio.superbwarfare.init.ModKeyMappings;
import frontline.combat.fcp.entity.vehicle.CamoEmplacementEntity;
import frontline.combat.fcp.network.FCPNetwork;
import frontline.combat.fcp.network.ReloadEmplacementPacket;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent.Post;

@EventBusSubscriber(modid = "fcp", value = Dist.CLIENT)
public final class EmplacementReloadKeyHandler {
   private static boolean wasDown = false;

   private EmplacementReloadKeyHandler() {
   }

   @SubscribeEvent
   public static void onClientTick(Post event) {
      Minecraft mc = Minecraft.getInstance();
      Player player = mc.player;
      if (player != null && mc.screen == null) {
         boolean down = ModKeyMappings.RELOAD.isDown();
         if (down && !wasDown && isManningEmplacement(player)) {
            FCPNetwork.FCP_HANDLER.sendToServer(new ReloadEmplacementPacket());
         }

         wasDown = down;
      } else {
         wasDown = false;
      }
   }

   private static boolean isManningEmplacement(Player player) {
      Entity vehicle = player.getVehicle();
      return vehicle instanceof CamoEmplacementEntity ? true : player.getRootVehicle() instanceof CamoEmplacementEntity;
   }
}
