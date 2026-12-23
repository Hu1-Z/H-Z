package frontline.combat.fcp.network;

import frontline.combat.fcp.entity.vehicle.Stugna.StugnaRemote;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;

public class StugnaAimPacket {
   private final float yaw;
   private final float pitch;

   public StugnaAimPacket(float yaw, float pitch) {
      this.yaw = yaw;
      this.pitch = pitch;
   }

   public static void encode(StugnaAimPacket msg, FriendlyByteBuf buf) {
      buf.writeFloat(msg.yaw);
      buf.writeFloat(msg.pitch);
   }

   public static StugnaAimPacket decode(FriendlyByteBuf buf) {
      return new StugnaAimPacket(buf.readFloat(), buf.readFloat());
   }

   public static void handle(StugnaAimPacket msg, Supplier<NetworkEvent.Context> ctx) {
      NetworkEvent.Context context = ctx.get();
      context.enqueueWork(() -> {
         ServerPlayer player = context.getSender();
         if (player != null && Float.isFinite(msg.yaw) && Float.isFinite(msg.pitch)) {
            StugnaRemote.setAim(player, msg.yaw, msg.pitch);
         }
      });
      context.setPacketHandled(true);
   }
}
