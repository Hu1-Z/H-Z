package frontline.combat.fcp.network;

import frontline.combat.fcp.entity.vehicle.Himars.HimarsEntity;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import org.jetbrains.annotations.Nullable;

public class HimarsTargetPacket {
   @Nullable
   private final BlockPos pos;

   public HimarsTargetPacket(@Nullable BlockPos pos) {
      this.pos = pos;
   }

   public static void encode(HimarsTargetPacket msg, FriendlyByteBuf buf) {
      buf.writeNullable(msg.pos, (b, pos) -> b.writeBlockPos(pos));
   }

   public static HimarsTargetPacket decode(FriendlyByteBuf buf) {
      return new HimarsTargetPacket((BlockPos)buf.readNullable(b -> b.readBlockPos()));
   }

   public static void handle(HimarsTargetPacket msg, Supplier<NetworkEvent.Context> ctx) {
      NetworkEvent.Context context = ctx.get();
      context.enqueueWork(() -> {
         ServerPlayer player = context.getSender();
         if (player != null && player.getVehicle() instanceof HimarsEntity himars && himars.getSeatIndex(player) == himars.getTurretControllerIndex()) {
            himars.setCoordTarget(msg.pos);
         }
      });
      context.setPacketHandled(true);
   }
}
