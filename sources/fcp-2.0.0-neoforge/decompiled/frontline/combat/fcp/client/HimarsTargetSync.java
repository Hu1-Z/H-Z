package frontline.combat.fcp.client;

import com.atsuishio.superbwarfare.event.ClientEventHandler;
import frontline.combat.fcp.entity.vehicle.Himars.HimarsEntity;
import frontline.combat.fcp.network.FCPNetwork;
import frontline.combat.fcp.network.HimarsTargetPacket;
import java.util.Objects;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent.Post;

@EventBusSubscriber(modid = "fcp", value = Dist.CLIENT)
public final class HimarsTargetSync {
   private static HimarsEntity vehicle;
   private static BlockPos sent;

   private HimarsTargetSync() {
   }

   @SubscribeEvent
   public static void onClientTick(Post event) {
      Player player = Minecraft.getInstance().player;
      if (player != null && player.getVehicle() instanceof HimarsEntity himars && himars.getSeatIndex(player) == himars.getTurretControllerIndex()) {
         BlockPos pos = ClientEventHandler.missileLockingPos;
         if (himars != vehicle || !Objects.equals(pos, sent)) {
            vehicle = himars;
            sent = pos;
            FCPNetwork.FCP_HANDLER.sendToServer(new HimarsTargetPacket(pos));
         }
      } else {
         vehicle = null;
      }
   }
}
