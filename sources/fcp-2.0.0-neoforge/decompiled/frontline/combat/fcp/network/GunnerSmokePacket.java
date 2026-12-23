package frontline.combat.fcp.network;

import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import frontline.combat.fcp.entity.vehicle.GunnerSmoke;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;

public class GunnerSmokePacket {
   public static void encode(GunnerSmokePacket msg, FriendlyByteBuf buf) {
   }

   public static GunnerSmokePacket decode(FriendlyByteBuf buf) {
      return new GunnerSmokePacket();
   }

   public static void handle(GunnerSmokePacket msg, Supplier<NetworkEvent.Context> ctx) {
      NetworkEvent.Context context = ctx.get();
      context.enqueueWork(() -> {
         ServerPlayer player = context.getSender();
         if (player != null && player.getVehicle() instanceof VehicleEntity vehicle && GunnerSmoke.isSmokeOperator(vehicle, player)) {
            GunnerSmoke.hold(vehicle);
         }
      });
      context.setPacketHandled(true);
   }
}
