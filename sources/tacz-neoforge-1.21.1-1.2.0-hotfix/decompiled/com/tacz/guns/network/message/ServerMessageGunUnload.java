package com.tacz.guns.network.message;

import com.tacz.guns.client.sound.SoundPlayManager;
import net.minecraft.client.Minecraft;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public class ServerMessageGunUnload implements CustomPacketPayload {
   public static final Type<ServerMessageGunUnload> TYPE = new Type(ResourceLocation.fromNamespaceAndPath("tacz", "server_message_gun_unload"));
   public static final StreamCodec<RegistryFriendlyByteBuf, ServerMessageGunUnload> STREAM_CODEC = StreamCodec.of(
      (buf, message) -> encode(message, buf), ServerMessageGunUnload::decode
   );
   private final ResourceLocation gunId;
   private final ResourceLocation gunDisplayId;

   public Type<? extends CustomPacketPayload> type() {
      return TYPE;
   }

   public ServerMessageGunUnload(ResourceLocation gunId, ResourceLocation gunDisplayId) {
      this.gunId = gunId;
      this.gunDisplayId = gunDisplayId;
   }

   public static void encode(ServerMessageGunUnload message, RegistryFriendlyByteBuf buf) {
      buf.writeResourceLocation(message.gunId);
      buf.writeResourceLocation(message.gunDisplayId);
   }

   public static ServerMessageGunUnload decode(RegistryFriendlyByteBuf buf) {
      return new ServerMessageGunUnload(buf.readResourceLocation(), buf.readResourceLocation());
   }

   public static void handle(ServerMessageGunUnload message, IPayloadContext context) {
      if (context.flow().isClientbound()) {
         context.enqueueWork(() -> playSound(message));
      }
   }

   @OnlyIn(Dist.CLIENT)
   private static void playSound(ServerMessageGunUnload message) {
      Player player = Minecraft.getInstance().player;
      if (player != null) {
         SoundPlayManager.playUnloadSound(player, message.gunId, message.gunDisplayId);
      }
   }
}
