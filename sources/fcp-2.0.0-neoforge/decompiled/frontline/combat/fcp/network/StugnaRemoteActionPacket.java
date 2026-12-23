package frontline.combat.fcp.network;

import frontline.combat.fcp.entity.vehicle.Stugna.StugnaRemote;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;

public class StugnaRemoteActionPacket {
   public static final byte FIRE = 0;
   public static final byte DISCONNECT = 1;
   private final byte action;

   public StugnaRemoteActionPacket(byte action) {
      this.action = action;
   }

   public static void encode(StugnaRemoteActionPacket msg, FriendlyByteBuf buf) {
      buf.writeByte(msg.action);
   }

   public static StugnaRemoteActionPacket decode(FriendlyByteBuf buf) {
      return new StugnaRemoteActionPacket(buf.readByte());
   }

   public static void handle(StugnaRemoteActionPacket msg, Supplier<NetworkEvent.Context> ctx) {
      NetworkEvent.Context context = ctx.get();
      context.enqueueWork(() -> {
         ServerPlayer player = context.getSender();
         if (player != null) {
            if (msg.action == 0) {
               StugnaRemote.fire(player);
            } else if (msg.action == 1) {
               StugnaRemote.stop(player, "Stugna-P disconnected");
            }
         }
      });
      context.setPacketHandled(true);
   }
}
