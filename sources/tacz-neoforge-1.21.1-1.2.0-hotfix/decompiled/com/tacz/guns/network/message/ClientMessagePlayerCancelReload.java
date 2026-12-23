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

public class ClientMessagePlayerCancelReload implements CustomPacketPayload {
   public static final ClientMessagePlayerCancelReload INSTANCE = new ClientMessagePlayerCancelReload();
   public static final Type<ClientMessagePlayerCancelReload> TYPE = new Type(ResourceLocation.fromNamespaceAndPath("tacz", "client_player_cancel_reload"));
   public static final StreamCodec<RegistryFriendlyByteBuf, ClientMessagePlayerCancelReload> STREAM_CODEC = StreamCodec.unit(INSTANCE);

   private ClientMessagePlayerCancelReload() {
   }

   @NotNull
   public Type<? extends CustomPacketPayload> type() {
      return TYPE;
   }

   public static void handle(ClientMessagePlayerCancelReload message, IPayloadContext context) {
      context.enqueueWork(() -> {
         ServerPlayer entity = (ServerPlayer)context.player();
         IGunOperator.fromLivingEntity(entity).cancelReload();
      });
   }
}
