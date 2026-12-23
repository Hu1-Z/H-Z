package frontline.combat.fcp.network;

import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import frontline.combat.fcp.entity.vehicle.engine.EngineControl;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;

public class EngineControlPacket {
   public static final byte HOLD = 0;
   public static final byte STOP = 1;
   private final byte action;

   public EngineControlPacket(byte action) {
      this.action = action;
   }

   public static void encode(EngineControlPacket msg, FriendlyByteBuf buf) {
      buf.writeByte(msg.action);
   }

   public static EngineControlPacket decode(FriendlyByteBuf buf) {
      return new EngineControlPacket(buf.readByte());
   }

   public static void handle(EngineControlPacket msg, Supplier<NetworkEvent.Context> ctx) {
      NetworkEvent.Context context = ctx.get();
      context.enqueueWork(() -> {
         ServerPlayer player = context.getSender();
         if (player != null && player.getVehicle() instanceof VehicleEntity vehicle && vehicle.getFirstPassenger() == player) {
            if (msg.action == 0) {
               EngineControl.holdStart(vehicle);
            } else if (msg.action == 1) {
               EngineControl.stop(vehicle);
            }
         }
      });
      context.setPacketHandled(true);
   }
}
