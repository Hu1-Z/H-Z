package com.tacz.guns.network.message;

import com.tacz.guns.GunMod;
import com.tacz.guns.api.entity.IGunOperator;
import com.tacz.guns.entity.shooter.ShooterDataHolder;
import com.tacz.guns.util.time.GunTime;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.apache.logging.log4j.Marker;
import org.apache.logging.log4j.MarkerManager;
import org.jetbrains.annotations.NotNull;

public class ClientMessageSyncBaseTimestamp implements CustomPacketPayload {
   public static final ClientMessageSyncBaseTimestamp INSTANCE = new ClientMessageSyncBaseTimestamp();
   public static final Type<ClientMessageSyncBaseTimestamp> TYPE = new Type(ResourceLocation.fromNamespaceAndPath("tacz", "client_sync_base_timestamp"));
   public static final StreamCodec<RegistryFriendlyByteBuf, ClientMessageSyncBaseTimestamp> STREAM_CODEC = StreamCodec.unit(INSTANCE);
   private static final Marker MARKER = MarkerManager.getMarker("SYNC_BASE_TIMESTAMP");

   private ClientMessageSyncBaseTimestamp() {
   }

   @NotNull
   public Type<? extends CustomPacketPayload> type() {
      return TYPE;
   }

   public static void encode(ClientMessageSyncBaseTimestamp message, RegistryFriendlyByteBuf buf) {
   }

   public static ClientMessageSyncBaseTimestamp decode(RegistryFriendlyByteBuf buf) {
      return new ClientMessageSyncBaseTimestamp();
   }

   public static void handle(ClientMessageSyncBaseTimestamp message, IPayloadContext context) {
      if (context.flow().isServerbound()) {
         long timestamp = GunTime.nowMillis();
         context.enqueueWork(() -> {
            ServerPlayer entity = (ServerPlayer)context.player();
            if (entity != null) {
               ShooterDataHolder dataHolder = IGunOperator.fromLivingEntity(entity).getDataHolder();
               dataHolder.baseTimestamp = timestamp;
               GunMod.LOGGER.debug(MARKER, "Update server base timestamp: {}", dataHolder.baseTimestamp);
            }
         });
      }
   }
}
