package com.tacz.guns.network.message;

import com.tacz.guns.api.entity.IGunOperator;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.jetbrains.annotations.NotNull;

public class ClientMessagePlayerReloadGun implements CustomPacketPayload {
   public static final ClientMessagePlayerReloadGun INSTANCE = new ClientMessagePlayerReloadGun();
   public static final Type<ClientMessagePlayerReloadGun> TYPE = new Type(ResourceLocation.fromNamespaceAndPath("tacz", "client_player_reload"));
   public static final StreamCodec<RegistryFriendlyByteBuf, ClientMessagePlayerReloadGun> STREAM_CODEC = StreamCodec.unit(INSTANCE);

   private ClientMessagePlayerReloadGun() {
   }

   @NotNull
   public Type<? extends CustomPacketPayload> type() {
      return TYPE;
   }

   public static void handle(ClientMessagePlayerReloadGun message, IPayloadContext context) {
      context.enqueueWork(() -> {
         ServerPlayer entity = (ServerPlayer)context.player();
         IGunOperator.fromLivingEntity(entity).reload();
      });
   }
}
