package frontline.combat.fcp.network;

import frontline.combat.fcp.entity.vehicle.VehicleInventory;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;

public class OpenVehicleHoldPacket {
   public static void encode(OpenVehicleHoldPacket msg, FriendlyByteBuf buf) {
   }

   public static OpenVehicleHoldPacket decode(FriendlyByteBuf buf) {
      return new OpenVehicleHoldPacket();
   }

   public static void handle(OpenVehicleHoldPacket msg, Supplier<NetworkEvent.Context> ctx) {
      NetworkEvent.Context context = ctx.get();
      context.enqueueWork(() -> {
         ServerPlayer player = context.getSender();
         if (player != null) {
            Entity vehicle = player.getVehicle();
            if (!(vehicle instanceof VehicleInventory)) {
               vehicle = player.getRootVehicle();
            }

            if (vehicle instanceof VehicleInventory camo) {
               camo.openHoldForRider(player);
            }
         }
      });
      context.setPacketHandled(true);
   }
}
