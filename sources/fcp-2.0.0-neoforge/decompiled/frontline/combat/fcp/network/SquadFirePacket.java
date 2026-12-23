package frontline.combat.fcp.network;

import frontline.combat.fcp.FCP;
import frontline.combat.fcp.client.sound.SquadWeaponSounds;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;

public class SquadFirePacket {
   private final int vehicleId;
   private final String weapon;
   private final int shooterId;

   public SquadFirePacket(int vehicleId, String weapon, int shooterId) {
      this.vehicleId = vehicleId;
      this.weapon = weapon;
      this.shooterId = shooterId;
   }

   public static void encode(SquadFirePacket msg, FriendlyByteBuf buf) {
      buf.writeVarInt(msg.vehicleId);
      buf.writeUtf(msg.weapon, 64);
      buf.writeVarInt(msg.shooterId);
   }

   public static SquadFirePacket decode(FriendlyByteBuf buf) {
      return new SquadFirePacket(buf.readVarInt(), buf.readUtf(64), buf.readVarInt());
   }

   public static void handle(SquadFirePacket msg, Supplier<NetworkEvent.Context> ctx) {
      ctx.get().enqueueWork(() -> FCP.runOnClient(() -> () -> SquadWeaponSounds.onShot(msg.vehicleId, msg.weapon, msg.shooterId)));
      ctx.get().setPacketHandled(true);
   }
}
