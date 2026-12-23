package frontline.combat.fcp.network;

import frontline.combat.fcp.entity.vehicle.CamoEmplacementEntity;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;

public class ReloadEmplacementPacket {
   public static void encode(ReloadEmplacementPacket msg, FriendlyByteBuf buf) {
   }

   public static ReloadEmplacementPacket decode(FriendlyByteBuf buf) {
      return new ReloadEmplacementPacket();
   }

   public static void handle(ReloadEmplacementPacket msg, Supplier<NetworkEvent.Context> ctx) {
      NetworkEvent.Context context = ctx.get();
      context.enqueueWork(() -> {
         ServerPlayer player = context.getSender();
         if (player != null) {
            Entity vehicle = player.getVehicle();
            if (!(vehicle instanceof CamoEmplacementEntity)) {
               vehicle = player.getRootVehicle();
            }

            if (vehicle instanceof CamoEmplacementEntity emplacement) {
               emplacement.requestManualReload(player);
            }
         }
      });
      context.setPacketHandled(true);
   }
}
