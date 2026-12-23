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

public class ClientMessagePlayerShoot implements CustomPacketPayload {
   public static final Type<ClientMessagePlayerShoot> TYPE = new Type(ResourceLocation.fromNamespaceAndPath("tacz", "client_player_shoot"));
   public static final StreamCodec<RegistryFriendlyByteBuf, ClientMessagePlayerShoot> STREAM_CODEC = StreamCodec.composite(
      ByteBufCodecs.VAR_LONG, message -> message.timestamp, ByteBufCodecs.FLOAT, message -> message.chargeProgress, ClientMessagePlayerShoot::new
   );
   private final long timestamp;
   private final float chargeProgress;

   @NotNull
   public Type<? extends CustomPacketPayload> type() {
      return TYPE;
   }

   public ClientMessagePlayerShoot(long timestamp) {
      this(timestamp, 0.0F);
   }

   public ClientMessagePlayerShoot(long timestamp, float chargeProgress) {
      this.timestamp = timestamp;
      this.chargeProgress = chargeProgress;
   }

   public static void handle(ClientMessagePlayerShoot message, IPayloadContext context) {
      context.enqueueWork(() -> {
         ServerPlayer entity = (ServerPlayer)context.player();
         IGunOperator.fromLivingEntity(entity).shoot(entity::getXRot, entity::getYRot, message.timestamp, message.chargeProgress);
      });
   }
}
