package glitchcore.neoforge.network;

import glitchcore.network.CustomPacket;
import java.util.Optional;
import net.minecraft.client.Minecraft;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.neoforged.neoforge.network.handling.IPayloadHandler;

public class GCPayloadFactory<T extends CustomPacket<T>> {
   private final Type<? extends CustomPacketPayload> type;
   private final CustomPacket<T> packet;
   private final GCPayloadFactory<T>.PayloadHandler payloadHandler;

   public GCPayloadFactory(Type<? extends CustomPacketPayload> type, CustomPacket<T> packet) {
      this.type = type;
      this.packet = packet;
      this.payloadHandler = new GCPayloadFactory.PayloadHandler();
   }

   public Type<GCPayloadFactory<T>.PacketPayload> type() {
      return (Type<GCPayloadFactory<T>.PacketPayload>)this.type;
   }

   public StreamCodec<? super FriendlyByteBuf, GCPayloadFactory<T>.PacketPayload> getCodec() {
      return CustomPacketPayload.codec(GCPayloadFactory.PacketPayload::write, x$0 -> new GCPayloadFactory.PacketPayload(x$0));
   }

   public GCPayloadFactory<T>.PayloadHandler getPayloadHandler() {
      return this.payloadHandler;
   }

   public GCPayloadFactory<T>.PacketPayload createPayload() {
      return new GCPayloadFactory.PacketPayload(this.packet);
   }

   public class PacketPayload implements CustomPacketPayload {
      protected final T data;

      private PacketPayload(T data) {
         this.data = data;
      }

      PacketPayload(FriendlyByteBuf buf) {
         this.data = GCPayloadFactory.this.packet.decode(buf);
      }

      public void write(FriendlyByteBuf buf) {
         this.data.encode(buf);
      }

      public Type<? extends CustomPacketPayload> type() {
         return GCPayloadFactory.this.type;
      }
   }

   public class PayloadHandler implements IPayloadHandler<GCPayloadFactory<T>.PacketPayload> {
      public void handle(GCPayloadFactory<T>.PacketPayload payload, IPayloadContext context) {
         context.enqueueWork(() -> payload.data.handle(payload.data, new CustomPacket.Context() {
            @Override
            public boolean isClientSide() {
               return context.flow() == PacketFlow.CLIENTBOUND;
            }

            @Override
            public Optional<Player> getPlayer() {
               Player player = context.player();
               if (player != null) {
                  return Optional.of(player);
               } else {
                  return this.isClientSide() ? Optional.ofNullable(Minecraft.getInstance().player) : Optional.empty();
               }
            }
         }));
      }
   }
}
