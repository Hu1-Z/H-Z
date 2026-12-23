package com.tacz.guns.network.message;

import com.tacz.guns.api.entity.IGunOperator;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.jetbrains.annotations.NotNull;

public class ClientMessagePlayerAim implements CustomPacketPayload {
   public static final Type<ClientMessagePlayerAim> TYPE = new Type(ResourceLocation.fromNamespaceAndPath("tacz", "client_player_aim"));
   public static final StreamCodec<RegistryFriendlyByteBuf, ClientMessagePlayerAim> STREAM_CODEC = StreamCodec.composite(
      ByteBufCodecs.BOOL, message -> message.isAim, ClientMessagePlayerAim::new
   );
   private final boolean isAim;

   @NotNull
   public Type<? extends CustomPacketPayload> type() {
      return TYPE;
   }

   public ClientMessagePlayerAim(boolean isAim) {
      this.isAim = isAim;
   }

   public static void handle(ClientMessagePlayerAim message, IPayloadContext context) {
      context.enqueueWork(() -> {
         ServerPlayer entity = (ServerPlayer)context.player();
         IGunOperator.fromLivingEntity(entity).aim(message.isAim);
      });
   }
}
