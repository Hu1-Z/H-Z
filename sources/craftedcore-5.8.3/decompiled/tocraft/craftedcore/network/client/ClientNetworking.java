package tocraft.craftedcore.network.client;

import net.minecraft.world.entity.player.Player;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import tocraft.craftedcore.client.CraftedCoreClient;
import tocraft.craftedcore.network.ModernNetworking;

@OnlyIn(Dist.CLIENT)
public class ClientNetworking {
   public static void runOrQueue(ModernNetworking.Context context, ClientNetworking.ApplicablePacket packet) {
      if (context.getPlayer() == null) {
         CraftedCoreClient.getSyncPacketQueue().add(packet);
      } else {
         context.queue(() -> packet.apply(context.getPlayer()));
      }
   }

   @FunctionalInterface
   public interface ApplicablePacket {
      void apply(Player var1);
   }
}
