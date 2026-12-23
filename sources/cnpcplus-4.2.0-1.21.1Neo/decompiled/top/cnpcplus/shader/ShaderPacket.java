package top.cnpcplus.shader;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import top.cnpcplus.shader.client.ClientShaders;

public record ShaderPacket(CompoundTag data) implements CustomPacketPayload {
   public static final Type<ShaderPacket> TYPE = new Type(ResourceLocation.fromNamespaceAndPath("cnpcplus", "shaders"));
   public static final StreamCodec<RegistryFriendlyByteBuf, ShaderPacket> STREAM_CODEC = StreamCodec.of(
      (buf, packet) -> packet.encode(buf), ShaderPacket::decode
   );

   public Type<ShaderPacket> type() {
      return TYPE;
   }

   public static void send(ServerPlayer player, CompoundTag data) {
      if (data.sizeInBytes() > 16384) {
         throw new IllegalArgumentException("Shader packet exceeds 16 KiB");
      }

      if (player.connection.hasChannel(TYPE)) {
         PacketDistributor.sendToPlayer(player, new ShaderPacket(data), new CustomPacketPayload[0]);
      }
   }

   public void encode(FriendlyByteBuf buffer) {
      buffer.writeNbt(this.data);
   }

   public static ShaderPacket decode(FriendlyByteBuf buffer) {
      if (buffer.readNbt(NbtAccounter.create(16384L)) instanceof CompoundTag data) {
         return new ShaderPacket(data);
      } else {
         throw new IllegalArgumentException("Shader payload must be a compound tag");
      }
   }

   public static void handle(ShaderPacket packet, IPayloadContext context) {
      context.enqueueWork(() -> ClientShaders.accept(packet.data));
   }
}
