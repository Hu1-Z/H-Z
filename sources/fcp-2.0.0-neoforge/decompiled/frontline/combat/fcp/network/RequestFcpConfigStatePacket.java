package frontline.combat.fcp.network;

import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;

public class RequestFcpConfigStatePacket {
   public static void encode(RequestFcpConfigStatePacket msg, FriendlyByteBuf buf) {
   }

   public static RequestFcpConfigStatePacket decode(FriendlyByteBuf buf) {
      return new RequestFcpConfigStatePacket();
   }

   public static void handle(RequestFcpConfigStatePacket msg, Supplier<NetworkEvent.Context> ctx) {
      ctx.get().enqueueWork(() -> {
         ServerPlayer player = ctx.get().getSender();
         if (player != null) {
            SetMulticrewPacket.sendStateTo(player);
         }
      });
      ctx.get().setPacketHandled(true);
   }
}
