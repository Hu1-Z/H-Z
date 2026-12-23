package bin.cnpcplus.trader.network;

import bin.cnpcplus.trader.client.TraderPageSyncClient;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record PacketTraderPageSync(int page) implements CustomPacketPayload {
   public static final Type<PacketTraderPageSync> TYPE = new Type(ResourceLocation.fromNamespaceAndPath("cnpcplus", "trader_page_sync"));
   public static final StreamCodec<RegistryFriendlyByteBuf, PacketTraderPageSync> STREAM_CODEC = StreamCodec.composite(
      ByteBufCodecs.VAR_INT, PacketTraderPageSync::page, PacketTraderPageSync::new
   );

   public Type<? extends CustomPacketPayload> type() {
      return TYPE;
   }

   public static void handle(PacketTraderPageSync msg, IPayloadContext ctx) {
      ctx.enqueueWork(() -> {
         if (msg.page() >= 0 && msg.page() < 64) {
            TraderPageSyncClient.apply(ctx.player(), msg.page());
         }
      });
   }
}
