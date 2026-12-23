package frontline.combat.fcp.network;

import frontline.combat.fcp.FCP;
import frontline.combat.fcp.client.StugnaRemoteClient;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;

public class StugnaRemoteStatePacket {
   private final int launcherId;

   public StugnaRemoteStatePacket(int launcherId) {
      this.launcherId = launcherId;
   }

   public static void encode(StugnaRemoteStatePacket msg, FriendlyByteBuf buf) {
      buf.writeVarInt(msg.launcherId);
   }

   public static StugnaRemoteStatePacket decode(FriendlyByteBuf buf) {
      return new StugnaRemoteStatePacket(buf.readVarInt());
   }

   public static void handle(StugnaRemoteStatePacket msg, Supplier<NetworkEvent.Context> ctx) {
      ctx.get().enqueueWork(() -> FCP.runOnClient(() -> () -> StugnaRemoteClient.setLauncher(msg.launcherId)));
      ctx.get().setPacketHandled(true);
   }
}
